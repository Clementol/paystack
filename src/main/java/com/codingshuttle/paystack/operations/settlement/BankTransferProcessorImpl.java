package com.codingshuttle.paystack.operations.settlement;

import com.codingshuttle.paystack.common.entity.Money;
import com.codingshuttle.paystack.common.util.RandomizerUtil;
import com.codingshuttle.paystack.operations.settlement.dto.BankTransferResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class BankTransferProcessorImpl implements BankTransferProcessor {

    @Override
    public BankTransferResult initiate(UUID settlementId, UUID merchantId, Money amount, String bankAccount, String bankCode) {
        // Call the Bank API
        String registrationRef = "TXN_" + RandomizerUtil.randomBase64(12);

        log.debug("Bank Transfer call completed for settlementId: {}, registrationRef: {}", settlementId, registrationRef);

        return new BankTransferResult(registrationRef);
    }
}
