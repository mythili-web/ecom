package com.ecom.domain;

import com.ecom.domain.enumeration.ServiceQuality;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Pincode.
 */
@Entity
@Table(name = "pincode")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "pincode")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Pincode implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 20)
    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    @Size(max = 200)
    @Column(name = "area", length = 200)
    private String area;

    @Size(max = 100)
    @Column(name = "district", length = 100)
    private String district;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @NotNull
    @Column(name = "delivery_available", nullable = false)
    private Boolean deliveryAvailable;

    @Column(name = "express_delivery_available")
    private Boolean expressDeliveryAvailable;

    @Column(name = "same_day_delivery_available")
    private Boolean sameDayDeliveryAvailable;

    @NotNull
    @Column(name = "cod_available", nullable = false)
    private Boolean codAvailable;

    @Min(value = 1)
    @Max(value = 30)
    @Column(name = "standard_delivery_days")
    private Integer standardDeliveryDays;

    @Min(value = 1)
    @Max(value = 7)
    @Column(name = "express_delivery_days")
    private Integer expressDeliveryDays;

    @Size(max = 10)
    @Column(name = "same_day_delivery_cutoff", length = 10)
    private String sameDayDeliveryCutoff;

    @Column(name = "is_urban")
    private Boolean isUrban;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "service_level", nullable = false)
    private ServiceQuality serviceLevel;

    @Size(max = 100)
    @Column(name = "last_mile_partner", length = 100)
    private String lastMilePartner;

    @DecimalMin(value = "0")
    @Column(name = "hub_distance")
    private Double hubDistance;

    @DecimalMin(value = "0")
    @Column(name = "standard_delivery_charge", precision = 21, scale = 2)
    private BigDecimal standardDeliveryCharge;

    @DecimalMin(value = "0")
    @Column(name = "express_delivery_charge", precision = 21, scale = 2)
    private BigDecimal expressDeliveryCharge;

    @DecimalMin(value = "0")
    @Column(name = "same_day_delivery_charge", precision = 21, scale = 2)
    private BigDecimal sameDayDeliveryCharge;

    @DecimalMin(value = "0")
    @Column(name = "free_delivery_threshold", precision = 21, scale = 2)
    private BigDecimal freeDeliveryThreshold;

    @DecimalMin(value = "0")
    @Column(name = "cod_charge", precision = 21, scale = 2)
    private BigDecimal codCharge;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Size(max = 1000)
    @Column(name = "delivery_restrictions", length = 1000)
    private String deliveryRestrictions;

    @Size(max = 1000)
    @Column(name = "special_instructions", length = 1000)
    private String specialInstructions;

    @Column(name = "blacklisted_categories")
    private String blacklistedCategories;

    @Column(name = "holiday_delivery")
    private Boolean holidayDelivery;

    @Column(name = "weekend_delivery")
    private Boolean weekendDelivery;

    @Column(name = "delivery_time_slots")
    private String deliveryTimeSlots;

    @Column(name = "high_risk_area")
    private Boolean highRiskArea;

    @DecimalMin(value = "0")
    @Column(name = "security_deposit", precision = 21, scale = 2)
    private BigDecimal securityDeposit;

    @Column(name = "verification_required")
    private Boolean verificationRequired;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    @Column(name = "average_delivery_rating")
    private Double averageDeliveryRating;

    @Min(value = 0)
    @Column(name = "delivery_attempts")
    private Integer deliveryAttempts;

    @Min(value = 0)
    @Column(name = "successful_deliveries")
    private Integer successfulDeliveries;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "rto_rate")
    private Double rtoRate;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "customer_complaint_rate")
    private Double customerComplaintRate;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "regionalPaymentMethods", "productAvailabilities", "regionalInventories", "pincodes", "createdBy", "modifiedBy", "state",
        },
        allowSetters = true
    )
    private City city;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Pincode id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public Pincode code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getArea() {
        return this.area;
    }

    public Pincode area(String area) {
        this.setArea(area);
        return this;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getDistrict() {
        return this.district;
    }

    public Pincode district(String district) {
        this.setDistrict(district);
        return this;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public Pincode isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getDeliveryAvailable() {
        return this.deliveryAvailable;
    }

    public Pincode deliveryAvailable(Boolean deliveryAvailable) {
        this.setDeliveryAvailable(deliveryAvailable);
        return this;
    }

    public void setDeliveryAvailable(Boolean deliveryAvailable) {
        this.deliveryAvailable = deliveryAvailable;
    }

    public Boolean getExpressDeliveryAvailable() {
        return this.expressDeliveryAvailable;
    }

    public Pincode expressDeliveryAvailable(Boolean expressDeliveryAvailable) {
        this.setExpressDeliveryAvailable(expressDeliveryAvailable);
        return this;
    }

    public void setExpressDeliveryAvailable(Boolean expressDeliveryAvailable) {
        this.expressDeliveryAvailable = expressDeliveryAvailable;
    }

    public Boolean getSameDayDeliveryAvailable() {
        return this.sameDayDeliveryAvailable;
    }

    public Pincode sameDayDeliveryAvailable(Boolean sameDayDeliveryAvailable) {
        this.setSameDayDeliveryAvailable(sameDayDeliveryAvailable);
        return this;
    }

    public void setSameDayDeliveryAvailable(Boolean sameDayDeliveryAvailable) {
        this.sameDayDeliveryAvailable = sameDayDeliveryAvailable;
    }

    public Boolean getCodAvailable() {
        return this.codAvailable;
    }

    public Pincode codAvailable(Boolean codAvailable) {
        this.setCodAvailable(codAvailable);
        return this;
    }

    public void setCodAvailable(Boolean codAvailable) {
        this.codAvailable = codAvailable;
    }

    public Integer getStandardDeliveryDays() {
        return this.standardDeliveryDays;
    }

    public Pincode standardDeliveryDays(Integer standardDeliveryDays) {
        this.setStandardDeliveryDays(standardDeliveryDays);
        return this;
    }

    public void setStandardDeliveryDays(Integer standardDeliveryDays) {
        this.standardDeliveryDays = standardDeliveryDays;
    }

    public Integer getExpressDeliveryDays() {
        return this.expressDeliveryDays;
    }

    public Pincode expressDeliveryDays(Integer expressDeliveryDays) {
        this.setExpressDeliveryDays(expressDeliveryDays);
        return this;
    }

    public void setExpressDeliveryDays(Integer expressDeliveryDays) {
        this.expressDeliveryDays = expressDeliveryDays;
    }

    public String getSameDayDeliveryCutoff() {
        return this.sameDayDeliveryCutoff;
    }

    public Pincode sameDayDeliveryCutoff(String sameDayDeliveryCutoff) {
        this.setSameDayDeliveryCutoff(sameDayDeliveryCutoff);
        return this;
    }

    public void setSameDayDeliveryCutoff(String sameDayDeliveryCutoff) {
        this.sameDayDeliveryCutoff = sameDayDeliveryCutoff;
    }

    public Boolean getIsUrban() {
        return this.isUrban;
    }

    public Pincode isUrban(Boolean isUrban) {
        this.setIsUrban(isUrban);
        return this;
    }

    public void setIsUrban(Boolean isUrban) {
        this.isUrban = isUrban;
    }

    public ServiceQuality getServiceLevel() {
        return this.serviceLevel;
    }

    public Pincode serviceLevel(ServiceQuality serviceLevel) {
        this.setServiceLevel(serviceLevel);
        return this;
    }

    public void setServiceLevel(ServiceQuality serviceLevel) {
        this.serviceLevel = serviceLevel;
    }

    public String getLastMilePartner() {
        return this.lastMilePartner;
    }

    public Pincode lastMilePartner(String lastMilePartner) {
        this.setLastMilePartner(lastMilePartner);
        return this;
    }

    public void setLastMilePartner(String lastMilePartner) {
        this.lastMilePartner = lastMilePartner;
    }

    public Double getHubDistance() {
        return this.hubDistance;
    }

    public Pincode hubDistance(Double hubDistance) {
        this.setHubDistance(hubDistance);
        return this;
    }

    public void setHubDistance(Double hubDistance) {
        this.hubDistance = hubDistance;
    }

    public BigDecimal getStandardDeliveryCharge() {
        return this.standardDeliveryCharge;
    }

    public Pincode standardDeliveryCharge(BigDecimal standardDeliveryCharge) {
        this.setStandardDeliveryCharge(standardDeliveryCharge);
        return this;
    }

    public void setStandardDeliveryCharge(BigDecimal standardDeliveryCharge) {
        this.standardDeliveryCharge = standardDeliveryCharge;
    }

    public BigDecimal getExpressDeliveryCharge() {
        return this.expressDeliveryCharge;
    }

    public Pincode expressDeliveryCharge(BigDecimal expressDeliveryCharge) {
        this.setExpressDeliveryCharge(expressDeliveryCharge);
        return this;
    }

    public void setExpressDeliveryCharge(BigDecimal expressDeliveryCharge) {
        this.expressDeliveryCharge = expressDeliveryCharge;
    }

    public BigDecimal getSameDayDeliveryCharge() {
        return this.sameDayDeliveryCharge;
    }

    public Pincode sameDayDeliveryCharge(BigDecimal sameDayDeliveryCharge) {
        this.setSameDayDeliveryCharge(sameDayDeliveryCharge);
        return this;
    }

    public void setSameDayDeliveryCharge(BigDecimal sameDayDeliveryCharge) {
        this.sameDayDeliveryCharge = sameDayDeliveryCharge;
    }

    public BigDecimal getFreeDeliveryThreshold() {
        return this.freeDeliveryThreshold;
    }

    public Pincode freeDeliveryThreshold(BigDecimal freeDeliveryThreshold) {
        this.setFreeDeliveryThreshold(freeDeliveryThreshold);
        return this;
    }

    public void setFreeDeliveryThreshold(BigDecimal freeDeliveryThreshold) {
        this.freeDeliveryThreshold = freeDeliveryThreshold;
    }

    public BigDecimal getCodCharge() {
        return this.codCharge;
    }

    public Pincode codCharge(BigDecimal codCharge) {
        this.setCodCharge(codCharge);
        return this;
    }

    public void setCodCharge(BigDecimal codCharge) {
        this.codCharge = codCharge;
    }

    public Double getLatitude() {
        return this.latitude;
    }

    public Pincode latitude(Double latitude) {
        this.setLatitude(latitude);
        return this;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return this.longitude;
    }

    public Pincode longitude(Double longitude) {
        this.setLongitude(longitude);
        return this;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getDeliveryRestrictions() {
        return this.deliveryRestrictions;
    }

    public Pincode deliveryRestrictions(String deliveryRestrictions) {
        this.setDeliveryRestrictions(deliveryRestrictions);
        return this;
    }

    public void setDeliveryRestrictions(String deliveryRestrictions) {
        this.deliveryRestrictions = deliveryRestrictions;
    }

    public String getSpecialInstructions() {
        return this.specialInstructions;
    }

    public Pincode specialInstructions(String specialInstructions) {
        this.setSpecialInstructions(specialInstructions);
        return this;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getBlacklistedCategories() {
        return this.blacklistedCategories;
    }

    public Pincode blacklistedCategories(String blacklistedCategories) {
        this.setBlacklistedCategories(blacklistedCategories);
        return this;
    }

    public void setBlacklistedCategories(String blacklistedCategories) {
        this.blacklistedCategories = blacklistedCategories;
    }

    public Boolean getHolidayDelivery() {
        return this.holidayDelivery;
    }

    public Pincode holidayDelivery(Boolean holidayDelivery) {
        this.setHolidayDelivery(holidayDelivery);
        return this;
    }

    public void setHolidayDelivery(Boolean holidayDelivery) {
        this.holidayDelivery = holidayDelivery;
    }

    public Boolean getWeekendDelivery() {
        return this.weekendDelivery;
    }

    public Pincode weekendDelivery(Boolean weekendDelivery) {
        this.setWeekendDelivery(weekendDelivery);
        return this;
    }

    public void setWeekendDelivery(Boolean weekendDelivery) {
        this.weekendDelivery = weekendDelivery;
    }

    public String getDeliveryTimeSlots() {
        return this.deliveryTimeSlots;
    }

    public Pincode deliveryTimeSlots(String deliveryTimeSlots) {
        this.setDeliveryTimeSlots(deliveryTimeSlots);
        return this;
    }

    public void setDeliveryTimeSlots(String deliveryTimeSlots) {
        this.deliveryTimeSlots = deliveryTimeSlots;
    }

    public Boolean getHighRiskArea() {
        return this.highRiskArea;
    }

    public Pincode highRiskArea(Boolean highRiskArea) {
        this.setHighRiskArea(highRiskArea);
        return this;
    }

    public void setHighRiskArea(Boolean highRiskArea) {
        this.highRiskArea = highRiskArea;
    }

    public BigDecimal getSecurityDeposit() {
        return this.securityDeposit;
    }

    public Pincode securityDeposit(BigDecimal securityDeposit) {
        this.setSecurityDeposit(securityDeposit);
        return this;
    }

    public void setSecurityDeposit(BigDecimal securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public Boolean getVerificationRequired() {
        return this.verificationRequired;
    }

    public Pincode verificationRequired(Boolean verificationRequired) {
        this.setVerificationRequired(verificationRequired);
        return this;
    }

    public void setVerificationRequired(Boolean verificationRequired) {
        this.verificationRequired = verificationRequired;
    }

    public Double getAverageDeliveryRating() {
        return this.averageDeliveryRating;
    }

    public Pincode averageDeliveryRating(Double averageDeliveryRating) {
        this.setAverageDeliveryRating(averageDeliveryRating);
        return this;
    }

    public void setAverageDeliveryRating(Double averageDeliveryRating) {
        this.averageDeliveryRating = averageDeliveryRating;
    }

    public Integer getDeliveryAttempts() {
        return this.deliveryAttempts;
    }

    public Pincode deliveryAttempts(Integer deliveryAttempts) {
        this.setDeliveryAttempts(deliveryAttempts);
        return this;
    }

    public void setDeliveryAttempts(Integer deliveryAttempts) {
        this.deliveryAttempts = deliveryAttempts;
    }

    public Integer getSuccessfulDeliveries() {
        return this.successfulDeliveries;
    }

    public Pincode successfulDeliveries(Integer successfulDeliveries) {
        this.setSuccessfulDeliveries(successfulDeliveries);
        return this;
    }

    public void setSuccessfulDeliveries(Integer successfulDeliveries) {
        this.successfulDeliveries = successfulDeliveries;
    }

    public Double getRtoRate() {
        return this.rtoRate;
    }

    public Pincode rtoRate(Double rtoRate) {
        this.setRtoRate(rtoRate);
        return this;
    }

    public void setRtoRate(Double rtoRate) {
        this.rtoRate = rtoRate;
    }

    public Double getCustomerComplaintRate() {
        return this.customerComplaintRate;
    }

    public Pincode customerComplaintRate(Double customerComplaintRate) {
        this.setCustomerComplaintRate(customerComplaintRate);
        return this;
    }

    public void setCustomerComplaintRate(Double customerComplaintRate) {
        this.customerComplaintRate = customerComplaintRate;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Pincode createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Pincode modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public Pincode createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public Pincode modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public City getCity() {
        return this.city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public Pincode city(City city) {
        this.setCity(city);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pincode)) {
            return false;
        }
        return id != null && id.equals(((Pincode) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Pincode{" +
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
            "}";
    }
}
