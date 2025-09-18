package com.ecom.domain;

import com.ecom.domain.enumeration.AddressType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A OrderAddress.
 */
@Entity
@Table(name = "order_address")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "orderaddress")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderAddress implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private AddressType type;

    // personal/contact/address snapshot fields removed — OrderAddress now references UserAddress for those details

    // Geographic relations removed from OrderAddress - referenced via UserAddress when needed

    @ManyToOne
    @JsonIgnoreProperties(value = { "city", "state", "country", "pincode", "createdBy", "modifiedBy" }, allowSetters = true)
    private UserAddress userAddress;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "items",
            "addresses",
            "payments",
            "returnOrders",
            "adjustments",
            "orderHistories",
            "shipments",
            "deliveryAttempts",
            "supportTickets",
            "customer",
        },
        allowSetters = true
    )
    private Order order;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public OrderAddress id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AddressType getType() {
        return this.type;
    }

    public OrderAddress type(AddressType type) {
        this.setType(type);
        return this;
    }

    public void setType(AddressType type) {
        this.type = type;
    }

    public UserAddress getUserAddress() {
        return this.userAddress;
    }

    public void setUserAddress(UserAddress userAddress) {
        this.userAddress = userAddress;
    }

    public OrderAddress userAddress(UserAddress userAddress) {
        this.setUserAddress(userAddress);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public OrderAddress order(Order order) {
        this.setOrder(order);
        return this;
    }

    public java.time.Instant getCreatedDate() {
        return this.createdDate;
    }

    public OrderAddress createdDate(java.time.Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(java.time.Instant createdDate) {
        this.createdDate = createdDate;
    }

    public java.time.Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public OrderAddress modifiedDate(java.time.Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(java.time.Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderAddress)) {
            return false;
        }
        return id != null && id.equals(((OrderAddress) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderAddress{" +
            "id=" + getId() +
            ", type='" + getType() + "'" +
            ", userAddress='" + (getUserAddress() != null ? getUserAddress().getId() : null) + "'" +
            "}";
    }
}
