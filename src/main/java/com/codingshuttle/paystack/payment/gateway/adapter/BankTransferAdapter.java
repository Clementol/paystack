package com.codingshuttle.paystack.payment.gateway.adapter;

import com.codingshuttle.paystack.common.enums.PaymentMethod;
import com.codingshuttle.paystack.payment.gateway.PaymentAdapter;
import com.codingshuttle.paystack.payment.gateway.dto.PaymentRequest;
import com.codingshuttle.paystack.payment.gateway.dto.PaymentResult;
import com.codingshuttle.paystack.payment.processor.PaymentProcessorRouter;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorRequest;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class BankTransferAdapter implements PaymentAdapter {

    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public PaymentResult initiate(PaymentRequest request) {
        log.info("Initiating payment request with Bank Transfer, paymentId: {}", request.paymentId());

        try {

            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.nonCard(
                    request.paymentId(),
                    PaymentMethod.BANK_TRANSFER, request.amount(),
                    request.methodDetails()
            );

            PaymentProcessorResponse paymentProcessorResponse = paymentProcessorRouter.charge(paymentProcessorRequest);

            return switch (paymentProcessorResponse) {
                case PaymentProcessorResponse.Failure failure ->
                    new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
                case PaymentProcessorResponse.Pending pending ->
                    new PaymentResult.Pending(pending.processorReference());
                case PaymentProcessorResponse.Success success ->
                    new PaymentResult.Success(success.bankReference());
            };
        } catch (Exception e) {
            log.warn("Bank Transfer Failed, paymentId: {}", request.paymentId(), e);
            return new PaymentResult.Failure("BANK_TRANSFER_FAILED", e.getMessage());
        }

    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("BANK_REF");
    }
}













