package com.ecom.domain;

import com.ecom.domain.enumeration.MediaType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ProductMedia.
 */
@Entity
@Table(name = "product_media")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "productmedia")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductMedia implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "media_url", nullable = false)
    private String mediaUrl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false)
    private MediaType mediaType;

    @Size(max = 200)
    @Column(name = "alt_text", length = 200)
    private String altText;

    @Size(max = 100)
    @Column(name = "title", length = 100)
    private String title;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_main")
    private Boolean isMain;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "file_size")
    private Long fileSize;

    @Size(max = 100)
    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "duration")
    private Integer duration;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_variant_specific")
    private Boolean isVariantSpecific;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "media")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "media", "variant" }, allowSetters = true)
    private Set<ProductMediaVariant> variantAssociations = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "media",
            "variants",
            "attributes",
            "inventories",
            "prices",
            "availabilities",
            "regionalInventories",
            "reviews",
            "cartItems",
            "wishlistItems",
            "supportTickets",
            "createdBy",
            "modifiedBy",
            "category",
            "vendor",
        },
        allowSetters = true
    )
    private Product product;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ProductMedia id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMediaUrl() {
        return this.mediaUrl;
    }

    public ProductMedia mediaUrl(String mediaUrl) {
        this.setMediaUrl(mediaUrl);
        return this;
    }

    public void setMediaUrl(String mediaUrl) {
        this.mediaUrl = mediaUrl;
    }

    public MediaType getMediaType() {
        return this.mediaType;
    }

    public ProductMedia mediaType(MediaType mediaType) {
        this.setMediaType(mediaType);
        return this;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    public String getAltText() {
        return this.altText;
    }

    public ProductMedia altText(String altText) {
        this.setAltText(altText);
        return this;
    }

    public void setAltText(String altText) {
        this.altText = altText;
    }

    public String getTitle() {
        return this.title;
    }

    public ProductMedia title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return this.description;
    }

    public ProductMedia description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsMain() {
        return this.isMain;
    }

    public ProductMedia isMain(Boolean isMain) {
        this.setIsMain(isMain);
        return this;
    }

    public void setIsMain(Boolean isMain) {
        this.isMain = isMain;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public ProductMedia sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Long getFileSize() {
        return this.fileSize;
    }

    public ProductMedia fileSize(Long fileSize) {
        this.setFileSize(fileSize);
        return this;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getMimeType() {
        return this.mimeType;
    }

    public ProductMedia mimeType(String mimeType) {
        this.setMimeType(mimeType);
        return this;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public Integer getWidth() {
        return this.width;
    }

    public ProductMedia width(Integer width) {
        this.setWidth(width);
        return this;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return this.height;
    }

    public ProductMedia height(Integer height) {
        this.setHeight(height);
        return this;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Integer getDuration() {
        return this.duration;
    }

    public ProductMedia duration(Integer duration) {
        this.setDuration(duration);
        return this;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getThumbnailUrl() {
        return this.thumbnailUrl;
    }

    public ProductMedia thumbnailUrl(String thumbnailUrl) {
        this.setThumbnailUrl(thumbnailUrl);
        return this;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public ProductMedia isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsVariantSpecific() {
        return this.isVariantSpecific;
    }

    public ProductMedia isVariantSpecific(Boolean isVariantSpecific) {
        this.setIsVariantSpecific(isVariantSpecific);
        return this;
    }

    public void setIsVariantSpecific(Boolean isVariantSpecific) {
        this.isVariantSpecific = isVariantSpecific;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public ProductMedia createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public ProductMedia modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<ProductMediaVariant> getVariantAssociations() {
        return this.variantAssociations;
    }

    public void setVariantAssociations(Set<ProductMediaVariant> productMediaVariants) {
        if (this.variantAssociations != null) {
            this.variantAssociations.forEach(i -> i.setMedia(null));
        }
        if (productMediaVariants != null) {
            productMediaVariants.forEach(i -> i.setMedia(this));
        }
        this.variantAssociations = productMediaVariants;
    }

    public ProductMedia variantAssociations(Set<ProductMediaVariant> productMediaVariants) {
        this.setVariantAssociations(productMediaVariants);
        return this;
    }

    public ProductMedia addVariantAssociations(ProductMediaVariant productMediaVariant) {
        this.variantAssociations.add(productMediaVariant);
        productMediaVariant.setMedia(this);
        return this;
    }

    public ProductMedia removeVariantAssociations(ProductMediaVariant productMediaVariant) {
        this.variantAssociations.remove(productMediaVariant);
        productMediaVariant.setMedia(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public ProductMedia createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public ProductMedia modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ProductMedia product(Product product) {
        this.setProduct(product);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductMedia)) {
            return false;
        }
        return id != null && id.equals(((ProductMedia) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductMedia{" +
            "id=" + getId() +
            ", mediaUrl='" + getMediaUrl() + "'" +
            ", mediaType='" + getMediaType() + "'" +
            ", altText='" + getAltText() + "'" +
            ", title='" + getTitle() + "'" +
            ", description='" + getDescription() + "'" +
            ", isMain='" + getIsMain() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", fileSize=" + getFileSize() +
            ", mimeType='" + getMimeType() + "'" +
            ", width=" + getWidth() +
            ", height=" + getHeight() +
            ", duration=" + getDuration() +
            ", thumbnailUrl='" + getThumbnailUrl() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", isVariantSpecific='" + getIsVariantSpecific() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
