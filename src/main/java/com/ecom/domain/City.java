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
 * A City.
 */
@Entity
@Table(name = "city")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "city")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class City implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Size(max = 10)
    @Column(name = "code", length = 10)
    private String code;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "delivery_available")
    private Boolean deliveryAvailable;

    @Column(name = "cod_available")
    private Boolean codAvailable;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "city")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "country", "state", "city", "paymentMethodType", "gateway" }, allowSetters = true)
    private Set<RegionalPaymentMethod> regionalPaymentMethods = new HashSet<>();

    @OneToMany(mappedBy = "city")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "createdBy", "modifiedBy", "product", "country", "state", "city" }, allowSetters = true)
    private Set<ProductAvailability> productAvailabilities = new HashSet<>();

    @OneToMany(mappedBy = "city")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "product", "state", "city" }, allowSetters = true)
    private Set<RegionalInventory> regionalInventories = new HashSet<>();

    @OneToMany(mappedBy = "city")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "city" }, allowSetters = true)
    private Set<Pincode> pincodes = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "cities",
            "regionalPaymentMethods",
            "productPrices",
            "productAvailabilities",
            "regionalInventories",
            "createdBy",
            "modifiedBy",
            "country",
        },
        allowSetters = true
    )
    private State state;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public City id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public City name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public City code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public City isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getDeliveryAvailable() {
        return this.deliveryAvailable;
    }

    public City deliveryAvailable(Boolean deliveryAvailable) {
        this.setDeliveryAvailable(deliveryAvailable);
        return this;
    }

    public void setDeliveryAvailable(Boolean deliveryAvailable) {
        this.deliveryAvailable = deliveryAvailable;
    }

    public Boolean getCodAvailable() {
        return this.codAvailable;
    }

    public City codAvailable(Boolean codAvailable) {
        this.setCodAvailable(codAvailable);
        return this;
    }

    public void setCodAvailable(Boolean codAvailable) {
        this.codAvailable = codAvailable;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public City createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public City modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<RegionalPaymentMethod> getRegionalPaymentMethods() {
        return this.regionalPaymentMethods;
    }

    public void setRegionalPaymentMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        if (this.regionalPaymentMethods != null) {
            this.regionalPaymentMethods.forEach(i -> i.setCity(null));
        }
        if (regionalPaymentMethods != null) {
            regionalPaymentMethods.forEach(i -> i.setCity(this));
        }
        this.regionalPaymentMethods = regionalPaymentMethods;
    }

    public City regionalPaymentMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        this.setRegionalPaymentMethods(regionalPaymentMethods);
        return this;
    }

    public City addRegionalPaymentMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.regionalPaymentMethods.add(regionalPaymentMethod);
        regionalPaymentMethod.setCity(this);
        return this;
    }

    public City removeRegionalPaymentMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.regionalPaymentMethods.remove(regionalPaymentMethod);
        regionalPaymentMethod.setCity(null);
        return this;
    }

    public Set<ProductAvailability> getProductAvailabilities() {
        return this.productAvailabilities;
    }

    public void setProductAvailabilities(Set<ProductAvailability> productAvailabilities) {
        if (this.productAvailabilities != null) {
            this.productAvailabilities.forEach(i -> i.setCity(null));
        }
        if (productAvailabilities != null) {
            productAvailabilities.forEach(i -> i.setCity(this));
        }
        this.productAvailabilities = productAvailabilities;
    }

    public City productAvailabilities(Set<ProductAvailability> productAvailabilities) {
        this.setProductAvailabilities(productAvailabilities);
        return this;
    }

    public City addProductAvailabilities(ProductAvailability productAvailability) {
        this.productAvailabilities.add(productAvailability);
        productAvailability.setCity(this);
        return this;
    }

    public City removeProductAvailabilities(ProductAvailability productAvailability) {
        this.productAvailabilities.remove(productAvailability);
        productAvailability.setCity(null);
        return this;
    }

    public Set<RegionalInventory> getRegionalInventories() {
        return this.regionalInventories;
    }

    public void setRegionalInventories(Set<RegionalInventory> regionalInventories) {
        if (this.regionalInventories != null) {
            this.regionalInventories.forEach(i -> i.setCity(null));
        }
        if (regionalInventories != null) {
            regionalInventories.forEach(i -> i.setCity(this));
        }
        this.regionalInventories = regionalInventories;
    }

    public City regionalInventories(Set<RegionalInventory> regionalInventories) {
        this.setRegionalInventories(regionalInventories);
        return this;
    }

    public City addRegionalInventories(RegionalInventory regionalInventory) {
        this.regionalInventories.add(regionalInventory);
        regionalInventory.setCity(this);
        return this;
    }

    public City removeRegionalInventories(RegionalInventory regionalInventory) {
        this.regionalInventories.remove(regionalInventory);
        regionalInventory.setCity(null);
        return this;
    }

    public Set<Pincode> getPincodes() {
        return this.pincodes;
    }

    public void setPincodes(Set<Pincode> pincodes) {
        if (this.pincodes != null) {
            this.pincodes.forEach(i -> i.setCity(null));
        }
        if (pincodes != null) {
            pincodes.forEach(i -> i.setCity(this));
        }
        this.pincodes = pincodes;
    }

    public City pincodes(Set<Pincode> pincodes) {
        this.setPincodes(pincodes);
        return this;
    }

    public City addPincodes(Pincode pincode) {
        this.pincodes.add(pincode);
        pincode.setCity(this);
        return this;
    }

    public City removePincodes(Pincode pincode) {
        this.pincodes.remove(pincode);
        pincode.setCity(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public City createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public City modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public City state(State state) {
        this.setState(state);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof City)) {
            return false;
        }
        return id != null && id.equals(((City) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "City{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", deliveryAvailable='" + getDeliveryAvailable() + "'" +
            ", codAvailable='" + getCodAvailable() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
