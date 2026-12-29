package com.codingshuttle.paystack.merchant.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateWebhookConfigRequest(
        @NotBlank(message = "Webhook URL is required")
        @Size
        @Pattern(regexp = "^https?://.*", message = "Webhook URL must be a valid http(s) URL")
        String targetUrl,

        // e.g "PAYMENT_STATUS_CHANGED,REFUND_CREATED"
        @Size(max = 1000)
        String eventTypes
) {
}
