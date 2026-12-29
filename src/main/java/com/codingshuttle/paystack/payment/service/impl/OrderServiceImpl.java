package com.codingshuttle.paystack.payment.service.impl;

import com.codingshuttle.paystack.common.enums.EventAggregateType;
import com.codingshuttle.paystack.common.enums.OrderStatus;
import com.codingshuttle.paystack.common.exception.BusinessRuleViolationException;
import com.codingshuttle.paystack.common.exception.DuplicateResourceException;
import com.codingshuttle.paystack.common.exception.ResourceNotFoundException;
import com.codingshuttle.paystack.merchant.service.CustomerService;
import com.codingshuttle.paystack.payment.dto.request.CreateOrderRequest;
import com.codingshuttle.paystack.payment.dto.response.OrderResponse;
import com.codingshuttle.paystack.payment.dto.response.PaymentResponse;
import com.codingshuttle.paystack.payment.entity.OrderRecord;
import com.codingshuttle.paystack.payment.entity.OutboxEvent;
import com.codingshuttle.paystack.payment.entity.Payment;
import com.codingshuttle.paystack.payment.mapper.OrderMapper;
import com.codingshuttle.paystack.payment.mapper.PaymentMapper;
import com.codingshuttle.paystack.payment.outbox.OutboxEventPublisher;
import com.codingshuttle.paystack.payment.repository.OrderRepository;
import com.codingshuttle.paystack.payment.repository.PaymentRepository;
import com.codingshuttle.paystack.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    private final CustomerService customerService;
    private final OutboxEventPublisher eventPublisher;

    @Value("${payment.order.default-order-expiry-minutes:30}")
    private int defaultOrderExpiryMinutes;

    @Override
    @Transactional()
    public OrderResponse create(UUID merchantId, CreateOrderRequest request) {
        if (request.receipt() != null && orderRepository.existsByMerchantIdAndReceipt(merchantId, request.receipt())) {
            throw new DuplicateResourceException("ORDER_RECEIPT_DUPLICATE", "Order with receipt already exists: "+request.receipt());
        }

        UUID customerId = null;
        if (request.customer() != null) {
            customerId = customerService.findOrCreate(
                    merchantId,
                    request.customer().email(),
                    request.customer().name(),
                    request.customer().phone()
            );
        }

        OrderRecord orderRecord = OrderRecord.builder()
                .receipt(request.receipt())
                .amount(request.amount())
                .notes(request.notes())
                .merchantId(merchantId)
                .customerId(customerId)
                .status(OrderStatus.CREATED)
                .expiresAt(request.expiresAt() != null ? request.expiresAt() :
                        LocalDateTime.now().plusMinutes(defaultOrderExpiryMinutes))
                .build();
        orderRecord =  orderRepository.save(orderRecord);

        // outbox event for Kafka
        eventPublisher.publish(EventAggregateType.ORDER, orderRecord.getId(), "ORDER_CREATED",
                Map.of("orderId", orderRecord.getId(),
                        "merchantId", merchantId.toString(),
                        "orderStatus", orderRecord.getStatus().name(),
                        "amountUnits", orderRecord.getAmount().getAmountUnits(),
                        "amountCurrency", orderRecord.getAmount().getCurrency()
                        )
                );


        return orderMapper.toOrderResponse(orderRecord);
    }

    @Override
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return orderMapper.toOrderResponse(orderRecord);

    }

    @Override
    @Transactional
    public OrderResponse cancel(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        if (orderRecord.getStatus().equals(OrderStatus.CANCELED) || orderRecord.getStatus().equals(OrderStatus.PAID)) {
            throw new BusinessRuleViolationException("ORDER_CANNOT_CANCELED", "Order with receipt canceled with status: "+orderRecord.getStatus());
        }
        orderRecord.setStatus(OrderStatus.CANCELED);
        orderRecord = orderRepository.save(orderRecord);
        eventPublisher.publish(EventAggregateType.ORDER, orderRecord.getId(), "ORDER_CANCELED",
                Map.of("orderId", orderRecord.getId(),
                        "merchantId", merchantId.toString(),
                        "orderStatus", orderRecord.getStatus().name(),
                        "amountUnits", orderRecord.getAmount().getAmountUnits(),
                        "amountCurrency", orderRecord.getAmount().getCurrency()
                )
        );
        return orderMapper.toOrderResponse(orderRecord);

    }

    @Override
    public List<PaymentResponse> listPayments(UUID merchantId, UUID orderId) {

        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        List<Payment> paymentList = paymentRepository.findByOrderRecord_Id(orderId);
//        return paymentList.stream().map(
//                paymentMapper::toPaymentResponse
//        ).collect(Collectors.toList());
        return paymentMapper.toPaymentResponseList(paymentList);

    }
}












