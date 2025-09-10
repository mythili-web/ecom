package com.ecom.domain;

import com.ecom.domain.enumeration.RoleCategory;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Role.
 */
@Entity
@Table(name = "role")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "role")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    @NotNull
    @Size(max = 100)
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @NotNull
    @Size(max = 100)
    @Column(name = "display_name", length = 100, nullable = false)
    private String displayName;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private RoleCategory category;

    @Min(value = 0)
    @Max(value = 10)
    @Column(name = "level")
    private Integer level;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_default")
    private Boolean isDefault;

    @Column(name = "requires_approval")
    private Boolean requiresApproval;

    @Column(name = "permissions")
    private String permissions;

    @Column(name = "restrictions")
    private String restrictions;

    @Column(name = "validity_period")
    private Integer validityPeriod;

    @Column(name = "max_users")
    private Integer maxUsers;

    @Min(value = 0)
    @Column(name = "current_users")
    private Integer currentUsers;

    @Column(name = "can_be_revoked")
    private Boolean canBeRevoked;

    @Size(max = 500)
    @Column(name = "revoke_reason", length = 500)
    private String revokeReason;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "role")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "createdBy", "modifiedBy", "assignedBy", "suspendedBy", "approvedBy", "revokedBy", "user", "role" },
        allowSetters = true
    )
    private Set<UserRole> userRoles = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Role id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public Role code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return this.name;
    }

    public Role name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public Role displayName(String displayName) {
        this.setDisplayName(displayName);
        return this;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return this.description;
    }

    public Role description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RoleCategory getCategory() {
        return this.category;
    }

    public Role category(RoleCategory category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(RoleCategory category) {
        this.category = category;
    }

    public Integer getLevel() {
        return this.level;
    }

    public Role level(Integer level) {
        this.setLevel(level);
        return this;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public Role isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDefault() {
        return this.isDefault;
    }

    public Role isDefault(Boolean isDefault) {
        this.setIsDefault(isDefault);
        return this;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getRequiresApproval() {
        return this.requiresApproval;
    }

    public Role requiresApproval(Boolean requiresApproval) {
        this.setRequiresApproval(requiresApproval);
        return this;
    }

    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }

    public String getPermissions() {
        return this.permissions;
    }

    public Role permissions(String permissions) {
        this.setPermissions(permissions);
        return this;
    }

    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }

    public String getRestrictions() {
        return this.restrictions;
    }

    public Role restrictions(String restrictions) {
        this.setRestrictions(restrictions);
        return this;
    }

    public void setRestrictions(String restrictions) {
        this.restrictions = restrictions;
    }

    public Integer getValidityPeriod() {
        return this.validityPeriod;
    }

    public Role validityPeriod(Integer validityPeriod) {
        this.setValidityPeriod(validityPeriod);
        return this;
    }

    public void setValidityPeriod(Integer validityPeriod) {
        this.validityPeriod = validityPeriod;
    }

    public Integer getMaxUsers() {
        return this.maxUsers;
    }

    public Role maxUsers(Integer maxUsers) {
        this.setMaxUsers(maxUsers);
        return this;
    }

    public void setMaxUsers(Integer maxUsers) {
        this.maxUsers = maxUsers;
    }

    public Integer getCurrentUsers() {
        return this.currentUsers;
    }

    public Role currentUsers(Integer currentUsers) {
        this.setCurrentUsers(currentUsers);
        return this;
    }

    public void setCurrentUsers(Integer currentUsers) {
        this.currentUsers = currentUsers;
    }

    public Boolean getCanBeRevoked() {
        return this.canBeRevoked;
    }

    public Role canBeRevoked(Boolean canBeRevoked) {
        this.setCanBeRevoked(canBeRevoked);
        return this;
    }

    public void setCanBeRevoked(Boolean canBeRevoked) {
        this.canBeRevoked = canBeRevoked;
    }

    public String getRevokeReason() {
        return this.revokeReason;
    }

    public Role revokeReason(String revokeReason) {
        this.setRevokeReason(revokeReason);
        return this;
    }

    public void setRevokeReason(String revokeReason) {
        this.revokeReason = revokeReason;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Role createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Role modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<UserRole> getUserRoles() {
        return this.userRoles;
    }

    public void setUserRoles(Set<UserRole> userRoles) {
        if (this.userRoles != null) {
            this.userRoles.forEach(i -> i.setRole(null));
        }
        if (userRoles != null) {
            userRoles.forEach(i -> i.setRole(this));
        }
        this.userRoles = userRoles;
    }

    public Role userRoles(Set<UserRole> userRoles) {
        this.setUserRoles(userRoles);
        return this;
    }

    public Role addUserRoles(UserRole userRole) {
        this.userRoles.add(userRole);
        userRole.setRole(this);
        return this;
    }

    public Role removeUserRoles(UserRole userRole) {
        this.userRoles.remove(userRole);
        userRole.setRole(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public Role createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public Role modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Role)) {
            return false;
        }
        return id != null && id.equals(((Role) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Role{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", name='" + getName() + "'" +
            ", displayName='" + getDisplayName() + "'" +
            ", description='" + getDescription() + "'" +
            ", category='" + getCategory() + "'" +
            ", level=" + getLevel() +
            ", isActive='" + getIsActive() + "'" +
            ", isDefault='" + getIsDefault() + "'" +
            ", requiresApproval='" + getRequiresApproval() + "'" +
            ", permissions='" + getPermissions() + "'" +
            ", restrictions='" + getRestrictions() + "'" +
            ", validityPeriod=" + getValidityPeriod() +
            ", maxUsers=" + getMaxUsers() +
            ", currentUsers=" + getCurrentUsers() +
            ", canBeRevoked='" + getCanBeRevoked() + "'" +
            ", revokeReason='" + getRevokeReason() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
