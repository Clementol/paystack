package com.codingshuttle.paystack.merchant.repository;

import com.codingshuttle.paystack.common.enums.MerchantStatus;
import com.codingshuttle.paystack.merchant.entity.Merchant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {
    boolean existsByEmail(String email);

    List<Merchant> findByStatus(MerchantStatus merchantStatus);
}
