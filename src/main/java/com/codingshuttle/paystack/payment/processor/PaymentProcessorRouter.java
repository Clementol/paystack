package com.codingshuttle.paystack.payment.processor;

import com.codingshuttle.paystack.common.enums.PaymentMethod;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorRequest;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorResponse;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Map;


@Component
@RequiredArgsConstructor
public class PaymentProcessorRouter {

    private final Map<PaymentMethod, PaymentProcessor> paymentProcessor;

    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        PaymentProcessor processor = paymentProcessor.get(request.method());
        if (processor == null) {
            throw new IllegalArgumentException("No PaymentProcessor found for method: " + request.method());
        }
        return processor.charge(request);
    }
}
