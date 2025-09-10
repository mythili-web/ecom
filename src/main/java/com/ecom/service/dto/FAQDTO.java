package com.ecom.service.dto;

import java.io.Serializable;
import java.util.Objects;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.FAQ} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FAQDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 500)
    private String question;

    @Lob
    private String answer;

    @Size(max = 100)
    private String category;

    private String tags;

    @NotNull
    private Boolean isActive;

    @Min(value = 0)
    private Integer viewCount;

    @Min(value = 0)
    private Integer helpfulCount;

    private Integer sortOrder;

    @Size(max = 5)
    private String language;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getHelpfulCount() {
        return helpfulCount;
    }

    public void setHelpfulCount(Integer helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FAQDTO)) {
            return false;
        }

        FAQDTO fAQDTO = (FAQDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, fAQDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FAQDTO{" +
            "id=" + getId() +
            ", question='" + getQuestion() + "'" +
            ", answer='" + getAnswer() + "'" +
            ", category='" + getCategory() + "'" +
            ", tags='" + getTags() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", viewCount=" + getViewCount() +
            ", helpfulCount=" + getHelpfulCount() +
            ", sortOrder=" + getSortOrder() +
            ", language='" + getLanguage() + "'" +
            "}";
    }
}
