package com.codingshuttle.paystack.payment.repository;

import com.codingshuttle.paystack.common.enums.OutboxStatus;
import com.codingshuttle.paystack.payment.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
