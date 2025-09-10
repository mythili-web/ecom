package com.ecom.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.Review} entity. This class is used
 * in {@link com.ecom.web.rest.ReviewResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /reviews?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReviewCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private IntegerFilter rating;

    private StringFilter title;

    private InstantFilter reviewDate;

    private BooleanFilter isVerified;

    private BooleanFilter isApproved;

    private IntegerFilter helpfulCount;

    private StringFilter images;

    private StringFilter pros;

    private StringFilter cons;

    private StringFilter recommendation;

    private LongFilter responsesId;

    private LongFilter userId;

    private LongFilter orderId;

    private LongFilter productId;

    private Boolean distinct;

    public ReviewCriteria() {}

    public ReviewCriteria(ReviewCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.rating = other.rating == null ? null : other.rating.copy();
        this.title = other.title == null ? null : other.title.copy();
        this.reviewDate = other.reviewDate == null ? null : other.reviewDate.copy();
        this.isVerified = other.isVerified == null ? null : other.isVerified.copy();
        this.isApproved = other.isApproved == null ? null : other.isApproved.copy();
        this.helpfulCount = other.helpfulCount == null ? null : other.helpfulCount.copy();
        this.images = other.images == null ? null : other.images.copy();
        this.pros = other.pros == null ? null : other.pros.copy();
        this.cons = other.cons == null ? null : other.cons.copy();
        this.recommendation = other.recommendation == null ? null : other.recommendation.copy();
        this.responsesId = other.responsesId == null ? null : other.responsesId.copy();
        this.userId = other.userId == null ? null : other.userId.copy();
        this.orderId = other.orderId == null ? null : other.orderId.copy();
        this.productId = other.productId == null ? null : other.productId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ReviewCriteria copy() {
        return new ReviewCriteria(this);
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

    public IntegerFilter getRating() {
        return rating;
    }

    public IntegerFilter rating() {
        if (rating == null) {
            rating = new IntegerFilter();
        }
        return rating;
    }

    public void setRating(IntegerFilter rating) {
        this.rating = rating;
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

    public InstantFilter getReviewDate() {
        return reviewDate;
    }

    public InstantFilter reviewDate() {
        if (reviewDate == null) {
            reviewDate = new InstantFilter();
        }
        return reviewDate;
    }

    public void setReviewDate(InstantFilter reviewDate) {
        this.reviewDate = reviewDate;
    }

    public BooleanFilter getIsVerified() {
        return isVerified;
    }

    public BooleanFilter isVerified() {
        if (isVerified == null) {
            isVerified = new BooleanFilter();
        }
        return isVerified;
    }

    public void setIsVerified(BooleanFilter isVerified) {
        this.isVerified = isVerified;
    }

    public BooleanFilter getIsApproved() {
        return isApproved;
    }

    public BooleanFilter isApproved() {
        if (isApproved == null) {
            isApproved = new BooleanFilter();
        }
        return isApproved;
    }

    public void setIsApproved(BooleanFilter isApproved) {
        this.isApproved = isApproved;
    }

    public IntegerFilter getHelpfulCount() {
        return helpfulCount;
    }

    public IntegerFilter helpfulCount() {
        if (helpfulCount == null) {
            helpfulCount = new IntegerFilter();
        }
        return helpfulCount;
    }

    public void setHelpfulCount(IntegerFilter helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public StringFilter getImages() {
        return images;
    }

    public StringFilter images() {
        if (images == null) {
            images = new StringFilter();
        }
        return images;
    }

    public void setImages(StringFilter images) {
        this.images = images;
    }

    public StringFilter getPros() {
        return pros;
    }

    public StringFilter pros() {
        if (pros == null) {
            pros = new StringFilter();
        }
        return pros;
    }

    public void setPros(StringFilter pros) {
        this.pros = pros;
    }

    public StringFilter getCons() {
        return cons;
    }

    public StringFilter cons() {
        if (cons == null) {
            cons = new StringFilter();
        }
        return cons;
    }

    public void setCons(StringFilter cons) {
        this.cons = cons;
    }

    public StringFilter getRecommendation() {
        return recommendation;
    }

    public StringFilter recommendation() {
        if (recommendation == null) {
            recommendation = new StringFilter();
        }
        return recommendation;
    }

    public void setRecommendation(StringFilter recommendation) {
        this.recommendation = recommendation;
    }

    public LongFilter getResponsesId() {
        return responsesId;
    }

    public LongFilter responsesId() {
        if (responsesId == null) {
            responsesId = new LongFilter();
        }
        return responsesId;
    }

    public void setResponsesId(LongFilter responsesId) {
        this.responsesId = responsesId;
    }

    public LongFilter getUserId() {
        return userId;
    }

    public LongFilter userId() {
        if (userId == null) {
            userId = new LongFilter();
        }
        return userId;
    }

    public void setUserId(LongFilter userId) {
        this.userId = userId;
    }

    public LongFilter getOrderId() {
        return orderId;
    }

    public LongFilter orderId() {
        if (orderId == null) {
            orderId = new LongFilter();
        }
        return orderId;
    }

    public void setOrderId(LongFilter orderId) {
        this.orderId = orderId;
    }

    public LongFilter getProductId() {
        return productId;
    }

    public LongFilter productId() {
        if (productId == null) {
            productId = new LongFilter();
        }
        return productId;
    }

    public void setProductId(LongFilter productId) {
        this.productId = productId;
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
        final ReviewCriteria that = (ReviewCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(rating, that.rating) &&
            Objects.equals(title, that.title) &&
            Objects.equals(reviewDate, that.reviewDate) &&
            Objects.equals(isVerified, that.isVerified) &&
            Objects.equals(isApproved, that.isApproved) &&
            Objects.equals(helpfulCount, that.helpfulCount) &&
            Objects.equals(images, that.images) &&
            Objects.equals(pros, that.pros) &&
            Objects.equals(cons, that.cons) &&
            Objects.equals(recommendation, that.recommendation) &&
            Objects.equals(responsesId, that.responsesId) &&
            Objects.equals(userId, that.userId) &&
            Objects.equals(orderId, that.orderId) &&
            Objects.equals(productId, that.productId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            rating,
            title,
            reviewDate,
            isVerified,
            isApproved,
            helpfulCount,
            images,
            pros,
            cons,
            recommendation,
            responsesId,
            userId,
            orderId,
            productId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReviewCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (rating != null ? "rating=" + rating + ", " : "") +
            (title != null ? "title=" + title + ", " : "") +
            (reviewDate != null ? "reviewDate=" + reviewDate + ", " : "") +
            (isVerified != null ? "isVerified=" + isVerified + ", " : "") +
            (isApproved != null ? "isApproved=" + isApproved + ", " : "") +
            (helpfulCount != null ? "helpfulCount=" + helpfulCount + ", " : "") +
            (images != null ? "images=" + images + ", " : "") +
            (pros != null ? "pros=" + pros + ", " : "") +
            (cons != null ? "cons=" + cons + ", " : "") +
            (recommendation != null ? "recommendation=" + recommendation + ", " : "") +
            (responsesId != null ? "responsesId=" + responsesId + ", " : "") +
            (userId != null ? "userId=" + userId + ", " : "") +
            (orderId != null ? "orderId=" + orderId + ", " : "") +
            (productId != null ? "productId=" + productId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
