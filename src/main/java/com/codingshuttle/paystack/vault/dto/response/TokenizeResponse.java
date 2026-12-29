package com.codingshuttle.paystack.vault.dto.response;

import com.codingshuttle.paystack.common.enums.CardBrand;

public record TokenizeResponse(
        String token,
        String lastFour,
        CardBrand brand,
        Integer expiryMonth,
        Integer expiryYear
) {
}
