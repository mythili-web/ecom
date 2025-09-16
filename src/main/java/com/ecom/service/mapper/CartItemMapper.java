package com.ecom.service.mapper;

import com.ecom.domain.Cart;
import com.ecom.domain.CartItem;
import com.ecom.domain.Product;
import com.ecom.domain.ProductVariant;
import com.ecom.service.dto.CartDTO;
import com.ecom.service.dto.CartItemDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductVariantDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CartItem} and its DTO {@link CartItemDTO}.
 */
@Mapper(componentModel = "spring")
public interface CartItemMapper extends EntityMapper<CartItemDTO, CartItem> {
    @Mapping(target = "itemSeqId", source = "itemSeqId")
    @Mapping(target = "variant", source = "variant", qualifiedByName = "productVariantId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    CartItemDTO toDto(CartItem s);

    @Mapping(target = "itemSeqId", source = "itemSeqId")
    CartItem toEntity(CartItemDTO cartItemDTO);

    @Named("productVariantId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductVariantDTO toDtoProductVariantId(ProductVariant productVariant);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "shortDescription", source = "shortDescription")
    @Mapping(target = "sku", source = "sku")
    @Mapping(target = "price", expression = "java(getProductPrice(product))")
    @Mapping(target = "discountPrice", expression = "java(getProductDiscountPrice(product))")
    @Mapping(target = "averageRating", source = "averageRating")
    @Mapping(target = "totalReviews", source = "totalReviews")
    @Mapping(target = "isActive", expression = "java(getProductIsActive(product))")
    @Mapping(target = "isFeatured", source = "isFeatured")
    @Mapping(target = "minimumQuantity", source = "minimumQuantity")
    @Mapping(target = "maximumQuantity", source = "maximumQuantity")
    ProductDTO toDtoProductId(Product product);

    @Named("cartId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CartDTO toDtoCartId(Cart cart);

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

    default Boolean getProductIsActive(Product product) {
        if (product != null && product.getPrices() != null) {
            return product.getPrices().stream().anyMatch(price -> Boolean.TRUE.equals(price.getIsActive()));
        }
        return false;
    }
}
