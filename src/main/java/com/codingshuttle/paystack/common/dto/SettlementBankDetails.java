package com.codingshuttle.paystack.common.dto;

public record SettlementBankDetails(
        String accountNumber,
        String bankCode,
        String accountHolderName
) {
}
