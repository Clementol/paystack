package com.codingshuttle.paystack.merchant.dto.response;

import com.codingshuttle.paystack.common.enums.BusinessType;
import com.codingshuttle.paystack.common.enums.MerchantStatus;

import java.util.UUID;

public record MerchantResponse(
        UUID id,
        String name,
        String email,
        String businessName,
        BusinessType businessType,
        MerchantStatus merchantStatus
        ) {
}


