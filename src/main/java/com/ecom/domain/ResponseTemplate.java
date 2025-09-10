package com.ecom.domain;

import com.ecom.domain.enumeration.SupportCategory;
import com.ecom.domain.enumeration.TemplateType;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ResponseTemplate.
 */
@Entity
@Table(name = "response_template")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "responsetemplate")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ResponseTemplate implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "template_name", length = 100, nullable = false)
    private String templateName;

    @Size(max = 255)
    @Column(name = "subject", length = 255)
    private String subject;

    @NotNull
    @Size(max = 2000)
    @Column(name = "content", length = 2000, nullable = false)
    private String content;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "template_type", nullable = false)
    private TemplateType templateType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private SupportCategory category;

    @Size(max = 10)
    @Column(name = "language", length = 10)
    private String language;

    @NotNull
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic;

    @Min(value = 0)
    @Column(name = "usage_count")
    private Integer usageCount;

    @Column(name = "last_used_date")
    private Instant lastUsedDate;

    @Column(name = "tags")
    private String tags;

    @Column(name = "variables")
    private String variables;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "updated_date")
    private Instant updatedDate;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ResponseTemplate id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTemplateName() {
        return this.templateName;
    }

    public ResponseTemplate templateName(String templateName) {
        this.setTemplateName(templateName);
        return this;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getSubject() {
        return this.subject;
    }

    public ResponseTemplate subject(String subject) {
        this.setSubject(subject);
        return this;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return this.content;
    }

    public ResponseTemplate content(String content) {
        this.setContent(content);
        return this;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public TemplateType getTemplateType() {
        return this.templateType;
    }

    public ResponseTemplate templateType(TemplateType templateType) {
        this.setTemplateType(templateType);
        return this;
    }

    public void setTemplateType(TemplateType templateType) {
        this.templateType = templateType;
    }

    public SupportCategory getCategory() {
        return this.category;
    }

    public ResponseTemplate category(SupportCategory category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(SupportCategory category) {
        this.category = category;
    }

    public String getLanguage() {
        return this.language;
    }

    public ResponseTemplate language(String language) {
        this.setLanguage(language);
        return this;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Boolean getIsPublic() {
        return this.isPublic;
    }

    public ResponseTemplate isPublic(Boolean isPublic) {
        this.setIsPublic(isPublic);
        return this;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Integer getUsageCount() {
        return this.usageCount;
    }

    public ResponseTemplate usageCount(Integer usageCount) {
        this.setUsageCount(usageCount);
        return this;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public Instant getLastUsedDate() {
        return this.lastUsedDate;
    }

    public ResponseTemplate lastUsedDate(Instant lastUsedDate) {
        this.setLastUsedDate(lastUsedDate);
        return this;
    }

    public void setLastUsedDate(Instant lastUsedDate) {
        this.lastUsedDate = lastUsedDate;
    }

    public String getTags() {
        return this.tags;
    }

    public ResponseTemplate tags(String tags) {
        this.setTags(tags);
        return this;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getVariables() {
        return this.variables;
    }

    public ResponseTemplate variables(String variables) {
        this.setVariables(variables);
        return this;
    }

    public void setVariables(String variables) {
        this.variables = variables;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public ResponseTemplate isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public ResponseTemplate createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getUpdatedDate() {
        return this.updatedDate;
    }

    public ResponseTemplate updatedDate(Instant updatedDate) {
        this.setUpdatedDate(updatedDate);
        return this;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public ResponseTemplate createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public ResponseTemplate modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ResponseTemplate)) {
            return false;
        }
        return id != null && id.equals(((ResponseTemplate) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ResponseTemplate{" +
            "id=" + getId() +
            ", templateName='" + getTemplateName() + "'" +
            ", subject='" + getSubject() + "'" +
            ", content='" + getContent() + "'" +
            ", templateType='" + getTemplateType() + "'" +
            ", category='" + getCategory() + "'" +
            ", language='" + getLanguage() + "'" +
            ", isPublic='" + getIsPublic() + "'" +
            ", usageCount=" + getUsageCount() +
            ", lastUsedDate='" + getLastUsedDate() + "'" +
            ", tags='" + getTags() + "'" +
            ", variables='" + getVariables() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", updatedDate='" + getUpdatedDate() + "'" +
            "}";
    }
}
