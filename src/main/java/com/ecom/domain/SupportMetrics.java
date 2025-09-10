package com.ecom.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A SupportMetrics.
 */
@Entity
@Table(name = "support_metrics")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "supportmetrics")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportMetrics implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "metric_date", nullable = false)
    private LocalDate metricDate;

    @Min(value = 0)
    @Column(name = "total_tickets")
    private Integer totalTickets;

    @Min(value = 0)
    @Column(name = "resolved_tickets")
    private Integer resolvedTickets;

    @Min(value = 0)
    @Column(name = "pending_tickets")
    private Integer pendingTickets;

    @Min(value = 0)
    @Column(name = "escalated_tickets")
    private Integer escalatedTickets;

    @Column(name = "average_resolution_time", precision = 21, scale = 2)
    private BigDecimal averageResolutionTime;

    @Column(name = "average_response_time", precision = 21, scale = 2)
    private BigDecimal averageResponseTime;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "first_contact_resolution_rate", precision = 21, scale = 2)
    private BigDecimal firstContactResolutionRate;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    @Column(name = "customer_satisfaction_score", precision = 21, scale = 2)
    private BigDecimal customerSatisfactionScore;

    @Min(value = 0)
    @Column(name = "chat_sessions")
    private Integer chatSessions;

    @Column(name = "average_chat_duration", precision = 21, scale = 2)
    private BigDecimal averageChatDuration;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "chat_abandonment_rate", precision = 21, scale = 2)
    private BigDecimal chatAbandonmentRate;

    @Min(value = 0)
    @Column(name = "kb_article_views")
    private Integer kbArticleViews;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    @Column(name = "kb_article_rating", precision = 21, scale = 2)
    private BigDecimal kbArticleRating;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "user", "assignedTickets", "agentMetrics", "chatSessions", "createdBy", "modifiedBy", "team", "team" },
        allowSetters = true
    )
    private SupportAgent agent;

    @ManyToOne
    @JsonIgnoreProperties(value = { "tickets", "agents", "teamMetrics", "createdBy", "modifiedBy" }, allowSetters = true)
    private SupportTeam team;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SupportMetrics id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getMetricDate() {
        return this.metricDate;
    }

    public SupportMetrics metricDate(LocalDate metricDate) {
        this.setMetricDate(metricDate);
        return this;
    }

    public void setMetricDate(LocalDate metricDate) {
        this.metricDate = metricDate;
    }

    public Integer getTotalTickets() {
        return this.totalTickets;
    }

    public SupportMetrics totalTickets(Integer totalTickets) {
        this.setTotalTickets(totalTickets);
        return this;
    }

    public void setTotalTickets(Integer totalTickets) {
        this.totalTickets = totalTickets;
    }

    public Integer getResolvedTickets() {
        return this.resolvedTickets;
    }

    public SupportMetrics resolvedTickets(Integer resolvedTickets) {
        this.setResolvedTickets(resolvedTickets);
        return this;
    }

    public void setResolvedTickets(Integer resolvedTickets) {
        this.resolvedTickets = resolvedTickets;
    }

    public Integer getPendingTickets() {
        return this.pendingTickets;
    }

    public SupportMetrics pendingTickets(Integer pendingTickets) {
        this.setPendingTickets(pendingTickets);
        return this;
    }

    public void setPendingTickets(Integer pendingTickets) {
        this.pendingTickets = pendingTickets;
    }

    public Integer getEscalatedTickets() {
        return this.escalatedTickets;
    }

    public SupportMetrics escalatedTickets(Integer escalatedTickets) {
        this.setEscalatedTickets(escalatedTickets);
        return this;
    }

    public void setEscalatedTickets(Integer escalatedTickets) {
        this.escalatedTickets = escalatedTickets;
    }

    public BigDecimal getAverageResolutionTime() {
        return this.averageResolutionTime;
    }

    public SupportMetrics averageResolutionTime(BigDecimal averageResolutionTime) {
        this.setAverageResolutionTime(averageResolutionTime);
        return this;
    }

    public void setAverageResolutionTime(BigDecimal averageResolutionTime) {
        this.averageResolutionTime = averageResolutionTime;
    }

    public BigDecimal getAverageResponseTime() {
        return this.averageResponseTime;
    }

    public SupportMetrics averageResponseTime(BigDecimal averageResponseTime) {
        this.setAverageResponseTime(averageResponseTime);
        return this;
    }

    public void setAverageResponseTime(BigDecimal averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public BigDecimal getFirstContactResolutionRate() {
        return this.firstContactResolutionRate;
    }

    public SupportMetrics firstContactResolutionRate(BigDecimal firstContactResolutionRate) {
        this.setFirstContactResolutionRate(firstContactResolutionRate);
        return this;
    }

    public void setFirstContactResolutionRate(BigDecimal firstContactResolutionRate) {
        this.firstContactResolutionRate = firstContactResolutionRate;
    }

    public BigDecimal getCustomerSatisfactionScore() {
        return this.customerSatisfactionScore;
    }

    public SupportMetrics customerSatisfactionScore(BigDecimal customerSatisfactionScore) {
        this.setCustomerSatisfactionScore(customerSatisfactionScore);
        return this;
    }

    public void setCustomerSatisfactionScore(BigDecimal customerSatisfactionScore) {
        this.customerSatisfactionScore = customerSatisfactionScore;
    }

    public Integer getChatSessions() {
        return this.chatSessions;
    }

    public SupportMetrics chatSessions(Integer chatSessions) {
        this.setChatSessions(chatSessions);
        return this;
    }

    public void setChatSessions(Integer chatSessions) {
        this.chatSessions = chatSessions;
    }

    public BigDecimal getAverageChatDuration() {
        return this.averageChatDuration;
    }

    public SupportMetrics averageChatDuration(BigDecimal averageChatDuration) {
        this.setAverageChatDuration(averageChatDuration);
        return this;
    }

    public void setAverageChatDuration(BigDecimal averageChatDuration) {
        this.averageChatDuration = averageChatDuration;
    }

    public BigDecimal getChatAbandonmentRate() {
        return this.chatAbandonmentRate;
    }

    public SupportMetrics chatAbandonmentRate(BigDecimal chatAbandonmentRate) {
        this.setChatAbandonmentRate(chatAbandonmentRate);
        return this;
    }

    public void setChatAbandonmentRate(BigDecimal chatAbandonmentRate) {
        this.chatAbandonmentRate = chatAbandonmentRate;
    }

    public Integer getKbArticleViews() {
        return this.kbArticleViews;
    }

    public SupportMetrics kbArticleViews(Integer kbArticleViews) {
        this.setKbArticleViews(kbArticleViews);
        return this;
    }

    public void setKbArticleViews(Integer kbArticleViews) {
        this.kbArticleViews = kbArticleViews;
    }

    public BigDecimal getKbArticleRating() {
        return this.kbArticleRating;
    }

    public SupportMetrics kbArticleRating(BigDecimal kbArticleRating) {
        this.setKbArticleRating(kbArticleRating);
        return this;
    }

    public void setKbArticleRating(BigDecimal kbArticleRating) {
        this.kbArticleRating = kbArticleRating;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public SupportMetrics createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public SupportMetrics isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public SupportMetrics createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public SupportMetrics modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public SupportAgent getAgent() {
        return this.agent;
    }

    public void setAgent(SupportAgent supportAgent) {
        this.agent = supportAgent;
    }

    public SupportMetrics agent(SupportAgent supportAgent) {
        this.setAgent(supportAgent);
        return this;
    }

    public SupportTeam getTeam() {
        return this.team;
    }

    public void setTeam(SupportTeam supportTeam) {
        this.team = supportTeam;
    }

    public SupportMetrics team(SupportTeam supportTeam) {
        this.setTeam(supportTeam);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportMetrics)) {
            return false;
        }
        return id != null && id.equals(((SupportMetrics) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportMetrics{" +
            "id=" + getId() +
            ", metricDate='" + getMetricDate() + "'" +
            ", totalTickets=" + getTotalTickets() +
            ", resolvedTickets=" + getResolvedTickets() +
            ", pendingTickets=" + getPendingTickets() +
            ", escalatedTickets=" + getEscalatedTickets() +
            ", averageResolutionTime=" + getAverageResolutionTime() +
            ", averageResponseTime=" + getAverageResponseTime() +
            ", firstContactResolutionRate=" + getFirstContactResolutionRate() +
            ", customerSatisfactionScore=" + getCustomerSatisfactionScore() +
            ", chatSessions=" + getChatSessions() +
            ", averageChatDuration=" + getAverageChatDuration() +
            ", chatAbandonmentRate=" + getChatAbandonmentRate() +
            ", kbArticleViews=" + getKbArticleViews() +
            ", kbArticleRating=" + getKbArticleRating() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", isActive='" + getIsActive() + "'" +
            "}";
    }
}
