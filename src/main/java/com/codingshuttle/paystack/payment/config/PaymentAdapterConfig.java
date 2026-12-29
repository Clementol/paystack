package com.codingshuttle.paystack.payment.config;

import com.codingshuttle.paystack.common.enums.PaymentMethod;
import com.codingshuttle.paystack.payment.gateway.PaymentAdapter;
import com.codingshuttle.paystack.payment.gateway.adapter.BankTransferAdapter;
import com.codingshuttle.paystack.payment.gateway.adapter.CardPaymentAdapter;
import com.codingshuttle.paystack.payment.gateway.adapter.UssdTransferAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@RequiredArgsConstructor
@Configuration
public class PaymentAdapterConfig {

    private final BankTransferAdapter bankTransferAdapter;
    private final CardPaymentAdapter cardPaymentAdapter;
    private final UssdTransferAdapter ussdTransferAdapter;

    @Bean
    public Map<PaymentMethod, PaymentAdapter> paymentAdapterMap() {
        return Map.of(
                PaymentMethod.CARD, cardPaymentAdapter,
                PaymentMethod.BANK_TRANSFER, bankTransferAdapter,
                PaymentMethod.USSD, ussdTransferAdapter
        );
    }
}
