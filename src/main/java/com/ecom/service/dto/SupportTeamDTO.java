package com.ecom.service.dto;

import com.ecom.domain.enumeration.TeamType;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.SupportTeam} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportTeamDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String teamName;

    @Size(max = 500)
    private String description;

    @NotNull
    private TeamType teamType;

    @Min(value = 1)
    @Max(value = 100)
    private Integer maxMembers;

    @Min(value = 0)
    private Integer currentMemberCount;

    private String managerIds;

    private String skills;

    private String categories;

    private String operatingHours;

    private BigDecimal averageResolutionTime;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    private BigDecimal customerSatisfactionRating;

    @NotNull
    private Boolean isActive;

    @NotNull
    private Instant createdDate;

    private Instant updatedDate;

    private String geoLocationIds;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TeamType getTeamType() {
        return teamType;
    }

    public void setTeamType(TeamType teamType) {
        this.teamType = teamType;
    }

    public Integer getMaxMembers() {
        return maxMembers;
    }

    public void setMaxMembers(Integer maxMembers) {
        this.maxMembers = maxMembers;
    }

    public Integer getCurrentMemberCount() {
        return currentMemberCount;
    }

    public void setCurrentMemberCount(Integer currentMemberCount) {
        this.currentMemberCount = currentMemberCount;
    }

    public String getManagerIds() {
        return managerIds;
    }

    public void setManagerIds(String managerIds) {
        this.managerIds = managerIds;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getCategories() {
        return categories;
    }

    public void setCategories(String categories) {
        this.categories = categories;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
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
        if (!(o instanceof SupportTeamDTO)) {
            return false;
        }

        SupportTeamDTO supportTeamDTO = (SupportTeamDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, supportTeamDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportTeamDTO{" +
            "id=" + getId() +
            ", teamName='" + getTeamName() + "'" +
            ", description='" + getDescription() + "'" +
            ", teamType='" + getTeamType() + "'" +
            ", maxMembers=" + getMaxMembers() +
            ", currentMemberCount=" + getCurrentMemberCount() +
            ", managerIds='" + getManagerIds() + "'" +
            ", skills='" + getSkills() + "'" +
            ", categories='" + getCategories() + "'" +
            ", operatingHours='" + getOperatingHours() + "'" +
            ", averageResolutionTime=" + getAverageResolutionTime() +
            ", customerSatisfactionRating=" + getCustomerSatisfactionRating() +
            ", isActive='" + getIsActive() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", updatedDate='" + getUpdatedDate() + "'" +
            ", geoLocationIds='" + getGeoLocationIds() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            "}";
    }
}
