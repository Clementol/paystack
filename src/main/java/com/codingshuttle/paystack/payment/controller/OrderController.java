package com.codingshuttle.paystack.payment.controller;

import com.codingshuttle.paystack.merchant.security.MerchantContext;
import com.codingshuttle.paystack.payment.dto.request.CreateOrderRequest;
import com.codingshuttle.paystack.payment.dto.response.OrderResponse;
import com.codingshuttle.paystack.payment.entity.OrderRecord;
import com.codingshuttle.paystack.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private final MerchantContext merchantContext;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @Valid CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.create(merchantContext.getMerchantId(), request));
    }
}
