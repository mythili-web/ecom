package com.ecom.service.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ProductMediaVariant} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductMediaVariantDTO implements Serializable {

    private Long id;

    @NotNull
    private String variantAttributeValues;

    private Boolean isMain;

    private Integer sortOrder;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private ProductMediaDTO media;

    private ProductVariantDTO variant;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVariantAttributeValues() {
        return variantAttributeValues;
    }

    public void setVariantAttributeValues(String variantAttributeValues) {
        this.variantAttributeValues = variantAttributeValues;
    }

    public Boolean getIsMain() {
        return isMain;
    }

    public void setIsMain(Boolean isMain) {
        this.isMain = isMain;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserDTO getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(UserDTO modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public ProductMediaDTO getMedia() {
        return media;
    }

    public void setMedia(ProductMediaDTO media) {
        this.media = media;
    }

    public ProductVariantDTO getVariant() {
        return variant;
    }

    public void setVariant(ProductVariantDTO variant) {
        this.variant = variant;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductMediaVariantDTO)) {
            return false;
        }

        ProductMediaVariantDTO productMediaVariantDTO = (ProductMediaVariantDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, productMediaVariantDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductMediaVariantDTO{" +
            "id=" + getId() +
            ", variantAttributeValues='" + getVariantAttributeValues() + "'" +
            ", isMain='" + getIsMain() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", media=" + getMedia() +
            ", variant=" + getVariant() +
            "}";
    }
}
