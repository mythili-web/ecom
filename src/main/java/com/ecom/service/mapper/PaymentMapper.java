package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.Payment;
import com.ecom.domain.PaymentGateway;
import com.ecom.domain.PaymentMethodType;
import com.ecom.domain.User;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.PaymentDTO;
import com.ecom.service.dto.PaymentGatewayDTO;
import com.ecom.service.dto.PaymentMethodTypeDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Payment} and its DTO {@link PaymentDTO}.
 */
@Mapper(componentModel = "spring")
public interface PaymentMapper extends EntityMapper<PaymentDTO, Payment> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "gateway", source = "gateway", qualifiedByName = "paymentGatewayId")
    @Mapping(target = "paymentMethodType", source = "paymentMethodType", qualifiedByName = "paymentMethodTypeId")
    PaymentDTO toDto(Payment s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("paymentGatewayId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PaymentGatewayDTO toDtoPaymentGatewayId(PaymentGateway paymentGateway);

    @Named("paymentMethodTypeId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PaymentMethodTypeDTO toDtoPaymentMethodTypeId(PaymentMethodType paymentMethodType);
}
