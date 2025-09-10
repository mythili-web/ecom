package com.ecom.service.dto;

import com.ecom.domain.enumeration.BuildingType;
import com.ecom.domain.enumeration.DeliveryAttemptStatus;
import com.ecom.domain.enumeration.DeliveryFailureReason;
import com.ecom.domain.enumeration.DeliveryProofType;
import com.ecom.domain.enumeration.EscalationLevel;
import com.ecom.domain.enumeration.NotificationChannel;
import com.ecom.domain.enumeration.PackageCondition;
import com.ecom.domain.enumeration.TrafficCondition;
import com.ecom.domain.enumeration.WeatherCondition;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.DeliveryAttempt} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DeliveryAttemptDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 1)
    private Integer attemptNumber;

    @NotNull
    private LocalDate attemptDate;

    @Size(max = 10)
    private String attemptTime;

    @NotNull
    private DeliveryAttemptStatus status;

    @Size(max = 200)
    private String deliveryAgentName;

    @Size(max = 20)
    private String agentPhone;

    @Size(max = 20)
    private String vehicleNumber;

    @Size(max = 500)
    private String attemptLocation;

    @Size(max = 100)
    private String gpsCoordinates;

    private DeliveryFailureReason failureReason;

    @Size(max = 1000)
    private String failureDescription;

    private Boolean customerAvailable;

    @Min(value = 0)
    private Integer customerContactAttempts;

    private Boolean alternatePersonReceived;

    @Size(max = 200)
    private String alternatePersonName;

    @Size(max = 100)
    private String alternatePersonRelation;

    @Size(max = 50)
    private String alternatePersonId;

    private DeliveryProofType deliveryProofType;

    private String signatureImage;

    private String deliveryPhoto;

    private Boolean otpVerified;

    private Boolean idVerificationDone;

    @Size(max = 500)
    private String verificationDetails;

    private Boolean isRescheduled;

    private LocalDate nextAttemptDate;

    @Size(max = 50)
    private String nextAttemptTimeSlot;

    @Size(max = 500)
    private String rescheduleReason;

    private Boolean customerRequestedReschedule;

    private Boolean maxAttemptsReached;

    private Boolean addressAccessible;

    private BuildingType buildingType;

    @Size(max = 10)
    private String floorNumber;

    private Boolean hasElevator;

    private Boolean securityAvailable;

    @Size(max = 1000)
    private String accessInstructions;

    @Size(max = 200)
    private String landmarkNearby;

    private Boolean customerNotified;

    private NotificationChannel notificationMethod;

    @Size(max = 500)
    private String customerResponse;

    @Size(max = 20)
    private String languageUsed;

    private Boolean communicationBarrier;

    @NotNull
    private PackageCondition packageCondition;

    private Boolean packageTampered;

    @Size(max = 500)
    private String tamperingDetails;

    private Boolean weightVerified;

    private Double actualWeight;

    private Double expectedWeight;

    private WeatherCondition weatherCondition;

    private TrafficCondition trafficCondition;

    private Boolean holidayOrEvent;

    @Size(max = 500)
    private String areaRestrictions;

    @Size(max = 1000)
    private String externalFactors;

    private Integer attemptDuration;

    private Integer travelTimeToLocation;

    private Integer waitingTime;

    private Integer returnJourneyTime;

    @DecimalMin(value = "0")
    private BigDecimal fuelCost;

    @DecimalMin(value = "0")
    private BigDecimal attemptCost;

    private Boolean supervisorVerified;

    @Size(max = 500)
    private String supervisorComments;

    @Min(value = 1)
    @Max(value = 5)
    private Integer customerSatisfactionRating;

    @Min(value = 1)
    @Max(value = 5)
    private Integer agentPerformanceRating;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double qualityScore;

    private Boolean followUpRequired;

    private LocalDate followUpDate;

    @Size(max = 200)
    private String followUpAssignedTo;

    private EscalationLevel escalationLevel;

    private Boolean managerNotified;

    @Size(max = 50)
    private String appVersion;

    @Size(max = 200)
    private String deviceInfo;

    private Boolean internetConnectivity;

    private Double gpsAccuracy;

    @Min(value = 0)
    @Max(value = 100)
    private Integer batteryLevel;

    private Boolean dataSync;

    @NotNull
    private Instant attemptStartTime;

    private Instant attemptEndTime;

    @NotNull
    private Instant createdAt;

    private Instant updatedAt;

    @Size(max = 45)
    private String ipAddress;

    private Boolean locationTracked;

    private Boolean complianceChecked;

    @Lob
    private String agentNotes;

    @Lob
    private String customerComments;

    @Lob
    private String internalNotes;

    private String attachments;

    private String audioRecording;

    private String videoRecording;

    private UserProfileDTO deliveryAgent;

    private PincodeDTO pincode;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private OrderDTO order;

    private ShipmentDTO shipment;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(Integer attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public LocalDate getAttemptDate() {
        return attemptDate;
    }

    public void setAttemptDate(LocalDate attemptDate) {
        this.attemptDate = attemptDate;
    }

    public String getAttemptTime() {
        return attemptTime;
    }

    public void setAttemptTime(String attemptTime) {
        this.attemptTime = attemptTime;
    }

    public DeliveryAttemptStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryAttemptStatus status) {
        this.status = status;
    }

    public String getDeliveryAgentName() {
        return deliveryAgentName;
    }

    public void setDeliveryAgentName(String deliveryAgentName) {
        this.deliveryAgentName = deliveryAgentName;
    }

    public String getAgentPhone() {
        return agentPhone;
    }

    public void setAgentPhone(String agentPhone) {
        this.agentPhone = agentPhone;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getAttemptLocation() {
        return attemptLocation;
    }

    public void setAttemptLocation(String attemptLocation) {
        this.attemptLocation = attemptLocation;
    }

    public String getGpsCoordinates() {
        return gpsCoordinates;
    }

    public void setGpsCoordinates(String gpsCoordinates) {
        this.gpsCoordinates = gpsCoordinates;
    }

    public DeliveryFailureReason getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(DeliveryFailureReason failureReason) {
        this.failureReason = failureReason;
    }

    public String getFailureDescription() {
        return failureDescription;
    }

    public void setFailureDescription(String failureDescription) {
        this.failureDescription = failureDescription;
    }

    public Boolean getCustomerAvailable() {
        return customerAvailable;
    }

    public void setCustomerAvailable(Boolean customerAvailable) {
        this.customerAvailable = customerAvailable;
    }

    public Integer getCustomerContactAttempts() {
        return customerContactAttempts;
    }

    public void setCustomerContactAttempts(Integer customerContactAttempts) {
        this.customerContactAttempts = customerContactAttempts;
    }

    public Boolean getAlternatePersonReceived() {
        return alternatePersonReceived;
    }

    public void setAlternatePersonReceived(Boolean alternatePersonReceived) {
        this.alternatePersonReceived = alternatePersonReceived;
    }

    public String getAlternatePersonName() {
        return alternatePersonName;
    }

    public void setAlternatePersonName(String alternatePersonName) {
        this.alternatePersonName = alternatePersonName;
    }

    public String getAlternatePersonRelation() {
        return alternatePersonRelation;
    }

    public void setAlternatePersonRelation(String alternatePersonRelation) {
        this.alternatePersonRelation = alternatePersonRelation;
    }

    public String getAlternatePersonId() {
        return alternatePersonId;
    }

    public void setAlternatePersonId(String alternatePersonId) {
        this.alternatePersonId = alternatePersonId;
    }

    public DeliveryProofType getDeliveryProofType() {
        return deliveryProofType;
    }

    public void setDeliveryProofType(DeliveryProofType deliveryProofType) {
        this.deliveryProofType = deliveryProofType;
    }

    public String getSignatureImage() {
        return signatureImage;
    }

    public void setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
    }

    public String getDeliveryPhoto() {
        return deliveryPhoto;
    }

    public void setDeliveryPhoto(String deliveryPhoto) {
        this.deliveryPhoto = deliveryPhoto;
    }

    public Boolean getOtpVerified() {
        return otpVerified;
    }

    public void setOtpVerified(Boolean otpVerified) {
        this.otpVerified = otpVerified;
    }

    public Boolean getIdVerificationDone() {
        return idVerificationDone;
    }

    public void setIdVerificationDone(Boolean idVerificationDone) {
        this.idVerificationDone = idVerificationDone;
    }

    public String getVerificationDetails() {
        return verificationDetails;
    }

    public void setVerificationDetails(String verificationDetails) {
        this.verificationDetails = verificationDetails;
    }

    public Boolean getIsRescheduled() {
        return isRescheduled;
    }

    public void setIsRescheduled(Boolean isRescheduled) {
        this.isRescheduled = isRescheduled;
    }

    public LocalDate getNextAttemptDate() {
        return nextAttemptDate;
    }

    public void setNextAttemptDate(LocalDate nextAttemptDate) {
        this.nextAttemptDate = nextAttemptDate;
    }

    public String getNextAttemptTimeSlot() {
        return nextAttemptTimeSlot;
    }

    public void setNextAttemptTimeSlot(String nextAttemptTimeSlot) {
        this.nextAttemptTimeSlot = nextAttemptTimeSlot;
    }

    public String getRescheduleReason() {
        return rescheduleReason;
    }

    public void setRescheduleReason(String rescheduleReason) {
        this.rescheduleReason = rescheduleReason;
    }

    public Boolean getCustomerRequestedReschedule() {
        return customerRequestedReschedule;
    }

    public void setCustomerRequestedReschedule(Boolean customerRequestedReschedule) {
        this.customerRequestedReschedule = customerRequestedReschedule;
    }

    public Boolean getMaxAttemptsReached() {
        return maxAttemptsReached;
    }

    public void setMaxAttemptsReached(Boolean maxAttemptsReached) {
        this.maxAttemptsReached = maxAttemptsReached;
    }

    public Boolean getAddressAccessible() {
        return addressAccessible;
    }

    public void setAddressAccessible(Boolean addressAccessible) {
        this.addressAccessible = addressAccessible;
    }

    public BuildingType getBuildingType() {
        return buildingType;
    }

    public void setBuildingType(BuildingType buildingType) {
        this.buildingType = buildingType;
    }

    public String getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(String floorNumber) {
        this.floorNumber = floorNumber;
    }

    public Boolean getHasElevator() {
        return hasElevator;
    }

    public void setHasElevator(Boolean hasElevator) {
        this.hasElevator = hasElevator;
    }

    public Boolean getSecurityAvailable() {
        return securityAvailable;
    }

    public void setSecurityAvailable(Boolean securityAvailable) {
        this.securityAvailable = securityAvailable;
    }

    public String getAccessInstructions() {
        return accessInstructions;
    }

    public void setAccessInstructions(String accessInstructions) {
        this.accessInstructions = accessInstructions;
    }

    public String getLandmarkNearby() {
        return landmarkNearby;
    }

    public void setLandmarkNearby(String landmarkNearby) {
        this.landmarkNearby = landmarkNearby;
    }

    public Boolean getCustomerNotified() {
        return customerNotified;
    }

    public void setCustomerNotified(Boolean customerNotified) {
        this.customerNotified = customerNotified;
    }

    public NotificationChannel getNotificationMethod() {
        return notificationMethod;
    }

    public void setNotificationMethod(NotificationChannel notificationMethod) {
        this.notificationMethod = notificationMethod;
    }

    public String getCustomerResponse() {
        return customerResponse;
    }

    public void setCustomerResponse(String customerResponse) {
        this.customerResponse = customerResponse;
    }

    public String getLanguageUsed() {
        return languageUsed;
    }

    public void setLanguageUsed(String languageUsed) {
        this.languageUsed = languageUsed;
    }

    public Boolean getCommunicationBarrier() {
        return communicationBarrier;
    }

    public void setCommunicationBarrier(Boolean communicationBarrier) {
        this.communicationBarrier = communicationBarrier;
    }

    public PackageCondition getPackageCondition() {
        return packageCondition;
    }

    public void setPackageCondition(PackageCondition packageCondition) {
        this.packageCondition = packageCondition;
    }

    public Boolean getPackageTampered() {
        return packageTampered;
    }

    public void setPackageTampered(Boolean packageTampered) {
        this.packageTampered = packageTampered;
    }

    public String getTamperingDetails() {
        return tamperingDetails;
    }

    public void setTamperingDetails(String tamperingDetails) {
        this.tamperingDetails = tamperingDetails;
    }

    public Boolean getWeightVerified() {
        return weightVerified;
    }

    public void setWeightVerified(Boolean weightVerified) {
        this.weightVerified = weightVerified;
    }

    public Double getActualWeight() {
        return actualWeight;
    }

    public void setActualWeight(Double actualWeight) {
        this.actualWeight = actualWeight;
    }

    public Double getExpectedWeight() {
        return expectedWeight;
    }

    public void setExpectedWeight(Double expectedWeight) {
        this.expectedWeight = expectedWeight;
    }

    public WeatherCondition getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(WeatherCondition weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public TrafficCondition getTrafficCondition() {
        return trafficCondition;
    }

    public void setTrafficCondition(TrafficCondition trafficCondition) {
        this.trafficCondition = trafficCondition;
    }

    public Boolean getHolidayOrEvent() {
        return holidayOrEvent;
    }

    public void setHolidayOrEvent(Boolean holidayOrEvent) {
        this.holidayOrEvent = holidayOrEvent;
    }

    public String getAreaRestrictions() {
        return areaRestrictions;
    }

    public void setAreaRestrictions(String areaRestrictions) {
        this.areaRestrictions = areaRestrictions;
    }

    public String getExternalFactors() {
        return externalFactors;
    }

    public void setExternalFactors(String externalFactors) {
        this.externalFactors = externalFactors;
    }

    public Integer getAttemptDuration() {
        return attemptDuration;
    }

    public void setAttemptDuration(Integer attemptDuration) {
        this.attemptDuration = attemptDuration;
    }

    public Integer getTravelTimeToLocation() {
        return travelTimeToLocation;
    }

    public void setTravelTimeToLocation(Integer travelTimeToLocation) {
        this.travelTimeToLocation = travelTimeToLocation;
    }

    public Integer getWaitingTime() {
        return waitingTime;
    }

    public void setWaitingTime(Integer waitingTime) {
        this.waitingTime = waitingTime;
    }

    public Integer getReturnJourneyTime() {
        return returnJourneyTime;
    }

    public void setReturnJourneyTime(Integer returnJourneyTime) {
        this.returnJourneyTime = returnJourneyTime;
    }

    public BigDecimal getFuelCost() {
        return fuelCost;
    }

    public void setFuelCost(BigDecimal fuelCost) {
        this.fuelCost = fuelCost;
    }

    public BigDecimal getAttemptCost() {
        return attemptCost;
    }

    public void setAttemptCost(BigDecimal attemptCost) {
        this.attemptCost = attemptCost;
    }

    public Boolean getSupervisorVerified() {
        return supervisorVerified;
    }

    public void setSupervisorVerified(Boolean supervisorVerified) {
        this.supervisorVerified = supervisorVerified;
    }

    public String getSupervisorComments() {
        return supervisorComments;
    }

    public void setSupervisorComments(String supervisorComments) {
        this.supervisorComments = supervisorComments;
    }

    public Integer getCustomerSatisfactionRating() {
        return customerSatisfactionRating;
    }

    public void setCustomerSatisfactionRating(Integer customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public Integer getAgentPerformanceRating() {
        return agentPerformanceRating;
    }

    public void setAgentPerformanceRating(Integer agentPerformanceRating) {
        this.agentPerformanceRating = agentPerformanceRating;
    }

    public Double getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(Double qualityScore) {
        this.qualityScore = qualityScore;
    }

    public Boolean getFollowUpRequired() {
        return followUpRequired;
    }

    public void setFollowUpRequired(Boolean followUpRequired) {
        this.followUpRequired = followUpRequired;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(LocalDate followUpDate) {
        this.followUpDate = followUpDate;
    }

    public String getFollowUpAssignedTo() {
        return followUpAssignedTo;
    }

    public void setFollowUpAssignedTo(String followUpAssignedTo) {
        this.followUpAssignedTo = followUpAssignedTo;
    }

    public EscalationLevel getEscalationLevel() {
        return escalationLevel;
    }

    public void setEscalationLevel(EscalationLevel escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public Boolean getManagerNotified() {
        return managerNotified;
    }

    public void setManagerNotified(Boolean managerNotified) {
        this.managerNotified = managerNotified;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public Boolean getInternetConnectivity() {
        return internetConnectivity;
    }

    public void setInternetConnectivity(Boolean internetConnectivity) {
        this.internetConnectivity = internetConnectivity;
    }

    public Double getGpsAccuracy() {
        return gpsAccuracy;
    }

    public void setGpsAccuracy(Double gpsAccuracy) {
        this.gpsAccuracy = gpsAccuracy;
    }

    public Integer getBatteryLevel() {
        return batteryLevel;
    }

    public void setBatteryLevel(Integer batteryLevel) {
        this.batteryLevel = batteryLevel;
    }

    public Boolean getDataSync() {
        return dataSync;
    }

    public void setDataSync(Boolean dataSync) {
        this.dataSync = dataSync;
    }

    public Instant getAttemptStartTime() {
        return attemptStartTime;
    }

    public void setAttemptStartTime(Instant attemptStartTime) {
        this.attemptStartTime = attemptStartTime;
    }

    public Instant getAttemptEndTime() {
        return attemptEndTime;
    }

    public void setAttemptEndTime(Instant attemptEndTime) {
        this.attemptEndTime = attemptEndTime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Boolean getLocationTracked() {
        return locationTracked;
    }

    public void setLocationTracked(Boolean locationTracked) {
        this.locationTracked = locationTracked;
    }

    public Boolean getComplianceChecked() {
        return complianceChecked;
    }

    public void setComplianceChecked(Boolean complianceChecked) {
        this.complianceChecked = complianceChecked;
    }

    public String getAgentNotes() {
        return agentNotes;
    }

    public void setAgentNotes(String agentNotes) {
        this.agentNotes = agentNotes;
    }

    public String getCustomerComments() {
        return customerComments;
    }

    public void setCustomerComments(String customerComments) {
        this.customerComments = customerComments;
    }

    public String getInternalNotes() {
        return internalNotes;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public String getAudioRecording() {
        return audioRecording;
    }

    public void setAudioRecording(String audioRecording) {
        this.audioRecording = audioRecording;
    }

    public String getVideoRecording() {
        return videoRecording;
    }

    public void setVideoRecording(String videoRecording) {
        this.videoRecording = videoRecording;
    }

    public UserProfileDTO getDeliveryAgent() {
        return deliveryAgent;
    }

    public void setDeliveryAgent(UserProfileDTO deliveryAgent) {
        this.deliveryAgent = deliveryAgent;
    }

    public PincodeDTO getPincode() {
        return pincode;
    }

    public void setPincode(PincodeDTO pincode) {
        this.pincode = pincode;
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

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    public ShipmentDTO getShipment() {
        return shipment;
    }

    public void setShipment(ShipmentDTO shipment) {
        this.shipment = shipment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryAttemptDTO)) {
            return false;
        }

        DeliveryAttemptDTO deliveryAttemptDTO = (DeliveryAttemptDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, deliveryAttemptDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DeliveryAttemptDTO{" +
            "id=" + getId() +
            ", attemptNumber=" + getAttemptNumber() +
            ", attemptDate='" + getAttemptDate() + "'" +
            ", attemptTime='" + getAttemptTime() + "'" +
            ", status='" + getStatus() + "'" +
            ", deliveryAgentName='" + getDeliveryAgentName() + "'" +
            ", agentPhone='" + getAgentPhone() + "'" +
            ", vehicleNumber='" + getVehicleNumber() + "'" +
            ", attemptLocation='" + getAttemptLocation() + "'" +
            ", gpsCoordinates='" + getGpsCoordinates() + "'" +
            ", failureReason='" + getFailureReason() + "'" +
            ", failureDescription='" + getFailureDescription() + "'" +
            ", customerAvailable='" + getCustomerAvailable() + "'" +
            ", customerContactAttempts=" + getCustomerContactAttempts() +
            ", alternatePersonReceived='" + getAlternatePersonReceived() + "'" +
            ", alternatePersonName='" + getAlternatePersonName() + "'" +
            ", alternatePersonRelation='" + getAlternatePersonRelation() + "'" +
            ", alternatePersonId='" + getAlternatePersonId() + "'" +
            ", deliveryProofType='" + getDeliveryProofType() + "'" +
            ", signatureImage='" + getSignatureImage() + "'" +
            ", deliveryPhoto='" + getDeliveryPhoto() + "'" +
            ", otpVerified='" + getOtpVerified() + "'" +
            ", idVerificationDone='" + getIdVerificationDone() + "'" +
            ", verificationDetails='" + getVerificationDetails() + "'" +
            ", isRescheduled='" + getIsRescheduled() + "'" +
            ", nextAttemptDate='" + getNextAttemptDate() + "'" +
            ", nextAttemptTimeSlot='" + getNextAttemptTimeSlot() + "'" +
            ", rescheduleReason='" + getRescheduleReason() + "'" +
            ", customerRequestedReschedule='" + getCustomerRequestedReschedule() + "'" +
            ", maxAttemptsReached='" + getMaxAttemptsReached() + "'" +
            ", addressAccessible='" + getAddressAccessible() + "'" +
            ", buildingType='" + getBuildingType() + "'" +
            ", floorNumber='" + getFloorNumber() + "'" +
            ", hasElevator='" + getHasElevator() + "'" +
            ", securityAvailable='" + getSecurityAvailable() + "'" +
            ", accessInstructions='" + getAccessInstructions() + "'" +
            ", landmarkNearby='" + getLandmarkNearby() + "'" +
            ", customerNotified='" + getCustomerNotified() + "'" +
            ", notificationMethod='" + getNotificationMethod() + "'" +
            ", customerResponse='" + getCustomerResponse() + "'" +
            ", languageUsed='" + getLanguageUsed() + "'" +
            ", communicationBarrier='" + getCommunicationBarrier() + "'" +
            ", packageCondition='" + getPackageCondition() + "'" +
            ", packageTampered='" + getPackageTampered() + "'" +
            ", tamperingDetails='" + getTamperingDetails() + "'" +
            ", weightVerified='" + getWeightVerified() + "'" +
            ", actualWeight=" + getActualWeight() +
            ", expectedWeight=" + getExpectedWeight() +
            ", weatherCondition='" + getWeatherCondition() + "'" +
            ", trafficCondition='" + getTrafficCondition() + "'" +
            ", holidayOrEvent='" + getHolidayOrEvent() + "'" +
            ", areaRestrictions='" + getAreaRestrictions() + "'" +
            ", externalFactors='" + getExternalFactors() + "'" +
            ", attemptDuration=" + getAttemptDuration() +
            ", travelTimeToLocation=" + getTravelTimeToLocation() +
            ", waitingTime=" + getWaitingTime() +
            ", returnJourneyTime=" + getReturnJourneyTime() +
            ", fuelCost=" + getFuelCost() +
            ", attemptCost=" + getAttemptCost() +
            ", supervisorVerified='" + getSupervisorVerified() + "'" +
            ", supervisorComments='" + getSupervisorComments() + "'" +
            ", customerSatisfactionRating=" + getCustomerSatisfactionRating() +
            ", agentPerformanceRating=" + getAgentPerformanceRating() +
            ", qualityScore=" + getQualityScore() +
            ", followUpRequired='" + getFollowUpRequired() + "'" +
            ", followUpDate='" + getFollowUpDate() + "'" +
            ", followUpAssignedTo='" + getFollowUpAssignedTo() + "'" +
            ", escalationLevel='" + getEscalationLevel() + "'" +
            ", managerNotified='" + getManagerNotified() + "'" +
            ", appVersion='" + getAppVersion() + "'" +
            ", deviceInfo='" + getDeviceInfo() + "'" +
            ", internetConnectivity='" + getInternetConnectivity() + "'" +
            ", gpsAccuracy=" + getGpsAccuracy() +
            ", batteryLevel=" + getBatteryLevel() +
            ", dataSync='" + getDataSync() + "'" +
            ", attemptStartTime='" + getAttemptStartTime() + "'" +
            ", attemptEndTime='" + getAttemptEndTime() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            ", ipAddress='" + getIpAddress() + "'" +
            ", locationTracked='" + getLocationTracked() + "'" +
            ", complianceChecked='" + getComplianceChecked() + "'" +
            ", agentNotes='" + getAgentNotes() + "'" +
            ", customerComments='" + getCustomerComments() + "'" +
            ", internalNotes='" + getInternalNotes() + "'" +
            ", attachments='" + getAttachments() + "'" +
            ", audioRecording='" + getAudioRecording() + "'" +
            ", videoRecording='" + getVideoRecording() + "'" +
            ", deliveryAgent=" + getDeliveryAgent() +
            ", pincode=" + getPincode() +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", order=" + getOrder() +
            ", shipment=" + getShipment() +
            "}";
    }
}
