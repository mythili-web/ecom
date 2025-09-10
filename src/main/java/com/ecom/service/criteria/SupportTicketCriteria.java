package com.ecom.service.criteria;

import com.ecom.domain.enumeration.SupportCategory;
import com.ecom.domain.enumeration.TicketPriority;
import com.ecom.domain.enumeration.TicketSource;
import com.ecom.domain.enumeration.TicketStatus;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.SupportTicket} entity. This class is used
 * in {@link com.ecom.web.rest.SupportTicketResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /support-tickets?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportTicketCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TicketPriority
     */
    public static class TicketPriorityFilter extends Filter<TicketPriority> {

        public TicketPriorityFilter() {}

        public TicketPriorityFilter(TicketPriorityFilter filter) {
            super(filter);
        }

        @Override
        public TicketPriorityFilter copy() {
            return new TicketPriorityFilter(this);
        }
    }

    /**
     * Class for filtering TicketStatus
     */
    public static class TicketStatusFilter extends Filter<TicketStatus> {

        public TicketStatusFilter() {}

        public TicketStatusFilter(TicketStatusFilter filter) {
            super(filter);
        }

        @Override
        public TicketStatusFilter copy() {
            return new TicketStatusFilter(this);
        }
    }

    /**
     * Class for filtering SupportCategory
     */
    public static class SupportCategoryFilter extends Filter<SupportCategory> {

        public SupportCategoryFilter() {}

        public SupportCategoryFilter(SupportCategoryFilter filter) {
            super(filter);
        }

        @Override
        public SupportCategoryFilter copy() {
            return new SupportCategoryFilter(this);
        }
    }

    /**
     * Class for filtering TicketSource
     */
    public static class TicketSourceFilter extends Filter<TicketSource> {

        public TicketSourceFilter() {}

        public TicketSourceFilter(TicketSourceFilter filter) {
            super(filter);
        }

        @Override
        public TicketSourceFilter copy() {
            return new TicketSourceFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter ticketNumber;

    private StringFilter subject;

    private StringFilter description;

    private TicketPriorityFilter priority;

    private TicketStatusFilter status;

    private SupportCategoryFilter category;

    private StringFilter subCategory;

    private TicketSourceFilter source;

    private InstantFilter estimatedResolutionTime;

    private InstantFilter actualResolutionTime;

    private IntegerFilter customerSatisfactionRating;

    private StringFilter customerFeedback;

    private StringFilter internalNotes;

    private StringFilter tags;

    private StringFilter attachments;

    private IntegerFilter escalationLevel;

    private BooleanFilter isEscalated;

    private InstantFilter lastActivity;

    private InstantFilter createdDate;

    private InstantFilter updatedDate;

    private InstantFilter resolvedDate;

    private InstantFilter closedDate;

    private BooleanFilter isActive;

    private LongFilter geoLocationId;

    private LongFilter messagesId;

    private LongFilter escalationsId;

    private LongFilter createdById;

    private LongFilter assignedAgentId;

    private LongFilter assignedTeamId;

    private LongFilter customerId;

    private LongFilter productId;

    private LongFilter orderId;

    private Boolean distinct;

    public SupportTicketCriteria() {}

    public SupportTicketCriteria(SupportTicketCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.ticketNumber = other.ticketNumber == null ? null : other.ticketNumber.copy();
        this.subject = other.subject == null ? null : other.subject.copy();
        this.description = other.description == null ? null : other.description.copy();
        this.priority = other.priority == null ? null : other.priority.copy();
        this.status = other.status == null ? null : other.status.copy();
        this.category = other.category == null ? null : other.category.copy();
        this.subCategory = other.subCategory == null ? null : other.subCategory.copy();
        this.source = other.source == null ? null : other.source.copy();
        this.estimatedResolutionTime = other.estimatedResolutionTime == null ? null : other.estimatedResolutionTime.copy();
        this.actualResolutionTime = other.actualResolutionTime == null ? null : other.actualResolutionTime.copy();
        this.customerSatisfactionRating = other.customerSatisfactionRating == null ? null : other.customerSatisfactionRating.copy();
        this.customerFeedback = other.customerFeedback == null ? null : other.customerFeedback.copy();
        this.internalNotes = other.internalNotes == null ? null : other.internalNotes.copy();
        this.tags = other.tags == null ? null : other.tags.copy();
        this.attachments = other.attachments == null ? null : other.attachments.copy();
        this.escalationLevel = other.escalationLevel == null ? null : other.escalationLevel.copy();
        this.isEscalated = other.isEscalated == null ? null : other.isEscalated.copy();
        this.lastActivity = other.lastActivity == null ? null : other.lastActivity.copy();
        this.createdDate = other.createdDate == null ? null : other.createdDate.copy();
        this.updatedDate = other.updatedDate == null ? null : other.updatedDate.copy();
        this.resolvedDate = other.resolvedDate == null ? null : other.resolvedDate.copy();
        this.closedDate = other.closedDate == null ? null : other.closedDate.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.geoLocationId = other.geoLocationId == null ? null : other.geoLocationId.copy();
        this.messagesId = other.messagesId == null ? null : other.messagesId.copy();
        this.escalationsId = other.escalationsId == null ? null : other.escalationsId.copy();
        this.createdById = other.createdById == null ? null : other.createdById.copy();
        this.assignedAgentId = other.assignedAgentId == null ? null : other.assignedAgentId.copy();
        this.assignedTeamId = other.assignedTeamId == null ? null : other.assignedTeamId.copy();
        this.customerId = other.customerId == null ? null : other.customerId.copy();
        this.productId = other.productId == null ? null : other.productId.copy();
        this.orderId = other.orderId == null ? null : other.orderId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public SupportTicketCriteria copy() {
        return new SupportTicketCriteria(this);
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

    public StringFilter getTicketNumber() {
        return ticketNumber;
    }

    public StringFilter ticketNumber() {
        if (ticketNumber == null) {
            ticketNumber = new StringFilter();
        }
        return ticketNumber;
    }

    public void setTicketNumber(StringFilter ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public StringFilter getSubject() {
        return subject;
    }

    public StringFilter subject() {
        if (subject == null) {
            subject = new StringFilter();
        }
        return subject;
    }

    public void setSubject(StringFilter subject) {
        this.subject = subject;
    }

    public StringFilter getDescription() {
        return description;
    }

    public StringFilter description() {
        if (description == null) {
            description = new StringFilter();
        }
        return description;
    }

    public void setDescription(StringFilter description) {
        this.description = description;
    }

    public TicketPriorityFilter getPriority() {
        return priority;
    }

    public TicketPriorityFilter priority() {
        if (priority == null) {
            priority = new TicketPriorityFilter();
        }
        return priority;
    }

    public void setPriority(TicketPriorityFilter priority) {
        this.priority = priority;
    }

    public TicketStatusFilter getStatus() {
        return status;
    }

    public TicketStatusFilter status() {
        if (status == null) {
            status = new TicketStatusFilter();
        }
        return status;
    }

    public void setStatus(TicketStatusFilter status) {
        this.status = status;
    }

    public SupportCategoryFilter getCategory() {
        return category;
    }

    public SupportCategoryFilter category() {
        if (category == null) {
            category = new SupportCategoryFilter();
        }
        return category;
    }

    public void setCategory(SupportCategoryFilter category) {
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

    public TicketSourceFilter getSource() {
        return source;
    }

    public TicketSourceFilter source() {
        if (source == null) {
            source = new TicketSourceFilter();
        }
        return source;
    }

    public void setSource(TicketSourceFilter source) {
        this.source = source;
    }

    public InstantFilter getEstimatedResolutionTime() {
        return estimatedResolutionTime;
    }

    public InstantFilter estimatedResolutionTime() {
        if (estimatedResolutionTime == null) {
            estimatedResolutionTime = new InstantFilter();
        }
        return estimatedResolutionTime;
    }

    public void setEstimatedResolutionTime(InstantFilter estimatedResolutionTime) {
        this.estimatedResolutionTime = estimatedResolutionTime;
    }

    public InstantFilter getActualResolutionTime() {
        return actualResolutionTime;
    }

    public InstantFilter actualResolutionTime() {
        if (actualResolutionTime == null) {
            actualResolutionTime = new InstantFilter();
        }
        return actualResolutionTime;
    }

    public void setActualResolutionTime(InstantFilter actualResolutionTime) {
        this.actualResolutionTime = actualResolutionTime;
    }

    public IntegerFilter getCustomerSatisfactionRating() {
        return customerSatisfactionRating;
    }

    public IntegerFilter customerSatisfactionRating() {
        if (customerSatisfactionRating == null) {
            customerSatisfactionRating = new IntegerFilter();
        }
        return customerSatisfactionRating;
    }

    public void setCustomerSatisfactionRating(IntegerFilter customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public StringFilter getCustomerFeedback() {
        return customerFeedback;
    }

    public StringFilter customerFeedback() {
        if (customerFeedback == null) {
            customerFeedback = new StringFilter();
        }
        return customerFeedback;
    }

    public void setCustomerFeedback(StringFilter customerFeedback) {
        this.customerFeedback = customerFeedback;
    }

    public StringFilter getInternalNotes() {
        return internalNotes;
    }

    public StringFilter internalNotes() {
        if (internalNotes == null) {
            internalNotes = new StringFilter();
        }
        return internalNotes;
    }

    public void setInternalNotes(StringFilter internalNotes) {
        this.internalNotes = internalNotes;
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

    public IntegerFilter getEscalationLevel() {
        return escalationLevel;
    }

    public IntegerFilter escalationLevel() {
        if (escalationLevel == null) {
            escalationLevel = new IntegerFilter();
        }
        return escalationLevel;
    }

    public void setEscalationLevel(IntegerFilter escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public BooleanFilter getIsEscalated() {
        return isEscalated;
    }

    public BooleanFilter isEscalated() {
        if (isEscalated == null) {
            isEscalated = new BooleanFilter();
        }
        return isEscalated;
    }

    public void setIsEscalated(BooleanFilter isEscalated) {
        this.isEscalated = isEscalated;
    }

    public InstantFilter getLastActivity() {
        return lastActivity;
    }

    public InstantFilter lastActivity() {
        if (lastActivity == null) {
            lastActivity = new InstantFilter();
        }
        return lastActivity;
    }

    public void setLastActivity(InstantFilter lastActivity) {
        this.lastActivity = lastActivity;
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

    public InstantFilter getResolvedDate() {
        return resolvedDate;
    }

    public InstantFilter resolvedDate() {
        if (resolvedDate == null) {
            resolvedDate = new InstantFilter();
        }
        return resolvedDate;
    }

    public void setResolvedDate(InstantFilter resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public InstantFilter getClosedDate() {
        return closedDate;
    }

    public InstantFilter closedDate() {
        if (closedDate == null) {
            closedDate = new InstantFilter();
        }
        return closedDate;
    }

    public void setClosedDate(InstantFilter closedDate) {
        this.closedDate = closedDate;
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

    public LongFilter getGeoLocationId() {
        return geoLocationId;
    }

    public LongFilter geoLocationId() {
        if (geoLocationId == null) {
            geoLocationId = new LongFilter();
        }
        return geoLocationId;
    }

    public void setGeoLocationId(LongFilter geoLocationId) {
        this.geoLocationId = geoLocationId;
    }

    public LongFilter getMessagesId() {
        return messagesId;
    }

    public LongFilter messagesId() {
        if (messagesId == null) {
            messagesId = new LongFilter();
        }
        return messagesId;
    }

    public void setMessagesId(LongFilter messagesId) {
        this.messagesId = messagesId;
    }

    public LongFilter getEscalationsId() {
        return escalationsId;
    }

    public LongFilter escalationsId() {
        if (escalationsId == null) {
            escalationsId = new LongFilter();
        }
        return escalationsId;
    }

    public void setEscalationsId(LongFilter escalationsId) {
        this.escalationsId = escalationsId;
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

    public LongFilter getAssignedAgentId() {
        return assignedAgentId;
    }

    public LongFilter assignedAgentId() {
        if (assignedAgentId == null) {
            assignedAgentId = new LongFilter();
        }
        return assignedAgentId;
    }

    public void setAssignedAgentId(LongFilter assignedAgentId) {
        this.assignedAgentId = assignedAgentId;
    }

    public LongFilter getAssignedTeamId() {
        return assignedTeamId;
    }

    public LongFilter assignedTeamId() {
        if (assignedTeamId == null) {
            assignedTeamId = new LongFilter();
        }
        return assignedTeamId;
    }

    public void setAssignedTeamId(LongFilter assignedTeamId) {
        this.assignedTeamId = assignedTeamId;
    }

    public LongFilter getCustomerId() {
        return customerId;
    }

    public LongFilter customerId() {
        if (customerId == null) {
            customerId = new LongFilter();
        }
        return customerId;
    }

    public void setCustomerId(LongFilter customerId) {
        this.customerId = customerId;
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
        final SupportTicketCriteria that = (SupportTicketCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(ticketNumber, that.ticketNumber) &&
            Objects.equals(subject, that.subject) &&
            Objects.equals(description, that.description) &&
            Objects.equals(priority, that.priority) &&
            Objects.equals(status, that.status) &&
            Objects.equals(category, that.category) &&
            Objects.equals(subCategory, that.subCategory) &&
            Objects.equals(source, that.source) &&
            Objects.equals(estimatedResolutionTime, that.estimatedResolutionTime) &&
            Objects.equals(actualResolutionTime, that.actualResolutionTime) &&
            Objects.equals(customerSatisfactionRating, that.customerSatisfactionRating) &&
            Objects.equals(customerFeedback, that.customerFeedback) &&
            Objects.equals(internalNotes, that.internalNotes) &&
            Objects.equals(tags, that.tags) &&
            Objects.equals(attachments, that.attachments) &&
            Objects.equals(escalationLevel, that.escalationLevel) &&
            Objects.equals(isEscalated, that.isEscalated) &&
            Objects.equals(lastActivity, that.lastActivity) &&
            Objects.equals(createdDate, that.createdDate) &&
            Objects.equals(updatedDate, that.updatedDate) &&
            Objects.equals(resolvedDate, that.resolvedDate) &&
            Objects.equals(closedDate, that.closedDate) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(geoLocationId, that.geoLocationId) &&
            Objects.equals(messagesId, that.messagesId) &&
            Objects.equals(escalationsId, that.escalationsId) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(assignedAgentId, that.assignedAgentId) &&
            Objects.equals(assignedTeamId, that.assignedTeamId) &&
            Objects.equals(customerId, that.customerId) &&
            Objects.equals(productId, that.productId) &&
            Objects.equals(orderId, that.orderId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            ticketNumber,
            subject,
            description,
            priority,
            status,
            category,
            subCategory,
            source,
            estimatedResolutionTime,
            actualResolutionTime,
            customerSatisfactionRating,
            customerFeedback,
            internalNotes,
            tags,
            attachments,
            escalationLevel,
            isEscalated,
            lastActivity,
            createdDate,
            updatedDate,
            resolvedDate,
            closedDate,
            isActive,
            geoLocationId,
            messagesId,
            escalationsId,
            createdById,
            assignedAgentId,
            assignedTeamId,
            customerId,
            productId,
            orderId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportTicketCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (ticketNumber != null ? "ticketNumber=" + ticketNumber + ", " : "") +
            (subject != null ? "subject=" + subject + ", " : "") +
            (description != null ? "description=" + description + ", " : "") +
            (priority != null ? "priority=" + priority + ", " : "") +
            (status != null ? "status=" + status + ", " : "") +
            (category != null ? "category=" + category + ", " : "") +
            (subCategory != null ? "subCategory=" + subCategory + ", " : "") +
            (source != null ? "source=" + source + ", " : "") +
            (estimatedResolutionTime != null ? "estimatedResolutionTime=" + estimatedResolutionTime + ", " : "") +
            (actualResolutionTime != null ? "actualResolutionTime=" + actualResolutionTime + ", " : "") +
            (customerSatisfactionRating != null ? "customerSatisfactionRating=" + customerSatisfactionRating + ", " : "") +
            (customerFeedback != null ? "customerFeedback=" + customerFeedback + ", " : "") +
            (internalNotes != null ? "internalNotes=" + internalNotes + ", " : "") +
            (tags != null ? "tags=" + tags + ", " : "") +
            (attachments != null ? "attachments=" + attachments + ", " : "") +
            (escalationLevel != null ? "escalationLevel=" + escalationLevel + ", " : "") +
            (isEscalated != null ? "isEscalated=" + isEscalated + ", " : "") +
            (lastActivity != null ? "lastActivity=" + lastActivity + ", " : "") +
            (createdDate != null ? "createdDate=" + createdDate + ", " : "") +
            (updatedDate != null ? "updatedDate=" + updatedDate + ", " : "") +
            (resolvedDate != null ? "resolvedDate=" + resolvedDate + ", " : "") +
            (closedDate != null ? "closedDate=" + closedDate + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (geoLocationId != null ? "geoLocationId=" + geoLocationId + ", " : "") +
            (messagesId != null ? "messagesId=" + messagesId + ", " : "") +
            (escalationsId != null ? "escalationsId=" + escalationsId + ", " : "") +
            (createdById != null ? "createdById=" + createdById + ", " : "") +
            (assignedAgentId != null ? "assignedAgentId=" + assignedAgentId + ", " : "") +
            (assignedTeamId != null ? "assignedTeamId=" + assignedTeamId + ", " : "") +
            (customerId != null ? "customerId=" + customerId + ", " : "") +
            (productId != null ? "productId=" + productId + ", " : "") +
            (orderId != null ? "orderId=" + orderId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
