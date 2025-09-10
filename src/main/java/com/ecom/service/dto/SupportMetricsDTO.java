package com.ecom.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.SupportMetrics} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportMetricsDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate metricDate;

    @Min(value = 0)
    private Integer totalTickets;

    @Min(value = 0)
    private Integer resolvedTickets;

    @Min(value = 0)
    private Integer pendingTickets;

    @Min(value = 0)
    private Integer escalatedTickets;

    private BigDecimal averageResolutionTime;

    private BigDecimal averageResponseTime;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private BigDecimal firstContactResolutionRate;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    private BigDecimal customerSatisfactionScore;

    @Min(value = 0)
    private Integer chatSessions;

    private BigDecimal averageChatDuration;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private BigDecimal chatAbandonmentRate;

    @Min(value = 0)
    private Integer kbArticleViews;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    private BigDecimal kbArticleRating;

    @NotNull
    private Instant createdDate;

    @NotNull
    private Boolean isActive;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private SupportAgentDTO agent;

    private SupportTeamDTO team;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getMetricDate() {
        return metricDate;
    }

    public void setMetricDate(LocalDate metricDate) {
        this.metricDate = metricDate;
    }

    public Integer getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(Integer totalTickets) {
        this.totalTickets = totalTickets;
    }

    public Integer getResolvedTickets() {
        return resolvedTickets;
    }

    public void setResolvedTickets(Integer resolvedTickets) {
        this.resolvedTickets = resolvedTickets;
    }

    public Integer getPendingTickets() {
        return pendingTickets;
    }

    public void setPendingTickets(Integer pendingTickets) {
        this.pendingTickets = pendingTickets;
    }

    public Integer getEscalatedTickets() {
        return escalatedTickets;
    }

    public void setEscalatedTickets(Integer escalatedTickets) {
        this.escalatedTickets = escalatedTickets;
    }

    public BigDecimal getAverageResolutionTime() {
        return averageResolutionTime;
    }

    public void setAverageResolutionTime(BigDecimal averageResolutionTime) {
        this.averageResolutionTime = averageResolutionTime;
    }

    public BigDecimal getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(BigDecimal averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public BigDecimal getFirstContactResolutionRate() {
        return firstContactResolutionRate;
    }

    public void setFirstContactResolutionRate(BigDecimal firstContactResolutionRate) {
        this.firstContactResolutionRate = firstContactResolutionRate;
    }

    public BigDecimal getCustomerSatisfactionScore() {
        return customerSatisfactionScore;
    }

    public void setCustomerSatisfactionScore(BigDecimal customerSatisfactionScore) {
        this.customerSatisfactionScore = customerSatisfactionScore;
    }

    public Integer getChatSessions() {
        return chatSessions;
    }

    public void setChatSessions(Integer chatSessions) {
        this.chatSessions = chatSessions;
    }

    public BigDecimal getAverageChatDuration() {
        return averageChatDuration;
    }

    public void setAverageChatDuration(BigDecimal averageChatDuration) {
        this.averageChatDuration = averageChatDuration;
    }

    public BigDecimal getChatAbandonmentRate() {
        return chatAbandonmentRate;
    }

    public void setChatAbandonmentRate(BigDecimal chatAbandonmentRate) {
        this.chatAbandonmentRate = chatAbandonmentRate;
    }

    public Integer getKbArticleViews() {
        return kbArticleViews;
    }

    public void setKbArticleViews(Integer kbArticleViews) {
        this.kbArticleViews = kbArticleViews;
    }

    public BigDecimal getKbArticleRating() {
        return kbArticleRating;
    }

    public void setKbArticleRating(BigDecimal kbArticleRating) {
        this.kbArticleRating = kbArticleRating;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

    public SupportAgentDTO getAgent() {
        return agent;
    }

    public void setAgent(SupportAgentDTO agent) {
        this.agent = agent;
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
        if (!(o instanceof SupportMetricsDTO)) {
            return false;
        }

        SupportMetricsDTO supportMetricsDTO = (SupportMetricsDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, supportMetricsDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportMetricsDTO{" +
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
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", agent=" + getAgent() +
            ", team=" + getTeam() +
            "}";
    }
}
