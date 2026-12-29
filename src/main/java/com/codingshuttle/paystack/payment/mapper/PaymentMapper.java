package com.codingshuttle.paystack.payment.mapper;

import com.codingshuttle.paystack.payment.dto.response.PaymentResponse;
import com.codingshuttle.paystack.payment.entity.Payment;
import org.mapstruct.MapMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

//    @Mapping(target = "amount", expression = "java(new Money(payment.getMoney().getAmountUnits()))")
    @Mapping(target = "amount", source = "money")
    @Mapping(target = "orderId", source = "orderRecord.id")
    PaymentResponse toPaymentResponse(Payment payment);


    List<PaymentResponse> toPaymentResponseList(List<Payment> payments);
}
