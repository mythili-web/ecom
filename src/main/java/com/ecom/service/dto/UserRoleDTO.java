package com.ecom.service.dto;

import com.ecom.domain.enumeration.AssignmentSource;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.UserRole} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserRoleDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant assignedAt;

    @NotNull
    private Boolean isActive;

    @Min(value = 1)
    @Max(value = 10)
    private Integer priority;

    private Instant expiresAt;

    private Instant suspendedAt;

    @Size(max = 500)
    private String suspensionReason;

    @Size(max = 1000)
    private String notes;

    private AssignmentSource source;

    private Instant approvedAt;

    private Instant revokedAt;

    @Size(max = 500)
    private String revocationReason;

    private String metadata;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private UserDTO assignedBy;

    private UserDTO suspendedBy;

    private UserDTO approvedBy;

    private UserDTO revokedBy;

    private UserProfileDTO user;

    private RoleDTO role;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(Instant assignedAt) {
        this.assignedAt = assignedAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getSuspendedAt() {
        return suspendedAt;
    }

    public void setSuspendedAt(Instant suspendedAt) {
        this.suspendedAt = suspendedAt;
    }

    public String getSuspensionReason() {
        return suspensionReason;
    }

    public void setSuspensionReason(String suspensionReason) {
        this.suspensionReason = suspensionReason;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public AssignmentSource getSource() {
        return source;
    }

    public void setSource(AssignmentSource source) {
        this.source = source;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(Instant approvedAt) {
        this.approvedAt = approvedAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }

    public String getRevocationReason() {
        return revocationReason;
    }

    public void setRevocationReason(String revocationReason) {
        this.revocationReason = revocationReason;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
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

    public UserDTO getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(UserDTO assignedBy) {
        this.assignedBy = assignedBy;
    }

    public UserDTO getSuspendedBy() {
        return suspendedBy;
    }

    public void setSuspendedBy(UserDTO suspendedBy) {
        this.suspendedBy = suspendedBy;
    }

    public UserDTO getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(UserDTO approvedBy) {
        this.approvedBy = approvedBy;
    }

    public UserDTO getRevokedBy() {
        return revokedBy;
    }

    public void setRevokedBy(UserDTO revokedBy) {
        this.revokedBy = revokedBy;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
    }

    public RoleDTO getRole() {
        return role;
    }

    public void setRole(RoleDTO role) {
        this.role = role;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserRoleDTO)) {
            return false;
        }

        UserRoleDTO userRoleDTO = (UserRoleDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, userRoleDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserRoleDTO{" +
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
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", assignedBy=" + getAssignedBy() +
            ", suspendedBy=" + getSuspendedBy() +
            ", approvedBy=" + getApprovedBy() +
            ", revokedBy=" + getRevokedBy() +
            ", user=" + getUser() +
            ", role=" + getRole() +
            "}";
    }
}
