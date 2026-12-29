package com.codingshuttle.paystack.payment.gateway.dto;

import com.codingshuttle.paystack.common.entity.Money;
import com.codingshuttle.paystack.common.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;

public record PaymentRequest(
        UUID paymentId,
        UUID orderId,
        UUID merchantId,
        Money amount,
        PaymentMethod method,
        Map<String, Object> methodDetails
) {
}
