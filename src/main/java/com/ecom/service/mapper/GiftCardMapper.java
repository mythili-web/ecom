package com.ecom.service.mapper;

import com.ecom.domain.GiftCard;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.GiftCardDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link GiftCard} and its DTO {@link GiftCardDTO}.
 */
@Mapper(componentModel = "spring")
public interface GiftCardMapper extends EntityMapper<GiftCardDTO, GiftCard> {
    @Mapping(target = "purchaser", source = "purchaser", qualifiedByName = "userProfileId")
    GiftCardDTO toDto(GiftCard s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
