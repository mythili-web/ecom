package com.ecom.domain;

import com.ecom.domain.enumeration.KBCategory;
import com.ecom.domain.enumeration.KBDifficulty;
import com.ecom.domain.enumeration.ReviewStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A KnowledgeBase.
 */
@Entity
@Table(name = "knowledge_base")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "knowledgebase")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class KnowledgeBase implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "title", length = 255, nullable = false)
    private String title;

    @NotNull
    @Size(max = 10000)
    @Column(name = "content", length = 10000, nullable = false)
    private String content;

    @Size(max = 500)
    @Column(name = "summary", length = 500)
    private String summary;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private KBCategory category;

    @Size(max = 100)
    @Column(name = "sub_category", length = 100)
    private String subCategory;

    @Column(name = "tags")
    private String tags;

    @Column(name = "keywords")
    private String keywords;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false)
    private KBDifficulty difficulty;

    @Min(value = 0)
    @Column(name = "view_count")
    private Integer viewCount;

    @Min(value = 0)
    @Column(name = "like_count")
    private Integer likeCount;

    @Min(value = 0)
    @Column(name = "dislike_count")
    private Integer dislikeCount;

    @NotNull
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic;

    @NotNull
    @Column(name = "is_pinned", nullable = false)
    private Boolean isPinned;

    @NotNull
    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured;

    @Column(name = "attachments")
    private String attachments;

    @Column(name = "related_articles")
    private String relatedArticles;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false)
    private ReviewStatus reviewStatus;

    @Size(max = 1000)
    @Column(name = "review_notes", length = 1000)
    private String reviewNotes;

    @Column(name = "last_review_date")
    private Instant lastReviewDate;

    @Column(name = "publish_date")
    private Instant publishDate;

    @Column(name = "expiry_date")
    private Instant expiryDate;

    @Min(value = 1)
    @Column(name = "version")
    private Integer version;

    @Size(max = 10)
    @Column(name = "language", length = 10)
    private String language;

    @Column(name = "geo_restrictions")
    private String geoRestrictions;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "updated_date")
    private Instant updatedDate;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "user",
            "addresses",
            "userRoles",
            "orders",
            "carts",
            "wishlists",
            "notifications",
            "contactForms",
            "assignedContactForms",
            "processedReturnOrders",
            "searchQueries",
            "otpVerifications",
            "authenticationLogs",
            "purchasedGiftCards",
            "supportTickets",
            "chatSessions",
            "authoredKnowledgeBases",
            "reviewedKnowledgeBases",
            "country",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private UserProfile author;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "user",
            "addresses",
            "userRoles",
            "orders",
            "carts",
            "wishlists",
            "notifications",
            "contactForms",
            "assignedContactForms",
            "processedReturnOrders",
            "searchQueries",
            "otpVerifications",
            "authenticationLogs",
            "purchasedGiftCards",
            "supportTickets",
            "chatSessions",
            "authoredKnowledgeBases",
            "reviewedKnowledgeBases",
            "country",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private UserProfile reviewer;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public KnowledgeBase id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public KnowledgeBase title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return this.content;
    }

    public KnowledgeBase content(String content) {
        this.setContent(content);
        return this;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSummary() {
        return this.summary;
    }

    public KnowledgeBase summary(String summary) {
        this.setSummary(summary);
        return this;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public KBCategory getCategory() {
        return this.category;
    }

    public KnowledgeBase category(KBCategory category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(KBCategory category) {
        this.category = category;
    }

    public String getSubCategory() {
        return this.subCategory;
    }

    public KnowledgeBase subCategory(String subCategory) {
        this.setSubCategory(subCategory);
        return this;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public String getTags() {
        return this.tags;
    }

    public KnowledgeBase tags(String tags) {
        this.setTags(tags);
        return this;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getKeywords() {
        return this.keywords;
    }

    public KnowledgeBase keywords(String keywords) {
        this.setKeywords(keywords);
        return this;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public KBDifficulty getDifficulty() {
        return this.difficulty;
    }

    public KnowledgeBase difficulty(KBDifficulty difficulty) {
        this.setDifficulty(difficulty);
        return this;
    }

    public void setDifficulty(KBDifficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    public KnowledgeBase viewCount(Integer viewCount) {
        this.setViewCount(viewCount);
        return this;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getLikeCount() {
        return this.likeCount;
    }

    public KnowledgeBase likeCount(Integer likeCount) {
        this.setLikeCount(likeCount);
        return this;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getDislikeCount() {
        return this.dislikeCount;
    }

    public KnowledgeBase dislikeCount(Integer dislikeCount) {
        this.setDislikeCount(dislikeCount);
        return this;
    }

    public void setDislikeCount(Integer dislikeCount) {
        this.dislikeCount = dislikeCount;
    }

    public Boolean getIsPublic() {
        return this.isPublic;
    }

    public KnowledgeBase isPublic(Boolean isPublic) {
        this.setIsPublic(isPublic);
        return this;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Boolean getIsPinned() {
        return this.isPinned;
    }

    public KnowledgeBase isPinned(Boolean isPinned) {
        this.setIsPinned(isPinned);
        return this;
    }

    public void setIsPinned(Boolean isPinned) {
        this.isPinned = isPinned;
    }

    public Boolean getIsFeatured() {
        return this.isFeatured;
    }

    public KnowledgeBase isFeatured(Boolean isFeatured) {
        this.setIsFeatured(isFeatured);
        return this;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public String getAttachments() {
        return this.attachments;
    }

    public KnowledgeBase attachments(String attachments) {
        this.setAttachments(attachments);
        return this;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public String getRelatedArticles() {
        return this.relatedArticles;
    }

    public KnowledgeBase relatedArticles(String relatedArticles) {
        this.setRelatedArticles(relatedArticles);
        return this;
    }

    public void setRelatedArticles(String relatedArticles) {
        this.relatedArticles = relatedArticles;
    }

    public ReviewStatus getReviewStatus() {
        return this.reviewStatus;
    }

    public KnowledgeBase reviewStatus(ReviewStatus reviewStatus) {
        this.setReviewStatus(reviewStatus);
        return this;
    }

    public void setReviewStatus(ReviewStatus reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getReviewNotes() {
        return this.reviewNotes;
    }

    public KnowledgeBase reviewNotes(String reviewNotes) {
        this.setReviewNotes(reviewNotes);
        return this;
    }

    public void setReviewNotes(String reviewNotes) {
        this.reviewNotes = reviewNotes;
    }

    public Instant getLastReviewDate() {
        return this.lastReviewDate;
    }

    public KnowledgeBase lastReviewDate(Instant lastReviewDate) {
        this.setLastReviewDate(lastReviewDate);
        return this;
    }

    public void setLastReviewDate(Instant lastReviewDate) {
        this.lastReviewDate = lastReviewDate;
    }

    public Instant getPublishDate() {
        return this.publishDate;
    }

    public KnowledgeBase publishDate(Instant publishDate) {
        this.setPublishDate(publishDate);
        return this;
    }

    public void setPublishDate(Instant publishDate) {
        this.publishDate = publishDate;
    }

    public Instant getExpiryDate() {
        return this.expiryDate;
    }

    public KnowledgeBase expiryDate(Instant expiryDate) {
        this.setExpiryDate(expiryDate);
        return this;
    }

    public void setExpiryDate(Instant expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getVersion() {
        return this.version;
    }

    public KnowledgeBase version(Integer version) {
        this.setVersion(version);
        return this;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getLanguage() {
        return this.language;
    }

    public KnowledgeBase language(String language) {
        this.setLanguage(language);
        return this;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getGeoRestrictions() {
        return this.geoRestrictions;
    }

    public KnowledgeBase geoRestrictions(String geoRestrictions) {
        this.setGeoRestrictions(geoRestrictions);
        return this;
    }

    public void setGeoRestrictions(String geoRestrictions) {
        this.geoRestrictions = geoRestrictions;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public KnowledgeBase createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getUpdatedDate() {
        return this.updatedDate;
    }

    public KnowledgeBase updatedDate(Instant updatedDate) {
        this.setUpdatedDate(updatedDate);
        return this;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public KnowledgeBase isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public KnowledgeBase createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public UserProfile getAuthor() {
        return this.author;
    }

    public void setAuthor(UserProfile userProfile) {
        this.author = userProfile;
    }

    public KnowledgeBase author(UserProfile userProfile) {
        this.setAuthor(userProfile);
        return this;
    }

    public UserProfile getReviewer() {
        return this.reviewer;
    }

    public void setReviewer(UserProfile userProfile) {
        this.reviewer = userProfile;
    }

    public KnowledgeBase reviewer(UserProfile userProfile) {
        this.setReviewer(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KnowledgeBase)) {
            return false;
        }
        return id != null && id.equals(((KnowledgeBase) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "KnowledgeBase{" +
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
            "}";
    }
}
