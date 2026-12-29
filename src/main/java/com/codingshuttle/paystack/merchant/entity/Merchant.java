package com.codingshuttle.paystack.merchant.entity;

import com.codingshuttle.paystack.common.entity.BaseEntity;
import com.codingshuttle.paystack.common.enums.BusinessType;
import com.codingshuttle.paystack.common.enums.MerchantStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "merchant",
    indexes = {
        @Index(name = "idx_merchant_status", columnList = "status")
    }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Merchant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, length = 200)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = true, length = 20)
    private String contactNumber;

    @Enumerated(EnumType.STRING)
    private BusinessType businessType;

    @Column(length = 100)
    private String businessName;

    @Column(length = 200)
    private String websiteUrl;

    @Enumerated(EnumType.STRING)
    private MerchantStatus status = MerchantStatus.PENDING_KYC;

    @Column(length = 20)
    private String vatId;

    @Column(length = 20)
    private String tinId; // --> panId

    @Column(length = 20, nullable = true)
    private String settlementBankAccount;  // Account number

    @Column(length = 20,  nullable = true)
    private String settlementBankCode; // Bank Code (057-zenith)

    @Column(length = 200)
    private String settlementBankAccountHolderName;


}
