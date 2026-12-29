package com.codingshuttle.paystack.payment.processor.strategy;

import com.codingshuttle.paystack.common.util.RandomizerUtil;
import com.codingshuttle.paystack.payment.processor.PaymentProcessor;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorRequest;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorResponse;
import org.springframework.stereotype.Component;

@Component
public class BankTransferPaymentProcessor implements PaymentProcessor {

    final String BANK_CODE_FAIL = "BANK_CODE_FAIL";

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        String bankCode = request.methodDetails() != null ?
                (String) request.methodDetails().getOrDefault("BANK", "").toString() : null;

        if (bankCode == null) {
            return new PaymentProcessorResponse.Failure("EMPTY_BANK_CODE", "Bank code is empty");
        }

        // simulation
        if (BANK_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure("BANK_REJECTED",
                    "Bank rejected the transaction registration");
        }
        String processorRef = "TRA_" + RandomizerUtil.randomBase64(16);

        String redirectRef = "http://bank.com/" + processorRef;
        // Call the third party


        return new PaymentProcessorResponse.Pending(processorRef);
    }
}











