package com.ecom.service.mapper;

import com.ecom.domain.GiftCard;
import com.ecom.domain.GiftCardTransaction;
import com.ecom.domain.Order;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.GiftCardDTO;
import com.ecom.service.dto.GiftCardTransactionDTO;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link GiftCardTransaction} and its DTO {@link GiftCardTransactionDTO}.
 */
@Mapper(componentModel = "spring")
public interface GiftCardTransactionMapper extends EntityMapper<GiftCardTransactionDTO, GiftCardTransaction> {
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "reversedBy", source = "reversedBy", qualifiedByName = "userId")
    @Mapping(target = "giftCard", source = "giftCard", qualifiedByName = "giftCardId")
    GiftCardTransactionDTO toDto(GiftCardTransaction s);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("giftCardId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    GiftCardDTO toDtoGiftCardId(GiftCard giftCard);
}
