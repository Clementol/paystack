package com.codingshuttle.paystack.payment.gateway.adapter;

import com.codingshuttle.paystack.payment.gateway.PaymentAdapter;
import com.codingshuttle.paystack.payment.gateway.dto.PaymentRequest;
import com.codingshuttle.paystack.payment.gateway.dto.PaymentResult;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorResponse;
import com.codingshuttle.paystack.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class CardPaymentAdapter implements PaymentAdapter {

    private final VaultService vaultService;

    @Override
    public PaymentResult initiate(PaymentRequest request) {
        String token = (String) request.methodDetails().get("token");
        PaymentProcessorResponse response = vaultService.charge(
                request.paymentId(), token, request.amount(), request.methodDetails()
        );
        return switch (response) {
            case PaymentProcessorResponse.Failure failure ->
                    new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
            case PaymentProcessorResponse.Pending pending ->
                    new PaymentResult.Pending(pending.processorReference());
            case PaymentProcessorResponse.Success success ->
                    new PaymentResult.Success(success.bankReference());
        };

    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("CARD_REF");
    }
}
