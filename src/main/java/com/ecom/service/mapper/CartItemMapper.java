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
    @Mapping(target = "averageRating", source = "averageRating")
    ProductDTO toDtoProductId(Product product);

    @Named("cartId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CartDTO toDtoCartId(Cart cart);
}
