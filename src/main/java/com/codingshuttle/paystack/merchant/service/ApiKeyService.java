package com.codingshuttle.paystack.merchant.service;

import com.codingshuttle.paystack.merchant.dto.request.CreateApiKeyRequest;
import com.codingshuttle.paystack.merchant.dto.response.ApiKeyCreateResponse;
import com.codingshuttle.paystack.merchant.dto.response.ApiKeyResponse;

import java.util.List;
import java.util.UUID;

public interface ApiKeyService {

    ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request);

    List<ApiKeyResponse> list(UUID merchantId);

    void revoke(UUID merchantId, UUID keyId);

    ApiKeyCreateResponse rotate(UUID merchantId, UUID keyId);
}
