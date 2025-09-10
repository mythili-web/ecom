package com.ecom.domain;

import com.ecom.domain.enumeration.AssignmentSource;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A UserRole.
 */
@Entity
@Table(name = "user_role")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "userrole")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserRole implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Min(value = 1)
    @Max(value = 10)
    @Column(name = "priority")
    private Integer priority;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "suspended_at")
    private Instant suspendedAt;

    @Size(max = 500)
    @Column(name = "suspension_reason", length = 500)
    private String suspensionReason;

    @Size(max = 1000)
    @Column(name = "notes", length = 1000)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "source")
    private AssignmentSource source;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Size(max = 500)
    @Column(name = "revocation_reason", length = 500)
    private String revocationReason;

    @Column(name = "metadata")
    private String metadata;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    private User assignedBy;

    @ManyToOne
    private User suspendedBy;

    @ManyToOne
    private User approvedBy;

    @ManyToOne
    private User revokedBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "user",
            "addresses",
            "userRoles",
            "orders",
            "carts",
            "wishlists",
            "notifications",
            "contactForms",
            "assignedContactForms",
            "processedReturnOrders",
            "searchQueries",
            "otpVerifications",
            "authenticationLogs",
            "purchasedGiftCards",
            "supportTickets",
            "chatSessions",
            "authoredKnowledgeBases",
            "reviewedKnowledgeBases",
            "country",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private UserProfile user;

    @ManyToOne
    @JsonIgnoreProperties(value = { "userRoles", "createdBy", "modifiedBy" }, allowSetters = true)
    private Role role;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public UserRole id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getAssignedAt() {
        return this.assignedAt;
    }

    public UserRole assignedAt(Instant assignedAt) {
        this.setAssignedAt(assignedAt);
        return this;
    }

    public void setAssignedAt(Instant assignedAt) {
        this.assignedAt = assignedAt;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public UserRole isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriority() {
        return this.priority;
    }

    public UserRole priority(Integer priority) {
        this.setPriority(priority);
        return this;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Instant getExpiresAt() {
        return this.expiresAt;
    }

    public UserRole expiresAt(Instant expiresAt) {
        this.setExpiresAt(expiresAt);
        return this;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getSuspendedAt() {
        return this.suspendedAt;
    }

    public UserRole suspendedAt(Instant suspendedAt) {
        this.setSuspendedAt(suspendedAt);
        return this;
    }

    public void setSuspendedAt(Instant suspendedAt) {
        this.suspendedAt = suspendedAt;
    }

    public String getSuspensionReason() {
        return this.suspensionReason;
    }

    public UserRole suspensionReason(String suspensionReason) {
        this.setSuspensionReason(suspensionReason);
        return this;
    }

    public void setSuspensionReason(String suspensionReason) {
        this.suspensionReason = suspensionReason;
    }

    public String getNotes() {
        return this.notes;
    }

    public UserRole notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public AssignmentSource getSource() {
        return this.source;
    }

    public UserRole source(AssignmentSource source) {
        this.setSource(source);
        return this;
    }

    public void setSource(AssignmentSource source) {
        this.source = source;
    }

    public Instant getApprovedAt() {
        return this.approvedAt;
    }

    public UserRole approvedAt(Instant approvedAt) {
        this.setApprovedAt(approvedAt);
        return this;
    }

    public void setApprovedAt(Instant approvedAt) {
        this.approvedAt = approvedAt;
    }

    public Instant getRevokedAt() {
        return this.revokedAt;
    }

    public UserRole revokedAt(Instant revokedAt) {
        this.setRevokedAt(revokedAt);
        return this;
    }

    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }

    public String getRevocationReason() {
        return this.revocationReason;
    }

    public UserRole revocationReason(String revocationReason) {
        this.setRevocationReason(revocationReason);
        return this;
    }

    public void setRevocationReason(String revocationReason) {
        this.revocationReason = revocationReason;
    }

    public String getMetadata() {
        return this.metadata;
    }

    public UserRole metadata(String metadata) {
        this.setMetadata(metadata);
        return this;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public UserRole createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public UserRole modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public UserRole createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public UserRole modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public User getAssignedBy() {
        return this.assignedBy;
    }

    public void setAssignedBy(User user) {
        this.assignedBy = user;
    }

    public UserRole assignedBy(User user) {
        this.setAssignedBy(user);
        return this;
    }

    public User getSuspendedBy() {
        return this.suspendedBy;
    }

    public void setSuspendedBy(User user) {
        this.suspendedBy = user;
    }

    public UserRole suspendedBy(User user) {
        this.setSuspendedBy(user);
        return this;
    }

    public User getApprovedBy() {
        return this.approvedBy;
    }

    public void setApprovedBy(User user) {
        this.approvedBy = user;
    }

    public UserRole approvedBy(User user) {
        this.setApprovedBy(user);
        return this;
    }

    public User getRevokedBy() {
        return this.revokedBy;
    }

    public void setRevokedBy(User user) {
        this.revokedBy = user;
    }

    public UserRole revokedBy(User user) {
        this.setRevokedBy(user);
        return this;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public UserRole user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    public Role getRole() {
        return this.role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public UserRole role(Role role) {
        this.setRole(role);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserRole)) {
            return false;
        }
        return id != null && id.equals(((UserRole) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserRole{" +
            "id=" + getId() +
            ", assignedAt='" + getAssignedAt() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", priority=" + getPriority() +
            ", expiresAt='" + getExpiresAt() + "'" +
            ", suspendedAt='" + getSuspendedAt() + "'" +
            ", suspensionReason='" + getSuspensionReason() + "'" +
            ", notes='" + getNotes() + "'" +
            ", source='" + getSource() + "'" +
            ", approvedAt='" + getApprovedAt() + "'" +
            ", revokedAt='" + getRevokedAt() + "'" +
            ", revocationReason='" + getRevocationReason() + "'" +
            ", metadata='" + getMetadata() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
