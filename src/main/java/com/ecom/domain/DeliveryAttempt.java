package com.ecom.domain;

import com.ecom.domain.enumeration.BuildingType;
import com.ecom.domain.enumeration.DeliveryAttemptStatus;
import com.ecom.domain.enumeration.DeliveryFailureReason;
import com.ecom.domain.enumeration.DeliveryProofType;
import com.ecom.domain.enumeration.EscalationLevel;
import com.ecom.domain.enumeration.NotificationChannel;
import com.ecom.domain.enumeration.PackageCondition;
import com.ecom.domain.enumeration.TrafficCondition;
import com.ecom.domain.enumeration.WeatherCondition;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A DeliveryAttempt.
 */
@Entity
@Table(name = "delivery_attempt")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "deliveryattempt")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DeliveryAttempt implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Min(value = 1)
    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;

    @NotNull
    @Column(name = "attempt_date", nullable = false)
    private LocalDate attemptDate;

    @Size(max = 10)
    @Column(name = "attempt_time", length = 10)
    private String attemptTime;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DeliveryAttemptStatus status;

    @Size(max = 200)
    @Column(name = "delivery_agent_name", length = 200)
    private String deliveryAgentName;

    @Size(max = 20)
    @Column(name = "agent_phone", length = 20)
    private String agentPhone;

    @Size(max = 20)
    @Column(name = "vehicle_number", length = 20)
    private String vehicleNumber;

    @Size(max = 500)
    @Column(name = "attempt_location", length = 500)
    private String attemptLocation;

    @Size(max = 100)
    @Column(name = "gps_coordinates", length = 100)
    private String gpsCoordinates;

    @Enumerated(EnumType.STRING)
    @Column(name = "failure_reason")
    private DeliveryFailureReason failureReason;

    @Size(max = 1000)
    @Column(name = "failure_description", length = 1000)
    private String failureDescription;

    @Column(name = "customer_available")
    private Boolean customerAvailable;

    @Min(value = 0)
    @Column(name = "customer_contact_attempts")
    private Integer customerContactAttempts;

    @Column(name = "alternate_person_received")
    private Boolean alternatePersonReceived;

    @Size(max = 200)
    @Column(name = "alternate_person_name", length = 200)
    private String alternatePersonName;

    @Size(max = 100)
    @Column(name = "alternate_person_relation", length = 100)
    private String alternatePersonRelation;

    @Size(max = 50)
    @Column(name = "alternate_person_id", length = 50)
    private String alternatePersonId;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_proof_type")
    private DeliveryProofType deliveryProofType;

    @Column(name = "signature_image")
    private String signatureImage;

    @Column(name = "delivery_photo")
    private String deliveryPhoto;

    @Column(name = "otp_verified")
    private Boolean otpVerified;

    @Column(name = "id_verification_done")
    private Boolean idVerificationDone;

    @Size(max = 500)
    @Column(name = "verification_details", length = 500)
    private String verificationDetails;

    @Column(name = "is_rescheduled")
    private Boolean isRescheduled;

    @Column(name = "next_attempt_date")
    private LocalDate nextAttemptDate;

    @Size(max = 50)
    @Column(name = "next_attempt_time_slot", length = 50)
    private String nextAttemptTimeSlot;

    @Size(max = 500)
    @Column(name = "reschedule_reason", length = 500)
    private String rescheduleReason;

    @Column(name = "customer_requested_reschedule")
    private Boolean customerRequestedReschedule;

    @Column(name = "max_attempts_reached")
    private Boolean maxAttemptsReached;

    @Column(name = "address_accessible")
    private Boolean addressAccessible;

    @Enumerated(EnumType.STRING)
    @Column(name = "building_type")
    private BuildingType buildingType;

    @Size(max = 10)
    @Column(name = "floor_number", length = 10)
    private String floorNumber;

    @Column(name = "has_elevator")
    private Boolean hasElevator;

    @Column(name = "security_available")
    private Boolean securityAvailable;

    @Size(max = 1000)
    @Column(name = "access_instructions", length = 1000)
    private String accessInstructions;

    @Size(max = 200)
    @Column(name = "landmark_nearby", length = 200)
    private String landmarkNearby;

    @Column(name = "customer_notified")
    private Boolean customerNotified;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_method")
    private NotificationChannel notificationMethod;

    @Size(max = 500)
    @Column(name = "customer_response", length = 500)
    private String customerResponse;

    @Size(max = 20)
    @Column(name = "language_used", length = 20)
    private String languageUsed;

    @Column(name = "communication_barrier")
    private Boolean communicationBarrier;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "package_condition", nullable = false)
    private PackageCondition packageCondition;

    @Column(name = "package_tampered")
    private Boolean packageTampered;

    @Size(max = 500)
    @Column(name = "tampering_details", length = 500)
    private String tamperingDetails;

    @Column(name = "weight_verified")
    private Boolean weightVerified;

    @Column(name = "actual_weight")
    private Double actualWeight;

    @Column(name = "expected_weight")
    private Double expectedWeight;

    @Enumerated(EnumType.STRING)
    @Column(name = "weather_condition")
    private WeatherCondition weatherCondition;

    @Enumerated(EnumType.STRING)
    @Column(name = "traffic_condition")
    private TrafficCondition trafficCondition;

    @Column(name = "holiday_or_event")
    private Boolean holidayOrEvent;

    @Size(max = 500)
    @Column(name = "area_restrictions", length = 500)
    private String areaRestrictions;

    @Size(max = 1000)
    @Column(name = "external_factors", length = 1000)
    private String externalFactors;

    @Column(name = "attempt_duration")
    private Integer attemptDuration;

    @Column(name = "travel_time_to_location")
    private Integer travelTimeToLocation;

    @Column(name = "waiting_time")
    private Integer waitingTime;

    @Column(name = "return_journey_time")
    private Integer returnJourneyTime;

    @DecimalMin(value = "0")
    @Column(name = "fuel_cost", precision = 21, scale = 2)
    private BigDecimal fuelCost;

    @DecimalMin(value = "0")
    @Column(name = "attempt_cost", precision = 21, scale = 2)
    private BigDecimal attemptCost;

    @Column(name = "supervisor_verified")
    private Boolean supervisorVerified;

    @Size(max = 500)
    @Column(name = "supervisor_comments", length = 500)
    private String supervisorComments;

    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "customer_satisfaction_rating")
    private Integer customerSatisfactionRating;

    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "agent_performance_rating")
    private Integer agentPerformanceRating;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "quality_score")
    private Double qualityScore;

    @Column(name = "follow_up_required")
    private Boolean followUpRequired;

    @Column(name = "follow_up_date")
    private LocalDate followUpDate;

    @Size(max = 200)
    @Column(name = "follow_up_assigned_to", length = 200)
    private String followUpAssignedTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "escalation_level")
    private EscalationLevel escalationLevel;

    @Column(name = "manager_notified")
    private Boolean managerNotified;

    @Size(max = 50)
    @Column(name = "app_version", length = 50)
    private String appVersion;

    @Size(max = 200)
    @Column(name = "device_info", length = 200)
    private String deviceInfo;

    @Column(name = "internet_connectivity")
    private Boolean internetConnectivity;

    @Column(name = "gps_accuracy")
    private Double gpsAccuracy;

    @Min(value = 0)
    @Max(value = 100)
    @Column(name = "battery_level")
    private Integer batteryLevel;

    @Column(name = "data_sync")
    private Boolean dataSync;

    @NotNull
    @Column(name = "attempt_start_time", nullable = false)
    private Instant attemptStartTime;

    @Column(name = "attempt_end_time")
    private Instant attemptEndTime;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Size(max = 45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "location_tracked")
    private Boolean locationTracked;

    @Column(name = "compliance_checked")
    private Boolean complianceChecked;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "agent_notes")
    private String agentNotes;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "customer_comments")
    private String customerComments;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "internal_notes")
    private String internalNotes;

    @Column(name = "attachments")
    private String attachments;

    @Column(name = "audio_recording")
    private String audioRecording;

    @Column(name = "video_recording")
    private String videoRecording;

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
    private UserProfile deliveryAgent;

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
            "items",
            "addresses",
            "payments",
            "returnOrders",
            "adjustments",
            "orderHistories",
            "shipments",
            "deliveryAttempts",
            "supportTickets",
            "customer",
        },
        allowSetters = true
    )
    private Order order;

    @ManyToOne
    @JsonIgnoreProperties(value = { "trackingUpdates", "deliveryAttempts", "shippingMethod", "order" }, allowSetters = true)
    private Shipment shipment;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DeliveryAttempt id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getAttemptNumber() {
        return this.attemptNumber;
    }

    public DeliveryAttempt attemptNumber(Integer attemptNumber) {
        this.setAttemptNumber(attemptNumber);
        return this;
    }

    public void setAttemptNumber(Integer attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public LocalDate getAttemptDate() {
        return this.attemptDate;
    }

    public DeliveryAttempt attemptDate(LocalDate attemptDate) {
        this.setAttemptDate(attemptDate);
        return this;
    }

    public void setAttemptDate(LocalDate attemptDate) {
        this.attemptDate = attemptDate;
    }

    public String getAttemptTime() {
        return this.attemptTime;
    }

    public DeliveryAttempt attemptTime(String attemptTime) {
        this.setAttemptTime(attemptTime);
        return this;
    }

    public void setAttemptTime(String attemptTime) {
        this.attemptTime = attemptTime;
    }

    public DeliveryAttemptStatus getStatus() {
        return this.status;
    }

    public DeliveryAttempt status(DeliveryAttemptStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(DeliveryAttemptStatus status) {
        this.status = status;
    }

    public String getDeliveryAgentName() {
        return this.deliveryAgentName;
    }

    public DeliveryAttempt deliveryAgentName(String deliveryAgentName) {
        this.setDeliveryAgentName(deliveryAgentName);
        return this;
    }

    public void setDeliveryAgentName(String deliveryAgentName) {
        this.deliveryAgentName = deliveryAgentName;
    }

    public String getAgentPhone() {
        return this.agentPhone;
    }

    public DeliveryAttempt agentPhone(String agentPhone) {
        this.setAgentPhone(agentPhone);
        return this;
    }

    public void setAgentPhone(String agentPhone) {
        this.agentPhone = agentPhone;
    }

    public String getVehicleNumber() {
        return this.vehicleNumber;
    }

    public DeliveryAttempt vehicleNumber(String vehicleNumber) {
        this.setVehicleNumber(vehicleNumber);
        return this;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getAttemptLocation() {
        return this.attemptLocation;
    }

    public DeliveryAttempt attemptLocation(String attemptLocation) {
        this.setAttemptLocation(attemptLocation);
        return this;
    }

    public void setAttemptLocation(String attemptLocation) {
        this.attemptLocation = attemptLocation;
    }

    public String getGpsCoordinates() {
        return this.gpsCoordinates;
    }

    public DeliveryAttempt gpsCoordinates(String gpsCoordinates) {
        this.setGpsCoordinates(gpsCoordinates);
        return this;
    }

    public void setGpsCoordinates(String gpsCoordinates) {
        this.gpsCoordinates = gpsCoordinates;
    }

    public DeliveryFailureReason getFailureReason() {
        return this.failureReason;
    }

    public DeliveryAttempt failureReason(DeliveryFailureReason failureReason) {
        this.setFailureReason(failureReason);
        return this;
    }

    public void setFailureReason(DeliveryFailureReason failureReason) {
        this.failureReason = failureReason;
    }

    public String getFailureDescription() {
        return this.failureDescription;
    }

    public DeliveryAttempt failureDescription(String failureDescription) {
        this.setFailureDescription(failureDescription);
        return this;
    }

    public void setFailureDescription(String failureDescription) {
        this.failureDescription = failureDescription;
    }

    public Boolean getCustomerAvailable() {
        return this.customerAvailable;
    }

    public DeliveryAttempt customerAvailable(Boolean customerAvailable) {
        this.setCustomerAvailable(customerAvailable);
        return this;
    }

    public void setCustomerAvailable(Boolean customerAvailable) {
        this.customerAvailable = customerAvailable;
    }

    public Integer getCustomerContactAttempts() {
        return this.customerContactAttempts;
    }

    public DeliveryAttempt customerContactAttempts(Integer customerContactAttempts) {
        this.setCustomerContactAttempts(customerContactAttempts);
        return this;
    }

    public void setCustomerContactAttempts(Integer customerContactAttempts) {
        this.customerContactAttempts = customerContactAttempts;
    }

    public Boolean getAlternatePersonReceived() {
        return this.alternatePersonReceived;
    }

    public DeliveryAttempt alternatePersonReceived(Boolean alternatePersonReceived) {
        this.setAlternatePersonReceived(alternatePersonReceived);
        return this;
    }

    public void setAlternatePersonReceived(Boolean alternatePersonReceived) {
        this.alternatePersonReceived = alternatePersonReceived;
    }

    public String getAlternatePersonName() {
        return this.alternatePersonName;
    }

    public DeliveryAttempt alternatePersonName(String alternatePersonName) {
        this.setAlternatePersonName(alternatePersonName);
        return this;
    }

    public void setAlternatePersonName(String alternatePersonName) {
        this.alternatePersonName = alternatePersonName;
    }

    public String getAlternatePersonRelation() {
        return this.alternatePersonRelation;
    }

    public DeliveryAttempt alternatePersonRelation(String alternatePersonRelation) {
        this.setAlternatePersonRelation(alternatePersonRelation);
        return this;
    }

    public void setAlternatePersonRelation(String alternatePersonRelation) {
        this.alternatePersonRelation = alternatePersonRelation;
    }

    public String getAlternatePersonId() {
        return this.alternatePersonId;
    }

    public DeliveryAttempt alternatePersonId(String alternatePersonId) {
        this.setAlternatePersonId(alternatePersonId);
        return this;
    }

    public void setAlternatePersonId(String alternatePersonId) {
        this.alternatePersonId = alternatePersonId;
    }

    public DeliveryProofType getDeliveryProofType() {
        return this.deliveryProofType;
    }

    public DeliveryAttempt deliveryProofType(DeliveryProofType deliveryProofType) {
        this.setDeliveryProofType(deliveryProofType);
        return this;
    }

    public void setDeliveryProofType(DeliveryProofType deliveryProofType) {
        this.deliveryProofType = deliveryProofType;
    }

    public String getSignatureImage() {
        return this.signatureImage;
    }

    public DeliveryAttempt signatureImage(String signatureImage) {
        this.setSignatureImage(signatureImage);
        return this;
    }

    public void setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
    }

    public String getDeliveryPhoto() {
        return this.deliveryPhoto;
    }

    public DeliveryAttempt deliveryPhoto(String deliveryPhoto) {
        this.setDeliveryPhoto(deliveryPhoto);
        return this;
    }

    public void setDeliveryPhoto(String deliveryPhoto) {
        this.deliveryPhoto = deliveryPhoto;
    }

    public Boolean getOtpVerified() {
        return this.otpVerified;
    }

    public DeliveryAttempt otpVerified(Boolean otpVerified) {
        this.setOtpVerified(otpVerified);
        return this;
    }

    public void setOtpVerified(Boolean otpVerified) {
        this.otpVerified = otpVerified;
    }

    public Boolean getIdVerificationDone() {
        return this.idVerificationDone;
    }

    public DeliveryAttempt idVerificationDone(Boolean idVerificationDone) {
        this.setIdVerificationDone(idVerificationDone);
        return this;
    }

    public void setIdVerificationDone(Boolean idVerificationDone) {
        this.idVerificationDone = idVerificationDone;
    }

    public String getVerificationDetails() {
        return this.verificationDetails;
    }

    public DeliveryAttempt verificationDetails(String verificationDetails) {
        this.setVerificationDetails(verificationDetails);
        return this;
    }

    public void setVerificationDetails(String verificationDetails) {
        this.verificationDetails = verificationDetails;
    }

    public Boolean getIsRescheduled() {
        return this.isRescheduled;
    }

    public DeliveryAttempt isRescheduled(Boolean isRescheduled) {
        this.setIsRescheduled(isRescheduled);
        return this;
    }

    public void setIsRescheduled(Boolean isRescheduled) {
        this.isRescheduled = isRescheduled;
    }

    public LocalDate getNextAttemptDate() {
        return this.nextAttemptDate;
    }

    public DeliveryAttempt nextAttemptDate(LocalDate nextAttemptDate) {
        this.setNextAttemptDate(nextAttemptDate);
        return this;
    }

    public void setNextAttemptDate(LocalDate nextAttemptDate) {
        this.nextAttemptDate = nextAttemptDate;
    }

    public String getNextAttemptTimeSlot() {
        return this.nextAttemptTimeSlot;
    }

    public DeliveryAttempt nextAttemptTimeSlot(String nextAttemptTimeSlot) {
        this.setNextAttemptTimeSlot(nextAttemptTimeSlot);
        return this;
    }

    public void setNextAttemptTimeSlot(String nextAttemptTimeSlot) {
        this.nextAttemptTimeSlot = nextAttemptTimeSlot;
    }

    public String getRescheduleReason() {
        return this.rescheduleReason;
    }

    public DeliveryAttempt rescheduleReason(String rescheduleReason) {
        this.setRescheduleReason(rescheduleReason);
        return this;
    }

    public void setRescheduleReason(String rescheduleReason) {
        this.rescheduleReason = rescheduleReason;
    }

    public Boolean getCustomerRequestedReschedule() {
        return this.customerRequestedReschedule;
    }

    public DeliveryAttempt customerRequestedReschedule(Boolean customerRequestedReschedule) {
        this.setCustomerRequestedReschedule(customerRequestedReschedule);
        return this;
    }

    public void setCustomerRequestedReschedule(Boolean customerRequestedReschedule) {
        this.customerRequestedReschedule = customerRequestedReschedule;
    }

    public Boolean getMaxAttemptsReached() {
        return this.maxAttemptsReached;
    }

    public DeliveryAttempt maxAttemptsReached(Boolean maxAttemptsReached) {
        this.setMaxAttemptsReached(maxAttemptsReached);
        return this;
    }

    public void setMaxAttemptsReached(Boolean maxAttemptsReached) {
        this.maxAttemptsReached = maxAttemptsReached;
    }

    public Boolean getAddressAccessible() {
        return this.addressAccessible;
    }

    public DeliveryAttempt addressAccessible(Boolean addressAccessible) {
        this.setAddressAccessible(addressAccessible);
        return this;
    }

    public void setAddressAccessible(Boolean addressAccessible) {
        this.addressAccessible = addressAccessible;
    }

    public BuildingType getBuildingType() {
        return this.buildingType;
    }

    public DeliveryAttempt buildingType(BuildingType buildingType) {
        this.setBuildingType(buildingType);
        return this;
    }

    public void setBuildingType(BuildingType buildingType) {
        this.buildingType = buildingType;
    }

    public String getFloorNumber() {
        return this.floorNumber;
    }

    public DeliveryAttempt floorNumber(String floorNumber) {
        this.setFloorNumber(floorNumber);
        return this;
    }

    public void setFloorNumber(String floorNumber) {
        this.floorNumber = floorNumber;
    }

    public Boolean getHasElevator() {
        return this.hasElevator;
    }

    public DeliveryAttempt hasElevator(Boolean hasElevator) {
        this.setHasElevator(hasElevator);
        return this;
    }

    public void setHasElevator(Boolean hasElevator) {
        this.hasElevator = hasElevator;
    }

    public Boolean getSecurityAvailable() {
        return this.securityAvailable;
    }

    public DeliveryAttempt securityAvailable(Boolean securityAvailable) {
        this.setSecurityAvailable(securityAvailable);
        return this;
    }

    public void setSecurityAvailable(Boolean securityAvailable) {
        this.securityAvailable = securityAvailable;
    }

    public String getAccessInstructions() {
        return this.accessInstructions;
    }

    public DeliveryAttempt accessInstructions(String accessInstructions) {
        this.setAccessInstructions(accessInstructions);
        return this;
    }

    public void setAccessInstructions(String accessInstructions) {
        this.accessInstructions = accessInstructions;
    }

    public String getLandmarkNearby() {
        return this.landmarkNearby;
    }

    public DeliveryAttempt landmarkNearby(String landmarkNearby) {
        this.setLandmarkNearby(landmarkNearby);
        return this;
    }

    public void setLandmarkNearby(String landmarkNearby) {
        this.landmarkNearby = landmarkNearby;
    }

    public Boolean getCustomerNotified() {
        return this.customerNotified;
    }

    public DeliveryAttempt customerNotified(Boolean customerNotified) {
        this.setCustomerNotified(customerNotified);
        return this;
    }

    public void setCustomerNotified(Boolean customerNotified) {
        this.customerNotified = customerNotified;
    }

    public NotificationChannel getNotificationMethod() {
        return this.notificationMethod;
    }

    public DeliveryAttempt notificationMethod(NotificationChannel notificationMethod) {
        this.setNotificationMethod(notificationMethod);
        return this;
    }

    public void setNotificationMethod(NotificationChannel notificationMethod) {
        this.notificationMethod = notificationMethod;
    }

    public String getCustomerResponse() {
        return this.customerResponse;
    }

    public DeliveryAttempt customerResponse(String customerResponse) {
        this.setCustomerResponse(customerResponse);
        return this;
    }

    public void setCustomerResponse(String customerResponse) {
        this.customerResponse = customerResponse;
    }

    public String getLanguageUsed() {
        return this.languageUsed;
    }

    public DeliveryAttempt languageUsed(String languageUsed) {
        this.setLanguageUsed(languageUsed);
        return this;
    }

    public void setLanguageUsed(String languageUsed) {
        this.languageUsed = languageUsed;
    }

    public Boolean getCommunicationBarrier() {
        return this.communicationBarrier;
    }

    public DeliveryAttempt communicationBarrier(Boolean communicationBarrier) {
        this.setCommunicationBarrier(communicationBarrier);
        return this;
    }

    public void setCommunicationBarrier(Boolean communicationBarrier) {
        this.communicationBarrier = communicationBarrier;
    }

    public PackageCondition getPackageCondition() {
        return this.packageCondition;
    }

    public DeliveryAttempt packageCondition(PackageCondition packageCondition) {
        this.setPackageCondition(packageCondition);
        return this;
    }

    public void setPackageCondition(PackageCondition packageCondition) {
        this.packageCondition = packageCondition;
    }

    public Boolean getPackageTampered() {
        return this.packageTampered;
    }

    public DeliveryAttempt packageTampered(Boolean packageTampered) {
        this.setPackageTampered(packageTampered);
        return this;
    }

    public void setPackageTampered(Boolean packageTampered) {
        this.packageTampered = packageTampered;
    }

    public String getTamperingDetails() {
        return this.tamperingDetails;
    }

    public DeliveryAttempt tamperingDetails(String tamperingDetails) {
        this.setTamperingDetails(tamperingDetails);
        return this;
    }

    public void setTamperingDetails(String tamperingDetails) {
        this.tamperingDetails = tamperingDetails;
    }

    public Boolean getWeightVerified() {
        return this.weightVerified;
    }

    public DeliveryAttempt weightVerified(Boolean weightVerified) {
        this.setWeightVerified(weightVerified);
        return this;
    }

    public void setWeightVerified(Boolean weightVerified) {
        this.weightVerified = weightVerified;
    }

    public Double getActualWeight() {
        return this.actualWeight;
    }

    public DeliveryAttempt actualWeight(Double actualWeight) {
        this.setActualWeight(actualWeight);
        return this;
    }

    public void setActualWeight(Double actualWeight) {
        this.actualWeight = actualWeight;
    }

    public Double getExpectedWeight() {
        return this.expectedWeight;
    }

    public DeliveryAttempt expectedWeight(Double expectedWeight) {
        this.setExpectedWeight(expectedWeight);
        return this;
    }

    public void setExpectedWeight(Double expectedWeight) {
        this.expectedWeight = expectedWeight;
    }

    public WeatherCondition getWeatherCondition() {
        return this.weatherCondition;
    }

    public DeliveryAttempt weatherCondition(WeatherCondition weatherCondition) {
        this.setWeatherCondition(weatherCondition);
        return this;
    }

    public void setWeatherCondition(WeatherCondition weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public TrafficCondition getTrafficCondition() {
        return this.trafficCondition;
    }

    public DeliveryAttempt trafficCondition(TrafficCondition trafficCondition) {
        this.setTrafficCondition(trafficCondition);
        return this;
    }

    public void setTrafficCondition(TrafficCondition trafficCondition) {
        this.trafficCondition = trafficCondition;
    }

    public Boolean getHolidayOrEvent() {
        return this.holidayOrEvent;
    }

    public DeliveryAttempt holidayOrEvent(Boolean holidayOrEvent) {
        this.setHolidayOrEvent(holidayOrEvent);
        return this;
    }

    public void setHolidayOrEvent(Boolean holidayOrEvent) {
        this.holidayOrEvent = holidayOrEvent;
    }

    public String getAreaRestrictions() {
        return this.areaRestrictions;
    }

    public DeliveryAttempt areaRestrictions(String areaRestrictions) {
        this.setAreaRestrictions(areaRestrictions);
        return this;
    }

    public void setAreaRestrictions(String areaRestrictions) {
        this.areaRestrictions = areaRestrictions;
    }

    public String getExternalFactors() {
        return this.externalFactors;
    }

    public DeliveryAttempt externalFactors(String externalFactors) {
        this.setExternalFactors(externalFactors);
        return this;
    }

    public void setExternalFactors(String externalFactors) {
        this.externalFactors = externalFactors;
    }

    public Integer getAttemptDuration() {
        return this.attemptDuration;
    }

    public DeliveryAttempt attemptDuration(Integer attemptDuration) {
        this.setAttemptDuration(attemptDuration);
        return this;
    }

    public void setAttemptDuration(Integer attemptDuration) {
        this.attemptDuration = attemptDuration;
    }

    public Integer getTravelTimeToLocation() {
        return this.travelTimeToLocation;
    }

    public DeliveryAttempt travelTimeToLocation(Integer travelTimeToLocation) {
        this.setTravelTimeToLocation(travelTimeToLocation);
        return this;
    }

    public void setTravelTimeToLocation(Integer travelTimeToLocation) {
        this.travelTimeToLocation = travelTimeToLocation;
    }

    public Integer getWaitingTime() {
        return this.waitingTime;
    }

    public DeliveryAttempt waitingTime(Integer waitingTime) {
        this.setWaitingTime(waitingTime);
        return this;
    }

    public void setWaitingTime(Integer waitingTime) {
        this.waitingTime = waitingTime;
    }

    public Integer getReturnJourneyTime() {
        return this.returnJourneyTime;
    }

    public DeliveryAttempt returnJourneyTime(Integer returnJourneyTime) {
        this.setReturnJourneyTime(returnJourneyTime);
        return this;
    }

    public void setReturnJourneyTime(Integer returnJourneyTime) {
        this.returnJourneyTime = returnJourneyTime;
    }

    public BigDecimal getFuelCost() {
        return this.fuelCost;
    }

    public DeliveryAttempt fuelCost(BigDecimal fuelCost) {
        this.setFuelCost(fuelCost);
        return this;
    }

    public void setFuelCost(BigDecimal fuelCost) {
        this.fuelCost = fuelCost;
    }

    public BigDecimal getAttemptCost() {
        return this.attemptCost;
    }

    public DeliveryAttempt attemptCost(BigDecimal attemptCost) {
        this.setAttemptCost(attemptCost);
        return this;
    }

    public void setAttemptCost(BigDecimal attemptCost) {
        this.attemptCost = attemptCost;
    }

    public Boolean getSupervisorVerified() {
        return this.supervisorVerified;
    }

    public DeliveryAttempt supervisorVerified(Boolean supervisorVerified) {
        this.setSupervisorVerified(supervisorVerified);
        return this;
    }

    public void setSupervisorVerified(Boolean supervisorVerified) {
        this.supervisorVerified = supervisorVerified;
    }

    public String getSupervisorComments() {
        return this.supervisorComments;
    }

    public DeliveryAttempt supervisorComments(String supervisorComments) {
        this.setSupervisorComments(supervisorComments);
        return this;
    }

    public void setSupervisorComments(String supervisorComments) {
        this.supervisorComments = supervisorComments;
    }

    public Integer getCustomerSatisfactionRating() {
        return this.customerSatisfactionRating;
    }

    public DeliveryAttempt customerSatisfactionRating(Integer customerSatisfactionRating) {
        this.setCustomerSatisfactionRating(customerSatisfactionRating);
        return this;
    }

    public void setCustomerSatisfactionRating(Integer customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public Integer getAgentPerformanceRating() {
        return this.agentPerformanceRating;
    }

    public DeliveryAttempt agentPerformanceRating(Integer agentPerformanceRating) {
        this.setAgentPerformanceRating(agentPerformanceRating);
        return this;
    }

    public void setAgentPerformanceRating(Integer agentPerformanceRating) {
        this.agentPerformanceRating = agentPerformanceRating;
    }

    public Double getQualityScore() {
        return this.qualityScore;
    }

    public DeliveryAttempt qualityScore(Double qualityScore) {
        this.setQualityScore(qualityScore);
        return this;
    }

    public void setQualityScore(Double qualityScore) {
        this.qualityScore = qualityScore;
    }

    public Boolean getFollowUpRequired() {
        return this.followUpRequired;
    }

    public DeliveryAttempt followUpRequired(Boolean followUpRequired) {
        this.setFollowUpRequired(followUpRequired);
        return this;
    }

    public void setFollowUpRequired(Boolean followUpRequired) {
        this.followUpRequired = followUpRequired;
    }

    public LocalDate getFollowUpDate() {
        return this.followUpDate;
    }

    public DeliveryAttempt followUpDate(LocalDate followUpDate) {
        this.setFollowUpDate(followUpDate);
        return this;
    }

    public void setFollowUpDate(LocalDate followUpDate) {
        this.followUpDate = followUpDate;
    }

    public String getFollowUpAssignedTo() {
        return this.followUpAssignedTo;
    }

    public DeliveryAttempt followUpAssignedTo(String followUpAssignedTo) {
        this.setFollowUpAssignedTo(followUpAssignedTo);
        return this;
    }

    public void setFollowUpAssignedTo(String followUpAssignedTo) {
        this.followUpAssignedTo = followUpAssignedTo;
    }

    public EscalationLevel getEscalationLevel() {
        return this.escalationLevel;
    }

    public DeliveryAttempt escalationLevel(EscalationLevel escalationLevel) {
        this.setEscalationLevel(escalationLevel);
        return this;
    }

    public void setEscalationLevel(EscalationLevel escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public Boolean getManagerNotified() {
        return this.managerNotified;
    }

    public DeliveryAttempt managerNotified(Boolean managerNotified) {
        this.setManagerNotified(managerNotified);
        return this;
    }

    public void setManagerNotified(Boolean managerNotified) {
        this.managerNotified = managerNotified;
    }

    public String getAppVersion() {
        return this.appVersion;
    }

    public DeliveryAttempt appVersion(String appVersion) {
        this.setAppVersion(appVersion);
        return this;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getDeviceInfo() {
        return this.deviceInfo;
    }

    public DeliveryAttempt deviceInfo(String deviceInfo) {
        this.setDeviceInfo(deviceInfo);
        return this;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public Boolean getInternetConnectivity() {
        return this.internetConnectivity;
    }

    public DeliveryAttempt internetConnectivity(Boolean internetConnectivity) {
        this.setInternetConnectivity(internetConnectivity);
        return this;
    }

    public void setInternetConnectivity(Boolean internetConnectivity) {
        this.internetConnectivity = internetConnectivity;
    }

    public Double getGpsAccuracy() {
        return this.gpsAccuracy;
    }

    public DeliveryAttempt gpsAccuracy(Double gpsAccuracy) {
        this.setGpsAccuracy(gpsAccuracy);
        return this;
    }

    public void setGpsAccuracy(Double gpsAccuracy) {
        this.gpsAccuracy = gpsAccuracy;
    }

    public Integer getBatteryLevel() {
        return this.batteryLevel;
    }

    public DeliveryAttempt batteryLevel(Integer batteryLevel) {
        this.setBatteryLevel(batteryLevel);
        return this;
    }

    public void setBatteryLevel(Integer batteryLevel) {
        this.batteryLevel = batteryLevel;
    }

    public Boolean getDataSync() {
        return this.dataSync;
    }

    public DeliveryAttempt dataSync(Boolean dataSync) {
        this.setDataSync(dataSync);
        return this;
    }

    public void setDataSync(Boolean dataSync) {
        this.dataSync = dataSync;
    }

    public Instant getAttemptStartTime() {
        return this.attemptStartTime;
    }

    public DeliveryAttempt attemptStartTime(Instant attemptStartTime) {
        this.setAttemptStartTime(attemptStartTime);
        return this;
    }

    public void setAttemptStartTime(Instant attemptStartTime) {
        this.attemptStartTime = attemptStartTime;
    }

    public Instant getAttemptEndTime() {
        return this.attemptEndTime;
    }

    public DeliveryAttempt attemptEndTime(Instant attemptEndTime) {
        this.setAttemptEndTime(attemptEndTime);
        return this;
    }

    public void setAttemptEndTime(Instant attemptEndTime) {
        this.attemptEndTime = attemptEndTime;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public DeliveryAttempt createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public DeliveryAttempt updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public DeliveryAttempt ipAddress(String ipAddress) {
        this.setIpAddress(ipAddress);
        return this;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Boolean getLocationTracked() {
        return this.locationTracked;
    }

    public DeliveryAttempt locationTracked(Boolean locationTracked) {
        this.setLocationTracked(locationTracked);
        return this;
    }

    public void setLocationTracked(Boolean locationTracked) {
        this.locationTracked = locationTracked;
    }

    public Boolean getComplianceChecked() {
        return this.complianceChecked;
    }

    public DeliveryAttempt complianceChecked(Boolean complianceChecked) {
        this.setComplianceChecked(complianceChecked);
        return this;
    }

    public void setComplianceChecked(Boolean complianceChecked) {
        this.complianceChecked = complianceChecked;
    }

    public String getAgentNotes() {
        return this.agentNotes;
    }

    public DeliveryAttempt agentNotes(String agentNotes) {
        this.setAgentNotes(agentNotes);
        return this;
    }

    public void setAgentNotes(String agentNotes) {
        this.agentNotes = agentNotes;
    }

    public String getCustomerComments() {
        return this.customerComments;
    }

    public DeliveryAttempt customerComments(String customerComments) {
        this.setCustomerComments(customerComments);
        return this;
    }

    public void setCustomerComments(String customerComments) {
        this.customerComments = customerComments;
    }

    public String getInternalNotes() {
        return this.internalNotes;
    }

    public DeliveryAttempt internalNotes(String internalNotes) {
        this.setInternalNotes(internalNotes);
        return this;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }

    public String getAttachments() {
        return this.attachments;
    }

    public DeliveryAttempt attachments(String attachments) {
        this.setAttachments(attachments);
        return this;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public String getAudioRecording() {
        return this.audioRecording;
    }

    public DeliveryAttempt audioRecording(String audioRecording) {
        this.setAudioRecording(audioRecording);
        return this;
    }

    public void setAudioRecording(String audioRecording) {
        this.audioRecording = audioRecording;
    }

    public String getVideoRecording() {
        return this.videoRecording;
    }

    public DeliveryAttempt videoRecording(String videoRecording) {
        this.setVideoRecording(videoRecording);
        return this;
    }

    public void setVideoRecording(String videoRecording) {
        this.videoRecording = videoRecording;
    }

    public UserProfile getDeliveryAgent() {
        return this.deliveryAgent;
    }

    public void setDeliveryAgent(UserProfile userProfile) {
        this.deliveryAgent = userProfile;
    }

    public DeliveryAttempt deliveryAgent(UserProfile userProfile) {
        this.setDeliveryAgent(userProfile);
        return this;
    }

    public Pincode getPincode() {
        return this.pincode;
    }

    public void setPincode(Pincode pincode) {
        this.pincode = pincode;
    }

    public DeliveryAttempt pincode(Pincode pincode) {
        this.setPincode(pincode);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public DeliveryAttempt createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public DeliveryAttempt modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public DeliveryAttempt order(Order order) {
        this.setOrder(order);
        return this;
    }

    public Shipment getShipment() {
        return this.shipment;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }

    public DeliveryAttempt shipment(Shipment shipment) {
        this.setShipment(shipment);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryAttempt)) {
            return false;
        }
        return id != null && id.equals(((DeliveryAttempt) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DeliveryAttempt{" +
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
            "}";
    }
}
