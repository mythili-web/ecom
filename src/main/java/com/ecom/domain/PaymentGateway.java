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
 * A PaymentGateway.
 */
@Entity
@Table(name = "payment_gateway")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "paymentgateway")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentGateway implements Serializable {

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
    @Size(max = 50)
    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "supported_currencies")
    private String supportedCurrencies;

    @Column(name = "supported_countries")
    private String supportedCountries;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "website_url")
    private String websiteUrl;

    @Size(max = 20)
    @Column(name = "api_version", length = 20)
    private String apiVersion;

    @Column(name = "test_mode")
    private Boolean testMode;

    @Column(name = "configuration")
    private String configuration;

    @Size(max = 100)
    @Column(name = "processing_time", length = 100)
    private String processingTime;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "global_fees")
    private String globalFees;

    @Column(name = "requires_ssl")
    private Boolean requiresSsl;

    @Column(name = "webhook_url")
    private String webhookUrl;

    @Size(max = 255)
    @Column(name = "support_email", length = 255)
    private String supportEmail;

    @Size(max = 50)
    @Column(name = "support_phone", length = 50)
    private String supportPhone;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "gateway")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "country", "state", "city", "paymentMethodType", "gateway" }, allowSetters = true)
    private Set<RegionalPaymentMethod> supportedMethods = new HashSet<>();

    @OneToMany(mappedBy = "gateway")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "order", "gateway", "paymentMethodType" }, allowSetters = true)
    private Set<Payment> payments = new HashSet<>();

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

    public PaymentGateway id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public PaymentGateway name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public PaymentGateway code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return this.description;
    }

    public PaymentGateway description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public PaymentGateway isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getSupportedCurrencies() {
        return this.supportedCurrencies;
    }

    public PaymentGateway supportedCurrencies(String supportedCurrencies) {
        this.setSupportedCurrencies(supportedCurrencies);
        return this;
    }

    public void setSupportedCurrencies(String supportedCurrencies) {
        this.supportedCurrencies = supportedCurrencies;
    }

    public String getSupportedCountries() {
        return this.supportedCountries;
    }

    public PaymentGateway supportedCountries(String supportedCountries) {
        this.setSupportedCountries(supportedCountries);
        return this;
    }

    public void setSupportedCountries(String supportedCountries) {
        this.supportedCountries = supportedCountries;
    }

    public String getLogoUrl() {
        return this.logoUrl;
    }

    public PaymentGateway logoUrl(String logoUrl) {
        this.setLogoUrl(logoUrl);
        return this;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getWebsiteUrl() {
        return this.websiteUrl;
    }

    public PaymentGateway websiteUrl(String websiteUrl) {
        this.setWebsiteUrl(websiteUrl);
        return this;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getApiVersion() {
        return this.apiVersion;
    }

    public PaymentGateway apiVersion(String apiVersion) {
        this.setApiVersion(apiVersion);
        return this;
    }

    public void setApiVersion(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    public Boolean getTestMode() {
        return this.testMode;
    }

    public PaymentGateway testMode(Boolean testMode) {
        this.setTestMode(testMode);
        return this;
    }

    public void setTestMode(Boolean testMode) {
        this.testMode = testMode;
    }

    public String getConfiguration() {
        return this.configuration;
    }

    public PaymentGateway configuration(String configuration) {
        this.setConfiguration(configuration);
        return this;
    }

    public void setConfiguration(String configuration) {
        this.configuration = configuration;
    }

    public String getProcessingTime() {
        return this.processingTime;
    }

    public PaymentGateway processingTime(String processingTime) {
        this.setProcessingTime(processingTime);
        return this;
    }

    public void setProcessingTime(String processingTime) {
        this.processingTime = processingTime;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public PaymentGateway sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getGlobalFees() {
        return this.globalFees;
    }

    public PaymentGateway globalFees(String globalFees) {
        this.setGlobalFees(globalFees);
        return this;
    }

    public void setGlobalFees(String globalFees) {
        this.globalFees = globalFees;
    }

    public Boolean getRequiresSsl() {
        return this.requiresSsl;
    }

    public PaymentGateway requiresSsl(Boolean requiresSsl) {
        this.setRequiresSsl(requiresSsl);
        return this;
    }

    public void setRequiresSsl(Boolean requiresSsl) {
        this.requiresSsl = requiresSsl;
    }

    public String getWebhookUrl() {
        return this.webhookUrl;
    }

    public PaymentGateway webhookUrl(String webhookUrl) {
        this.setWebhookUrl(webhookUrl);
        return this;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public String getSupportEmail() {
        return this.supportEmail;
    }

    public PaymentGateway supportEmail(String supportEmail) {
        this.setSupportEmail(supportEmail);
        return this;
    }

    public void setSupportEmail(String supportEmail) {
        this.supportEmail = supportEmail;
    }

    public String getSupportPhone() {
        return this.supportPhone;
    }

    public PaymentGateway supportPhone(String supportPhone) {
        this.setSupportPhone(supportPhone);
        return this;
    }

    public void setSupportPhone(String supportPhone) {
        this.supportPhone = supportPhone;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public PaymentGateway createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public PaymentGateway modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<RegionalPaymentMethod> getSupportedMethods() {
        return this.supportedMethods;
    }

    public void setSupportedMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        if (this.supportedMethods != null) {
            this.supportedMethods.forEach(i -> i.setGateway(null));
        }
        if (regionalPaymentMethods != null) {
            regionalPaymentMethods.forEach(i -> i.setGateway(this));
        }
        this.supportedMethods = regionalPaymentMethods;
    }

    public PaymentGateway supportedMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        this.setSupportedMethods(regionalPaymentMethods);
        return this;
    }

    public PaymentGateway addSupportedMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.supportedMethods.add(regionalPaymentMethod);
        regionalPaymentMethod.setGateway(this);
        return this;
    }

    public PaymentGateway removeSupportedMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.supportedMethods.remove(regionalPaymentMethod);
        regionalPaymentMethod.setGateway(null);
        return this;
    }

    public Set<Payment> getPayments() {
        return this.payments;
    }

    public void setPayments(Set<Payment> payments) {
        if (this.payments != null) {
            this.payments.forEach(i -> i.setGateway(null));
        }
        if (payments != null) {
            payments.forEach(i -> i.setGateway(this));
        }
        this.payments = payments;
    }

    public PaymentGateway payments(Set<Payment> payments) {
        this.setPayments(payments);
        return this;
    }

    public PaymentGateway addPayments(Payment payment) {
        this.payments.add(payment);
        payment.setGateway(this);
        return this;
    }

    public PaymentGateway removePayments(Payment payment) {
        this.payments.remove(payment);
        payment.setGateway(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public PaymentGateway createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public PaymentGateway modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public PaymentGateway country(Country country) {
        this.setCountry(country);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentGateway)) {
            return false;
        }
        return id != null && id.equals(((PaymentGateway) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentGateway{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", description='" + getDescription() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", supportedCurrencies='" + getSupportedCurrencies() + "'" +
            ", supportedCountries='" + getSupportedCountries() + "'" +
            ", logoUrl='" + getLogoUrl() + "'" +
            ", websiteUrl='" + getWebsiteUrl() + "'" +
            ", apiVersion='" + getApiVersion() + "'" +
            ", testMode='" + getTestMode() + "'" +
            ", configuration='" + getConfiguration() + "'" +
            ", processingTime='" + getProcessingTime() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", globalFees='" + getGlobalFees() + "'" +
            ", requiresSsl='" + getRequiresSsl() + "'" +
            ", webhookUrl='" + getWebhookUrl() + "'" +
            ", supportEmail='" + getSupportEmail() + "'" +
            ", supportPhone='" + getSupportPhone() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
