package com.codingshuttle.paystack.payment.api;

import com.codingshuttle.paystack.payment.entity.Payment;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface PaymentLookupService {

    List<Payment> findUnsettledCapturedPayments(UUID merchantId);

}
