package com.ecom.service.dto;

import com.ecom.domain.enumeration.ServiceQuality;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.Pincode} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PincodeDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 20)
    private String code;

    @Size(max = 200)
    private String area;

    @Size(max = 100)
    private String district;

    @NotNull
    private Boolean isActive;

    @NotNull
    private Boolean deliveryAvailable;

    private Boolean expressDeliveryAvailable;

    private Boolean sameDayDeliveryAvailable;

    @NotNull
    private Boolean codAvailable;

    @Min(value = 1)
    @Max(value = 30)
    private Integer standardDeliveryDays;

    @Min(value = 1)
    @Max(value = 7)
    private Integer expressDeliveryDays;

    @Size(max = 10)
    private String sameDayDeliveryCutoff;

    private Boolean isUrban;

    @NotNull
    private ServiceQuality serviceLevel;

    @Size(max = 100)
    private String lastMilePartner;

    @DecimalMin(value = "0")
    private Double hubDistance;

    @DecimalMin(value = "0")
    private BigDecimal standardDeliveryCharge;

    @DecimalMin(value = "0")
    private BigDecimal expressDeliveryCharge;

    @DecimalMin(value = "0")
    private BigDecimal sameDayDeliveryCharge;

    @DecimalMin(value = "0")
    private BigDecimal freeDeliveryThreshold;

    @DecimalMin(value = "0")
    private BigDecimal codCharge;

    private Double latitude;

    private Double longitude;

    @Size(max = 1000)
    private String deliveryRestrictions;

    @Size(max = 1000)
    private String specialInstructions;

    private String blacklistedCategories;

    private Boolean holidayDelivery;

    private Boolean weekendDelivery;

    private String deliveryTimeSlots;

    private Boolean highRiskArea;

    @DecimalMin(value = "0")
    private BigDecimal securityDeposit;

    private Boolean verificationRequired;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    private Double averageDeliveryRating;

    @Min(value = 0)
    private Integer deliveryAttempts;

    @Min(value = 0)
    private Integer successfulDeliveries;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double rtoRate;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double customerComplaintRate;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private CityDTO city;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getDeliveryAvailable() {
        return deliveryAvailable;
    }

    public void setDeliveryAvailable(Boolean deliveryAvailable) {
        this.deliveryAvailable = deliveryAvailable;
    }

    public Boolean getExpressDeliveryAvailable() {
        return expressDeliveryAvailable;
    }

    public void setExpressDeliveryAvailable(Boolean expressDeliveryAvailable) {
        this.expressDeliveryAvailable = expressDeliveryAvailable;
    }

    public Boolean getSameDayDeliveryAvailable() {
        return sameDayDeliveryAvailable;
    }

    public void setSameDayDeliveryAvailable(Boolean sameDayDeliveryAvailable) {
        this.sameDayDeliveryAvailable = sameDayDeliveryAvailable;
    }

    public Boolean getCodAvailable() {
        return codAvailable;
    }

    public void setCodAvailable(Boolean codAvailable) {
        this.codAvailable = codAvailable;
    }

    public Integer getStandardDeliveryDays() {
        return standardDeliveryDays;
    }

    public void setStandardDeliveryDays(Integer standardDeliveryDays) {
        this.standardDeliveryDays = standardDeliveryDays;
    }

    public Integer getExpressDeliveryDays() {
        return expressDeliveryDays;
    }

    public void setExpressDeliveryDays(Integer expressDeliveryDays) {
        this.expressDeliveryDays = expressDeliveryDays;
    }

    public String getSameDayDeliveryCutoff() {
        return sameDayDeliveryCutoff;
    }

    public void setSameDayDeliveryCutoff(String sameDayDeliveryCutoff) {
        this.sameDayDeliveryCutoff = sameDayDeliveryCutoff;
    }

    public Boolean getIsUrban() {
        return isUrban;
    }

    public void setIsUrban(Boolean isUrban) {
        this.isUrban = isUrban;
    }

    public ServiceQuality getServiceLevel() {
        return serviceLevel;
    }

    public void setServiceLevel(ServiceQuality serviceLevel) {
        this.serviceLevel = serviceLevel;
    }

    public String getLastMilePartner() {
        return lastMilePartner;
    }

    public void setLastMilePartner(String lastMilePartner) {
        this.lastMilePartner = lastMilePartner;
    }

    public Double getHubDistance() {
        return hubDistance;
    }

    public void setHubDistance(Double hubDistance) {
        this.hubDistance = hubDistance;
    }

    public BigDecimal getStandardDeliveryCharge() {
        return standardDeliveryCharge;
    }

    public void setStandardDeliveryCharge(BigDecimal standardDeliveryCharge) {
        this.standardDeliveryCharge = standardDeliveryCharge;
    }

    public BigDecimal getExpressDeliveryCharge() {
        return expressDeliveryCharge;
    }

    public void setExpressDeliveryCharge(BigDecimal expressDeliveryCharge) {
        this.expressDeliveryCharge = expressDeliveryCharge;
    }

    public BigDecimal getSameDayDeliveryCharge() {
        return sameDayDeliveryCharge;
    }

    public void setSameDayDeliveryCharge(BigDecimal sameDayDeliveryCharge) {
        this.sameDayDeliveryCharge = sameDayDeliveryCharge;
    }

    public BigDecimal getFreeDeliveryThreshold() {
        return freeDeliveryThreshold;
    }

    public void setFreeDeliveryThreshold(BigDecimal freeDeliveryThreshold) {
        this.freeDeliveryThreshold = freeDeliveryThreshold;
    }

    public BigDecimal getCodCharge() {
        return codCharge;
    }

    public void setCodCharge(BigDecimal codCharge) {
        this.codCharge = codCharge;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getDeliveryRestrictions() {
        return deliveryRestrictions;
    }

    public void setDeliveryRestrictions(String deliveryRestrictions) {
        this.deliveryRestrictions = deliveryRestrictions;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getBlacklistedCategories() {
        return blacklistedCategories;
    }

    public void setBlacklistedCategories(String blacklistedCategories) {
        this.blacklistedCategories = blacklistedCategories;
    }

    public Boolean getHolidayDelivery() {
        return holidayDelivery;
    }

    public void setHolidayDelivery(Boolean holidayDelivery) {
        this.holidayDelivery = holidayDelivery;
    }

    public Boolean getWeekendDelivery() {
        return weekendDelivery;
    }

    public void setWeekendDelivery(Boolean weekendDelivery) {
        this.weekendDelivery = weekendDelivery;
    }

    public String getDeliveryTimeSlots() {
        return deliveryTimeSlots;
    }

    public void setDeliveryTimeSlots(String deliveryTimeSlots) {
        this.deliveryTimeSlots = deliveryTimeSlots;
    }

    public Boolean getHighRiskArea() {
        return highRiskArea;
    }

    public void setHighRiskArea(Boolean highRiskArea) {
        this.highRiskArea = highRiskArea;
    }

    public BigDecimal getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(BigDecimal securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public Boolean getVerificationRequired() {
        return verificationRequired;
    }

    public void setVerificationRequired(Boolean verificationRequired) {
        this.verificationRequired = verificationRequired;
    }

    public Double getAverageDeliveryRating() {
        return averageDeliveryRating;
    }

    public void setAverageDeliveryRating(Double averageDeliveryRating) {
        this.averageDeliveryRating = averageDeliveryRating;
    }

    public Integer getDeliveryAttempts() {
        return deliveryAttempts;
    }

    public void setDeliveryAttempts(Integer deliveryAttempts) {
        this.deliveryAttempts = deliveryAttempts;
    }

    public Integer getSuccessfulDeliveries() {
        return successfulDeliveries;
    }

    public void setSuccessfulDeliveries(Integer successfulDeliveries) {
        this.successfulDeliveries = successfulDeliveries;
    }

    public Double getRtoRate() {
        return rtoRate;
    }

    public void setRtoRate(Double rtoRate) {
        this.rtoRate = rtoRate;
    }

    public Double getCustomerComplaintRate() {
        return customerComplaintRate;
    }

    public void setCustomerComplaintRate(Double customerComplaintRate) {
        this.customerComplaintRate = customerComplaintRate;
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

    public CityDTO getCity() {
        return city;
    }

    public void setCity(CityDTO city) {
        this.city = city;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PincodeDTO)) {
            return false;
        }

        PincodeDTO pincodeDTO = (PincodeDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, pincodeDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PincodeDTO{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", area='" + getArea() + "'" +
            ", district='" + getDistrict() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", deliveryAvailable='" + getDeliveryAvailable() + "'" +
            ", expressDeliveryAvailable='" + getExpressDeliveryAvailable() + "'" +
            ", sameDayDeliveryAvailable='" + getSameDayDeliveryAvailable() + "'" +
            ", codAvailable='" + getCodAvailable() + "'" +
            ", standardDeliveryDays=" + getStandardDeliveryDays() +
            ", expressDeliveryDays=" + getExpressDeliveryDays() +
            ", sameDayDeliveryCutoff='" + getSameDayDeliveryCutoff() + "'" +
            ", isUrban='" + getIsUrban() + "'" +
            ", serviceLevel='" + getServiceLevel() + "'" +
            ", lastMilePartner='" + getLastMilePartner() + "'" +
            ", hubDistance=" + getHubDistance() +
            ", standardDeliveryCharge=" + getStandardDeliveryCharge() +
            ", expressDeliveryCharge=" + getExpressDeliveryCharge() +
            ", sameDayDeliveryCharge=" + getSameDayDeliveryCharge() +
            ", freeDeliveryThreshold=" + getFreeDeliveryThreshold() +
            ", codCharge=" + getCodCharge() +
            ", latitude=" + getLatitude() +
            ", longitude=" + getLongitude() +
            ", deliveryRestrictions='" + getDeliveryRestrictions() + "'" +
            ", specialInstructions='" + getSpecialInstructions() + "'" +
            ", blacklistedCategories='" + getBlacklistedCategories() + "'" +
            ", holidayDelivery='" + getHolidayDelivery() + "'" +
            ", weekendDelivery='" + getWeekendDelivery() + "'" +
            ", deliveryTimeSlots='" + getDeliveryTimeSlots() + "'" +
            ", highRiskArea='" + getHighRiskArea() + "'" +
            ", securityDeposit=" + getSecurityDeposit() +
            ", verificationRequired='" + getVerificationRequired() + "'" +
            ", averageDeliveryRating=" + getAverageDeliveryRating() +
            ", deliveryAttempts=" + getDeliveryAttempts() +
            ", successfulDeliveries=" + getSuccessfulDeliveries() +
            ", rtoRate=" + getRtoRate() +
            ", customerComplaintRate=" + getCustomerComplaintRate() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", city=" + getCity() +
            "}";
    }
}
