package com.ecom.service.mapper;

import com.ecom.domain.OrderItem;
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
    @Mapping(target = "productMainImage", source = "productMainImage")
    @Mapping(target = "productThumbnail", source = "productThumbnail")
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
}
