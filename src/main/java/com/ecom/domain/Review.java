package com.ecom.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A Review.
 */
@Entity
@Table(name = "review")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "review")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Size(max = 200)
    @Column(name = "title", length = 200)
    private String title;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "comment")
    private String comment;

    @NotNull
    @Column(name = "review_date", nullable = false)
    private Instant reviewDate;

    @Column(name = "is_verified")
    private Boolean isVerified;

    @Column(name = "is_approved")
    private Boolean isApproved;

    @Min(value = 0)
    @Column(name = "helpful_count")
    private Integer helpfulCount;

    @Column(name = "images")
    private String images;

    @Size(max = 1000)
    @Column(name = "pros", length = 1000)
    private String pros;

    @Size(max = 1000)
    @Column(name = "cons", length = 1000)
    private String cons;

    @Size(max = 500)
    @Column(name = "recommendation", length = 500)
    private String recommendation;

    @OneToMany(mappedBy = "review")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "review" }, allowSetters = true)
    private Set<ReviewResponse> responses = new HashSet<>();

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
    private UserProfile user;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "items",
            "addresses",
            "payments",
            "returnOrders",
            "adjustments",
            "orderHistories",
            "shipments",
            "deliveryAttempts",
            "supportTickets",
            "customer",
        },
        allowSetters = true
    )
    private Order order;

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

    public Review id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getRating() {
        return this.rating;
    }

    public Review rating(Integer rating) {
        this.setRating(rating);
        return this;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getTitle() {
        return this.title;
    }

    public Review title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getComment() {
        return this.comment;
    }

    public Review comment(String comment) {
        this.setComment(comment);
        return this;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Instant getReviewDate() {
        return this.reviewDate;
    }

    public Review reviewDate(Instant reviewDate) {
        this.setReviewDate(reviewDate);
        return this;
    }

    public void setReviewDate(Instant reviewDate) {
        this.reviewDate = reviewDate;
    }

    public Boolean getIsVerified() {
        return this.isVerified;
    }

    public Review isVerified(Boolean isVerified) {
        this.setIsVerified(isVerified);
        return this;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public Boolean getIsApproved() {
        return this.isApproved;
    }

    public Review isApproved(Boolean isApproved) {
        this.setIsApproved(isApproved);
        return this;
    }

    public void setIsApproved(Boolean isApproved) {
        this.isApproved = isApproved;
    }

    public Integer getHelpfulCount() {
        return this.helpfulCount;
    }

    public Review helpfulCount(Integer helpfulCount) {
        this.setHelpfulCount(helpfulCount);
        return this;
    }

    public void setHelpfulCount(Integer helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public String getImages() {
        return this.images;
    }

    public Review images(String images) {
        this.setImages(images);
        return this;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getPros() {
        return this.pros;
    }

    public Review pros(String pros) {
        this.setPros(pros);
        return this;
    }

    public void setPros(String pros) {
        this.pros = pros;
    }

    public String getCons() {
        return this.cons;
    }

    public Review cons(String cons) {
        this.setCons(cons);
        return this;
    }

    public void setCons(String cons) {
        this.cons = cons;
    }

    public String getRecommendation() {
        return this.recommendation;
    }

    public Review recommendation(String recommendation) {
        this.setRecommendation(recommendation);
        return this;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public Set<ReviewResponse> getResponses() {
        return this.responses;
    }

    public void setResponses(Set<ReviewResponse> reviewResponses) {
        if (this.responses != null) {
            this.responses.forEach(i -> i.setReview(null));
        }
        if (reviewResponses != null) {
            reviewResponses.forEach(i -> i.setReview(this));
        }
        this.responses = reviewResponses;
    }

    public Review responses(Set<ReviewResponse> reviewResponses) {
        this.setResponses(reviewResponses);
        return this;
    }

    public Review addResponses(ReviewResponse reviewResponse) {
        this.responses.add(reviewResponse);
        reviewResponse.setReview(this);
        return this;
    }

    public Review removeResponses(ReviewResponse reviewResponse) {
        this.responses.remove(reviewResponse);
        reviewResponse.setReview(null);
        return this;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public Review user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Review order(Order order) {
        this.setOrder(order);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Review product(Product product) {
        this.setProduct(product);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Review)) {
            return false;
        }
        return id != null && id.equals(((Review) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Review{" +
            "id=" + getId() +
            ", rating=" + getRating() +
            ", title='" + getTitle() + "'" +
            ", comment='" + getComment() + "'" +
            ", reviewDate='" + getReviewDate() + "'" +
            ", isVerified='" + getIsVerified() + "'" +
            ", isApproved='" + getIsApproved() + "'" +
            ", helpfulCount=" + getHelpfulCount() +
            ", images='" + getImages() + "'" +
            ", pros='" + getPros() + "'" +
            ", cons='" + getCons() + "'" +
            ", recommendation='" + getRecommendation() + "'" +
            "}";
    }
}
