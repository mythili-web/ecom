package com.ecom.service.mapper;

import com.ecom.domain.GiftCard;
import com.ecom.domain.GiftCardDesign;
import com.ecom.service.dto.GiftCardDTO;
import com.ecom.service.dto.GiftCardDesignDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link GiftCardDesign} and its DTO {@link GiftCardDesignDTO}.
 */
@Mapper(componentModel = "spring")
public interface GiftCardDesignMapper extends EntityMapper<GiftCardDesignDTO, GiftCardDesign> {
    @Mapping(target = "giftCard", source = "giftCard", qualifiedByName = "giftCardId")
    GiftCardDesignDTO toDto(GiftCardDesign s);

    @Named("giftCardId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    GiftCardDTO toDtoGiftCardId(GiftCard giftCard);
}
