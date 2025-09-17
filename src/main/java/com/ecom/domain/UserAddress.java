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
 * A UserAddress.
 */
@Entity
@Table(name = "user_address")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "useraddress")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserAddress implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "address_type", nullable = false)
    private AddressType addressType;

    @NotNull
    @Size(max = 255)
    @Column(name = "address_line_1", length = 255, nullable = false)
    private String addressLine1;

    @Size(max = 255)
    @Column(name = "address_line_2", length = 255)
    private String addressLine2;

    @Size(max = 100)
    @Column(name = "landmark", length = 100)
    private String landmark;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "is_default")
    private Boolean isDefault;

    @Column(name = "is_active")
    private Boolean isActive;

    @Size(max = 255)
    @Column(name = "city_str", length = 255)
    private String cityStr;

    @Size(max = 255)
    @Column(name = "state_str", length = 255)
    private String stateStr;

    @Size(max = 20)
    @Column(name = "pincode_str", length = 20)
    private String pincodeStr;

    @Size(max = 255)
    @Column(name = "country_str", length = 255)
    private String CountryStr;

    @Size(max = 20)
    @Column(name = "phone_number_str", length = 20)
    private String phoneNumberStr;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @ManyToOne(optional = true)
    @JsonIgnoreProperties(
        value = {
            "regionalPaymentMethods", "productAvailabilities", "regionalInventories", "pincodes", "createdBy", "modifiedBy", "state",
        },
        allowSetters = true
    )
    private City city;

    @ManyToOne(optional = true)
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

    @ManyToOne(optional = true)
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

    @ManyToOne
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "city" }, allowSetters = true)
    private Pincode pincode;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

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

    @NotNull
    @Size(max = 255)
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public UserAddress id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AddressType getAddressType() {
        return this.addressType;
    }

    public UserAddress addressType(AddressType addressType) {
        this.setAddressType(addressType);
        return this;
    }

    public void setAddressType(AddressType addressType) {
        this.addressType = addressType;
    }

    public String getAddressLine1() {
        return this.addressLine1;
    }

    public UserAddress addressLine1(String addressLine1) {
        this.setAddressLine1(addressLine1);
        return this;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return this.addressLine2;
    }

    public UserAddress addressLine2(String addressLine2) {
        this.setAddressLine2(addressLine2);
        return this;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public String getLandmark() {
        return this.landmark;
    }

    public UserAddress landmark(String landmark) {
        this.setLandmark(landmark);
        return this;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public Double getLatitude() {
        return this.latitude;
    }

    public UserAddress latitude(Double latitude) {
        this.setLatitude(latitude);
        return this;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return this.longitude;
    }

    public UserAddress longitude(Double longitude) {
        this.setLongitude(longitude);
        return this;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Boolean getIsDefault() {
        return this.isDefault;
    }

    public UserAddress isDefault(Boolean isDefault) {
        this.setIsDefault(isDefault);
        return this;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public UserAddress isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public UserAddress createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public UserAddress modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public City getCity() {
        return this.city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public UserAddress city(City city) {
        this.setCity(city);
        return this;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public UserAddress state(State state) {
        this.setState(state);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public UserAddress country(Country country) {
        this.setCountry(country);
        return this;
    }

    public Pincode getPincode() {
        return this.pincode;
    }

    public void setPincode(Pincode pincode) {
        this.pincode = pincode;
    }

    public UserAddress pincode(Pincode pincode) {
        this.setPincode(pincode);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public UserAddress createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public UserAddress modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public UserAddress user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    public String getName() {
        return this.name;
    }

    public UserAddress name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCityStr() {
        return this.cityStr;
    }

    public UserAddress cityStr(String cityStr) {
        this.setCityStr(cityStr);
        return this;
    }

    public void setCityStr(String cityStr) {
        this.cityStr = cityStr;
    }

    public String getStateStr() {
        return this.stateStr;
    }

    public UserAddress stateStr(String stateStr) {
        this.setStateStr(stateStr);
        return this;
    }

    public void setStateStr(String stateStr) {
        this.stateStr = stateStr;
    }

    public String getPincodeStr() {
        return this.pincodeStr;
    }

    public UserAddress pincodeStr(String pincodeStr) {
        this.setPincodeStr(pincodeStr);
        return this;
    }

    public void setPincodeStr(String pincodeStr) {
        this.pincodeStr = pincodeStr;
    }

    public String getCountryStr() {
        return this.CountryStr;
    }

    public UserAddress CountryStr(String CountryStr) {
        this.setCountryStr(CountryStr);
        return this;
    }

    public void setCountryStr(String CountryStr) {
        this.CountryStr = CountryStr;
    }

    public String getPhoneNumberStr() {
        return this.phoneNumberStr;
    }

    public UserAddress phoneNumberStr(String phoneNumberStr) {
        this.setPhoneNumberStr(phoneNumberStr);
        return this;
    }

    public void setPhoneNumberStr(String phoneNumberStr) {
        this.phoneNumberStr = phoneNumberStr;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserAddress)) {
            return false;
        }
        return id != null && id.equals(((UserAddress) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserAddress{" +
            "id=" + getId() +
            ", addressType='" + getAddressType() + "'" +
            ", addressLine1='" + getAddressLine1() + "'" +
            ", addressLine2='" + getAddressLine2() + "'" +
            ", landmark='" + getLandmark() + "'" +
            ", latitude=" + getLatitude() +
            ", longitude=" + getLongitude() +
            ", isDefault='" + getIsDefault() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", cityStr='" + getCityStr() + "'" +
            ", stateStr='" + getStateStr() + "'" +
            ", pincodeStr='" + getPincodeStr() + "'" +
            ", CountryStr='" + getCountryStr() + "'" +
            ", phoneNumberStr='" + getPhoneNumberStr() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
