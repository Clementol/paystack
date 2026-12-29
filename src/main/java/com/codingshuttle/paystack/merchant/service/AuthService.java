package com.codingshuttle.paystack.merchant.service;

import com.codingshuttle.paystack.merchant.dto.request.LoginRequest;
import com.codingshuttle.paystack.merchant.dto.request.MerchantSignupRequest;
import com.codingshuttle.paystack.merchant.dto.response.LoginResponse;
import com.codingshuttle.paystack.merchant.dto.response.MerchantResponse;
import jakarta.validation.Valid;

public interface AuthService {
    MerchantResponse signup(MerchantSignupRequest request);

    LoginResponse login(LoginRequest request);
}
