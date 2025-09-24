package com.ecom.service.dto;

import java.time.Instant;

public class WishlistItemPLPDTO {

    private Long id;
    private Instant addedAt;
    private ProductPLPDTO product;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(Instant addedAt) {
        this.addedAt = addedAt;
    }

    public ProductPLPDTO getProduct() {
        return product;
    }

    public void setProduct(ProductPLPDTO product) {
        this.product = product;
    }
}
