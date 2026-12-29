package com.codingshuttle.paystack.payment.entity;

import com.codingshuttle.paystack.common.entity.BaseEntity;
import com.codingshuttle.paystack.common.enums.PaymentActor;
import com.codingshuttle.paystack.common.enums.PaymentEvent;
import com.codingshuttle.paystack.common.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_transition_log",
    indexes = {
        @Index(name = "idx_payment_transition_log_payment_id", columnList = "payment_id")
    }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentTransitionLog extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Enumerated(EnumType.STRING)
    private PaymentStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentEvent event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus toStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentActor actor;

    @Column(nullable = false)
    private LocalDateTime occurredAt;
}
