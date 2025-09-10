package com.ecom.service.mapper;

import com.ecom.domain.DeliveryAttempt;
import com.ecom.domain.Order;
import com.ecom.domain.Pincode;
import com.ecom.domain.Shipment;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.DeliveryAttemptDTO;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.PincodeDTO;
import com.ecom.service.dto.ShipmentDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DeliveryAttempt} and its DTO {@link DeliveryAttemptDTO}.
 */
@Mapper(componentModel = "spring")
public interface DeliveryAttemptMapper extends EntityMapper<DeliveryAttemptDTO, DeliveryAttempt> {
    @Mapping(target = "deliveryAgent", source = "deliveryAgent", qualifiedByName = "userProfileId")
    @Mapping(target = "pincode", source = "pincode", qualifiedByName = "pincodeId")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "shipment", source = "shipment", qualifiedByName = "shipmentId")
    DeliveryAttemptDTO toDto(DeliveryAttempt s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("pincodeId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PincodeDTO toDtoPincodeId(Pincode pincode);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("shipmentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShipmentDTO toDtoShipmentId(Shipment shipment);
}
