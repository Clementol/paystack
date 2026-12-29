package com.codingshuttle.paystack.vault.repository;


import com.codingshuttle.paystack.vault.entity.CardToken;
import com.codingshuttle.paystack.vault.entity.VaultCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;


public interface VaultCardRepository extends JpaRepository<VaultCard, UUID> {
}
