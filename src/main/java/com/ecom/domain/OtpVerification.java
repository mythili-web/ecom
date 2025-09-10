package com.ecom.domain;

import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.domain.enumeration.OtpType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A OtpVerification.
 */
@Entity
@Table(name = "otp_verification")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "otpverification")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OtpVerification implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "identifier", length = 100, nullable = false)
    private String identifier;

    @NotNull
    @Size(max = 10)
    @Column(name = "otp", length = 10, nullable = false)
    private String otp;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "otp_type", nullable = false)
    private OtpType otpType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false)
    private OtpPurpose purpose;

    @NotNull
    @Column(name = "is_used", nullable = false)
    private Boolean isUsed;

    @Min(value = 0)
    @Column(name = "attempts_count")
    private Integer attemptsCount;

    @Min(value = 1)
    @Max(value = 10)
    @Column(name = "max_attempts")
    private Integer maxAttempts;

    @NotNull
    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    @NotNull
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Size(max = 45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Size(max = 500)
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Size(max = 100)
    @Column(name = "device_fingerprint", length = 100)
    private String deviceFingerprint;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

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

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public OtpVerification id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdentifier() {
        return this.identifier;
    }

    public OtpVerification identifier(String identifier) {
        this.setIdentifier(identifier);
        return this;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getOtp() {
        return this.otp;
    }

    public OtpVerification otp(String otp) {
        this.setOtp(otp);
        return this;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public OtpType getOtpType() {
        return this.otpType;
    }

    public OtpVerification otpType(OtpType otpType) {
        this.setOtpType(otpType);
        return this;
    }

    public void setOtpType(OtpType otpType) {
        this.otpType = otpType;
    }

    public OtpPurpose getPurpose() {
        return this.purpose;
    }

    public OtpVerification purpose(OtpPurpose purpose) {
        this.setPurpose(purpose);
        return this;
    }

    public void setPurpose(OtpPurpose purpose) {
        this.purpose = purpose;
    }

    public Boolean getIsUsed() {
        return this.isUsed;
    }

    public OtpVerification isUsed(Boolean isUsed) {
        this.setIsUsed(isUsed);
        return this;
    }

    public void setIsUsed(Boolean isUsed) {
        this.isUsed = isUsed;
    }

    public Integer getAttemptsCount() {
        return this.attemptsCount;
    }

    public OtpVerification attemptsCount(Integer attemptsCount) {
        this.setAttemptsCount(attemptsCount);
        return this;
    }

    public void setAttemptsCount(Integer attemptsCount) {
        this.attemptsCount = attemptsCount;
    }

    public Integer getMaxAttempts() {
        return this.maxAttempts;
    }

    public OtpVerification maxAttempts(Integer maxAttempts) {
        this.setMaxAttempts(maxAttempts);
        return this;
    }

    public void setMaxAttempts(Integer maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public Instant getGeneratedAt() {
        return this.generatedAt;
    }

    public OtpVerification generatedAt(Instant generatedAt) {
        this.setGeneratedAt(generatedAt);
        return this;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Instant getExpiresAt() {
        return this.expiresAt;
    }

    public OtpVerification expiresAt(Instant expiresAt) {
        this.setExpiresAt(expiresAt);
        return this;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getVerifiedAt() {
        return this.verifiedAt;
    }

    public OtpVerification verifiedAt(Instant verifiedAt) {
        this.setVerifiedAt(verifiedAt);
        return this;
    }

    public void setVerifiedAt(Instant verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public OtpVerification ipAddress(String ipAddress) {
        this.setIpAddress(ipAddress);
        return this;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public OtpVerification userAgent(String userAgent) {
        this.setUserAgent(userAgent);
        return this;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getDeviceFingerprint() {
        return this.deviceFingerprint;
    }

    public OtpVerification deviceFingerprint(String deviceFingerprint) {
        this.setDeviceFingerprint(deviceFingerprint);
        return this;
    }

    public void setDeviceFingerprint(String deviceFingerprint) {
        this.deviceFingerprint = deviceFingerprint;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public OtpVerification createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public OtpVerification modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public OtpVerification country(Country country) {
        this.setCountry(country);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public OtpVerification createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public OtpVerification modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public OtpVerification user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OtpVerification)) {
            return false;
        }
        return id != null && id.equals(((OtpVerification) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OtpVerification{" +
            "id=" + getId() +
            ", identifier='" + getIdentifier() + "'" +
            ", otp='" + getOtp() + "'" +
            ", otpType='" + getOtpType() + "'" +
            ", purpose='" + getPurpose() + "'" +
            ", isUsed='" + getIsUsed() + "'" +
            ", attemptsCount=" + getAttemptsCount() +
            ", maxAttempts=" + getMaxAttempts() +
            ", generatedAt='" + getGeneratedAt() + "'" +
            ", expiresAt='" + getExpiresAt() + "'" +
            ", verifiedAt='" + getVerifiedAt() + "'" +
            ", ipAddress='" + getIpAddress() + "'" +
            ", userAgent='" + getUserAgent() + "'" +
            ", deviceFingerprint='" + getDeviceFingerprint() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
