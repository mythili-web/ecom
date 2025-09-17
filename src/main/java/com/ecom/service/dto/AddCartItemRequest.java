package com.ecom.service.dto;

import java.io.Serializable;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * A DTO for adding items to cart.
 */
public class AddCartItemRequest implements Serializable {

    @NotNull(message = "{NotNull.AddCartItemRequest.productId}")
    private Long productId;

    private Long variantId;

    @NotNull(message = "{NotNull.AddCartItemRequest.quantity}")
    @Min(value = 1, message = "{Min.AddCartItemRequest.quantity}")
    private Integer quantity;

    @NotNull(message = "{NotNull.AddCartItemRequest.countryId}")
    private Long countryId;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Long getCountryId() {
        return countryId;
    }

    public void setCountryId(Long countryId) {
        this.countryId = countryId;
    }
}
