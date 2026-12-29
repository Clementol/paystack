package com.codingshuttle.paystack.merchant.service.impl;

import com.codingshuttle.paystack.common.exception.ResourceNotFoundException;
import com.codingshuttle.paystack.merchant.entity.Customer;
import com.codingshuttle.paystack.merchant.entity.Merchant;
import com.codingshuttle.paystack.merchant.repository.CustomerRepository;
import com.codingshuttle.paystack.merchant.repository.MerchantRepository;
import com.codingshuttle.paystack.merchant.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final MerchantRepository merchantRepository;

    @Override
    public UUID findOrCreate(UUID merchantId, String email, String name, String phone) {

        if (email == null || email.isBlank()) {
            return null;
        }

        return customerRepository.findByMerchant_IdAndEmail(merchantId, email)
                .map(Customer::getId)
                .orElseGet(() -> createNew(merchantId, email, name, phone));
    }

    private UUID createNew(UUID merchantId, String email, String name, String phone) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId));

        Customer customer = Customer.builder()
                .merchant(merchant)
                .email(email)
                .name(name)
                .phone(phone)
                .build();
        customer = customerRepository.save(customer);
        log.info("Customer created via findOrCreate id={} merchantId={} email={}", customer.getId(), merchant.getId(), email);
        return customer.getId();
    }

}















