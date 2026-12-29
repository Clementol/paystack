package com.codingshuttle.paystack.merchant.dto.response;

import com.codingshuttle.paystack.common.enums.Environment;

import java.util.UUID;

public record ApiKeyCreateResponse(
        UUID id,
        String keyId,
        String keySecret,
        Environment environment
) {
}
