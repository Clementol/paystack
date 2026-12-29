package com.codingshuttle.paystack.payment.mapper;

import com.codingshuttle.paystack.payment.dto.response.OrderResponse;
import com.codingshuttle.paystack.payment.entity.OrderRecord;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    OrderResponse toOrderResponse(OrderRecord order);
}
