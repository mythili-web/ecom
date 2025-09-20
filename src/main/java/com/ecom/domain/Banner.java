package com.ecom.domain;

import com.ecom.domain.enumeration.BannerPosition;
import com.ecom.domain.enumeration.LinkType;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Banner.
 */
@Entity
@Table(name = "banner")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "banner")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Banner implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "title", length = 200, nullable = false)
    private String title;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @NotNull
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Column(name = "mobile_image_url")
    private String mobileImageUrl;

    @Column(name = "link_url")
    private String linkUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "link_type")
    private LinkType linkType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "position", nullable = false)
    private BannerPosition position;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "priority")
    private Integer priority;

    @Min(value = 0)
    @Column(name = "click_count")
    private Integer clickCount;

    @Min(value = 0)
    @Column(name = "impression_count")
    private Integer impressionCount;

    @Column(name = "target_audience")
    private String targetAudience;

    @Column(name = "device_type")
    private String deviceType;

    @ManyToOne
    private Category category;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Banner id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public Banner title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return this.description;
    }

    public Banner description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public Banner imageUrl(String imageUrl) {
        this.setImageUrl(imageUrl);
        return this;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getMobileImageUrl() {
        return this.mobileImageUrl;
    }

    public Banner mobileImageUrl(String mobileImageUrl) {
        this.setMobileImageUrl(mobileImageUrl);
        return this;
    }

    public void setMobileImageUrl(String mobileImageUrl) {
        this.mobileImageUrl = mobileImageUrl;
    }

    public String getLinkUrl() {
        return this.linkUrl;
    }

    public Banner linkUrl(String linkUrl) {
        this.setLinkUrl(linkUrl);
        return this;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public LinkType getLinkType() {
        return this.linkType;
    }

    public Banner linkType(LinkType linkType) {
        this.setLinkType(linkType);
        return this;
    }

    public void setLinkType(LinkType linkType) {
        this.linkType = linkType;
    }

    public BannerPosition getPosition() {
        return this.position;
    }

    public Banner position(BannerPosition position) {
        this.setPosition(position);
        return this;
    }

    public void setPosition(BannerPosition position) {
        this.position = position;
    }

    public Instant getStartDate() {
        return this.startDate;
    }

    public Banner startDate(Instant startDate) {
        this.setStartDate(startDate);
        return this;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return this.endDate;
    }

    public Banner endDate(Instant endDate) {
        this.setEndDate(endDate);
        return this;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public Banner isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriority() {
        return this.priority;
    }

    public Banner priority(Integer priority) {
        this.setPriority(priority);
        return this;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Integer getClickCount() {
        return this.clickCount;
    }

    public Banner clickCount(Integer clickCount) {
        this.setClickCount(clickCount);
        return this;
    }

    public void setClickCount(Integer clickCount) {
        this.clickCount = clickCount;
    }

    public Integer getImpressionCount() {
        return this.impressionCount;
    }

    public Banner impressionCount(Integer impressionCount) {
        this.setImpressionCount(impressionCount);
        return this;
    }

    public void setImpressionCount(Integer impressionCount) {
        this.impressionCount = impressionCount;
    }

    public String getTargetAudience() {
        return this.targetAudience;
    }

    public Banner targetAudience(String targetAudience) {
        this.setTargetAudience(targetAudience);
        return this;
    }

    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }

    public String getDeviceType() {
        return this.deviceType;
    }

    public Banner deviceType(String deviceType) {
        this.setDeviceType(deviceType);
        return this;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public Category getCategory() {
        return this.category;
    }

    public Banner category(Category category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Banner)) {
            return false;
        }
        return id != null && id.equals(((Banner) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Banner{" +
            "id=" + getId() +
            ", title='" + getTitle() + "'" +
            ", description='" + getDescription() + "'" +
            ", imageUrl='" + getImageUrl() + "'" +
            ", mobileImageUrl='" + getMobileImageUrl() + "'" +
            ", linkUrl='" + getLinkUrl() + "'" +
            ", linkType='" + getLinkType() + "'" +
            ", position='" + getPosition() + "'" +
            ", startDate='" + getStartDate() + "'" +
            ", endDate='" + getEndDate() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", priority=" + getPriority() +
            ", clickCount=" + getClickCount() +
            ", impressionCount=" + getImpressionCount() +
            ", targetAudience='" + getTargetAudience() + "'" +
            ", deviceType='" + getDeviceType() + "'" +
            ", category='" + getCategory() + "'" +
            "}";
    }
}
