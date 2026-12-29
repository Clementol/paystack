package com.codingshuttle.paystack.operations.repository;

import com.codingshuttle.paystack.common.enums.SettlementStatus;
import com.codingshuttle.paystack.operations.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {
    List<Settlement> findByStatus(SettlementStatus settlementStatus);
}
