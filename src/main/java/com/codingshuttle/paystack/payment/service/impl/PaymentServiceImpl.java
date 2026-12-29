package com.codingshuttle.paystack.payment.service.impl;

import com.codingshuttle.paystack.common.enums.EventAggregateType;
import com.codingshuttle.paystack.common.enums.OrderStatus;
import com.codingshuttle.paystack.common.enums.PaymentEvent;
import com.codingshuttle.paystack.common.enums.PaymentStatus;
import com.codingshuttle.paystack.common.exception.BusinessRuleViolationException;
import com.codingshuttle.paystack.common.exception.ResourceNotFoundException;
import com.codingshuttle.paystack.payment.dto.request.PaymentInitRequest;
import com.codingshuttle.paystack.payment.dto.response.PaymentResponse;
import com.codingshuttle.paystack.payment.entity.OrderRecord;
import com.codingshuttle.paystack.payment.entity.Payment;
import com.codingshuttle.paystack.payment.gateway.PaymentGatewayRouter;
import com.codingshuttle.paystack.payment.gateway.dto.PaymentRequest;
import com.codingshuttle.paystack.payment.gateway.dto.PaymentResult;
import com.codingshuttle.paystack.payment.mapper.PaymentMapper;
import com.codingshuttle.paystack.payment.outbox.OutboxEventPublisher;
import com.codingshuttle.paystack.payment.repository.OrderRepository;
import com.codingshuttle.paystack.payment.repository.PaymentRepository;
import com.codingshuttle.paystack.payment.service.PaymentService;
import com.codingshuttle.paystack.payment.statemachine.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService  paymentTransitionService;
    private final OutboxEventPublisher eventPublisher;

    @Override
    @Transactional()
    public PaymentResponse initiate(UUID merchantId, PaymentInitRequest request) {
//        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(request.orderId(), merchantId)
//                .orElseThrow(() -> new ResourceNotFoundException("Order", request.orderId()));

        OrderRecord orderRecord = orderRepository.findByIdAndMerchantIdForUpdate(request.orderId(), merchantId);
//                .orElseThrow(() -> new ResourceNotFoundException("Order", request.orderId()));

        if (!orderRecord.getStatus().isPayable()) {
            throw new BusinessRuleViolationException("ORDER_NOT_PAYABLE",
                    "Order cannot accept payment in status " + orderRecord.getStatus());
        }
        orderRecord.setStatus(OrderStatus.ATTEMPTED);
        orderRecord.setAttempts(orderRecord.getAttempts() + 1);

        Payment payment = Payment.builder()
                .orderRecord(orderRecord)
                .merchantId(merchantId)
                .money(orderRecord.getAmount())
                .status(PaymentStatus.CREATED)
                .method(request.method())
                .idempotencyKey(UUID.randomUUID().toString()) // TODO: check later
                .methodDetails(request.methodDetails())
                .build();
        payment = paymentRepository.save(payment);

        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(), request.orderId(),
                merchantId, orderRecord.getAmount(), request.method(), request.methodDetails()
        );

        paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_ATTEMPT);
        PaymentResult paymentResult = paymentGatewayRouter.initiate(paymentRequest);
        


        switch (paymentResult) {
            case PaymentResult.Pending pending -> payment.setProcessorReference(pending.registrationRef());
            case PaymentResult.Failure failure -> {
//                payment.setStatus(PaymentStatus.FAILED);
                paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
            case PaymentResult.Success success -> {
                log.warn("Invalid state");
                return null;
            }
        }

        payment = paymentRepository.save(payment);
        orderRepository.save(orderRecord);

        // send an outbox (Kafka event)
        eventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(), "PAYMENT_CREATED",
                Map.of("orderId", orderRecord.getId(),
                        "paymentId", payment.getId(),
                        "merchantId", merchantId.toString(),
                        "paymentStatus", payment.getStatus().toString(),
                        "amountUnits", orderRecord.getAmount().getAmountUnits(),
                        "amountCurrency", orderRecord.getAmount().getCurrency(),
                        "paymentMethod", payment.getMethod()
                )
        );

        return paymentMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {
//        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId, merchantId)
//                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        Payment payment = paymentRepository.findByIdAndMerchantIdForUpdate(paymentId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

         // statemachine
        paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);

        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);

        if (paymentResult instanceof PaymentResult.Success success) {
//            payment.setStatus(PaymentStatus.CAPTURED);
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setCapturedAt(LocalDateTime.now());
            log.info("Payment captured paymentID: {}", paymentId);
        } else if(paymentResult instanceof PaymentResult.Failure) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);

            payment.setErrorCode(payment.getErrorCode());
            payment.setErrorDescription(payment.getErrorDescription());
            log.warn("Payment failed failed, paymentID: {}", paymentId);
        }
        payment = paymentRepository.save(payment);
        // save outbox event for (Kafka event)
        eventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(), "PAYMENT_STATUS_CHANGED",
                Map.of("orderId", payment.getOrderRecord().getId().toString(),
                        "paymentId", payment.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "paymentStatus", payment.getStatus().toString(),
                        "amountUnits", payment.getMoney().getAmountUnits(),
                        "amountCurrency", payment.getOrderRecord().getAmount().getCurrency(),
                        "paymentMethod", payment.getMethod()
                )
        );

        return paymentMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public void resolveAuthorization(UUID paymentId, boolean approve, String bankRef, String errorCode, String errorDescription) {

        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        if (payment.getStatus() != PaymentStatus.AUTHORIZING) {
            log.warn("Payment is not in Authorizing state, paymentID: {}, status: {}", paymentId, payment.getStatus());
            return;
        }

        OrderRecord orderRecord = payment.getOrderRecord();

        if (approve) {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());

            // Auto-capture
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
            PaymentResult captureResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);

            if (captureResult instanceof PaymentResult.Success success) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
                payment.setCapturedAt(LocalDateTime.now());
                orderRecord.setStatus(OrderStatus.PAID);
            } else if (captureResult instanceof PaymentResult.Failure failure) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
                payment.setErrorCode(payment.getErrorCode());
                payment.setErrorDescription(payment.getErrorDescription());
            }

        } else  {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);

        }
        paymentRepository.save(payment);
        orderRepository.save(orderRecord);
        // TODO: send an outbox (kafka event)
        eventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(), "PAYMENT_STATUS_CHANGED",
                Map.of("orderId", payment.getOrderRecord().getId().toString(),
                        "paymentId", payment.getId().toString(),
                        "merchantId", payment.getMerchantId().toString(),
                        "paymentStatus", payment.getStatus().toString(),
                        "amountUnits", payment.getMoney().getAmountUnits(),
                        "amountCurrency", payment.getOrderRecord().getAmount().getCurrency(),
                        "paymentMethod", payment.getMethod()
                )
        );
    }
}



















