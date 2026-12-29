package com.codingshuttle.paystack.merchant.dto.request;

import com.codingshuttle.paystack.common.enums.Environment;
import jakarta.validation.constraints.NotNull;

public record CreateApiKeyRequest(

   @NotNull(message = "environment cannot be null")
    Environment environment
) {
}
