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
    @Mapping(target = "name", source = "name")
    @Mapping(target = "sku", source = "sku")
    @Mapping(target = "shortDescription", source = "shortDescription")
    @Mapping(target = "price", expression = "java(getProductPrice(product))")
    @Mapping(target = "discountPrice", expression = "java(getProductDiscountPrice(product))")
    @Mapping(target = "imageUrl", expression = "java(getProductImageUrl(product))")
    @Mapping(target = "averageRating", source = "averageRating")
    @Mapping(target = "totalReviews", source = "totalReviews")
    ProductDTO toDtoProductId(Product product);

    @Named("wishlistId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "isDefault", source = "isDefault")
    WishlistDTO toDtoWishlistId(Wishlist wishlist);

    default java.math.BigDecimal getProductPrice(Product product) {
        if (product != null && product.getPrices() != null) {
            return product
                .getPrices()
                .stream()
                .filter(price -> Boolean.TRUE.equals(price.getIsActive()))
                .findFirst()
                .map(com.ecom.domain.ProductPrice::getBasePrice)
                .orElse(null);
        }
        return null;
    }

    default java.math.BigDecimal getProductDiscountPrice(Product product) {
        if (product != null && product.getPrices() != null) {
            return product
                .getPrices()
                .stream()
                .filter(price -> Boolean.TRUE.equals(price.getIsActive()))
                .findFirst()
                .map(com.ecom.domain.ProductPrice::getDiscountPrice)
                .orElse(null);
        }
        return null;
    }

    default String getProductImageUrl(Product product) {
        if (product != null && product.getMedia() != null) {
            return product
                .getMedia()
                .stream()
                .filter(media -> Boolean.TRUE.equals(media.getIsActive()))
                .findFirst()
                .map(com.ecom.domain.ProductMedia::getMediaUrl)
                .orElse(null);
        }
        return null;
    }
}
