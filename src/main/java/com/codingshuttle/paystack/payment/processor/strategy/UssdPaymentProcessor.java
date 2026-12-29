package com.codingshuttle.paystack.payment.processor.strategy;

import com.codingshuttle.paystack.common.util.RandomizerUtil;
import com.codingshuttle.paystack.payment.processor.PaymentProcessor;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorRequest;
import com.codingshuttle.paystack.payment.processor.dto.PaymentProcessorResponse;
import org.springframework.stereotype.Component;

@Component
public class UssdPaymentProcessor implements PaymentProcessor {

    final String VPA_CODE_FAIL = "fail@okaxis";

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        String bankCode = request.methodDetails() != null ?
                request.methodDetails().get("vpa").toString() : null;

        // simulation
        if (VPA_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure("USSD_REJECTED",
                    "Bank rejected the transaction registration");
        }
        String processorRef = "USSD_" + RandomizerUtil.randomBase64(16);

        return new PaymentProcessorResponse.Pending(processorRef);
    }

}
