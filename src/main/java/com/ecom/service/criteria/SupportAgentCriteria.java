package com.ecom.service.criteria;

import com.ecom.domain.enumeration.AgentStatus;
import com.ecom.domain.enumeration.ShiftType;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.SupportAgent} entity. This class is used
 * in {@link com.ecom.web.rest.SupportAgentResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /support-agents?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportAgentCriteria implements Serializable, Criteria {

    /**
     * Class for filtering AgentStatus
     */
    public static class AgentStatusFilter extends Filter<AgentStatus> {

        public AgentStatusFilter() {}

        public AgentStatusFilter(AgentStatusFilter filter) {
            super(filter);
        }

        @Override
        public AgentStatusFilter copy() {
            return new AgentStatusFilter(this);
        }
    }

    /**
     * Class for filtering ShiftType
     */
    public static class ShiftTypeFilter extends Filter<ShiftType> {

        public ShiftTypeFilter() {}

        public ShiftTypeFilter(ShiftTypeFilter filter) {
            super(filter);
        }

        @Override
        public ShiftTypeFilter copy() {
            return new ShiftTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter firstName;

    private StringFilter lastName;

    private StringFilter email;

    private StringFilter phone;

    private StringFilter skills;

    private StringFilter languages;

    private StringFilter specializations;

    private IntegerFilter maxConcurrentTickets;

    private IntegerFilter currentTicketCount;

    private AgentStatusFilter status;

    private ShiftTypeFilter shift;

    private StringFilter timezone;

    private BigDecimalFilter averageResolutionTime;

    private BigDecimalFilter customerSatisfactionRating;

    private IntegerFilter totalTicketsResolved;

    private BigDecimalFilter escalationRate;

    private LocalDateFilter hireDate;

    private InstantFilter lastLoginDate;

    private BooleanFilter isOnline;

    private BooleanFilter isActive;

    private InstantFilter createdDate;

    private InstantFilter updatedDate;

    private StringFilter geoLocationIds;

    private LongFilter userId;

    private LongFilter assignedTicketsId;

    private LongFilter agentMetricsId;

    private LongFilter chatSessionsId;

    private LongFilter createdById;

    private LongFilter modifiedById;

    private LongFilter teamId;

    private Boolean distinct;

    public SupportAgentCriteria() {}

    public SupportAgentCriteria(SupportAgentCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.firstName = other.firstName == null ? null : other.firstName.copy();
        this.lastName = other.lastName == null ? null : other.lastName.copy();
        this.email = other.email == null ? null : other.email.copy();
        this.phone = other.phone == null ? null : other.phone.copy();
        this.skills = other.skills == null ? null : other.skills.copy();
        this.languages = other.languages == null ? null : other.languages.copy();
        this.specializations = other.specializations == null ? null : other.specializations.copy();
        this.maxConcurrentTickets = other.maxConcurrentTickets == null ? null : other.maxConcurrentTickets.copy();
        this.currentTicketCount = other.currentTicketCount == null ? null : other.currentTicketCount.copy();
        this.status = other.status == null ? null : other.status.copy();
        this.shift = other.shift == null ? null : other.shift.copy();
        this.timezone = other.timezone == null ? null : other.timezone.copy();
        this.averageResolutionTime = other.averageResolutionTime == null ? null : other.averageResolutionTime.copy();
        this.customerSatisfactionRating = other.customerSatisfactionRating == null ? null : other.customerSatisfactionRating.copy();
        this.totalTicketsResolved = other.totalTicketsResolved == null ? null : other.totalTicketsResolved.copy();
        this.escalationRate = other.escalationRate == null ? null : other.escalationRate.copy();
        this.hireDate = other.hireDate == null ? null : other.hireDate.copy();
        this.lastLoginDate = other.lastLoginDate == null ? null : other.lastLoginDate.copy();
        this.isOnline = other.isOnline == null ? null : other.isOnline.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.createdDate = other.createdDate == null ? null : other.createdDate.copy();
        this.updatedDate = other.updatedDate == null ? null : other.updatedDate.copy();
        this.geoLocationIds = other.geoLocationIds == null ? null : other.geoLocationIds.copy();
        this.userId = other.userId == null ? null : other.userId.copy();
        this.assignedTicketsId = other.assignedTicketsId == null ? null : other.assignedTicketsId.copy();
        this.agentMetricsId = other.agentMetricsId == null ? null : other.agentMetricsId.copy();
        this.chatSessionsId = other.chatSessionsId == null ? null : other.chatSessionsId.copy();
        this.createdById = other.createdById == null ? null : other.createdById.copy();
        this.modifiedById = other.modifiedById == null ? null : other.modifiedById.copy();
        this.teamId = other.teamId == null ? null : other.teamId.copy();
        this.teamId = other.teamId == null ? null : other.teamId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public SupportAgentCriteria copy() {
        return new SupportAgentCriteria(this);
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

    public StringFilter getFirstName() {
        return firstName;
    }

    public StringFilter firstName() {
        if (firstName == null) {
            firstName = new StringFilter();
        }
        return firstName;
    }

    public void setFirstName(StringFilter firstName) {
        this.firstName = firstName;
    }

    public StringFilter getLastName() {
        return lastName;
    }

    public StringFilter lastName() {
        if (lastName == null) {
            lastName = new StringFilter();
        }
        return lastName;
    }

    public void setLastName(StringFilter lastName) {
        this.lastName = lastName;
    }

    public StringFilter getEmail() {
        return email;
    }

    public StringFilter email() {
        if (email == null) {
            email = new StringFilter();
        }
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
    }

    public StringFilter getPhone() {
        return phone;
    }

    public StringFilter phone() {
        if (phone == null) {
            phone = new StringFilter();
        }
        return phone;
    }

    public void setPhone(StringFilter phone) {
        this.phone = phone;
    }

    public StringFilter getSkills() {
        return skills;
    }

    public StringFilter skills() {
        if (skills == null) {
            skills = new StringFilter();
        }
        return skills;
    }

    public void setSkills(StringFilter skills) {
        this.skills = skills;
    }

    public StringFilter getLanguages() {
        return languages;
    }

    public StringFilter languages() {
        if (languages == null) {
            languages = new StringFilter();
        }
        return languages;
    }

    public void setLanguages(StringFilter languages) {
        this.languages = languages;
    }

    public StringFilter getSpecializations() {
        return specializations;
    }

    public StringFilter specializations() {
        if (specializations == null) {
            specializations = new StringFilter();
        }
        return specializations;
    }

    public void setSpecializations(StringFilter specializations) {
        this.specializations = specializations;
    }

    public IntegerFilter getMaxConcurrentTickets() {
        return maxConcurrentTickets;
    }

    public IntegerFilter maxConcurrentTickets() {
        if (maxConcurrentTickets == null) {
            maxConcurrentTickets = new IntegerFilter();
        }
        return maxConcurrentTickets;
    }

    public void setMaxConcurrentTickets(IntegerFilter maxConcurrentTickets) {
        this.maxConcurrentTickets = maxConcurrentTickets;
    }

    public IntegerFilter getCurrentTicketCount() {
        return currentTicketCount;
    }

    public IntegerFilter currentTicketCount() {
        if (currentTicketCount == null) {
            currentTicketCount = new IntegerFilter();
        }
        return currentTicketCount;
    }

    public void setCurrentTicketCount(IntegerFilter currentTicketCount) {
        this.currentTicketCount = currentTicketCount;
    }

    public AgentStatusFilter getStatus() {
        return status;
    }

    public AgentStatusFilter status() {
        if (status == null) {
            status = new AgentStatusFilter();
        }
        return status;
    }

    public void setStatus(AgentStatusFilter status) {
        this.status = status;
    }

    public ShiftTypeFilter getShift() {
        return shift;
    }

    public ShiftTypeFilter shift() {
        if (shift == null) {
            shift = new ShiftTypeFilter();
        }
        return shift;
    }

    public void setShift(ShiftTypeFilter shift) {
        this.shift = shift;
    }

    public StringFilter getTimezone() {
        return timezone;
    }

    public StringFilter timezone() {
        if (timezone == null) {
            timezone = new StringFilter();
        }
        return timezone;
    }

    public void setTimezone(StringFilter timezone) {
        this.timezone = timezone;
    }

    public BigDecimalFilter getAverageResolutionTime() {
        return averageResolutionTime;
    }

    public BigDecimalFilter averageResolutionTime() {
        if (averageResolutionTime == null) {
            averageResolutionTime = new BigDecimalFilter();
        }
        return averageResolutionTime;
    }

    public void setAverageResolutionTime(BigDecimalFilter averageResolutionTime) {
        this.averageResolutionTime = averageResolutionTime;
    }

    public BigDecimalFilter getCustomerSatisfactionRating() {
        return customerSatisfactionRating;
    }

    public BigDecimalFilter customerSatisfactionRating() {
        if (customerSatisfactionRating == null) {
            customerSatisfactionRating = new BigDecimalFilter();
        }
        return customerSatisfactionRating;
    }

    public void setCustomerSatisfactionRating(BigDecimalFilter customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public IntegerFilter getTotalTicketsResolved() {
        return totalTicketsResolved;
    }

    public IntegerFilter totalTicketsResolved() {
        if (totalTicketsResolved == null) {
            totalTicketsResolved = new IntegerFilter();
        }
        return totalTicketsResolved;
    }

    public void setTotalTicketsResolved(IntegerFilter totalTicketsResolved) {
        this.totalTicketsResolved = totalTicketsResolved;
    }

    public BigDecimalFilter getEscalationRate() {
        return escalationRate;
    }

    public BigDecimalFilter escalationRate() {
        if (escalationRate == null) {
            escalationRate = new BigDecimalFilter();
        }
        return escalationRate;
    }

    public void setEscalationRate(BigDecimalFilter escalationRate) {
        this.escalationRate = escalationRate;
    }

    public LocalDateFilter getHireDate() {
        return hireDate;
    }

    public LocalDateFilter hireDate() {
        if (hireDate == null) {
            hireDate = new LocalDateFilter();
        }
        return hireDate;
    }

    public void setHireDate(LocalDateFilter hireDate) {
        this.hireDate = hireDate;
    }

    public InstantFilter getLastLoginDate() {
        return lastLoginDate;
    }

    public InstantFilter lastLoginDate() {
        if (lastLoginDate == null) {
            lastLoginDate = new InstantFilter();
        }
        return lastLoginDate;
    }

    public void setLastLoginDate(InstantFilter lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }

    public BooleanFilter getIsOnline() {
        return isOnline;
    }

    public BooleanFilter isOnline() {
        if (isOnline == null) {
            isOnline = new BooleanFilter();
        }
        return isOnline;
    }

    public void setIsOnline(BooleanFilter isOnline) {
        this.isOnline = isOnline;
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

    public StringFilter getGeoLocationIds() {
        return geoLocationIds;
    }

    public StringFilter geoLocationIds() {
        if (geoLocationIds == null) {
            geoLocationIds = new StringFilter();
        }
        return geoLocationIds;
    }

    public void setGeoLocationIds(StringFilter geoLocationIds) {
        this.geoLocationIds = geoLocationIds;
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

    public LongFilter getAssignedTicketsId() {
        return assignedTicketsId;
    }

    public LongFilter assignedTicketsId() {
        if (assignedTicketsId == null) {
            assignedTicketsId = new LongFilter();
        }
        return assignedTicketsId;
    }

    public void setAssignedTicketsId(LongFilter assignedTicketsId) {
        this.assignedTicketsId = assignedTicketsId;
    }

    public LongFilter getAgentMetricsId() {
        return agentMetricsId;
    }

    public LongFilter agentMetricsId() {
        if (agentMetricsId == null) {
            agentMetricsId = new LongFilter();
        }
        return agentMetricsId;
    }

    public void setAgentMetricsId(LongFilter agentMetricsId) {
        this.agentMetricsId = agentMetricsId;
    }

    public LongFilter getChatSessionsId() {
        return chatSessionsId;
    }

    public LongFilter chatSessionsId() {
        if (chatSessionsId == null) {
            chatSessionsId = new LongFilter();
        }
        return chatSessionsId;
    }

    public void setChatSessionsId(LongFilter chatSessionsId) {
        this.chatSessionsId = chatSessionsId;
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

    public LongFilter getModifiedById() {
        return modifiedById;
    }

    public LongFilter modifiedById() {
        if (modifiedById == null) {
            modifiedById = new LongFilter();
        }
        return modifiedById;
    }

    public void setModifiedById(LongFilter modifiedById) {
        this.modifiedById = modifiedById;
    }

    public LongFilter getTeamId() {
        return teamId;
    }

    public LongFilter teamId() {
        if (teamId == null) {
            teamId = new LongFilter();
        }
        return teamId;
    }

    public void setTeamId(LongFilter teamId) {
        this.teamId = teamId;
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
        final SupportAgentCriteria that = (SupportAgentCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(firstName, that.firstName) &&
            Objects.equals(lastName, that.lastName) &&
            Objects.equals(email, that.email) &&
            Objects.equals(phone, that.phone) &&
            Objects.equals(skills, that.skills) &&
            Objects.equals(languages, that.languages) &&
            Objects.equals(specializations, that.specializations) &&
            Objects.equals(maxConcurrentTickets, that.maxConcurrentTickets) &&
            Objects.equals(currentTicketCount, that.currentTicketCount) &&
            Objects.equals(status, that.status) &&
            Objects.equals(shift, that.shift) &&
            Objects.equals(timezone, that.timezone) &&
            Objects.equals(averageResolutionTime, that.averageResolutionTime) &&
            Objects.equals(customerSatisfactionRating, that.customerSatisfactionRating) &&
            Objects.equals(totalTicketsResolved, that.totalTicketsResolved) &&
            Objects.equals(escalationRate, that.escalationRate) &&
            Objects.equals(hireDate, that.hireDate) &&
            Objects.equals(lastLoginDate, that.lastLoginDate) &&
            Objects.equals(isOnline, that.isOnline) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(createdDate, that.createdDate) &&
            Objects.equals(updatedDate, that.updatedDate) &&
            Objects.equals(geoLocationIds, that.geoLocationIds) &&
            Objects.equals(userId, that.userId) &&
            Objects.equals(assignedTicketsId, that.assignedTicketsId) &&
            Objects.equals(agentMetricsId, that.agentMetricsId) &&
            Objects.equals(chatSessionsId, that.chatSessionsId) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(modifiedById, that.modifiedById) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            firstName,
            lastName,
            email,
            phone,
            skills,
            languages,
            specializations,
            maxConcurrentTickets,
            currentTicketCount,
            status,
            shift,
            timezone,
            averageResolutionTime,
            customerSatisfactionRating,
            totalTicketsResolved,
            escalationRate,
            hireDate,
            lastLoginDate,
            isOnline,
            isActive,
            createdDate,
            updatedDate,
            geoLocationIds,
            userId,
            assignedTicketsId,
            agentMetricsId,
            chatSessionsId,
            createdById,
            modifiedById,
            teamId,
            teamId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportAgentCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (firstName != null ? "firstName=" + firstName + ", " : "") +
            (lastName != null ? "lastName=" + lastName + ", " : "") +
            (email != null ? "email=" + email + ", " : "") +
            (phone != null ? "phone=" + phone + ", " : "") +
            (skills != null ? "skills=" + skills + ", " : "") +
            (languages != null ? "languages=" + languages + ", " : "") +
            (specializations != null ? "specializations=" + specializations + ", " : "") +
            (maxConcurrentTickets != null ? "maxConcurrentTickets=" + maxConcurrentTickets + ", " : "") +
            (currentTicketCount != null ? "currentTicketCount=" + currentTicketCount + ", " : "") +
            (status != null ? "status=" + status + ", " : "") +
            (shift != null ? "shift=" + shift + ", " : "") +
            (timezone != null ? "timezone=" + timezone + ", " : "") +
            (averageResolutionTime != null ? "averageResolutionTime=" + averageResolutionTime + ", " : "") +
            (customerSatisfactionRating != null ? "customerSatisfactionRating=" + customerSatisfactionRating + ", " : "") +
            (totalTicketsResolved != null ? "totalTicketsResolved=" + totalTicketsResolved + ", " : "") +
            (escalationRate != null ? "escalationRate=" + escalationRate + ", " : "") +
            (hireDate != null ? "hireDate=" + hireDate + ", " : "") +
            (lastLoginDate != null ? "lastLoginDate=" + lastLoginDate + ", " : "") +
            (isOnline != null ? "isOnline=" + isOnline + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (createdDate != null ? "createdDate=" + createdDate + ", " : "") +
            (updatedDate != null ? "updatedDate=" + updatedDate + ", " : "") +
            (geoLocationIds != null ? "geoLocationIds=" + geoLocationIds + ", " : "") +
            (userId != null ? "userId=" + userId + ", " : "") +
            (assignedTicketsId != null ? "assignedTicketsId=" + assignedTicketsId + ", " : "") +
            (agentMetricsId != null ? "agentMetricsId=" + agentMetricsId + ", " : "") +
            (chatSessionsId != null ? "chatSessionsId=" + chatSessionsId + ", " : "") +
            (createdById != null ? "createdById=" + createdById + ", " : "") +
            (modifiedById != null ? "modifiedById=" + modifiedById + ", " : "") +
            (teamId != null ? "teamId=" + teamId + ", " : "") +
            (teamId != null ? "teamId=" + teamId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
