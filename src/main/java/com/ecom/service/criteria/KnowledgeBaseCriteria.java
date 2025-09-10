package com.ecom.service.criteria;

import com.ecom.domain.enumeration.KBCategory;
import com.ecom.domain.enumeration.KBDifficulty;
import com.ecom.domain.enumeration.ReviewStatus;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.KnowledgeBase} entity. This class is used
 * in {@link com.ecom.web.rest.KnowledgeBaseResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /knowledge-bases?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class KnowledgeBaseCriteria implements Serializable, Criteria {

    /**
     * Class for filtering KBCategory
     */
    public static class KBCategoryFilter extends Filter<KBCategory> {

        public KBCategoryFilter() {}

        public KBCategoryFilter(KBCategoryFilter filter) {
            super(filter);
        }

        @Override
        public KBCategoryFilter copy() {
            return new KBCategoryFilter(this);
        }
    }

    /**
     * Class for filtering KBDifficulty
     */
    public static class KBDifficultyFilter extends Filter<KBDifficulty> {

        public KBDifficultyFilter() {}

        public KBDifficultyFilter(KBDifficultyFilter filter) {
            super(filter);
        }

        @Override
        public KBDifficultyFilter copy() {
            return new KBDifficultyFilter(this);
        }
    }

    /**
     * Class for filtering ReviewStatus
     */
    public static class ReviewStatusFilter extends Filter<ReviewStatus> {

        public ReviewStatusFilter() {}

        public ReviewStatusFilter(ReviewStatusFilter filter) {
            super(filter);
        }

        @Override
        public ReviewStatusFilter copy() {
            return new ReviewStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter title;

    private StringFilter content;

    private StringFilter summary;

    private KBCategoryFilter category;

    private StringFilter subCategory;

    private StringFilter tags;

    private StringFilter keywords;

    private KBDifficultyFilter difficulty;

    private IntegerFilter viewCount;

    private IntegerFilter likeCount;

    private IntegerFilter dislikeCount;

    private BooleanFilter isPublic;

    private BooleanFilter isPinned;

    private BooleanFilter isFeatured;

    private StringFilter attachments;

    private StringFilter relatedArticles;

    private ReviewStatusFilter reviewStatus;

    private StringFilter reviewNotes;

    private InstantFilter lastReviewDate;

    private InstantFilter publishDate;

    private InstantFilter expiryDate;

    private IntegerFilter version;

    private StringFilter language;

    private StringFilter geoRestrictions;

    private InstantFilter createdDate;

    private InstantFilter updatedDate;

    private BooleanFilter isActive;

    private LongFilter createdById;

    private LongFilter authorId;

    private LongFilter reviewerId;

    private Boolean distinct;

    public KnowledgeBaseCriteria() {}

    public KnowledgeBaseCriteria(KnowledgeBaseCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.title = other.title == null ? null : other.title.copy();
        this.content = other.content == null ? null : other.content.copy();
        this.summary = other.summary == null ? null : other.summary.copy();
        this.category = other.category == null ? null : other.category.copy();
        this.subCategory = other.subCategory == null ? null : other.subCategory.copy();
        this.tags = other.tags == null ? null : other.tags.copy();
        this.keywords = other.keywords == null ? null : other.keywords.copy();
        this.difficulty = other.difficulty == null ? null : other.difficulty.copy();
        this.viewCount = other.viewCount == null ? null : other.viewCount.copy();
        this.likeCount = other.likeCount == null ? null : other.likeCount.copy();
        this.dislikeCount = other.dislikeCount == null ? null : other.dislikeCount.copy();
        this.isPublic = other.isPublic == null ? null : other.isPublic.copy();
        this.isPinned = other.isPinned == null ? null : other.isPinned.copy();
        this.isFeatured = other.isFeatured == null ? null : other.isFeatured.copy();
        this.attachments = other.attachments == null ? null : other.attachments.copy();
        this.relatedArticles = other.relatedArticles == null ? null : other.relatedArticles.copy();
        this.reviewStatus = other.reviewStatus == null ? null : other.reviewStatus.copy();
        this.reviewNotes = other.reviewNotes == null ? null : other.reviewNotes.copy();
        this.lastReviewDate = other.lastReviewDate == null ? null : other.lastReviewDate.copy();
        this.publishDate = other.publishDate == null ? null : other.publishDate.copy();
        this.expiryDate = other.expiryDate == null ? null : other.expiryDate.copy();
        this.version = other.version == null ? null : other.version.copy();
        this.language = other.language == null ? null : other.language.copy();
        this.geoRestrictions = other.geoRestrictions == null ? null : other.geoRestrictions.copy();
        this.createdDate = other.createdDate == null ? null : other.createdDate.copy();
        this.updatedDate = other.updatedDate == null ? null : other.updatedDate.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.createdById = other.createdById == null ? null : other.createdById.copy();
        this.authorId = other.authorId == null ? null : other.authorId.copy();
        this.reviewerId = other.reviewerId == null ? null : other.reviewerId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public KnowledgeBaseCriteria copy() {
        return new KnowledgeBaseCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public LongFilter id() {
        if (id == null) {
            id = new LongFilter();
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getTitle() {
        return title;
    }

    public StringFilter title() {
        if (title == null) {
            title = new StringFilter();
        }
        return title;
    }

    public void setTitle(StringFilter title) {
        this.title = title;
    }

    public StringFilter getContent() {
        return content;
    }

    public StringFilter content() {
        if (content == null) {
            content = new StringFilter();
        }
        return content;
    }

    public void setContent(StringFilter content) {
        this.content = content;
    }

    public StringFilter getSummary() {
        return summary;
    }

    public StringFilter summary() {
        if (summary == null) {
            summary = new StringFilter();
        }
        return summary;
    }

    public void setSummary(StringFilter summary) {
        this.summary = summary;
    }

    public KBCategoryFilter getCategory() {
        return category;
    }

    public KBCategoryFilter category() {
        if (category == null) {
            category = new KBCategoryFilter();
        }
        return category;
    }

    public void setCategory(KBCategoryFilter category) {
        this.category = category;
    }

    public StringFilter getSubCategory() {
        return subCategory;
    }

    public StringFilter subCategory() {
        if (subCategory == null) {
            subCategory = new StringFilter();
        }
        return subCategory;
    }

    public void setSubCategory(StringFilter subCategory) {
        this.subCategory = subCategory;
    }

    public StringFilter getTags() {
        return tags;
    }

    public StringFilter tags() {
        if (tags == null) {
            tags = new StringFilter();
        }
        return tags;
    }

    public void setTags(StringFilter tags) {
        this.tags = tags;
    }

    public StringFilter getKeywords() {
        return keywords;
    }

    public StringFilter keywords() {
        if (keywords == null) {
            keywords = new StringFilter();
        }
        return keywords;
    }

    public void setKeywords(StringFilter keywords) {
        this.keywords = keywords;
    }

    public KBDifficultyFilter getDifficulty() {
        return difficulty;
    }

    public KBDifficultyFilter difficulty() {
        if (difficulty == null) {
            difficulty = new KBDifficultyFilter();
        }
        return difficulty;
    }

    public void setDifficulty(KBDifficultyFilter difficulty) {
        this.difficulty = difficulty;
    }

    public IntegerFilter getViewCount() {
        return viewCount;
    }

    public IntegerFilter viewCount() {
        if (viewCount == null) {
            viewCount = new IntegerFilter();
        }
        return viewCount;
    }

    public void setViewCount(IntegerFilter viewCount) {
        this.viewCount = viewCount;
    }

    public IntegerFilter getLikeCount() {
        return likeCount;
    }

    public IntegerFilter likeCount() {
        if (likeCount == null) {
            likeCount = new IntegerFilter();
        }
        return likeCount;
    }

    public void setLikeCount(IntegerFilter likeCount) {
        this.likeCount = likeCount;
    }

    public IntegerFilter getDislikeCount() {
        return dislikeCount;
    }

    public IntegerFilter dislikeCount() {
        if (dislikeCount == null) {
            dislikeCount = new IntegerFilter();
        }
        return dislikeCount;
    }

    public void setDislikeCount(IntegerFilter dislikeCount) {
        this.dislikeCount = dislikeCount;
    }

    public BooleanFilter getIsPublic() {
        return isPublic;
    }

    public BooleanFilter isPublic() {
        if (isPublic == null) {
            isPublic = new BooleanFilter();
        }
        return isPublic;
    }

    public void setIsPublic(BooleanFilter isPublic) {
        this.isPublic = isPublic;
    }

    public BooleanFilter getIsPinned() {
        return isPinned;
    }

    public BooleanFilter isPinned() {
        if (isPinned == null) {
            isPinned = new BooleanFilter();
        }
        return isPinned;
    }

    public void setIsPinned(BooleanFilter isPinned) {
        this.isPinned = isPinned;
    }

    public BooleanFilter getIsFeatured() {
        return isFeatured;
    }

    public BooleanFilter isFeatured() {
        if (isFeatured == null) {
            isFeatured = new BooleanFilter();
        }
        return isFeatured;
    }

    public void setIsFeatured(BooleanFilter isFeatured) {
        this.isFeatured = isFeatured;
    }

    public StringFilter getAttachments() {
        return attachments;
    }

    public StringFilter attachments() {
        if (attachments == null) {
            attachments = new StringFilter();
        }
        return attachments;
    }

    public void setAttachments(StringFilter attachments) {
        this.attachments = attachments;
    }

    public StringFilter getRelatedArticles() {
        return relatedArticles;
    }

    public StringFilter relatedArticles() {
        if (relatedArticles == null) {
            relatedArticles = new StringFilter();
        }
        return relatedArticles;
    }

    public void setRelatedArticles(StringFilter relatedArticles) {
        this.relatedArticles = relatedArticles;
    }

    public ReviewStatusFilter getReviewStatus() {
        return reviewStatus;
    }

    public ReviewStatusFilter reviewStatus() {
        if (reviewStatus == null) {
            reviewStatus = new ReviewStatusFilter();
        }
        return reviewStatus;
    }

    public void setReviewStatus(ReviewStatusFilter reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public StringFilter getReviewNotes() {
        return reviewNotes;
    }

    public StringFilter reviewNotes() {
        if (reviewNotes == null) {
            reviewNotes = new StringFilter();
        }
        return reviewNotes;
    }

    public void setReviewNotes(StringFilter reviewNotes) {
        this.reviewNotes = reviewNotes;
    }

    public InstantFilter getLastReviewDate() {
        return lastReviewDate;
    }

    public InstantFilter lastReviewDate() {
        if (lastReviewDate == null) {
            lastReviewDate = new InstantFilter();
        }
        return lastReviewDate;
    }

    public void setLastReviewDate(InstantFilter lastReviewDate) {
        this.lastReviewDate = lastReviewDate;
    }

    public InstantFilter getPublishDate() {
        return publishDate;
    }

    public InstantFilter publishDate() {
        if (publishDate == null) {
            publishDate = new InstantFilter();
        }
        return publishDate;
    }

    public void setPublishDate(InstantFilter publishDate) {
        this.publishDate = publishDate;
    }

    public InstantFilter getExpiryDate() {
        return expiryDate;
    }

    public InstantFilter expiryDate() {
        if (expiryDate == null) {
            expiryDate = new InstantFilter();
        }
        return expiryDate;
    }

    public void setExpiryDate(InstantFilter expiryDate) {
        this.expiryDate = expiryDate;
    }

    public IntegerFilter getVersion() {
        return version;
    }

    public IntegerFilter version() {
        if (version == null) {
            version = new IntegerFilter();
        }
        return version;
    }

    public void setVersion(IntegerFilter version) {
        this.version = version;
    }

    public StringFilter getLanguage() {
        return language;
    }

    public StringFilter language() {
        if (language == null) {
            language = new StringFilter();
        }
        return language;
    }

    public void setLanguage(StringFilter language) {
        this.language = language;
    }

    public StringFilter getGeoRestrictions() {
        return geoRestrictions;
    }

    public StringFilter geoRestrictions() {
        if (geoRestrictions == null) {
            geoRestrictions = new StringFilter();
        }
        return geoRestrictions;
    }

    public void setGeoRestrictions(StringFilter geoRestrictions) {
        this.geoRestrictions = geoRestrictions;
    }

    public InstantFilter getCreatedDate() {
        return createdDate;
    }

    public InstantFilter createdDate() {
        if (createdDate == null) {
            createdDate = new InstantFilter();
        }
        return createdDate;
    }

    public void setCreatedDate(InstantFilter createdDate) {
        this.createdDate = createdDate;
    }

    public InstantFilter getUpdatedDate() {
        return updatedDate;
    }

    public InstantFilter updatedDate() {
        if (updatedDate == null) {
            updatedDate = new InstantFilter();
        }
        return updatedDate;
    }

    public void setUpdatedDate(InstantFilter updatedDate) {
        this.updatedDate = updatedDate;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public BooleanFilter isActive() {
        if (isActive == null) {
            isActive = new BooleanFilter();
        }
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public LongFilter getCreatedById() {
        return createdById;
    }

    public LongFilter createdById() {
        if (createdById == null) {
            createdById = new LongFilter();
        }
        return createdById;
    }

    public void setCreatedById(LongFilter createdById) {
        this.createdById = createdById;
    }

    public LongFilter getAuthorId() {
        return authorId;
    }

    public LongFilter authorId() {
        if (authorId == null) {
            authorId = new LongFilter();
        }
        return authorId;
    }

    public void setAuthorId(LongFilter authorId) {
        this.authorId = authorId;
    }

    public LongFilter getReviewerId() {
        return reviewerId;
    }

    public LongFilter reviewerId() {
        if (reviewerId == null) {
            reviewerId = new LongFilter();
        }
        return reviewerId;
    }

    public void setReviewerId(LongFilter reviewerId) {
        this.reviewerId = reviewerId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final KnowledgeBaseCriteria that = (KnowledgeBaseCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(title, that.title) &&
            Objects.equals(content, that.content) &&
            Objects.equals(summary, that.summary) &&
            Objects.equals(category, that.category) &&
            Objects.equals(subCategory, that.subCategory) &&
            Objects.equals(tags, that.tags) &&
            Objects.equals(keywords, that.keywords) &&
            Objects.equals(difficulty, that.difficulty) &&
            Objects.equals(viewCount, that.viewCount) &&
            Objects.equals(likeCount, that.likeCount) &&
            Objects.equals(dislikeCount, that.dislikeCount) &&
            Objects.equals(isPublic, that.isPublic) &&
            Objects.equals(isPinned, that.isPinned) &&
            Objects.equals(isFeatured, that.isFeatured) &&
            Objects.equals(attachments, that.attachments) &&
            Objects.equals(relatedArticles, that.relatedArticles) &&
            Objects.equals(reviewStatus, that.reviewStatus) &&
            Objects.equals(reviewNotes, that.reviewNotes) &&
            Objects.equals(lastReviewDate, that.lastReviewDate) &&
            Objects.equals(publishDate, that.publishDate) &&
            Objects.equals(expiryDate, that.expiryDate) &&
            Objects.equals(version, that.version) &&
            Objects.equals(language, that.language) &&
            Objects.equals(geoRestrictions, that.geoRestrictions) &&
            Objects.equals(createdDate, that.createdDate) &&
            Objects.equals(updatedDate, that.updatedDate) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(authorId, that.authorId) &&
            Objects.equals(reviewerId, that.reviewerId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            title,
            content,
            summary,
            category,
            subCategory,
            tags,
            keywords,
            difficulty,
            viewCount,
            likeCount,
            dislikeCount,
            isPublic,
            isPinned,
            isFeatured,
            attachments,
            relatedArticles,
            reviewStatus,
            reviewNotes,
            lastReviewDate,
            publishDate,
            expiryDate,
            version,
            language,
            geoRestrictions,
            createdDate,
            updatedDate,
            isActive,
            createdById,
            authorId,
            reviewerId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "KnowledgeBaseCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (title != null ? "title=" + title + ", " : "") +
            (content != null ? "content=" + content + ", " : "") +
            (summary != null ? "summary=" + summary + ", " : "") +
            (category != null ? "category=" + category + ", " : "") +
            (subCategory != null ? "subCategory=" + subCategory + ", " : "") +
            (tags != null ? "tags=" + tags + ", " : "") +
            (keywords != null ? "keywords=" + keywords + ", " : "") +
            (difficulty != null ? "difficulty=" + difficulty + ", " : "") +
            (viewCount != null ? "viewCount=" + viewCount + ", " : "") +
            (likeCount != null ? "likeCount=" + likeCount + ", " : "") +
            (dislikeCount != null ? "dislikeCount=" + dislikeCount + ", " : "") +
            (isPublic != null ? "isPublic=" + isPublic + ", " : "") +
            (isPinned != null ? "isPinned=" + isPinned + ", " : "") +
            (isFeatured != null ? "isFeatured=" + isFeatured + ", " : "") +
            (attachments != null ? "attachments=" + attachments + ", " : "") +
            (relatedArticles != null ? "relatedArticles=" + relatedArticles + ", " : "") +
            (reviewStatus != null ? "reviewStatus=" + reviewStatus + ", " : "") +
            (reviewNotes != null ? "reviewNotes=" + reviewNotes + ", " : "") +
            (lastReviewDate != null ? "lastReviewDate=" + lastReviewDate + ", " : "") +
            (publishDate != null ? "publishDate=" + publishDate + ", " : "") +
            (expiryDate != null ? "expiryDate=" + expiryDate + ", " : "") +
            (version != null ? "version=" + version + ", " : "") +
            (language != null ? "language=" + language + ", " : "") +
            (geoRestrictions != null ? "geoRestrictions=" + geoRestrictions + ", " : "") +
            (createdDate != null ? "createdDate=" + createdDate + ", " : "") +
            (updatedDate != null ? "updatedDate=" + updatedDate + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (createdById != null ? "createdById=" + createdById + ", " : "") +
            (authorId != null ? "authorId=" + authorId + ", " : "") +
            (reviewerId != null ? "reviewerId=" + reviewerId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
