package com.codingshuttle.paystack.operations.settlement;

import com.codingshuttle.paystack.common.entity.Money;
import com.codingshuttle.paystack.operations.settlement.dto.BankTransferResult;

import java.util.UUID;

public interface BankTransferProcessor {

    BankTransferResult initiate(UUID settlementId, UUID merchantId, Money amount, String bankAccount, String bankCode);

}
