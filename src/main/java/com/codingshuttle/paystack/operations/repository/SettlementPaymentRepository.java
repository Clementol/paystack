package com.codingshuttle.paystack.operations.repository;

import com.codingshuttle.paystack.operations.entity.SettlementPayment;
import com.codingshuttle.paystack.operations.entity.SettlementPaymentId;
import org.springframework.data.jpa.repository.JpaRepository;


public interface SettlementPaymentRepository extends JpaRepository<SettlementPayment, SettlementPaymentId> {
}
