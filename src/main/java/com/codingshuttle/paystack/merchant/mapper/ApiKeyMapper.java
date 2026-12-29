package com.codingshuttle.paystack.merchant.mapper;

import com.codingshuttle.paystack.merchant.dto.response.ApiKeyCreateResponse;
import com.codingshuttle.paystack.merchant.dto.response.ApiKeyResponse;
import com.codingshuttle.paystack.merchant.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApiKeyMapper {

    @Mapping(target = "keySecret", source = "rawSecret")
    ApiKeyCreateResponse toApiKeyCreateResponse(ApiKey apiKey, String rawSecret);

    ApiKeyResponse toApiKeyResponse(ApiKey apiKey);

    List<ApiKeyResponse> toApiKeyResponseList(List<ApiKey> apiKeys);
}
