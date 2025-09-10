package com.ecom.domain;

import com.ecom.domain.enumeration.GiftCardCategory;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A GiftCardDesign.
 */
@Entity
@Table(name = "gift_card_design")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "giftcarddesign")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiftCardDesign implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @NotNull
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private GiftCardCategory category;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_default")
    private Boolean isDefault;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "occasion_tags")
    private String occasionTags;

    @Size(max = 50)
    @Column(name = "color_scheme", length = 50)
    private String colorScheme;

    @Column(name = "design_template")
    private String designTemplate;

    @Column(name = "created_at")
    private Instant createdAt;

    @ManyToOne
    @JsonIgnoreProperties(value = { "transactions", "designs", "purchaser" }, allowSetters = true)
    private GiftCard giftCard;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public GiftCardDesign id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public GiftCardDesign name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public GiftCardDesign description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public GiftCardDesign imageUrl(String imageUrl) {
        this.setImageUrl(imageUrl);
        return this;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getThumbnailUrl() {
        return this.thumbnailUrl;
    }

    public GiftCardDesign thumbnailUrl(String thumbnailUrl) {
        this.setThumbnailUrl(thumbnailUrl);
        return this;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public GiftCardCategory getCategory() {
        return this.category;
    }

    public GiftCardDesign category(GiftCardCategory category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(GiftCardCategory category) {
        this.category = category;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public GiftCardDesign isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDefault() {
        return this.isDefault;
    }

    public GiftCardDesign isDefault(Boolean isDefault) {
        this.setIsDefault(isDefault);
        return this;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public GiftCardDesign sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getOccasionTags() {
        return this.occasionTags;
    }

    public GiftCardDesign occasionTags(String occasionTags) {
        this.setOccasionTags(occasionTags);
        return this;
    }

    public void setOccasionTags(String occasionTags) {
        this.occasionTags = occasionTags;
    }

    public String getColorScheme() {
        return this.colorScheme;
    }

    public GiftCardDesign colorScheme(String colorScheme) {
        this.setColorScheme(colorScheme);
        return this;
    }

    public void setColorScheme(String colorScheme) {
        this.colorScheme = colorScheme;
    }

    public String getDesignTemplate() {
        return this.designTemplate;
    }

    public GiftCardDesign designTemplate(String designTemplate) {
        this.setDesignTemplate(designTemplate);
        return this;
    }

    public void setDesignTemplate(String designTemplate) {
        this.designTemplate = designTemplate;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public GiftCardDesign createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public GiftCard getGiftCard() {
        return this.giftCard;
    }

    public void setGiftCard(GiftCard giftCard) {
        this.giftCard = giftCard;
    }

    public GiftCardDesign giftCard(GiftCard giftCard) {
        this.setGiftCard(giftCard);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GiftCardDesign)) {
            return false;
        }
        return id != null && id.equals(((GiftCardDesign) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiftCardDesign{" +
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
            "}";
    }
}
