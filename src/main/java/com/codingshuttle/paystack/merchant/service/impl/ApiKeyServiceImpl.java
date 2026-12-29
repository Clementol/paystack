package com.codingshuttle.paystack.merchant.service.impl;

import com.codingshuttle.paystack.common.exception.ResourceNotFoundException;
import com.codingshuttle.paystack.common.util.RandomizerUtil;
import com.codingshuttle.paystack.merchant.cache.ApiKeyCache;
import com.codingshuttle.paystack.merchant.mapper.ApiKeyMapper;
import com.codingshuttle.paystack.merchant.dto.request.CreateApiKeyRequest;
import com.codingshuttle.paystack.merchant.dto.response.ApiKeyCreateResponse;
import com.codingshuttle.paystack.merchant.dto.response.ApiKeyResponse;
import com.codingshuttle.paystack.merchant.entity.ApiKey;
import com.codingshuttle.paystack.merchant.entity.Merchant;
import com.codingshuttle.paystack.merchant.repository.ApiKeyRepository;
import com.codingshuttle.paystack.merchant.repository.MerchantRepository;
import com.codingshuttle.paystack.merchant.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ApiKeyServiceImpl implements ApiKeyService {

    private final MerchantRepository merchantRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyMapper apiKeyMapper;
    private final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();
    private final ApiKeyCache apiKeyCache;

    @Override
    @Transactional
    public ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request) {
        Merchant  merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("merchant", merchantId)) ;

        String keyId =  "pyk_"+ request.environment().name().toLowerCase() + "_" + RandomizerUtil.randomBase64(24);
        String rawSecret = RandomizerUtil.randomBase64(40);

        ApiKey apiKey = ApiKey.builder()
                .merchant(merchant)
                .keyId(keyId)
                .keySecretHash(BCRYPT.encode(rawSecret)) // TODO: encode with BcryptPassword
                .environment(request.environment())
                .build();
        apiKey = apiKeyRepository.save(apiKey);
//        return new ApiKeyCreateResponse(apiKey.getId(), keyId, rawSecret, request.environment());
        return apiKeyMapper.toApiKeyCreateResponse(apiKey, rawSecret);
    }

    @Override
    public List<ApiKeyResponse> list(UUID merchantId) {
//        return apiKeyRepository.findByMerchant_Id(merchantId).stream()
//                .map(apiKey ->
//                        new ApiKeyResponse(apiKey.id(), apiKey.keyId(), apiKey.environment(), apiKey.enabled(), apiKey.lastUsedAt())
//                ).toList();
        List<ApiKey> apiKeys = apiKeyRepository.findByMerchant_Id(merchantId);
        return apiKeyMapper.toApiKeyResponseList(apiKeys);

    }

    @Override
    @Transactional
    public void revoke(UUID merchantId, UUID keyId) {
        ApiKey key = apiKeyRepository.findById(keyId)
                .filter(apiKey -> apiKey.getMerchant().getId().equals(merchantId))
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", keyId));
        key.setEnabled(false);
        apiKeyRepository.save(key);
        apiKeyCache.evict(key.getKeyId());
    }

    @Override
    @Transactional
    public ApiKeyCreateResponse rotate(UUID merchantId, UUID keyId) {
        ApiKey apikey = apiKeyRepository.findById(keyId)
                .filter(apiKey -> apiKey.getMerchant().getId().equals(merchantId))
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", keyId));

        if (!apikey.isEnabled()) {
            throw new ResourceNotFoundException("ApiKey", keyId);
        }
        String newRawSecret = RandomizerUtil.randomBase64(40);
        apikey.setPreviousKeySecretHash(apikey.getKeySecretHash());
        apikey.setKeySecretHash(BCRYPT.encode(newRawSecret));
        apikey.setRotatedAt(LocalDateTime.now());
        apikey.setGracePeriodExpiresAt(LocalDateTime.now().plusHours(24));

        apikey = apiKeyRepository.save(apikey);
        apiKeyCache.evict(apikey.getKeyId());
        return new ApiKeyCreateResponse(
                apikey.getId(),
                apikey.getKeyId(),
                newRawSecret,
                apikey.getEnvironment()

        );
    }
}











