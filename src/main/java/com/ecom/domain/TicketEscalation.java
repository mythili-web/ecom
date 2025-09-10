package com.ecom.domain;

import com.ecom.domain.enumeration.EscalationReason;
import com.ecom.domain.enumeration.TicketPriority;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A TicketEscalation.
 */
@Entity
@Table(name = "ticket_escalation")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "ticketescalation")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TicketEscalation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "escalation_reason", nullable = false)
    private EscalationReason escalationReason;

    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "escalation_level")
    private Integer escalationLevel;

    @Size(max = 1000)
    @Column(name = "description", length = 1000)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private TicketPriority priority;

    @NotNull
    @Column(name = "escalated_date", nullable = false)
    private Instant escalatedDate;

    @Column(name = "acknowledged_date")
    private Instant acknowledgedDate;

    @Column(name = "resolved_date")
    private Instant resolvedDate;

    @Size(max = 2000)
    @Column(name = "notes", length = 2000)
    private String notes;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    private User escalatedByUser;

    @ManyToOne
    private User acknowledgedByUser;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "messages", "escalations", "createdBy", "assignedAgent", "assignedTeam", "customer", "product", "order" },
        allowSetters = true
    )
    private SupportTicket ticket;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public TicketEscalation id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EscalationReason getEscalationReason() {
        return this.escalationReason;
    }

    public TicketEscalation escalationReason(EscalationReason escalationReason) {
        this.setEscalationReason(escalationReason);
        return this;
    }

    public void setEscalationReason(EscalationReason escalationReason) {
        this.escalationReason = escalationReason;
    }

    public Integer getEscalationLevel() {
        return this.escalationLevel;
    }

    public TicketEscalation escalationLevel(Integer escalationLevel) {
        this.setEscalationLevel(escalationLevel);
        return this;
    }

    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public String getDescription() {
        return this.description;
    }

    public TicketEscalation description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketPriority getPriority() {
        return this.priority;
    }

    public TicketEscalation priority(TicketPriority priority) {
        this.setPriority(priority);
        return this;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public Instant getEscalatedDate() {
        return this.escalatedDate;
    }

    public TicketEscalation escalatedDate(Instant escalatedDate) {
        this.setEscalatedDate(escalatedDate);
        return this;
    }

    public void setEscalatedDate(Instant escalatedDate) {
        this.escalatedDate = escalatedDate;
    }

    public Instant getAcknowledgedDate() {
        return this.acknowledgedDate;
    }

    public TicketEscalation acknowledgedDate(Instant acknowledgedDate) {
        this.setAcknowledgedDate(acknowledgedDate);
        return this;
    }

    public void setAcknowledgedDate(Instant acknowledgedDate) {
        this.acknowledgedDate = acknowledgedDate;
    }

    public Instant getResolvedDate() {
        return this.resolvedDate;
    }

    public TicketEscalation resolvedDate(Instant resolvedDate) {
        this.setResolvedDate(resolvedDate);
        return this;
    }

    public void setResolvedDate(Instant resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public String getNotes() {
        return this.notes;
    }

    public TicketEscalation notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public TicketEscalation isActive(Boolean isActive) {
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

    public TicketEscalation createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public TicketEscalation modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public User getEscalatedByUser() {
        return this.escalatedByUser;
    }

    public void setEscalatedByUser(User user) {
        this.escalatedByUser = user;
    }

    public TicketEscalation escalatedByUser(User user) {
        this.setEscalatedByUser(user);
        return this;
    }

    public User getAcknowledgedByUser() {
        return this.acknowledgedByUser;
    }

    public void setAcknowledgedByUser(User user) {
        this.acknowledgedByUser = user;
    }

    public TicketEscalation acknowledgedByUser(User user) {
        this.setAcknowledgedByUser(user);
        return this;
    }

    public SupportTicket getTicket() {
        return this.ticket;
    }

    public void setTicket(SupportTicket supportTicket) {
        this.ticket = supportTicket;
    }

    public TicketEscalation ticket(SupportTicket supportTicket) {
        this.setTicket(supportTicket);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TicketEscalation)) {
            return false;
        }
        return id != null && id.equals(((TicketEscalation) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TicketEscalation{" +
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
            "}";
    }
}
