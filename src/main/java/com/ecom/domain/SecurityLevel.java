package com.ecom.domain;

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
 * A SecurityLevel.
 */
@Entity
@Table(name = "security_level")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "securitylevel")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SecurityLevel implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 20)
    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    @NotNull
    @Size(max = 50)
    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "requirements_list")
    private String requirementsList;

    @Min(value = 0)
    @Max(value = 100)
    @Column(name = "risk_score")
    private Integer riskScore;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "securityLevel")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "regionalMethods", "payments", "createdBy", "modifiedBy", "category", "securityLevel" },
        allowSetters = true
    )
    private Set<PaymentMethodType> paymentMethods = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SecurityLevel id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public SecurityLevel code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return this.name;
    }

    public SecurityLevel name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public SecurityLevel description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequirementsList() {
        return this.requirementsList;
    }

    public SecurityLevel requirementsList(String requirementsList) {
        this.setRequirementsList(requirementsList);
        return this;
    }

    public void setRequirementsList(String requirementsList) {
        this.requirementsList = requirementsList;
    }

    public Integer getRiskScore() {
        return this.riskScore;
    }

    public SecurityLevel riskScore(Integer riskScore) {
        this.setRiskScore(riskScore);
        return this;
    }

    public void setRiskScore(Integer riskScore) {
        this.riskScore = riskScore;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public SecurityLevel isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public SecurityLevel sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public SecurityLevel createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public SecurityLevel updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<PaymentMethodType> getPaymentMethods() {
        return this.paymentMethods;
    }

    public void setPaymentMethods(Set<PaymentMethodType> paymentMethodTypes) {
        if (this.paymentMethods != null) {
            this.paymentMethods.forEach(i -> i.setSecurityLevel(null));
        }
        if (paymentMethodTypes != null) {
            paymentMethodTypes.forEach(i -> i.setSecurityLevel(this));
        }
        this.paymentMethods = paymentMethodTypes;
    }

    public SecurityLevel paymentMethods(Set<PaymentMethodType> paymentMethodTypes) {
        this.setPaymentMethods(paymentMethodTypes);
        return this;
    }

    public SecurityLevel addPaymentMethods(PaymentMethodType paymentMethodType) {
        this.paymentMethods.add(paymentMethodType);
        paymentMethodType.setSecurityLevel(this);
        return this;
    }

    public SecurityLevel removePaymentMethods(PaymentMethodType paymentMethodType) {
        this.paymentMethods.remove(paymentMethodType);
        paymentMethodType.setSecurityLevel(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SecurityLevel)) {
            return false;
        }
        return id != null && id.equals(((SecurityLevel) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SecurityLevel{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", name='" + getName() + "'" +
            ", description='" + getDescription() + "'" +
            ", requirementsList='" + getRequirementsList() + "'" +
            ", riskScore=" + getRiskScore() +
            ", isActive='" + getIsActive() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
