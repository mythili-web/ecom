package com.ecom.service.dto;

import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.domain.enumeration.OtpType;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.OtpVerification} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OtpVerificationDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String identifier;

    @NotNull
    @Size(max = 10)
    private String otp;

    @NotNull
    private OtpType otpType;

    @NotNull
    private OtpPurpose purpose;

    @NotNull
    private Boolean isUsed;

    @Min(value = 0)
    private Integer attemptsCount;

    @Min(value = 1)
    @Max(value = 10)
    private Integer maxAttempts;

    @NotNull
    private Instant generatedAt;

    @NotNull
    private Instant expiresAt;

    private Instant verifiedAt;

    @Size(max = 45)
    private String ipAddress;

    @Size(max = 500)
    private String userAgent;

    @Size(max = 100)
    private String deviceFingerprint;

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

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public OtpType getOtpType() {
        return otpType;
    }

    public void setOtpType(OtpType otpType) {
        this.otpType = otpType;
    }

    public OtpPurpose getPurpose() {
        return purpose;
    }

    public void setPurpose(OtpPurpose purpose) {
        this.purpose = purpose;
    }

    public Boolean getIsUsed() {
        return isUsed;
    }

    public void setIsUsed(Boolean isUsed) {
        this.isUsed = isUsed;
    }

    public Integer getAttemptsCount() {
        return attemptsCount;
    }

    public void setAttemptsCount(Integer attemptsCount) {
        this.attemptsCount = attemptsCount;
    }

    public Integer getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(Integer maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(Instant verifiedAt) {
        this.verifiedAt = verifiedAt;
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

    public String getDeviceFingerprint() {
        return deviceFingerprint;
    }

    public void setDeviceFingerprint(String deviceFingerprint) {
        this.deviceFingerprint = deviceFingerprint;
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
        if (!(o instanceof OtpVerificationDTO)) {
            return false;
        }

        OtpVerificationDTO otpVerificationDTO = (OtpVerificationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, otpVerificationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OtpVerificationDTO{" +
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
            ", country=" + getCountry() +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", user=" + getUser() +
            "}";
    }
}
