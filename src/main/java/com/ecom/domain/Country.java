package com.ecom.domain;

import com.ecom.domain.enumeration.AuthMethod;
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
 * A Country.
 */
@Entity
@Table(name = "country")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "country")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Country implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "name", length = 100, nullable = false, unique = true)
    private String name;

    @NotNull
    @Size(max = 3)
    @Column(name = "code", length = 3, nullable = false, unique = true)
    private String code;

    @NotNull
    @Size(max = 5)
    @Column(name = "phone_code", length = 5, nullable = false)
    private String phoneCode;

    @NotNull
    @Size(max = 3)
    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @NotNull
    @Column(name = "timezone", nullable = false)
    private String timezone;

    @NotNull
    @Column(name = "date_format", nullable = false)
    private String dateFormat;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "supported_payment_gateways")
    private String supportedPaymentGateways;

    @Column(name = "supported_languages")
    private String supportedLanguages;

    @Column(name = "tax_rate")
    private Double taxRate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "primary_auth_method", nullable = false)
    private AuthMethod primaryAuthMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "secondary_auth_method")
    private AuthMethod secondaryAuthMethod;

    @Size(max = 50)
    @Column(name = "phone_number_format", length = 50)
    private String phoneNumberFormat;

    @NotNull
    @Column(name = "require_phone_verification", nullable = false)
    private Boolean requirePhoneVerification;

    @NotNull
    @Column(name = "require_email_verification", nullable = false)
    private Boolean requireEmailVerification;

    @NotNull
    @Column(name = "allow_social_login", nullable = false)
    private Boolean allowSocialLogin;

    @Column(name = "supported_social_providers")
    private String supportedSocialProviders;

    @Min(value = 4)
    @Max(value = 8)
    @Column(name = "otp_length")
    private Integer otpLength;

    @Min(value = 1)
    @Max(value = 30)
    @Column(name = "otp_expiry_minutes")
    private Integer otpExpiryMinutes;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "country")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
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
    private Set<State> states = new HashSet<>();

    @OneToMany(mappedBy = "country")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "supportedMethods", "payments", "createdBy", "modifiedBy", "country" }, allowSetters = true)
    private Set<PaymentGateway> paymentGateways = new HashSet<>();

    @OneToMany(mappedBy = "country")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "country", "state", "city", "paymentMethodType", "gateway" }, allowSetters = true)
    private Set<RegionalPaymentMethod> regionalPaymentMethods = new HashSet<>();

    @OneToMany(mappedBy = "country")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "createdBy", "modifiedBy", "product", "country", "state" }, allowSetters = true)
    private Set<ProductPrice> productPrices = new HashSet<>();

    @OneToMany(mappedBy = "country")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "createdBy", "modifiedBy", "product", "country", "state", "city" }, allowSetters = true)
    private Set<ProductAvailability> productAvailabilities = new HashSet<>();

    @OneToMany(mappedBy = "country")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "rates", "country" }, allowSetters = true)
    private Set<ShippingMethod> shippingMethods = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Country id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Country name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public Country code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getPhoneCode() {
        return this.phoneCode;
    }

    public Country phoneCode(String phoneCode) {
        this.setPhoneCode(phoneCode);
        return this;
    }

    public void setPhoneCode(String phoneCode) {
        this.phoneCode = phoneCode;
    }

    public String getCurrency() {
        return this.currency;
    }

    public Country currency(String currency) {
        this.setCurrency(currency);
        return this;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getTimezone() {
        return this.timezone;
    }

    public Country timezone(String timezone) {
        this.setTimezone(timezone);
        return this;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getDateFormat() {
        return this.dateFormat;
    }

    public Country dateFormat(String dateFormat) {
        this.setDateFormat(dateFormat);
        return this;
    }

    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public Country isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getSupportedPaymentGateways() {
        return this.supportedPaymentGateways;
    }

    public Country supportedPaymentGateways(String supportedPaymentGateways) {
        this.setSupportedPaymentGateways(supportedPaymentGateways);
        return this;
    }

    public void setSupportedPaymentGateways(String supportedPaymentGateways) {
        this.supportedPaymentGateways = supportedPaymentGateways;
    }

    public String getSupportedLanguages() {
        return this.supportedLanguages;
    }

    public Country supportedLanguages(String supportedLanguages) {
        this.setSupportedLanguages(supportedLanguages);
        return this;
    }

    public void setSupportedLanguages(String supportedLanguages) {
        this.supportedLanguages = supportedLanguages;
    }

    public Double getTaxRate() {
        return this.taxRate;
    }

    public Country taxRate(Double taxRate) {
        this.setTaxRate(taxRate);
        return this;
    }

    public void setTaxRate(Double taxRate) {
        this.taxRate = taxRate;
    }

    public AuthMethod getPrimaryAuthMethod() {
        return this.primaryAuthMethod;
    }

    public Country primaryAuthMethod(AuthMethod primaryAuthMethod) {
        this.setPrimaryAuthMethod(primaryAuthMethod);
        return this;
    }

    public void setPrimaryAuthMethod(AuthMethod primaryAuthMethod) {
        this.primaryAuthMethod = primaryAuthMethod;
    }

    public AuthMethod getSecondaryAuthMethod() {
        return this.secondaryAuthMethod;
    }

    public Country secondaryAuthMethod(AuthMethod secondaryAuthMethod) {
        this.setSecondaryAuthMethod(secondaryAuthMethod);
        return this;
    }

    public void setSecondaryAuthMethod(AuthMethod secondaryAuthMethod) {
        this.secondaryAuthMethod = secondaryAuthMethod;
    }

    public String getPhoneNumberFormat() {
        return this.phoneNumberFormat;
    }

    public Country phoneNumberFormat(String phoneNumberFormat) {
        this.setPhoneNumberFormat(phoneNumberFormat);
        return this;
    }

    public void setPhoneNumberFormat(String phoneNumberFormat) {
        this.phoneNumberFormat = phoneNumberFormat;
    }

    public Boolean getRequirePhoneVerification() {
        return this.requirePhoneVerification;
    }

    public Country requirePhoneVerification(Boolean requirePhoneVerification) {
        this.setRequirePhoneVerification(requirePhoneVerification);
        return this;
    }

    public void setRequirePhoneVerification(Boolean requirePhoneVerification) {
        this.requirePhoneVerification = requirePhoneVerification;
    }

    public Boolean getRequireEmailVerification() {
        return this.requireEmailVerification;
    }

    public Country requireEmailVerification(Boolean requireEmailVerification) {
        this.setRequireEmailVerification(requireEmailVerification);
        return this;
    }

    public void setRequireEmailVerification(Boolean requireEmailVerification) {
        this.requireEmailVerification = requireEmailVerification;
    }

    public Boolean getAllowSocialLogin() {
        return this.allowSocialLogin;
    }

    public Country allowSocialLogin(Boolean allowSocialLogin) {
        this.setAllowSocialLogin(allowSocialLogin);
        return this;
    }

    public void setAllowSocialLogin(Boolean allowSocialLogin) {
        this.allowSocialLogin = allowSocialLogin;
    }

    public String getSupportedSocialProviders() {
        return this.supportedSocialProviders;
    }

    public Country supportedSocialProviders(String supportedSocialProviders) {
        this.setSupportedSocialProviders(supportedSocialProviders);
        return this;
    }

    public void setSupportedSocialProviders(String supportedSocialProviders) {
        this.supportedSocialProviders = supportedSocialProviders;
    }

    public Integer getOtpLength() {
        return this.otpLength;
    }

    public Country otpLength(Integer otpLength) {
        this.setOtpLength(otpLength);
        return this;
    }

    public void setOtpLength(Integer otpLength) {
        this.otpLength = otpLength;
    }

    public Integer getOtpExpiryMinutes() {
        return this.otpExpiryMinutes;
    }

    public Country otpExpiryMinutes(Integer otpExpiryMinutes) {
        this.setOtpExpiryMinutes(otpExpiryMinutes);
        return this;
    }

    public void setOtpExpiryMinutes(Integer otpExpiryMinutes) {
        this.otpExpiryMinutes = otpExpiryMinutes;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Country createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Country modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<State> getStates() {
        return this.states;
    }

    public void setStates(Set<State> states) {
        if (this.states != null) {
            this.states.forEach(i -> i.setCountry(null));
        }
        if (states != null) {
            states.forEach(i -> i.setCountry(this));
        }
        this.states = states;
    }

    public Country states(Set<State> states) {
        this.setStates(states);
        return this;
    }

    public Country addStates(State state) {
        this.states.add(state);
        state.setCountry(this);
        return this;
    }

    public Country removeStates(State state) {
        this.states.remove(state);
        state.setCountry(null);
        return this;
    }

    public Set<PaymentGateway> getPaymentGateways() {
        return this.paymentGateways;
    }

    public void setPaymentGateways(Set<PaymentGateway> paymentGateways) {
        if (this.paymentGateways != null) {
            this.paymentGateways.forEach(i -> i.setCountry(null));
        }
        if (paymentGateways != null) {
            paymentGateways.forEach(i -> i.setCountry(this));
        }
        this.paymentGateways = paymentGateways;
    }

    public Country paymentGateways(Set<PaymentGateway> paymentGateways) {
        this.setPaymentGateways(paymentGateways);
        return this;
    }

    public Country addPaymentGateways(PaymentGateway paymentGateway) {
        this.paymentGateways.add(paymentGateway);
        paymentGateway.setCountry(this);
        return this;
    }

    public Country removePaymentGateways(PaymentGateway paymentGateway) {
        this.paymentGateways.remove(paymentGateway);
        paymentGateway.setCountry(null);
        return this;
    }

    public Set<RegionalPaymentMethod> getRegionalPaymentMethods() {
        return this.regionalPaymentMethods;
    }

    public void setRegionalPaymentMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        if (this.regionalPaymentMethods != null) {
            this.regionalPaymentMethods.forEach(i -> i.setCountry(null));
        }
        if (regionalPaymentMethods != null) {
            regionalPaymentMethods.forEach(i -> i.setCountry(this));
        }
        this.regionalPaymentMethods = regionalPaymentMethods;
    }

    public Country regionalPaymentMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        this.setRegionalPaymentMethods(regionalPaymentMethods);
        return this;
    }

    public Country addRegionalPaymentMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.regionalPaymentMethods.add(regionalPaymentMethod);
        regionalPaymentMethod.setCountry(this);
        return this;
    }

    public Country removeRegionalPaymentMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.regionalPaymentMethods.remove(regionalPaymentMethod);
        regionalPaymentMethod.setCountry(null);
        return this;
    }

    public Set<ProductPrice> getProductPrices() {
        return this.productPrices;
    }

    public void setProductPrices(Set<ProductPrice> productPrices) {
        if (this.productPrices != null) {
            this.productPrices.forEach(i -> i.setCountry(null));
        }
        if (productPrices != null) {
            productPrices.forEach(i -> i.setCountry(this));
        }
        this.productPrices = productPrices;
    }

    public Country productPrices(Set<ProductPrice> productPrices) {
        this.setProductPrices(productPrices);
        return this;
    }

    public Country addProductPrices(ProductPrice productPrice) {
        this.productPrices.add(productPrice);
        productPrice.setCountry(this);
        return this;
    }

    public Country removeProductPrices(ProductPrice productPrice) {
        this.productPrices.remove(productPrice);
        productPrice.setCountry(null);
        return this;
    }

    public Set<ProductAvailability> getProductAvailabilities() {
        return this.productAvailabilities;
    }

    public void setProductAvailabilities(Set<ProductAvailability> productAvailabilities) {
        if (this.productAvailabilities != null) {
            this.productAvailabilities.forEach(i -> i.setCountry(null));
        }
        if (productAvailabilities != null) {
            productAvailabilities.forEach(i -> i.setCountry(this));
        }
        this.productAvailabilities = productAvailabilities;
    }

    public Country productAvailabilities(Set<ProductAvailability> productAvailabilities) {
        this.setProductAvailabilities(productAvailabilities);
        return this;
    }

    public Country addProductAvailabilities(ProductAvailability productAvailability) {
        this.productAvailabilities.add(productAvailability);
        productAvailability.setCountry(this);
        return this;
    }

    public Country removeProductAvailabilities(ProductAvailability productAvailability) {
        this.productAvailabilities.remove(productAvailability);
        productAvailability.setCountry(null);
        return this;
    }

    public Set<ShippingMethod> getShippingMethods() {
        return this.shippingMethods;
    }

    public void setShippingMethods(Set<ShippingMethod> shippingMethods) {
        if (this.shippingMethods != null) {
            this.shippingMethods.forEach(i -> i.setCountry(null));
        }
        if (shippingMethods != null) {
            shippingMethods.forEach(i -> i.setCountry(this));
        }
        this.shippingMethods = shippingMethods;
    }

    public Country shippingMethods(Set<ShippingMethod> shippingMethods) {
        this.setShippingMethods(shippingMethods);
        return this;
    }

    public Country addShippingMethods(ShippingMethod shippingMethod) {
        this.shippingMethods.add(shippingMethod);
        shippingMethod.setCountry(this);
        return this;
    }

    public Country removeShippingMethods(ShippingMethod shippingMethod) {
        this.shippingMethods.remove(shippingMethod);
        shippingMethod.setCountry(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public Country createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public Country modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Country)) {
            return false;
        }
        return id != null && id.equals(((Country) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Country{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", phoneCode='" + getPhoneCode() + "'" +
            ", currency='" + getCurrency() + "'" +
            ", timezone='" + getTimezone() + "'" +
            ", dateFormat='" + getDateFormat() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", supportedPaymentGateways='" + getSupportedPaymentGateways() + "'" +
            ", supportedLanguages='" + getSupportedLanguages() + "'" +
            ", taxRate=" + getTaxRate() +
            ", primaryAuthMethod='" + getPrimaryAuthMethod() + "'" +
            ", secondaryAuthMethod='" + getSecondaryAuthMethod() + "'" +
            ", phoneNumberFormat='" + getPhoneNumberFormat() + "'" +
            ", requirePhoneVerification='" + getRequirePhoneVerification() + "'" +
            ", requireEmailVerification='" + getRequireEmailVerification() + "'" +
            ", allowSocialLogin='" + getAllowSocialLogin() + "'" +
            ", supportedSocialProviders='" + getSupportedSocialProviders() + "'" +
            ", otpLength=" + getOtpLength() +
            ", otpExpiryMinutes=" + getOtpExpiryMinutes() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
