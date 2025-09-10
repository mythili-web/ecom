package com.ecom.service.dto;

import com.ecom.domain.enumeration.ResponderType;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ReviewResponse} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReviewResponseDTO implements Serializable {

    private Long id;

    @Lob
    private String response;

    @NotNull
    private Instant responseDate;

    @NotNull
    private ResponderType responderType;

    private Boolean isPublic;

    private UserProfileDTO user;

    private ReviewDTO review;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public Instant getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(Instant responseDate) {
        this.responseDate = responseDate;
    }

    public ResponderType getResponderType() {
        return responderType;
    }

    public void setResponderType(ResponderType responderType) {
        this.responderType = responderType;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
    }

    public ReviewDTO getReview() {
        return review;
    }

    public void setReview(ReviewDTO review) {
        this.review = review;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReviewResponseDTO)) {
            return false;
        }

        ReviewResponseDTO reviewResponseDTO = (ReviewResponseDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, reviewResponseDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReviewResponseDTO{" +
            "id=" + getId() +
            ", response='" + getResponse() + "'" +
            ", responseDate='" + getResponseDate() + "'" +
            ", responderType='" + getResponderType() + "'" +
            ", isPublic='" + getIsPublic() + "'" +
            ", user=" + getUser() +
            ", review=" + getReview() +
            "}";
    }
}
