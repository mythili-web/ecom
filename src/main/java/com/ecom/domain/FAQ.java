package com.ecom.domain;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A FAQ.
 */
@Entity
@Table(name = "faq")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "faq")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FAQ implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 500)
    @Column(name = "question", length = 500, nullable = false)
    private String question;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "answer", nullable = false)
    private String answer;

    @Size(max = 100)
    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "tags")
    private String tags;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Min(value = 0)
    @Column(name = "view_count")
    private Integer viewCount;

    @Min(value = 0)
    @Column(name = "helpful_count")
    private Integer helpfulCount;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Size(max = 5)
    @Column(name = "language", length = 5)
    private String language;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public FAQ id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestion() {
        return this.question;
    }

    public FAQ question(String question) {
        this.setQuestion(question);
        return this;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return this.answer;
    }

    public FAQ answer(String answer) {
        this.setAnswer(answer);
        return this;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getCategory() {
        return this.category;
    }

    public FAQ category(String category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTags() {
        return this.tags;
    }

    public FAQ tags(String tags) {
        this.setTags(tags);
        return this;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public FAQ isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    public FAQ viewCount(Integer viewCount) {
        this.setViewCount(viewCount);
        return this;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getHelpfulCount() {
        return this.helpfulCount;
    }

    public FAQ helpfulCount(Integer helpfulCount) {
        this.setHelpfulCount(helpfulCount);
        return this;
    }

    public void setHelpfulCount(Integer helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public FAQ sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getLanguage() {
        return this.language;
    }

    public FAQ language(String language) {
        this.setLanguage(language);
        return this;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FAQ)) {
            return false;
        }
        return id != null && id.equals(((FAQ) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FAQ{" +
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
