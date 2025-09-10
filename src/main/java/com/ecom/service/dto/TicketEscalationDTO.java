package com.ecom.service.dto;

import com.ecom.domain.enumeration.EscalationReason;
import com.ecom.domain.enumeration.TicketPriority;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.TicketEscalation} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TicketEscalationDTO implements Serializable {

    private Long id;

    @NotNull
    private EscalationReason escalationReason;

    @Min(value = 1)
    @Max(value = 5)
    private Integer escalationLevel;

    @Size(max = 1000)
    private String description;

    @NotNull
    private TicketPriority priority;

    @NotNull
    private Instant escalatedDate;

    private Instant acknowledgedDate;

    private Instant resolvedDate;

    @Size(max = 2000)
    private String notes;

    @NotNull
    private Boolean isActive;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private UserDTO escalatedByUser;

    private UserDTO acknowledgedByUser;

    private SupportTicketDTO ticket;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EscalationReason getEscalationReason() {
        return escalationReason;
    }

    public void setEscalationReason(EscalationReason escalationReason) {
        this.escalationReason = escalationReason;
    }

    public Integer getEscalationLevel() {
        return escalationLevel;
    }

    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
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

    public Instant getEscalatedDate() {
        return escalatedDate;
    }

    public void setEscalatedDate(Instant escalatedDate) {
        this.escalatedDate = escalatedDate;
    }

    public Instant getAcknowledgedDate() {
        return acknowledgedDate;
    }

    public void setAcknowledgedDate(Instant acknowledgedDate) {
        this.acknowledgedDate = acknowledgedDate;
    }

    public Instant getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(Instant resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public UserDTO getEscalatedByUser() {
        return escalatedByUser;
    }

    public void setEscalatedByUser(UserDTO escalatedByUser) {
        this.escalatedByUser = escalatedByUser;
    }

    public UserDTO getAcknowledgedByUser() {
        return acknowledgedByUser;
    }

    public void setAcknowledgedByUser(UserDTO acknowledgedByUser) {
        this.acknowledgedByUser = acknowledgedByUser;
    }

    public SupportTicketDTO getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicketDTO ticket) {
        this.ticket = ticket;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TicketEscalationDTO)) {
            return false;
        }

        TicketEscalationDTO ticketEscalationDTO = (TicketEscalationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, ticketEscalationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TicketEscalationDTO{" +
            "id=" + getId() +
            ", escalationReason='" + getEscalationReason() + "'" +
            ", escalationLevel=" + getEscalationLevel() +
            ", description='" + getDescription() + "'" +
            ", priority='" + getPriority() + "'" +
            ", escalatedDate='" + getEscalatedDate() + "'" +
            ", acknowledgedDate='" + getAcknowledgedDate() + "'" +
            ", resolvedDate='" + getResolvedDate() + "'" +
            ", notes='" + getNotes() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", escalatedByUser=" + getEscalatedByUser() +
            ", acknowledgedByUser=" + getAcknowledgedByUser() +
            ", ticket=" + getTicket() +
            "}";
    }
}
