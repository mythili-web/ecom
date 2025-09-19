package com.ecom.service.mapper;

import com.ecom.domain.OrderItem;
import com.ecom.domain.ProductMedia;
import com.ecom.service.dto.OrderItemSummaryDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderItem} and its DTO {@link OrderItemSummaryDTO}.
 * This mapper creates a simplified version of OrderItem for use in Order responses,
 * excluding the product and order fields to prevent circular references.
 */
@Mapper(componentModel = "spring", uses = {})
public interface OrderItemSummaryMapper extends EntityMapper<OrderItemSummaryDTO, OrderItem> {
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productSku", source = "product.sku")
    @Mapping(target = "productMainImage", expression = "java(getMainImageUrl(s.getProduct()))")
    @Mapping(target = "productThumbnail", expression = "java(getThumbnailUrl(s.getProduct()))")
    @Mapping(target = "variantInfo", source = "variantInfo")
    OrderItemSummaryDTO toDto(OrderItem s);

    OrderItem toEntity(OrderItemSummaryDTO orderItemSummaryDTO);

    default OrderItem fromId(Long id) {
        if (id == null) {
            return null;
        }
        OrderItem orderItem = new OrderItem();
        orderItem.setId(id);
        return orderItem;
    }

    default String getMainImageUrl(com.ecom.domain.Product product) {
        if (product == null || product.getMedia() == null) {
            return null;
        }
        return product
            .getMedia()
            .stream()
            .filter(media -> Boolean.TRUE.equals(media.getIsMain()))
            .findFirst()
            .map(ProductMedia::getMediaUrl)
            .orElse(null);
    }

    default String getThumbnailUrl(com.ecom.domain.Product product) {
        if (product == null || product.getMedia() == null) {
            return null;
        }
        return product
            .getMedia()
            .stream()
            .filter(media -> media.getThumbnailUrl() != null)
            .findFirst()
            .map(ProductMedia::getThumbnailUrl)
            .orElse(null);
    }
}
