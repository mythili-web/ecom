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
 * A State.
 */
@Entity
@Table(name = "state")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "state")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class State implements Serializable {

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

    @NotNull
    @Size(max = 10)
    @Column(name = "code", length = 10, nullable = false)
    private String code;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "state")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = {
            "regionalPaymentMethods", "productAvailabilities", "regionalInventories", "pincodes", "createdBy", "modifiedBy", "state",
        },
        allowSetters = true
    )
    private Set<City> cities = new HashSet<>();

    @OneToMany(mappedBy = "state")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "country", "state", "city", "paymentMethodType", "gateway" }, allowSetters = true)
    private Set<RegionalPaymentMethod> regionalPaymentMethods = new HashSet<>();

    @OneToMany(mappedBy = "state")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "createdBy", "modifiedBy", "product", "country", "state" }, allowSetters = true)
    private Set<ProductPrice> productPrices = new HashSet<>();

    @OneToMany(mappedBy = "state")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "createdBy", "modifiedBy", "product", "country", "state", "city" }, allowSetters = true)
    private Set<ProductAvailability> productAvailabilities = new HashSet<>();

    @OneToMany(mappedBy = "state")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "product", "state", "city" }, allowSetters = true)
    private Set<RegionalInventory> regionalInventories = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "states",
            "paymentGateways",
            "regionalPaymentMethods",
            "productPrices",
            "productAvailabilities",
            "shippingMethods",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private Country country;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public State id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public State name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public State code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public State isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public State createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public State modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<City> getCities() {
        return this.cities;
    }

    public void setCities(Set<City> cities) {
        if (this.cities != null) {
            this.cities.forEach(i -> i.setState(null));
        }
        if (cities != null) {
            cities.forEach(i -> i.setState(this));
        }
        this.cities = cities;
    }

    public State cities(Set<City> cities) {
        this.setCities(cities);
        return this;
    }

    public State addCities(City city) {
        this.cities.add(city);
        city.setState(this);
        return this;
    }

    public State removeCities(City city) {
        this.cities.remove(city);
        city.setState(null);
        return this;
    }

    public Set<RegionalPaymentMethod> getRegionalPaymentMethods() {
        return this.regionalPaymentMethods;
    }

    public void setRegionalPaymentMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        if (this.regionalPaymentMethods != null) {
            this.regionalPaymentMethods.forEach(i -> i.setState(null));
        }
        if (regionalPaymentMethods != null) {
            regionalPaymentMethods.forEach(i -> i.setState(this));
        }
        this.regionalPaymentMethods = regionalPaymentMethods;
    }

    public State regionalPaymentMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        this.setRegionalPaymentMethods(regionalPaymentMethods);
        return this;
    }

    public State addRegionalPaymentMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.regionalPaymentMethods.add(regionalPaymentMethod);
        regionalPaymentMethod.setState(this);
        return this;
    }

    public State removeRegionalPaymentMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.regionalPaymentMethods.remove(regionalPaymentMethod);
        regionalPaymentMethod.setState(null);
        return this;
    }

    public Set<ProductPrice> getProductPrices() {
        return this.productPrices;
    }

    public void setProductPrices(Set<ProductPrice> productPrices) {
        if (this.productPrices != null) {
            this.productPrices.forEach(i -> i.setState(null));
        }
        if (productPrices != null) {
            productPrices.forEach(i -> i.setState(this));
        }
        this.productPrices = productPrices;
    }

    public State productPrices(Set<ProductPrice> productPrices) {
        this.setProductPrices(productPrices);
        return this;
    }

    public State addProductPrices(ProductPrice productPrice) {
        this.productPrices.add(productPrice);
        productPrice.setState(this);
        return this;
    }

    public State removeProductPrices(ProductPrice productPrice) {
        this.productPrices.remove(productPrice);
        productPrice.setState(null);
        return this;
    }

    public Set<ProductAvailability> getProductAvailabilities() {
        return this.productAvailabilities;
    }

    public void setProductAvailabilities(Set<ProductAvailability> productAvailabilities) {
        if (this.productAvailabilities != null) {
            this.productAvailabilities.forEach(i -> i.setState(null));
        }
        if (productAvailabilities != null) {
            productAvailabilities.forEach(i -> i.setState(this));
        }
        this.productAvailabilities = productAvailabilities;
    }

    public State productAvailabilities(Set<ProductAvailability> productAvailabilities) {
        this.setProductAvailabilities(productAvailabilities);
        return this;
    }

    public State addProductAvailabilities(ProductAvailability productAvailability) {
        this.productAvailabilities.add(productAvailability);
        productAvailability.setState(this);
        return this;
    }

    public State removeProductAvailabilities(ProductAvailability productAvailability) {
        this.productAvailabilities.remove(productAvailability);
        productAvailability.setState(null);
        return this;
    }

    public Set<RegionalInventory> getRegionalInventories() {
        return this.regionalInventories;
    }

    public void setRegionalInventories(Set<RegionalInventory> regionalInventories) {
        if (this.regionalInventories != null) {
            this.regionalInventories.forEach(i -> i.setState(null));
        }
        if (regionalInventories != null) {
            regionalInventories.forEach(i -> i.setState(this));
        }
        this.regionalInventories = regionalInventories;
    }

    public State regionalInventories(Set<RegionalInventory> regionalInventories) {
        this.setRegionalInventories(regionalInventories);
        return this;
    }

    public State addRegionalInventories(RegionalInventory regionalInventory) {
        this.regionalInventories.add(regionalInventory);
        regionalInventory.setState(this);
        return this;
    }

    public State removeRegionalInventories(RegionalInventory regionalInventory) {
        this.regionalInventories.remove(regionalInventory);
        regionalInventory.setState(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public State createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public State modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public State country(Country country) {
        this.setCountry(country);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof State)) {
            return false;
        }
        return id != null && id.equals(((State) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "State{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
