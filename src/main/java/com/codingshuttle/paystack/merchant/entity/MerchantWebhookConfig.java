package com.codingshuttle.paystack.merchant.entity;

import com.codingshuttle.paystack.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "merchant_webhook_config",
    indexes = {
        @Index(name = "idx_webhook_merchant_id", columnList = "merchant_id, enabled")
    }
)
public class MerchantWebhookConfig extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(nullable = false)
    private String targetUrl; // https://api.jumia.com/webhook

    @Column(nullable = false, length = 255)
    private String webhookSecret;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(length = 255)
    // order.created, payment.captured
    private String eventTypes; // comma-seperated list of events types to subscribe to.


    public boolean isSubscribedTo(String eventType) {
        if (eventTypes == null || eventTypes.isBlank()) {
            return true;
        }
        for (String type: eventTypes.split(",")) {
            String trimmed = type.trim();
            if (trimmed.equalsIgnoreCase("ALL") ||  trimmed.equalsIgnoreCase(eventType)) {
                return true;
            }
        }
        return false;
    }

}
