package com.ecom.domain;

import com.ecom.domain.enumeration.AuthMethod;
import com.ecom.domain.enumeration.AuthStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A AuthenticationLog.
 */
@Entity
@Table(name = "authentication_log")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "authenticationlog")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AuthenticationLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "username", length = 100, nullable = false)
    private String username;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "auth_method", nullable = false)
    private AuthMethod authMethod;

    @Size(max = 50)
    @Column(name = "provider", length = 50)
    private String provider;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AuthStatus status;

    @Size(max = 45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Size(max = 500)
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Size(max = 200)
    @Column(name = "location", length = 200)
    private String location;

    @Size(max = 500)
    @Column(name = "device_info", length = 500)
    private String deviceInfo;

    @Size(max = 200)
    @Column(name = "failure_reason", length = 200)
    private String failureReason;

    @Size(max = 100)
    @Column(name = "session_id", length = 100)
    private String sessionId;

    @NotNull
    @Column(name = "attempted_at", nullable = false)
    private Instant attemptedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @NotNull
    @Column(name = "is_successful", nullable = false)
    private Boolean isSuccessful;

    @Column(name = "two_factor_used")
    private Boolean twoFactorUsed;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "risk_score")
    private Double riskScore;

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

    public AuthenticationLog id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return this.username;
    }

    public AuthenticationLog username(String username) {
        this.setUsername(username);
        return this;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public AuthMethod getAuthMethod() {
        return this.authMethod;
    }

    public AuthenticationLog authMethod(AuthMethod authMethod) {
        this.setAuthMethod(authMethod);
        return this;
    }

    public void setAuthMethod(AuthMethod authMethod) {
        this.authMethod = authMethod;
    }

    public String getProvider() {
        return this.provider;
    }

    public AuthenticationLog provider(String provider) {
        this.setProvider(provider);
        return this;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public AuthStatus getStatus() {
        return this.status;
    }

    public AuthenticationLog status(AuthStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(AuthStatus status) {
        this.status = status;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public AuthenticationLog ipAddress(String ipAddress) {
        this.setIpAddress(ipAddress);
        return this;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public AuthenticationLog userAgent(String userAgent) {
        this.setUserAgent(userAgent);
        return this;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getLocation() {
        return this.location;
    }

    public AuthenticationLog location(String location) {
        this.setLocation(location);
        return this;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDeviceInfo() {
        return this.deviceInfo;
    }

    public AuthenticationLog deviceInfo(String deviceInfo) {
        this.setDeviceInfo(deviceInfo);
        return this;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getFailureReason() {
        return this.failureReason;
    }

    public AuthenticationLog failureReason(String failureReason) {
        this.setFailureReason(failureReason);
        return this;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public String getSessionId() {
        return this.sessionId;
    }

    public AuthenticationLog sessionId(String sessionId) {
        this.setSessionId(sessionId);
        return this;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Instant getAttemptedAt() {
        return this.attemptedAt;
    }

    public AuthenticationLog attemptedAt(Instant attemptedAt) {
        this.setAttemptedAt(attemptedAt);
        return this;
    }

    public void setAttemptedAt(Instant attemptedAt) {
        this.attemptedAt = attemptedAt;
    }

    public Instant getCompletedAt() {
        return this.completedAt;
    }

    public AuthenticationLog completedAt(Instant completedAt) {
        this.setCompletedAt(completedAt);
        return this;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Boolean getIsSuccessful() {
        return this.isSuccessful;
    }

    public AuthenticationLog isSuccessful(Boolean isSuccessful) {
        this.setIsSuccessful(isSuccessful);
        return this;
    }

    public void setIsSuccessful(Boolean isSuccessful) {
        this.isSuccessful = isSuccessful;
    }

    public Boolean getTwoFactorUsed() {
        return this.twoFactorUsed;
    }

    public AuthenticationLog twoFactorUsed(Boolean twoFactorUsed) {
        this.setTwoFactorUsed(twoFactorUsed);
        return this;
    }

    public void setTwoFactorUsed(Boolean twoFactorUsed) {
        this.twoFactorUsed = twoFactorUsed;
    }

    public Double getRiskScore() {
        return this.riskScore;
    }

    public AuthenticationLog riskScore(Double riskScore) {
        this.setRiskScore(riskScore);
        return this;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public AuthenticationLog createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public AuthenticationLog modifiedDate(Instant modifiedDate) {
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

    public AuthenticationLog country(Country country) {
        this.setCountry(country);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public AuthenticationLog createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public AuthenticationLog modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public AuthenticationLog user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AuthenticationLog)) {
            return false;
        }
        return id != null && id.equals(((AuthenticationLog) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AuthenticationLog{" +
            "id=" + getId() +
            ", username='" + getUsername() + "'" +
            ", authMethod='" + getAuthMethod() + "'" +
            ", provider='" + getProvider() + "'" +
            ", status='" + getStatus() + "'" +
            ", ipAddress='" + getIpAddress() + "'" +
            ", userAgent='" + getUserAgent() + "'" +
            ", location='" + getLocation() + "'" +
            ", deviceInfo='" + getDeviceInfo() + "'" +
            ", failureReason='" + getFailureReason() + "'" +
            ", sessionId='" + getSessionId() + "'" +
            ", attemptedAt='" + getAttemptedAt() + "'" +
            ", completedAt='" + getCompletedAt() + "'" +
            ", isSuccessful='" + getIsSuccessful() + "'" +
            ", twoFactorUsed='" + getTwoFactorUsed() + "'" +
            ", riskScore=" + getRiskScore() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
