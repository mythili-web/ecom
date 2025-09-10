package com.ecom.service.mapper;

import com.ecom.domain.Product;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.Wishlist;
import com.ecom.domain.WishlistItem;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductVariantDTO;
import com.ecom.service.dto.WishlistDTO;
import com.ecom.service.dto.WishlistItemDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link WishlistItem} and its DTO {@link WishlistItemDTO}.
 */
@Mapper(componentModel = "spring")
public interface WishlistItemMapper extends EntityMapper<WishlistItemDTO, WishlistItem> {
    @Mapping(target = "variant", source = "variant", qualifiedByName = "productVariantId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    @Mapping(target = "wishlist", source = "wishlist", qualifiedByName = "wishlistId")
    WishlistItemDTO toDto(WishlistItem s);

    @Named("productVariantId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductVariantDTO toDtoProductVariantId(ProductVariant productVariant);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);

    @Named("wishlistId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    WishlistDTO toDtoWishlistId(Wishlist wishlist);
}
