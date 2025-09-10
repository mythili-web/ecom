package com.ecom.service.dto;

import com.ecom.domain.enumeration.AuthMethod;
import com.ecom.domain.enumeration.AuthStatus;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.AuthenticationLog} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AuthenticationLogDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String username;

    @NotNull
    private AuthMethod authMethod;

    @Size(max = 50)
    private String provider;

    @NotNull
    private AuthStatus status;

    @Size(max = 45)
    private String ipAddress;

    @Size(max = 500)
    private String userAgent;

    @Size(max = 200)
    private String location;

    @Size(max = 500)
    private String deviceInfo;

    @Size(max = 200)
    private String failureReason;

    @Size(max = 100)
    private String sessionId;

    @NotNull
    private Instant attemptedAt;

    private Instant completedAt;

    @NotNull
    private Boolean isSuccessful;

    private Boolean twoFactorUsed;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double riskScore;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private CountryDTO country;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private UserProfileDTO user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public AuthMethod getAuthMethod() {
        return authMethod;
    }

    public void setAuthMethod(AuthMethod authMethod) {
        this.authMethod = authMethod;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public AuthStatus getStatus() {
        return status;
    }

    public void setStatus(AuthStatus status) {
        this.status = status;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Instant getAttemptedAt() {
        return attemptedAt;
    }

    public void setAttemptedAt(Instant attemptedAt) {
        this.attemptedAt = attemptedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Boolean getIsSuccessful() {
        return isSuccessful;
    }

    public void setIsSuccessful(Boolean isSuccessful) {
        this.isSuccessful = isSuccessful;
    }

    public Boolean getTwoFactorUsed() {
        return twoFactorUsed;
    }

    public void setTwoFactorUsed(Boolean twoFactorUsed) {
        this.twoFactorUsed = twoFactorUsed;
    }

    public Double getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserDTO getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(UserDTO modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AuthenticationLogDTO)) {
            return false;
        }

        AuthenticationLogDTO authenticationLogDTO = (AuthenticationLogDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, authenticationLogDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AuthenticationLogDTO{" +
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
            ", country=" + getCountry() +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", user=" + getUser() +
            "}";
    }
}
