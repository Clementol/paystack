package com.codingshuttle.paystack.payment.controller;

import com.codingshuttle.paystack.merchant.security.MerchantContext;
import com.codingshuttle.paystack.payment.dto.request.PaymentInitRequest;
import com.codingshuttle.paystack.payment.dto.response.PaymentResponse;
import com.codingshuttle.paystack.payment.entity.Payment;
import com.codingshuttle.paystack.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequestMapping("/v1/payments")
@RestController
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final MerchantContext  merchantContext;

    @PostMapping
    public ResponseEntity<PaymentResponse> initiate(@RequestBody @Valid PaymentInitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.initiate(merchantContext.getMerchantId(), request));
    }

    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<PaymentResponse> capture(@PathVariable UUID paymentId) {
        return ResponseEntity
                .ok(paymentService.capture(merchantContext.getMerchantId(), paymentId));
    }
}










