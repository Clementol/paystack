package com.codingshuttle.paystack.payment.gateway;

import com.codingshuttle.paystack.payment.gateway.dto.PaymentRequest;
import com.codingshuttle.paystack.payment.gateway.dto.PaymentResult;

import java.util.UUID;

public interface PaymentAdapter {

    PaymentResult initiate(PaymentRequest request);

    PaymentResult capture(UUID paymentId);
}
