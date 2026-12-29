package com.codingshuttle.paystack.merchant.mapper;

import com.codingshuttle.paystack.merchant.dto.request.MerchantSignupRequest;
import com.codingshuttle.paystack.merchant.dto.response.MerchantResponse;
import com.codingshuttle.paystack.merchant.entity.Merchant;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MerchantMapper {

    Merchant toEntityFromSignUpRequest(MerchantSignupRequest request);

    MerchantResponse toMerchantResponse(Merchant entity);
}
