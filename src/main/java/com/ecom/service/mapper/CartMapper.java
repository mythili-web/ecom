package com.ecom.service.mapper;

import com.ecom.domain.Cart;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.CartDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Cart} and its DTO {@link CartDTO}.
 */
@Mapper(componentModel = "spring", uses = { CartItemMapper.class })
public interface CartMapper extends EntityMapper<CartDTO, Cart> {
    // Avoid mapping the `items` collection here because many service methods
    // explicitly set items after mapping using a repository query. Mapping
    // the collection can trigger Hibernate to initialize a lazy collection
    // (which may reference just-deleted entities) and cause
    // EntityNotFoundException. Services set items explicitly via
    // cartItemRepository.findByCartIdOrderByItemSeqId(...).
    @Mapping(target = "items", ignore = true)
    CartDTO toDto(Cart s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
