package com.ecom.service.dto;

import com.ecom.domain.enumeration.SupportCategory;
import com.ecom.domain.enumeration.TicketPriority;
import com.ecom.domain.enumeration.TicketSource;
import com.ecom.domain.enumeration.TicketStatus;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.SupportTicket} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportTicketDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 20)
    private String ticketNumber;

    @NotNull
    @Size(max = 255)
    private String subject;

    @NotNull
    @Size(max = 2000)
    private String description;

    @NotNull
    private TicketPriority priority;

    @NotNull
    private TicketStatus status;

    @NotNull
    private SupportCategory category;

    @Size(max = 100)
    private String subCategory;

    @NotNull
    private TicketSource source;

    private Instant estimatedResolutionTime;

    private Instant actualResolutionTime;

    @Min(value = 1)
    @Max(value = 5)
    private Integer customerSatisfactionRating;

    @Size(max = 1000)
    private String customerFeedback;

    @Size(max = 2000)
    private String internalNotes;

    private String tags;

    private String attachments;

    @Min(value = 1)
    @Max(value = 5)
    private Integer escalationLevel;

    @NotNull
    private Boolean isEscalated;

    private Instant lastActivity;

    @NotNull
    private Instant createdDate;

    private Instant updatedDate;

    private Instant resolvedDate;

    private Instant closedDate;

    @NotNull
    private Boolean isActive;

    private Long geoLocationId;

    private UserDTO createdBy;

    private SupportAgentDTO assignedAgent;

    private SupportTeamDTO assignedTeam;

    private UserProfileDTO customer;

    private ProductDTO product;

    private OrderDTO order;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public SupportCategory getCategory() {
        return category;
    }

    public void setCategory(SupportCategory category) {
        this.category = category;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public TicketSource getSource() {
        return source;
    }

    public void setSource(TicketSource source) {
        this.source = source;
    }

    public Instant getEstimatedResolutionTime() {
        return estimatedResolutionTime;
    }

    public void setEstimatedResolutionTime(Instant estimatedResolutionTime) {
        this.estimatedResolutionTime = estimatedResolutionTime;
    }

    public Instant getActualResolutionTime() {
        return actualResolutionTime;
    }

    public void setActualResolutionTime(Instant actualResolutionTime) {
        this.actualResolutionTime = actualResolutionTime;
    }

    public Integer getCustomerSatisfactionRating() {
        return customerSatisfactionRating;
    }

    public void setCustomerSatisfactionRating(Integer customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public String getCustomerFeedback() {
        return customerFeedback;
    }

    public void setCustomerFeedback(String customerFeedback) {
        this.customerFeedback = customerFeedback;
    }

    public String getInternalNotes() {
        return internalNotes;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Integer getEscalationLevel() {
        return escalationLevel;
    }

    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public Boolean getIsEscalated() {
        return isEscalated;
    }

    public void setIsEscalated(Boolean isEscalated) {
        this.isEscalated = isEscalated;
    }

    public Instant getLastActivity() {
        return lastActivity;
    }

    public void setLastActivity(Instant lastActivity) {
        this.lastActivity = lastActivity;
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

    public Instant getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(Instant resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public Instant getClosedDate() {
        return closedDate;
    }

    public void setClosedDate(Instant closedDate) {
        this.closedDate = closedDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Long getGeoLocationId() {
        return geoLocationId;
    }

    public void setGeoLocationId(Long geoLocationId) {
        this.geoLocationId = geoLocationId;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public SupportAgentDTO getAssignedAgent() {
        return assignedAgent;
    }

    public void setAssignedAgent(SupportAgentDTO assignedAgent) {
        this.assignedAgent = assignedAgent;
    }

    public SupportTeamDTO getAssignedTeam() {
        return assignedTeam;
    }

    public void setAssignedTeam(SupportTeamDTO assignedTeam) {
        this.assignedTeam = assignedTeam;
    }

    public UserProfileDTO getCustomer() {
        return customer;
    }

    public void setCustomer(UserProfileDTO customer) {
        this.customer = customer;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
    }

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportTicketDTO)) {
            return false;
        }

        SupportTicketDTO supportTicketDTO = (SupportTicketDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, supportTicketDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportTicketDTO{" +
            "id=" + getId() +
            ", ticketNumber='" + getTicketNumber() + "'" +
            ", subject='" + getSubject() + "'" +
            ", description='" + getDescription() + "'" +
            ", priority='" + getPriority() + "'" +
            ", status='" + getStatus() + "'" +
            ", category='" + getCategory() + "'" +
            ", subCategory='" + getSubCategory() + "'" +
            ", source='" + getSource() + "'" +
            ", estimatedResolutionTime='" + getEstimatedResolutionTime() + "'" +
            ", actualResolutionTime='" + getActualResolutionTime() + "'" +
            ", customerSatisfactionRating=" + getCustomerSatisfactionRating() +
            ", customerFeedback='" + getCustomerFeedback() + "'" +
            ", internalNotes='" + getInternalNotes() + "'" +
            ", tags='" + getTags() + "'" +
            ", attachments='" + getAttachments() + "'" +
            ", escalationLevel=" + getEscalationLevel() +
            ", isEscalated='" + getIsEscalated() + "'" +
            ", lastActivity='" + getLastActivity() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", updatedDate='" + getUpdatedDate() + "'" +
            ", resolvedDate='" + getResolvedDate() + "'" +
            ", closedDate='" + getClosedDate() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", geoLocationId=" + getGeoLocationId() +
            ", createdBy=" + getCreatedBy() +
            ", assignedAgent=" + getAssignedAgent() +
            ", assignedTeam=" + getAssignedTeam() +
            ", customer=" + getCustomer() +
            ", product=" + getProduct() +
            ", order=" + getOrder() +
            "}";
    }
}
