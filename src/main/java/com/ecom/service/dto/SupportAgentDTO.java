package com.ecom.service.dto;

import com.ecom.domain.enumeration.AgentStatus;
import com.ecom.domain.enumeration.ShiftType;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.SupportAgent} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportAgentDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String firstName;

    @NotNull
    @Size(max = 50)
    private String lastName;

    @NotNull
    @Size(max = 255)
    private String email;

    @Size(max = 20)
    private String phone;

    private String skills;

    private String languages;

    private String specializations;

    @Min(value = 1)
    @Max(value = 50)
    private Integer maxConcurrentTickets;

    @Min(value = 0)
    private Integer currentTicketCount;

    @NotNull
    private AgentStatus status;

    @NotNull
    private ShiftType shift;

    @Size(max = 50)
    private String timezone;

    private BigDecimal averageResolutionTime;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    private BigDecimal customerSatisfactionRating;

    @Min(value = 0)
    private Integer totalTicketsResolved;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private BigDecimal escalationRate;

    private LocalDate hireDate;

    private Instant lastLoginDate;

    @NotNull
    private Boolean isOnline;

    @NotNull
    private Boolean isActive;

    @NotNull
    private Instant createdDate;

    private Instant updatedDate;

    private String geoLocationIds;

    private UserDTO user;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private SupportTeamDTO team;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getLanguages() {
        return languages;
    }

    public void setLanguages(String languages) {
        this.languages = languages;
    }

    public String getSpecializations() {
        return specializations;
    }

    public void setSpecializations(String specializations) {
        this.specializations = specializations;
    }

    public Integer getMaxConcurrentTickets() {
        return maxConcurrentTickets;
    }

    public void setMaxConcurrentTickets(Integer maxConcurrentTickets) {
        this.maxConcurrentTickets = maxConcurrentTickets;
    }

    public Integer getCurrentTicketCount() {
        return currentTicketCount;
    }

    public void setCurrentTicketCount(Integer currentTicketCount) {
        this.currentTicketCount = currentTicketCount;
    }

    public AgentStatus getStatus() {
        return status;
    }

    public void setStatus(AgentStatus status) {
        this.status = status;
    }

    public ShiftType getShift() {
        return shift;
    }

    public void setShift(ShiftType shift) {
        this.shift = shift;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public BigDecimal getAverageResolutionTime() {
        return averageResolutionTime;
    }

    public void setAverageResolutionTime(BigDecimal averageResolutionTime) {
        this.averageResolutionTime = averageResolutionTime;
    }

    public BigDecimal getCustomerSatisfactionRating() {
        return customerSatisfactionRating;
    }

    public void setCustomerSatisfactionRating(BigDecimal customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public Integer getTotalTicketsResolved() {
        return totalTicketsResolved;
    }

    public void setTotalTicketsResolved(Integer totalTicketsResolved) {
        this.totalTicketsResolved = totalTicketsResolved;
    }

    public BigDecimal getEscalationRate() {
        return escalationRate;
    }

    public void setEscalationRate(BigDecimal escalationRate) {
        this.escalationRate = escalationRate;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Instant getLastLoginDate() {
        return lastLoginDate;
    }

    public void setLastLoginDate(Instant lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }

    public Boolean getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(Boolean isOnline) {
        this.isOnline = isOnline;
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

    public String getGeoLocationIds() {
        return geoLocationIds;
    }

    public void setGeoLocationIds(String geoLocationIds) {
        this.geoLocationIds = geoLocationIds;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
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

    public SupportTeamDTO getTeam() {
        return team;
    }

    public void setTeam(SupportTeamDTO team) {
        this.team = team;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportAgentDTO)) {
            return false;
        }

        SupportAgentDTO supportAgentDTO = (SupportAgentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, supportAgentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportAgentDTO{" +
            "id=" + getId() +
            ", firstName='" + getFirstName() + "'" +
            ", lastName='" + getLastName() + "'" +
            ", email='" + getEmail() + "'" +
            ", phone='" + getPhone() + "'" +
            ", skills='" + getSkills() + "'" +
            ", languages='" + getLanguages() + "'" +
            ", specializations='" + getSpecializations() + "'" +
            ", maxConcurrentTickets=" + getMaxConcurrentTickets() +
            ", currentTicketCount=" + getCurrentTicketCount() +
            ", status='" + getStatus() + "'" +
            ", shift='" + getShift() + "'" +
            ", timezone='" + getTimezone() + "'" +
            ", averageResolutionTime=" + getAverageResolutionTime() +
            ", customerSatisfactionRating=" + getCustomerSatisfactionRating() +
            ", totalTicketsResolved=" + getTotalTicketsResolved() +
            ", escalationRate=" + getEscalationRate() +
            ", hireDate='" + getHireDate() + "'" +
            ", lastLoginDate='" + getLastLoginDate() + "'" +
            ", isOnline='" + getIsOnline() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", updatedDate='" + getUpdatedDate() + "'" +
            ", geoLocationIds='" + getGeoLocationIds() + "'" +
            ", user=" + getUser() +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", team=" + getTeam() +
            "}";
    }
}
