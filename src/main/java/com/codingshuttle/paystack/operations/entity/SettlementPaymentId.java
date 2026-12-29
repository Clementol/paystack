package com.codingshuttle.paystack.operations.entity;

import com.codingshuttle.paystack.common.entity.BaseEntity;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import lombok.*;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
@Embeddable
public class SettlementPaymentId {
    private UUID paymentId;
    private UUID settlementId;
}
