package com.ecom.service.dto;

import java.io.Serializable;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * A DTO for updating cart items.
 */
public class UpdateCartItemRequest implements Serializable {

    @NotNull(message = "{NotNull.UpdateCartItemRequest.quantity}")
    @Min(value = 1, message = "{Min.UpdateCartItemRequest.quantity}")
    private Integer quantity;

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
