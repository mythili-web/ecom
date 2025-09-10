package com.ecom.service.mapper;

import com.ecom.domain.UserProfile;
import com.ecom.domain.Wishlist;
import com.ecom.service.dto.UserProfileDTO;
import com.ecom.service.dto.WishlistDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Wishlist} and its DTO {@link WishlistDTO}.
 */
@Mapper(componentModel = "spring")
public interface WishlistMapper extends EntityMapper<WishlistDTO, Wishlist> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    WishlistDTO toDto(Wishlist s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
