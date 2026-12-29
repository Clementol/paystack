package com.codingshuttle.paystack.vault.service;

import com.codingshuttle.paystack.common.entity.Money;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorResponse;
import com.codingshuttle.paystack.vault.dto.request.TokenizeRequest;
import com.codingshuttle.paystack.vault.dto.response.TokenizeResponse;
import jakarta.validation.Valid;

import java.util.Map;
import java.util.UUID;

public interface VaultService {
    TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId);

    PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails);
}
