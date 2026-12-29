package com.codingshuttle.paystack.merchant.controller;

import com.codingshuttle.paystack.merchant.dto.request.LoginRequest;
import com.codingshuttle.paystack.merchant.dto.request.MerchantSignupRequest;
import com.codingshuttle.paystack.merchant.dto.response.LoginResponse;
import com.codingshuttle.paystack.merchant.dto.response.MerchantResponse;
import com.codingshuttle.paystack.merchant.entity.AppUser;
import com.codingshuttle.paystack.merchant.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<MerchantResponse> signup(@RequestBody @Valid MerchantSignupRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                authService.signup(request)
        );
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                authService.login(request)
        );
    }
}























