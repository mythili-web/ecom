package com.ecom.domain;

import com.ecom.domain.enumeration.ResponderType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A ReviewResponse.
 */
@Entity
@Table(name = "review_response")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "reviewresponse")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReviewResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "response", nullable = false)
    private String response;

    @NotNull
    @Column(name = "response_date", nullable = false)
    private Instant responseDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "responder_type", nullable = false)
    private ResponderType responderType;

    @Column(name = "is_public")
    private Boolean isPublic;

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
    @JsonIgnoreProperties(value = { "responses", "user", "order", "product" }, allowSetters = true)
    private Review review;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ReviewResponse id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getResponse() {
        return this.response;
    }

    public ReviewResponse response(String response) {
        this.setResponse(response);
        return this;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public Instant getResponseDate() {
        return this.responseDate;
    }

    public ReviewResponse responseDate(Instant responseDate) {
        this.setResponseDate(responseDate);
        return this;
    }

    public void setResponseDate(Instant responseDate) {
        this.responseDate = responseDate;
    }

    public ResponderType getResponderType() {
        return this.responderType;
    }

    public ReviewResponse responderType(ResponderType responderType) {
        this.setResponderType(responderType);
        return this;
    }

    public void setResponderType(ResponderType responderType) {
        this.responderType = responderType;
    }

    public Boolean getIsPublic() {
        return this.isPublic;
    }

    public ReviewResponse isPublic(Boolean isPublic) {
        this.setIsPublic(isPublic);
        return this;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public ReviewResponse user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    public Review getReview() {
        return this.review;
    }

    public void setReview(Review review) {
        this.review = review;
    }

    public ReviewResponse review(Review review) {
        this.setReview(review);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReviewResponse)) {
            return false;
        }
        return id != null && id.equals(((ReviewResponse) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReviewResponse{" +
            "id=" + getId() +
            ", response='" + getResponse() + "'" +
            ", responseDate='" + getResponseDate() + "'" +
            ", responderType='" + getResponderType() + "'" +
            ", isPublic='" + getIsPublic() + "'" +
            "}";
    }
}
