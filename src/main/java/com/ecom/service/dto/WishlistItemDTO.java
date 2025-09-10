package com.ecom.service.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.WishlistItem} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class WishlistItemDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant addedAt;

    private Integer priority;

    @Size(max = 500)
    private String notes;

    private ProductVariantDTO variant;

    private ProductDTO product;

    private WishlistDTO wishlist;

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

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public ProductVariantDTO getVariant() {
        return variant;
    }

    public void setVariant(ProductVariantDTO variant) {
        this.variant = variant;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
    }

    public WishlistDTO getWishlist() {
        return wishlist;
    }

    public void setWishlist(WishlistDTO wishlist) {
        this.wishlist = wishlist;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WishlistItemDTO)) {
            return false;
        }

        WishlistItemDTO wishlistItemDTO = (WishlistItemDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, wishlistItemDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "WishlistItemDTO{" +
            "id=" + getId() +
            ", addedAt='" + getAddedAt() + "'" +
            ", priority=" + getPriority() +
            ", notes='" + getNotes() + "'" +
            ", variant=" + getVariant() +
            ", product=" + getProduct() +
            ", wishlist=" + getWishlist() +
            "}";
    }
}
