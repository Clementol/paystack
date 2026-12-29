package com.codingshuttle.paystack.payment.config;

import com.codingshuttle.paystack.common.enums.PaymentMethod;
import com.codingshuttle.paystack.payment.processor.PaymentProcessor;
import com.codingshuttle.paystack.payment.processor.strategy.BankTransferPaymentProcessor;
import com.codingshuttle.paystack.payment.processor.strategy.CardPaymentProcessor;
import com.codingshuttle.paystack.payment.processor.strategy.UssdPaymentProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class PaymentProcessorConfig {

    private final CardPaymentProcessor  cardPaymentProcessor;
    private final BankTransferPaymentProcessor bankTransferPaymentProcessor;
    private final UssdPaymentProcessor ussdPaymentProcessor;

    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessorMap() {
        return Map.of(
                PaymentMethod.CARD, cardPaymentProcessor,
                PaymentMethod.BANK_TRANSFER, bankTransferPaymentProcessor,
                PaymentMethod.USSD, ussdPaymentProcessor
        );
    }

}
