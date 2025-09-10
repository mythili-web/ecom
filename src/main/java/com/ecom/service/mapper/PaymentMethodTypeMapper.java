package com.ecom.service.mapper;

import com.ecom.domain.PaymentCategory;
import com.ecom.domain.PaymentMethodType;
import com.ecom.domain.SecurityLevel;
import com.ecom.domain.User;
import com.ecom.service.dto.PaymentCategoryDTO;
import com.ecom.service.dto.PaymentMethodTypeDTO;
import com.ecom.service.dto.SecurityLevelDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link PaymentMethodType} and its DTO {@link PaymentMethodTypeDTO}.
 */
@Mapper(componentModel = "spring")
public interface PaymentMethodTypeMapper extends EntityMapper<PaymentMethodTypeDTO, PaymentMethodType> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "category", source = "category", qualifiedByName = "paymentCategoryId")
    @Mapping(target = "securityLevel", source = "securityLevel", qualifiedByName = "securityLevelId")
    PaymentMethodTypeDTO toDto(PaymentMethodType s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("paymentCategoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PaymentCategoryDTO toDtoPaymentCategoryId(PaymentCategory paymentCategory);

    @Named("securityLevelId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SecurityLevelDTO toDtoSecurityLevelId(SecurityLevel securityLevel);
}
