package com.ecom.service.dto;

import com.ecom.domain.enumeration.GiftCardCategory;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.GiftCardDesign} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiftCardDesignDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull
    private String imageUrl;

    private String thumbnailUrl;

    @NotNull
    private GiftCardCategory category;

    @NotNull
    private Boolean isActive;

    private Boolean isDefault;

    private Integer sortOrder;

    private String occasionTags;

    @Size(max = 50)
    private String colorScheme;

    private String designTemplate;

    private Instant createdAt;

    private GiftCardDTO giftCard;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public GiftCardCategory getCategory() {
        return category;
    }

    public void setCategory(GiftCardCategory category) {
        this.category = category;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getOccasionTags() {
        return occasionTags;
    }

    public void setOccasionTags(String occasionTags) {
        this.occasionTags = occasionTags;
    }

    public String getColorScheme() {
        return colorScheme;
    }

    public void setColorScheme(String colorScheme) {
        this.colorScheme = colorScheme;
    }

    public String getDesignTemplate() {
        return designTemplate;
    }

    public void setDesignTemplate(String designTemplate) {
        this.designTemplate = designTemplate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public GiftCardDTO getGiftCard() {
        return giftCard;
    }

    public void setGiftCard(GiftCardDTO giftCard) {
        this.giftCard = giftCard;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GiftCardDesignDTO)) {
            return false;
        }

        GiftCardDesignDTO giftCardDesignDTO = (GiftCardDesignDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, giftCardDesignDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiftCardDesignDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", description='" + getDescription() + "'" +
            ", imageUrl='" + getImageUrl() + "'" +
            ", thumbnailUrl='" + getThumbnailUrl() + "'" +
            ", category='" + getCategory() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", isDefault='" + getIsDefault() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", occasionTags='" + getOccasionTags() + "'" +
            ", colorScheme='" + getColorScheme() + "'" +
            ", designTemplate='" + getDesignTemplate() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", giftCard=" + getGiftCard() +
            "}";
    }
}
