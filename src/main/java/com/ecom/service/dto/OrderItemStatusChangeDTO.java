package com.ecom.service.dto;

import com.ecom.domain.enumeration.OrderItemStatus;
import java.io.Serializable;
import javax.validation.constraints.NotNull;

/**
 * A DTO for changing order item status.
 */
public class OrderItemStatusChangeDTO implements Serializable {

    @NotNull
    private Long orderItemId;

    @NotNull
    private OrderItemStatus newStatus;

    public OrderItemStatusChangeDTO() {}

    public OrderItemStatusChangeDTO(Long orderItemId, OrderItemStatus newStatus) {
        this.orderItemId = orderItemId;
        this.newStatus = newStatus;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public OrderItemStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(OrderItemStatus newStatus) {
        this.newStatus = newStatus;
    }

    @Override
    public String toString() {
        return "OrderItemStatusChangeDTO{" + "orderItemId=" + orderItemId + ", newStatus=" + newStatus + '}';
    }
}
