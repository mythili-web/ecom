package com.ecom.domain;

import com.ecom.domain.enumeration.TeamType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A SupportTeam.
 */
@Entity
@Table(name = "support_team")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "supportteam")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportTeam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "team_name", length = 100, nullable = false)
    private String teamName;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "team_type", nullable = false)
    private TeamType teamType;

    @Min(value = 1)
    @Max(value = 100)
    @Column(name = "max_members")
    private Integer maxMembers;

    @Min(value = 0)
    @Column(name = "current_member_count")
    private Integer currentMemberCount;

    @Column(name = "manager_ids")
    private String managerIds;

    @Column(name = "skills")
    private String skills;

    @Column(name = "categories")
    private String categories;

    @Column(name = "operating_hours")
    private String operatingHours;

    @Column(name = "average_resolution_time", precision = 21, scale = 2)
    private BigDecimal averageResolutionTime;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    @Column(name = "customer_satisfaction_rating", precision = 21, scale = 2)
    private BigDecimal customerSatisfactionRating;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "updated_date")
    private Instant updatedDate;

    @Column(name = "geo_location_ids")
    private String geoLocationIds;

    @OneToMany(mappedBy = "assignedTeam")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "messages", "escalations", "createdBy", "assignedAgent", "assignedTeam", "customer", "product", "order" },
        allowSetters = true
    )
    private Set<SupportTicket> tickets = new HashSet<>();

    @OneToMany(mappedBy = "team")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "user", "assignedTickets", "agentMetrics", "chatSessions", "createdBy", "modifiedBy", "team", "team" },
        allowSetters = true
    )
    private Set<SupportAgent> agents = new HashSet<>();

    @OneToMany(mappedBy = "team")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "agent", "team" }, allowSetters = true)
    private Set<SupportMetrics> teamMetrics = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SupportTeam id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTeamName() {
        return this.teamName;
    }

    public SupportTeam teamName(String teamName) {
        this.setTeamName(teamName);
        return this;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getDescription() {
        return this.description;
    }

    public SupportTeam description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TeamType getTeamType() {
        return this.teamType;
    }

    public SupportTeam teamType(TeamType teamType) {
        this.setTeamType(teamType);
        return this;
    }

    public void setTeamType(TeamType teamType) {
        this.teamType = teamType;
    }

    public Integer getMaxMembers() {
        return this.maxMembers;
    }

    public SupportTeam maxMembers(Integer maxMembers) {
        this.setMaxMembers(maxMembers);
        return this;
    }

    public void setMaxMembers(Integer maxMembers) {
        this.maxMembers = maxMembers;
    }

    public Integer getCurrentMemberCount() {
        return this.currentMemberCount;
    }

    public SupportTeam currentMemberCount(Integer currentMemberCount) {
        this.setCurrentMemberCount(currentMemberCount);
        return this;
    }

    public void setCurrentMemberCount(Integer currentMemberCount) {
        this.currentMemberCount = currentMemberCount;
    }

    public String getManagerIds() {
        return this.managerIds;
    }

    public SupportTeam managerIds(String managerIds) {
        this.setManagerIds(managerIds);
        return this;
    }

    public void setManagerIds(String managerIds) {
        this.managerIds = managerIds;
    }

    public String getSkills() {
        return this.skills;
    }

    public SupportTeam skills(String skills) {
        this.setSkills(skills);
        return this;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getCategories() {
        return this.categories;
    }

    public SupportTeam categories(String categories) {
        this.setCategories(categories);
        return this;
    }

    public void setCategories(String categories) {
        this.categories = categories;
    }

    public String getOperatingHours() {
        return this.operatingHours;
    }

    public SupportTeam operatingHours(String operatingHours) {
        this.setOperatingHours(operatingHours);
        return this;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public BigDecimal getAverageResolutionTime() {
        return this.averageResolutionTime;
    }

    public SupportTeam averageResolutionTime(BigDecimal averageResolutionTime) {
        this.setAverageResolutionTime(averageResolutionTime);
        return this;
    }

    public void setAverageResolutionTime(BigDecimal averageResolutionTime) {
        this.averageResolutionTime = averageResolutionTime;
    }

    public BigDecimal getCustomerSatisfactionRating() {
        return this.customerSatisfactionRating;
    }

    public SupportTeam customerSatisfactionRating(BigDecimal customerSatisfactionRating) {
        this.setCustomerSatisfactionRating(customerSatisfactionRating);
        return this;
    }

    public void setCustomerSatisfactionRating(BigDecimal customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public SupportTeam isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public SupportTeam createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getUpdatedDate() {
        return this.updatedDate;
    }

    public SupportTeam updatedDate(Instant updatedDate) {
        this.setUpdatedDate(updatedDate);
        return this;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }

    public String getGeoLocationIds() {
        return this.geoLocationIds;
    }

    public SupportTeam geoLocationIds(String geoLocationIds) {
        this.setGeoLocationIds(geoLocationIds);
        return this;
    }

    public void setGeoLocationIds(String geoLocationIds) {
        this.geoLocationIds = geoLocationIds;
    }

    public Set<SupportTicket> getTickets() {
        return this.tickets;
    }

    public void setTickets(Set<SupportTicket> supportTickets) {
        if (this.tickets != null) {
            this.tickets.forEach(i -> i.setAssignedTeam(null));
        }
        if (supportTickets != null) {
            supportTickets.forEach(i -> i.setAssignedTeam(this));
        }
        this.tickets = supportTickets;
    }

    public SupportTeam tickets(Set<SupportTicket> supportTickets) {
        this.setTickets(supportTickets);
        return this;
    }

    public SupportTeam addTickets(SupportTicket supportTicket) {
        this.tickets.add(supportTicket);
        supportTicket.setAssignedTeam(this);
        return this;
    }

    public SupportTeam removeTickets(SupportTicket supportTicket) {
        this.tickets.remove(supportTicket);
        supportTicket.setAssignedTeam(null);
        return this;
    }

    public Set<SupportAgent> getAgents() {
        return this.agents;
    }

    public void setAgents(Set<SupportAgent> supportAgents) {
        if (this.agents != null) {
            this.agents.forEach(i -> i.setTeam(null));
        }
        if (supportAgents != null) {
            supportAgents.forEach(i -> i.setTeam(this));
        }
        this.agents = supportAgents;
    }

    public SupportTeam agents(Set<SupportAgent> supportAgents) {
        this.setAgents(supportAgents);
        return this;
    }

    public SupportTeam addAgents(SupportAgent supportAgent) {
        this.agents.add(supportAgent);
        supportAgent.setTeam(this);
        return this;
    }

    public SupportTeam removeAgents(SupportAgent supportAgent) {
        this.agents.remove(supportAgent);
        supportAgent.setTeam(null);
        return this;
    }

    public Set<SupportMetrics> getTeamMetrics() {
        return this.teamMetrics;
    }

    public void setTeamMetrics(Set<SupportMetrics> supportMetrics) {
        if (this.teamMetrics != null) {
            this.teamMetrics.forEach(i -> i.setTeam(null));
        }
        if (supportMetrics != null) {
            supportMetrics.forEach(i -> i.setTeam(this));
        }
        this.teamMetrics = supportMetrics;
    }

    public SupportTeam teamMetrics(Set<SupportMetrics> supportMetrics) {
        this.setTeamMetrics(supportMetrics);
        return this;
    }

    public SupportTeam addTeamMetrics(SupportMetrics supportMetrics) {
        this.teamMetrics.add(supportMetrics);
        supportMetrics.setTeam(this);
        return this;
    }

    public SupportTeam removeTeamMetrics(SupportMetrics supportMetrics) {
        this.teamMetrics.remove(supportMetrics);
        supportMetrics.setTeam(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public SupportTeam createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public SupportTeam modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportTeam)) {
            return false;
        }
        return id != null && id.equals(((SupportTeam) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportTeam{" +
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
            "}";
    }
}
