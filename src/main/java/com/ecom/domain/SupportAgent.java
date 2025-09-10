package com.ecom.domain;

import com.ecom.domain.enumeration.AgentStatus;
import com.ecom.domain.enumeration.ShiftType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A SupportAgent.
 */
@Entity
@Table(name = "support_agent")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "supportagent")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportAgent implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "first_name", length = 50, nullable = false)
    private String firstName;

    @NotNull
    @Size(max = 50)
    @Column(name = "last_name", length = 50, nullable = false)
    private String lastName;

    @NotNull
    @Size(max = 255)
    @Column(name = "email", length = 255, nullable = false, unique = true)
    private String email;

    @Size(max = 20)
    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "skills")
    private String skills;

    @Column(name = "languages")
    private String languages;

    @Column(name = "specializations")
    private String specializations;

    @Min(value = 1)
    @Max(value = 50)
    @Column(name = "max_concurrent_tickets")
    private Integer maxConcurrentTickets;

    @Min(value = 0)
    @Column(name = "current_ticket_count")
    private Integer currentTicketCount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AgentStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "shift", nullable = false)
    private ShiftType shift;

    @Size(max = 50)
    @Column(name = "timezone", length = 50)
    private String timezone;

    @Column(name = "average_resolution_time", precision = 21, scale = 2)
    private BigDecimal averageResolutionTime;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    @Column(name = "customer_satisfaction_rating", precision = 21, scale = 2)
    private BigDecimal customerSatisfactionRating;

    @Min(value = 0)
    @Column(name = "total_tickets_resolved")
    private Integer totalTicketsResolved;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "escalation_rate", precision = 21, scale = 2)
    private BigDecimal escalationRate;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(name = "last_login_date")
    private Instant lastLoginDate;

    @NotNull
    @Column(name = "is_online", nullable = false)
    private Boolean isOnline;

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

    @OneToOne
    @JoinColumn(unique = true)
    private User user;

    @OneToMany(mappedBy = "assignedAgent")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "messages", "escalations", "createdBy", "assignedAgent", "assignedTeam", "customer", "product", "order" },
        allowSetters = true
    )
    private Set<SupportTicket> assignedTickets = new HashSet<>();

    @OneToMany(mappedBy = "agent")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "agent", "team" }, allowSetters = true)
    private Set<SupportMetrics> agentMetrics = new HashSet<>();

    @OneToMany(mappedBy = "agent")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "messages", "createdBy", "modifiedBy", "customer", "agent" }, allowSetters = true)
    private Set<ChatSession> chatSessions = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(value = { "tickets", "agents", "teamMetrics", "createdBy", "modifiedBy" }, allowSetters = true)
    private SupportTeam team;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SupportAgent id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return this.firstName;
    }

    public SupportAgent firstName(String firstName) {
        this.setFirstName(firstName);
        return this;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return this.lastName;
    }

    public SupportAgent lastName(String lastName) {
        this.setLastName(lastName);
        return this;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return this.email;
    }

    public SupportAgent email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return this.phone;
    }

    public SupportAgent phone(String phone) {
        this.setPhone(phone);
        return this;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSkills() {
        return this.skills;
    }

    public SupportAgent skills(String skills) {
        this.setSkills(skills);
        return this;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getLanguages() {
        return this.languages;
    }

    public SupportAgent languages(String languages) {
        this.setLanguages(languages);
        return this;
    }

    public void setLanguages(String languages) {
        this.languages = languages;
    }

    public String getSpecializations() {
        return this.specializations;
    }

    public SupportAgent specializations(String specializations) {
        this.setSpecializations(specializations);
        return this;
    }

    public void setSpecializations(String specializations) {
        this.specializations = specializations;
    }

    public Integer getMaxConcurrentTickets() {
        return this.maxConcurrentTickets;
    }

    public SupportAgent maxConcurrentTickets(Integer maxConcurrentTickets) {
        this.setMaxConcurrentTickets(maxConcurrentTickets);
        return this;
    }

    public void setMaxConcurrentTickets(Integer maxConcurrentTickets) {
        this.maxConcurrentTickets = maxConcurrentTickets;
    }

    public Integer getCurrentTicketCount() {
        return this.currentTicketCount;
    }

    public SupportAgent currentTicketCount(Integer currentTicketCount) {
        this.setCurrentTicketCount(currentTicketCount);
        return this;
    }

    public void setCurrentTicketCount(Integer currentTicketCount) {
        this.currentTicketCount = currentTicketCount;
    }

    public AgentStatus getStatus() {
        return this.status;
    }

    public SupportAgent status(AgentStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(AgentStatus status) {
        this.status = status;
    }

    public ShiftType getShift() {
        return this.shift;
    }

    public SupportAgent shift(ShiftType shift) {
        this.setShift(shift);
        return this;
    }

    public void setShift(ShiftType shift) {
        this.shift = shift;
    }

    public String getTimezone() {
        return this.timezone;
    }

    public SupportAgent timezone(String timezone) {
        this.setTimezone(timezone);
        return this;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public BigDecimal getAverageResolutionTime() {
        return this.averageResolutionTime;
    }

    public SupportAgent averageResolutionTime(BigDecimal averageResolutionTime) {
        this.setAverageResolutionTime(averageResolutionTime);
        return this;
    }

    public void setAverageResolutionTime(BigDecimal averageResolutionTime) {
        this.averageResolutionTime = averageResolutionTime;
    }

    public BigDecimal getCustomerSatisfactionRating() {
        return this.customerSatisfactionRating;
    }

    public SupportAgent customerSatisfactionRating(BigDecimal customerSatisfactionRating) {
        this.setCustomerSatisfactionRating(customerSatisfactionRating);
        return this;
    }

    public void setCustomerSatisfactionRating(BigDecimal customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public Integer getTotalTicketsResolved() {
        return this.totalTicketsResolved;
    }

    public SupportAgent totalTicketsResolved(Integer totalTicketsResolved) {
        this.setTotalTicketsResolved(totalTicketsResolved);
        return this;
    }

    public void setTotalTicketsResolved(Integer totalTicketsResolved) {
        this.totalTicketsResolved = totalTicketsResolved;
    }

    public BigDecimal getEscalationRate() {
        return this.escalationRate;
    }

    public SupportAgent escalationRate(BigDecimal escalationRate) {
        this.setEscalationRate(escalationRate);
        return this;
    }

    public void setEscalationRate(BigDecimal escalationRate) {
        this.escalationRate = escalationRate;
    }

    public LocalDate getHireDate() {
        return this.hireDate;
    }

    public SupportAgent hireDate(LocalDate hireDate) {
        this.setHireDate(hireDate);
        return this;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Instant getLastLoginDate() {
        return this.lastLoginDate;
    }

    public SupportAgent lastLoginDate(Instant lastLoginDate) {
        this.setLastLoginDate(lastLoginDate);
        return this;
    }

    public void setLastLoginDate(Instant lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }

    public Boolean getIsOnline() {
        return this.isOnline;
    }

    public SupportAgent isOnline(Boolean isOnline) {
        this.setIsOnline(isOnline);
        return this;
    }

    public void setIsOnline(Boolean isOnline) {
        this.isOnline = isOnline;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public SupportAgent isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public SupportAgent createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getUpdatedDate() {
        return this.updatedDate;
    }

    public SupportAgent updatedDate(Instant updatedDate) {
        this.setUpdatedDate(updatedDate);
        return this;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }

    public String getGeoLocationIds() {
        return this.geoLocationIds;
    }

    public SupportAgent geoLocationIds(String geoLocationIds) {
        this.setGeoLocationIds(geoLocationIds);
        return this;
    }

    public void setGeoLocationIds(String geoLocationIds) {
        this.geoLocationIds = geoLocationIds;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public SupportAgent user(User user) {
        this.setUser(user);
        return this;
    }

    public Set<SupportTicket> getAssignedTickets() {
        return this.assignedTickets;
    }

    public void setAssignedTickets(Set<SupportTicket> supportTickets) {
        if (this.assignedTickets != null) {
            this.assignedTickets.forEach(i -> i.setAssignedAgent(null));
        }
        if (supportTickets != null) {
            supportTickets.forEach(i -> i.setAssignedAgent(this));
        }
        this.assignedTickets = supportTickets;
    }

    public SupportAgent assignedTickets(Set<SupportTicket> supportTickets) {
        this.setAssignedTickets(supportTickets);
        return this;
    }

    public SupportAgent addAssignedTickets(SupportTicket supportTicket) {
        this.assignedTickets.add(supportTicket);
        supportTicket.setAssignedAgent(this);
        return this;
    }

    public SupportAgent removeAssignedTickets(SupportTicket supportTicket) {
        this.assignedTickets.remove(supportTicket);
        supportTicket.setAssignedAgent(null);
        return this;
    }

    public Set<SupportMetrics> getAgentMetrics() {
        return this.agentMetrics;
    }

    public void setAgentMetrics(Set<SupportMetrics> supportMetrics) {
        if (this.agentMetrics != null) {
            this.agentMetrics.forEach(i -> i.setAgent(null));
        }
        if (supportMetrics != null) {
            supportMetrics.forEach(i -> i.setAgent(this));
        }
        this.agentMetrics = supportMetrics;
    }

    public SupportAgent agentMetrics(Set<SupportMetrics> supportMetrics) {
        this.setAgentMetrics(supportMetrics);
        return this;
    }

    public SupportAgent addAgentMetrics(SupportMetrics supportMetrics) {
        this.agentMetrics.add(supportMetrics);
        supportMetrics.setAgent(this);
        return this;
    }

    public SupportAgent removeAgentMetrics(SupportMetrics supportMetrics) {
        this.agentMetrics.remove(supportMetrics);
        supportMetrics.setAgent(null);
        return this;
    }

    public Set<ChatSession> getChatSessions() {
        return this.chatSessions;
    }

    public void setChatSessions(Set<ChatSession> chatSessions) {
        if (this.chatSessions != null) {
            this.chatSessions.forEach(i -> i.setAgent(null));
        }
        if (chatSessions != null) {
            chatSessions.forEach(i -> i.setAgent(this));
        }
        this.chatSessions = chatSessions;
    }

    public SupportAgent chatSessions(Set<ChatSession> chatSessions) {
        this.setChatSessions(chatSessions);
        return this;
    }

    public SupportAgent addChatSessions(ChatSession chatSession) {
        this.chatSessions.add(chatSession);
        chatSession.setAgent(this);
        return this;
    }

    public SupportAgent removeChatSessions(ChatSession chatSession) {
        this.chatSessions.remove(chatSession);
        chatSession.setAgent(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public SupportAgent createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public SupportAgent modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public SupportTeam getTeam() {
        return this.team;
    }

    public void setTeam(SupportTeam supportTeam) {
        this.team = supportTeam;
    }

    public SupportAgent team(SupportTeam supportTeam) {
        this.setTeam(supportTeam);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportAgent)) {
            return false;
        }
        return id != null && id.equals(((SupportAgent) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportAgent{" +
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
            "}";
    }
}
