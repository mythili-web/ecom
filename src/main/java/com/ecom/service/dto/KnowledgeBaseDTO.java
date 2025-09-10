package com.ecom.service.dto;

import com.ecom.domain.enumeration.KBCategory;
import com.ecom.domain.enumeration.KBDifficulty;
import com.ecom.domain.enumeration.ReviewStatus;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.KnowledgeBase} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class KnowledgeBaseDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String title;

    @NotNull
    @Size(max = 10000)
    private String content;

    @Size(max = 500)
    private String summary;

    @NotNull
    private KBCategory category;

    @Size(max = 100)
    private String subCategory;

    private String tags;

    private String keywords;

    @NotNull
    private KBDifficulty difficulty;

    @Min(value = 0)
    private Integer viewCount;

    @Min(value = 0)
    private Integer likeCount;

    @Min(value = 0)
    private Integer dislikeCount;

    @NotNull
    private Boolean isPublic;

    @NotNull
    private Boolean isPinned;

    @NotNull
    private Boolean isFeatured;

    private String attachments;

    private String relatedArticles;

    @NotNull
    private ReviewStatus reviewStatus;

    @Size(max = 1000)
    private String reviewNotes;

    private Instant lastReviewDate;

    private Instant publishDate;

    private Instant expiryDate;

    @Min(value = 1)
    private Integer version;

    @Size(max = 10)
    private String language;

    private String geoRestrictions;

    @NotNull
    private Instant createdDate;

    private Instant updatedDate;

    @NotNull
    private Boolean isActive;

    private UserDTO createdBy;

    private UserProfileDTO author;

    private UserProfileDTO reviewer;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public KBCategory getCategory() {
        return category;
    }

    public void setCategory(KBCategory category) {
        this.category = category;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public KBDifficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(KBDifficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getDislikeCount() {
        return dislikeCount;
    }

    public void setDislikeCount(Integer dislikeCount) {
        this.dislikeCount = dislikeCount;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Boolean getIsPinned() {
        return isPinned;
    }

    public void setIsPinned(Boolean isPinned) {
        this.isPinned = isPinned;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public String getRelatedArticles() {
        return relatedArticles;
    }

    public void setRelatedArticles(String relatedArticles) {
        this.relatedArticles = relatedArticles;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(ReviewStatus reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getReviewNotes() {
        return reviewNotes;
    }

    public void setReviewNotes(String reviewNotes) {
        this.reviewNotes = reviewNotes;
    }

    public Instant getLastReviewDate() {
        return lastReviewDate;
    }

    public void setLastReviewDate(Instant lastReviewDate) {
        this.lastReviewDate = lastReviewDate;
    }

    public Instant getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(Instant publishDate) {
        this.publishDate = publishDate;
    }

    public Instant getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Instant expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getGeoRestrictions() {
        return geoRestrictions;
    }

    public void setGeoRestrictions(String geoRestrictions) {
        this.geoRestrictions = geoRestrictions;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserProfileDTO getAuthor() {
        return author;
    }

    public void setAuthor(UserProfileDTO author) {
        this.author = author;
    }

    public UserProfileDTO getReviewer() {
        return reviewer;
    }

    public void setReviewer(UserProfileDTO reviewer) {
        this.reviewer = reviewer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KnowledgeBaseDTO)) {
            return false;
        }

        KnowledgeBaseDTO knowledgeBaseDTO = (KnowledgeBaseDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, knowledgeBaseDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "KnowledgeBaseDTO{" +
            "id=" + getId() +
            ", title='" + getTitle() + "'" +
            ", content='" + getContent() + "'" +
            ", summary='" + getSummary() + "'" +
            ", category='" + getCategory() + "'" +
            ", subCategory='" + getSubCategory() + "'" +
            ", tags='" + getTags() + "'" +
            ", keywords='" + getKeywords() + "'" +
            ", difficulty='" + getDifficulty() + "'" +
            ", viewCount=" + getViewCount() +
            ", likeCount=" + getLikeCount() +
            ", dislikeCount=" + getDislikeCount() +
            ", isPublic='" + getIsPublic() + "'" +
            ", isPinned='" + getIsPinned() + "'" +
            ", isFeatured='" + getIsFeatured() + "'" +
            ", attachments='" + getAttachments() + "'" +
            ", relatedArticles='" + getRelatedArticles() + "'" +
            ", reviewStatus='" + getReviewStatus() + "'" +
            ", reviewNotes='" + getReviewNotes() + "'" +
            ", lastReviewDate='" + getLastReviewDate() + "'" +
            ", publishDate='" + getPublishDate() + "'" +
            ", expiryDate='" + getExpiryDate() + "'" +
            ", version=" + getVersion() +
            ", language='" + getLanguage() + "'" +
            ", geoRestrictions='" + getGeoRestrictions() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", updatedDate='" + getUpdatedDate() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", author=" + getAuthor() +
            ", reviewer=" + getReviewer() +
            "}";
    }
}
