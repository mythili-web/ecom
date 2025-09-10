package com.ecom.service.dto;

import com.ecom.domain.enumeration.SupportCategory;
import com.ecom.domain.enumeration.TemplateType;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ResponseTemplate} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ResponseTemplateDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String templateName;

    @Size(max = 255)
    private String subject;

    @NotNull
    @Size(max = 2000)
    private String content;

    @NotNull
    private TemplateType templateType;

    @NotNull
    private SupportCategory category;

    @Size(max = 10)
    private String language;

    @NotNull
    private Boolean isPublic;

    @Min(value = 0)
    private Integer usageCount;

    private Instant lastUsedDate;

    private String tags;

    private String variables;

    @NotNull
    private Boolean isActive;

    @NotNull
    private Instant createdDate;

    private Instant updatedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public TemplateType getTemplateType() {
        return templateType;
    }

    public void setTemplateType(TemplateType templateType) {
        this.templateType = templateType;
    }

    public SupportCategory getCategory() {
        return category;
    }

    public void setCategory(SupportCategory category) {
        this.category = category;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Integer getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public Instant getLastUsedDate() {
        return lastUsedDate;
    }

    public void setLastUsedDate(Instant lastUsedDate) {
        this.lastUsedDate = lastUsedDate;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getVariables() {
        return variables;
    }

    public void setVariables(String variables) {
        this.variables = variables;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserDTO getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(UserDTO modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ResponseTemplateDTO)) {
            return false;
        }

        ResponseTemplateDTO responseTemplateDTO = (ResponseTemplateDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, responseTemplateDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ResponseTemplateDTO{" +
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
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            "}";
    }
}
