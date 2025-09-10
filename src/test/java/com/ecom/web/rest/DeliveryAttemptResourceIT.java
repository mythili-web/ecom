package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.DeliveryAttempt;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.BuildingType;
import com.ecom.domain.enumeration.DeliveryAttemptStatus;
import com.ecom.domain.enumeration.DeliveryFailureReason;
import com.ecom.domain.enumeration.DeliveryProofType;
import com.ecom.domain.enumeration.EscalationLevel;
import com.ecom.domain.enumeration.NotificationChannel;
import com.ecom.domain.enumeration.PackageCondition;
import com.ecom.domain.enumeration.TrafficCondition;
import com.ecom.domain.enumeration.WeatherCondition;
import com.ecom.repository.DeliveryAttemptRepository;
import com.ecom.repository.search.DeliveryAttemptSearchRepository;
import com.ecom.service.dto.DeliveryAttemptDTO;
import com.ecom.service.mapper.DeliveryAttemptMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import javax.persistence.EntityManager;
import org.apache.commons.collections4.IterableUtils;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Base64Utils;

/**
 * Integration tests for the {@link DeliveryAttemptResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class DeliveryAttemptResourceIT {

    private static final Integer DEFAULT_ATTEMPT_NUMBER = 1;
    private static final Integer UPDATED_ATTEMPT_NUMBER = 2;

    private static final LocalDate DEFAULT_ATTEMPT_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_ATTEMPT_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_ATTEMPT_TIME = "AAAAAAAAAA";
    private static final String UPDATED_ATTEMPT_TIME = "BBBBBBBBBB";

    private static final DeliveryAttemptStatus DEFAULT_STATUS = DeliveryAttemptStatus.SUCCESS;
    private static final DeliveryAttemptStatus UPDATED_STATUS = DeliveryAttemptStatus.FAILED;

    private static final String DEFAULT_DELIVERY_AGENT_NAME_NAME = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_AGENT_NAME_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_AGENT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_AGENT_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_VEHICLE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_VEHICLE_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_ATTEMPT_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_ATTEMPT_LOCATION = "BBBBBBBBBB";

    private static final String DEFAULT_GPS_COORDINATES = "AAAAAAAAAA";
    private static final String UPDATED_GPS_COORDINATES = "BBBBBBBBBB";

    private static final DeliveryFailureReason DEFAULT_FAILURE_REASON = DeliveryFailureReason.CUSTOMER_NOT_AVAILABLE;
    private static final DeliveryFailureReason UPDATED_FAILURE_REASON = DeliveryFailureReason.WRONG_ADDRESS;

    private static final String DEFAULT_FAILURE_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_FAILURE_DESCRIPTION = "BBBBBBBBBB";

    private static final Boolean DEFAULT_CUSTOMER_AVAILABLE = false;
    private static final Boolean UPDATED_CUSTOMER_AVAILABLE = true;

    private static final Integer DEFAULT_CUSTOMER_CONTACT_ATTEMPTS = 0;
    private static final Integer UPDATED_CUSTOMER_CONTACT_ATTEMPTS = 1;

    private static final Boolean DEFAULT_ALTERNATE_PERSON_RECEIVED = false;
    private static final Boolean UPDATED_ALTERNATE_PERSON_RECEIVED = true;

    private static final String DEFAULT_ALTERNATE_PERSON_NAME = "AAAAAAAAAA";
    private static final String UPDATED_ALTERNATE_PERSON_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_ALTERNATE_PERSON_RELATION = "AAAAAAAAAA";
    private static final String UPDATED_ALTERNATE_PERSON_RELATION = "BBBBBBBBBB";

    private static final String DEFAULT_ALTERNATE_PERSON_ID = "AAAAAAAAAA";
    private static final String UPDATED_ALTERNATE_PERSON_ID = "BBBBBBBBBB";

    private static final DeliveryProofType DEFAULT_DELIVERY_PROOF_TYPE = DeliveryProofType.DIGITAL_SIGNATURE;
    private static final DeliveryProofType UPDATED_DELIVERY_PROOF_TYPE = DeliveryProofType.PHOTO_PROOF;

    private static final String DEFAULT_SIGNATURE_IMAGE = "AAAAAAAAAA";
    private static final String UPDATED_SIGNATURE_IMAGE = "BBBBBBBBBB";

    private static final String DEFAULT_DELIVERY_PHOTO = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_PHOTO = "BBBBBBBBBB";

    private static final Boolean DEFAULT_OTP_VERIFIED = false;
    private static final Boolean UPDATED_OTP_VERIFIED = true;

    private static final Boolean DEFAULT_ID_VERIFICATION_DONE = false;
    private static final Boolean UPDATED_ID_VERIFICATION_DONE = true;

    private static final String DEFAULT_VERIFICATION_DETAILS = "AAAAAAAAAA";
    private static final String UPDATED_VERIFICATION_DETAILS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_RESCHEDULED = false;
    private static final Boolean UPDATED_IS_RESCHEDULED = true;

    private static final LocalDate DEFAULT_NEXT_ATTEMPT_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_NEXT_ATTEMPT_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_NEXT_ATTEMPT_TIME_SLOT = "AAAAAAAAAA";
    private static final String UPDATED_NEXT_ATTEMPT_TIME_SLOT = "BBBBBBBBBB";

    private static final String DEFAULT_RESCHEDULE_REASON = "AAAAAAAAAA";
    private static final String UPDATED_RESCHEDULE_REASON = "BBBBBBBBBB";

    private static final Boolean DEFAULT_CUSTOMER_REQUESTED_RESCHEDULE = false;
    private static final Boolean UPDATED_CUSTOMER_REQUESTED_RESCHEDULE = true;

    private static final Boolean DEFAULT_MAX_ATTEMPTS_REACHED = false;
    private static final Boolean UPDATED_MAX_ATTEMPTS_REACHED = true;

    private static final Boolean DEFAULT_ADDRESS_ACCESSIBLE = false;
    private static final Boolean UPDATED_ADDRESS_ACCESSIBLE = true;

    private static final BuildingType DEFAULT_BUILDING_TYPE = BuildingType.APARTMENT;
    private static final BuildingType UPDATED_BUILDING_TYPE = BuildingType.INDEPENDENT_HOUSE;

    private static final String DEFAULT_FLOOR_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_FLOOR_NUMBER = "BBBBBBBBBB";

    private static final Boolean DEFAULT_HAS_ELEVATOR = false;
    private static final Boolean UPDATED_HAS_ELEVATOR = true;

    private static final Boolean DEFAULT_SECURITY_AVAILABLE = false;
    private static final Boolean UPDATED_SECURITY_AVAILABLE = true;

    private static final String DEFAULT_ACCESS_INSTRUCTIONS = "AAAAAAAAAA";
    private static final String UPDATED_ACCESS_INSTRUCTIONS = "BBBBBBBBBB";

    private static final String DEFAULT_LANDMARK_NEARBY = "AAAAAAAAAA";
    private static final String UPDATED_LANDMARK_NEARBY = "BBBBBBBBBB";

    private static final Boolean DEFAULT_CUSTOMER_NOTIFIED = false;
    private static final Boolean UPDATED_CUSTOMER_NOTIFIED = true;

    private static final NotificationChannel DEFAULT_NOTIFICATION_METHOD = NotificationChannel.EMAIL;
    private static final NotificationChannel UPDATED_NOTIFICATION_METHOD = NotificationChannel.SMS;

    private static final String DEFAULT_CUSTOMER_RESPONSE = "AAAAAAAAAA";
    private static final String UPDATED_CUSTOMER_RESPONSE = "BBBBBBBBBB";

    private static final String DEFAULT_LANGUAGE_USED = "AAAAAAAAAA";
    private static final String UPDATED_LANGUAGE_USED = "BBBBBBBBBB";

    private static final Boolean DEFAULT_COMMUNICATION_BARRIER = false;
    private static final Boolean UPDATED_COMMUNICATION_BARRIER = true;

    private static final PackageCondition DEFAULT_PACKAGE_CONDITION = PackageCondition.PERFECT;
    private static final PackageCondition UPDATED_PACKAGE_CONDITION = PackageCondition.GOOD;

    private static final Boolean DEFAULT_PACKAGE_TAMPERED = false;
    private static final Boolean UPDATED_PACKAGE_TAMPERED = true;

    private static final String DEFAULT_TAMPERING_DETAILS = "AAAAAAAAAA";
    private static final String UPDATED_TAMPERING_DETAILS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_WEIGHT_VERIFIED = false;
    private static final Boolean UPDATED_WEIGHT_VERIFIED = true;

    private static final Double DEFAULT_ACTUAL_WEIGHT = 1D;
    private static final Double UPDATED_ACTUAL_WEIGHT = 2D;

    private static final Double DEFAULT_EXPECTED_WEIGHT = 1D;
    private static final Double UPDATED_EXPECTED_WEIGHT = 2D;

    private static final WeatherCondition DEFAULT_WEATHER_CONDITION = WeatherCondition.SUNNY;
    private static final WeatherCondition UPDATED_WEATHER_CONDITION = WeatherCondition.CLOUDY;

    private static final TrafficCondition DEFAULT_TRAFFIC_CONDITION = TrafficCondition.LIGHT;
    private static final TrafficCondition UPDATED_TRAFFIC_CONDITION = TrafficCondition.MODERATE;

    private static final Boolean DEFAULT_HOLIDAY_OR_EVENT = false;
    private static final Boolean UPDATED_HOLIDAY_OR_EVENT = true;

    private static final String DEFAULT_AREA_RESTRICTIONS = "AAAAAAAAAA";
    private static final String UPDATED_AREA_RESTRICTIONS = "BBBBBBBBBB";

    private static final String DEFAULT_EXTERNAL_FACTORS = "AAAAAAAAAA";
    private static final String UPDATED_EXTERNAL_FACTORS = "BBBBBBBBBB";

    private static final Integer DEFAULT_ATTEMPT_DURATION = 1;
    private static final Integer UPDATED_ATTEMPT_DURATION = 2;

    private static final Integer DEFAULT_TRAVEL_TIME_TO_LOCATION = 1;
    private static final Integer UPDATED_TRAVEL_TIME_TO_LOCATION = 2;

    private static final Integer DEFAULT_WAITING_TIME = 1;
    private static final Integer UPDATED_WAITING_TIME = 2;

    private static final Integer DEFAULT_RETURN_JOURNEY_TIME = 1;
    private static final Integer UPDATED_RETURN_JOURNEY_TIME = 2;

    private static final BigDecimal DEFAULT_FUEL_COST = new BigDecimal(0);
    private static final BigDecimal UPDATED_FUEL_COST = new BigDecimal(1);

    private static final BigDecimal DEFAULT_ATTEMPT_COST = new BigDecimal(0);
    private static final BigDecimal UPDATED_ATTEMPT_COST = new BigDecimal(1);

    private static final Boolean DEFAULT_SUPERVISOR_VERIFIED = false;
    private static final Boolean UPDATED_SUPERVISOR_VERIFIED = true;

    private static final String DEFAULT_SUPERVISOR_COMMENTS = "AAAAAAAAAA";
    private static final String UPDATED_SUPERVISOR_COMMENTS = "BBBBBBBBBB";

    private static final Integer DEFAULT_CUSTOMER_SATISFACTION_RATING = 1;
    private static final Integer UPDATED_CUSTOMER_SATISFACTION_RATING = 2;

    private static final Integer DEFAULT_AGENT_PERFORMANCE_RATING = 1;
    private static final Integer UPDATED_AGENT_PERFORMANCE_RATING = 2;

    private static final Double DEFAULT_QUALITY_SCORE = 0D;
    private static final Double UPDATED_QUALITY_SCORE = 1D;

    private static final Boolean DEFAULT_FOLLOW_UP_REQUIRED = false;
    private static final Boolean UPDATED_FOLLOW_UP_REQUIRED = true;

    private static final LocalDate DEFAULT_FOLLOW_UP_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FOLLOW_UP_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_FOLLOW_UP_ASSIGNED_TO = "AAAAAAAAAA";
    private static final String UPDATED_FOLLOW_UP_ASSIGNED_TO = "BBBBBBBBBB";

    private static final EscalationLevel DEFAULT_ESCALATION_LEVEL = EscalationLevel.NONE;
    private static final EscalationLevel UPDATED_ESCALATION_LEVEL = EscalationLevel.LEVEL_1;

    private static final Boolean DEFAULT_MANAGER_NOTIFIED = false;
    private static final Boolean UPDATED_MANAGER_NOTIFIED = true;

    private static final String DEFAULT_APP_VERSION = "AAAAAAAAAA";
    private static final String UPDATED_APP_VERSION = "BBBBBBBBBB";

    private static final String DEFAULT_DEVICE_INFO = "AAAAAAAAAA";
    private static final String UPDATED_DEVICE_INFO = "BBBBBBBBBB";

    private static final Boolean DEFAULT_INTERNET_CONNECTIVITY = false;
    private static final Boolean UPDATED_INTERNET_CONNECTIVITY = true;

    private static final Double DEFAULT_GPS_ACCURACY = 1D;
    private static final Double UPDATED_GPS_ACCURACY = 2D;

    private static final Integer DEFAULT_BATTERY_LEVEL = 0;
    private static final Integer UPDATED_BATTERY_LEVEL = 1;

    private static final Boolean DEFAULT_DATA_SYNC = false;
    private static final Boolean UPDATED_DATA_SYNC = true;

    private static final Instant DEFAULT_ATTEMPT_START_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ATTEMPT_START_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_ATTEMPT_END_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ATTEMPT_END_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_IP_ADDRESS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_LOCATION_TRACKED = false;
    private static final Boolean UPDATED_LOCATION_TRACKED = true;

    private static final Boolean DEFAULT_COMPLIANCE_CHECKED = false;
    private static final Boolean UPDATED_COMPLIANCE_CHECKED = true;

    private static final String DEFAULT_AGENT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_AGENT_NOTES = "BBBBBBBBBB";

    private static final String DEFAULT_CUSTOMER_COMMENTS = "AAAAAAAAAA";
    private static final String UPDATED_CUSTOMER_COMMENTS = "BBBBBBBBBB";

    private static final String DEFAULT_INTERNAL_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_INTERNAL_NOTES = "BBBBBBBBBB";

    private static final String DEFAULT_ATTACHMENTS = "AAAAAAAAAA";
    private static final String UPDATED_ATTACHMENTS = "BBBBBBBBBB";

    private static final String DEFAULT_AUDIO_RECORDING = "AAAAAAAAAA";
    private static final String UPDATED_AUDIO_RECORDING = "BBBBBBBBBB";

    private static final String DEFAULT_VIDEO_RECORDING = "AAAAAAAAAA";
    private static final String UPDATED_VIDEO_RECORDING = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/delivery-attempts";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/delivery-attempts";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private DeliveryAttemptRepository deliveryAttemptRepository;

    @Autowired
    private DeliveryAttemptMapper deliveryAttemptMapper;

    @Autowired
    private DeliveryAttemptSearchRepository deliveryAttemptSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDeliveryAttemptMockMvc;

    private DeliveryAttempt deliveryAttempt;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DeliveryAttempt createEntity(EntityManager em) {
        DeliveryAttempt deliveryAttempt = new DeliveryAttempt()
            .attemptNumber(DEFAULT_ATTEMPT_NUMBER)
            .attemptDate(DEFAULT_ATTEMPT_DATE)
            .attemptTime(DEFAULT_ATTEMPT_TIME)
            .status(DEFAULT_STATUS)
            .deliveryAgentNameName(DEFAULT_DELIVERY_AGENT_NAME_NAME)
            .agentPhone(DEFAULT_AGENT_PHONE)
            .vehicleNumber(DEFAULT_VEHICLE_NUMBER)
            .attemptLocation(DEFAULT_ATTEMPT_LOCATION)
            .gpsCoordinates(DEFAULT_GPS_COORDINATES)
            .failureReason(DEFAULT_FAILURE_REASON)
            .failureDescription(DEFAULT_FAILURE_DESCRIPTION)
            .customerAvailable(DEFAULT_CUSTOMER_AVAILABLE)
            .customerContactAttempts(DEFAULT_CUSTOMER_CONTACT_ATTEMPTS)
            .alternatePersonReceived(DEFAULT_ALTERNATE_PERSON_RECEIVED)
            .alternatePersonName(DEFAULT_ALTERNATE_PERSON_NAME)
            .alternatePersonRelation(DEFAULT_ALTERNATE_PERSON_RELATION)
            .alternatePersonId(DEFAULT_ALTERNATE_PERSON_ID)
            .deliveryProofType(DEFAULT_DELIVERY_PROOF_TYPE)
            .signatureImage(DEFAULT_SIGNATURE_IMAGE)
            .deliveryPhoto(DEFAULT_DELIVERY_PHOTO)
            .otpVerified(DEFAULT_OTP_VERIFIED)
            .idVerificationDone(DEFAULT_ID_VERIFICATION_DONE)
            .verificationDetails(DEFAULT_VERIFICATION_DETAILS)
            .isRescheduled(DEFAULT_IS_RESCHEDULED)
            .nextAttemptDate(DEFAULT_NEXT_ATTEMPT_DATE)
            .nextAttemptTimeSlot(DEFAULT_NEXT_ATTEMPT_TIME_SLOT)
            .rescheduleReason(DEFAULT_RESCHEDULE_REASON)
            .customerRequestedReschedule(DEFAULT_CUSTOMER_REQUESTED_RESCHEDULE)
            .maxAttemptsReached(DEFAULT_MAX_ATTEMPTS_REACHED)
            .addressAccessible(DEFAULT_ADDRESS_ACCESSIBLE)
            .buildingType(DEFAULT_BUILDING_TYPE)
            .floorNumber(DEFAULT_FLOOR_NUMBER)
            .hasElevator(DEFAULT_HAS_ELEVATOR)
            .securityAvailable(DEFAULT_SECURITY_AVAILABLE)
            .accessInstructions(DEFAULT_ACCESS_INSTRUCTIONS)
            .landmarkNearby(DEFAULT_LANDMARK_NEARBY)
            .customerNotified(DEFAULT_CUSTOMER_NOTIFIED)
            .notificationMethod(DEFAULT_NOTIFICATION_METHOD)
            .customerResponse(DEFAULT_CUSTOMER_RESPONSE)
            .languageUsed(DEFAULT_LANGUAGE_USED)
            .communicationBarrier(DEFAULT_COMMUNICATION_BARRIER)
            .packageCondition(DEFAULT_PACKAGE_CONDITION)
            .packageTampered(DEFAULT_PACKAGE_TAMPERED)
            .tamperingDetails(DEFAULT_TAMPERING_DETAILS)
            .weightVerified(DEFAULT_WEIGHT_VERIFIED)
            .actualWeight(DEFAULT_ACTUAL_WEIGHT)
            .expectedWeight(DEFAULT_EXPECTED_WEIGHT)
            .weatherCondition(DEFAULT_WEATHER_CONDITION)
            .trafficCondition(DEFAULT_TRAFFIC_CONDITION)
            .holidayOrEvent(DEFAULT_HOLIDAY_OR_EVENT)
            .areaRestrictions(DEFAULT_AREA_RESTRICTIONS)
            .externalFactors(DEFAULT_EXTERNAL_FACTORS)
            .attemptDuration(DEFAULT_ATTEMPT_DURATION)
            .travelTimeToLocation(DEFAULT_TRAVEL_TIME_TO_LOCATION)
            .waitingTime(DEFAULT_WAITING_TIME)
            .returnJourneyTime(DEFAULT_RETURN_JOURNEY_TIME)
            .fuelCost(DEFAULT_FUEL_COST)
            .attemptCost(DEFAULT_ATTEMPT_COST)
            .supervisorVerified(DEFAULT_SUPERVISOR_VERIFIED)
            .supervisorComments(DEFAULT_SUPERVISOR_COMMENTS)
            .customerSatisfactionRating(DEFAULT_CUSTOMER_SATISFACTION_RATING)
            .agentPerformanceRating(DEFAULT_AGENT_PERFORMANCE_RATING)
            .qualityScore(DEFAULT_QUALITY_SCORE)
            .followUpRequired(DEFAULT_FOLLOW_UP_REQUIRED)
            .followUpDate(DEFAULT_FOLLOW_UP_DATE)
            .followUpAssignedTo(DEFAULT_FOLLOW_UP_ASSIGNED_TO)
            .escalationLevel(DEFAULT_ESCALATION_LEVEL)
            .managerNotified(DEFAULT_MANAGER_NOTIFIED)
            .appVersion(DEFAULT_APP_VERSION)
            .deviceInfo(DEFAULT_DEVICE_INFO)
            .internetConnectivity(DEFAULT_INTERNET_CONNECTIVITY)
            .gpsAccuracy(DEFAULT_GPS_ACCURACY)
            .batteryLevel(DEFAULT_BATTERY_LEVEL)
            .dataSync(DEFAULT_DATA_SYNC)
            .attemptStartTime(DEFAULT_ATTEMPT_START_TIME)
            .attemptEndTime(DEFAULT_ATTEMPT_END_TIME)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT)
            .ipAddress(DEFAULT_IP_ADDRESS)
            .locationTracked(DEFAULT_LOCATION_TRACKED)
            .complianceChecked(DEFAULT_COMPLIANCE_CHECKED)
            .agentNotes(DEFAULT_AGENT_NOTES)
            .customerComments(DEFAULT_CUSTOMER_COMMENTS)
            .internalNotes(DEFAULT_INTERNAL_NOTES)
            .attachments(DEFAULT_ATTACHMENTS)
            .audioRecording(DEFAULT_AUDIO_RECORDING)
            .videoRecording(DEFAULT_VIDEO_RECORDING);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        deliveryAttempt.setCreatedBy(user);
        return deliveryAttempt;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DeliveryAttempt createUpdatedEntity(EntityManager em) {
        DeliveryAttempt deliveryAttempt = new DeliveryAttempt()
            .attemptNumber(UPDATED_ATTEMPT_NUMBER)
            .attemptDate(UPDATED_ATTEMPT_DATE)
            .attemptTime(UPDATED_ATTEMPT_TIME)
            .status(UPDATED_STATUS)
            .deliveryAgentNameName(UPDATED_DELIVERY_AGENT_NAME_NAME)
            .agentPhone(UPDATED_AGENT_PHONE)
            .vehicleNumber(UPDATED_VEHICLE_NUMBER)
            .attemptLocation(UPDATED_ATTEMPT_LOCATION)
            .gpsCoordinates(UPDATED_GPS_COORDINATES)
            .failureReason(UPDATED_FAILURE_REASON)
            .failureDescription(UPDATED_FAILURE_DESCRIPTION)
            .customerAvailable(UPDATED_CUSTOMER_AVAILABLE)
            .customerContactAttempts(UPDATED_CUSTOMER_CONTACT_ATTEMPTS)
            .alternatePersonReceived(UPDATED_ALTERNATE_PERSON_RECEIVED)
            .alternatePersonName(UPDATED_ALTERNATE_PERSON_NAME)
            .alternatePersonRelation(UPDATED_ALTERNATE_PERSON_RELATION)
            .alternatePersonId(UPDATED_ALTERNATE_PERSON_ID)
            .deliveryProofType(UPDATED_DELIVERY_PROOF_TYPE)
            .signatureImage(UPDATED_SIGNATURE_IMAGE)
            .deliveryPhoto(UPDATED_DELIVERY_PHOTO)
            .otpVerified(UPDATED_OTP_VERIFIED)
            .idVerificationDone(UPDATED_ID_VERIFICATION_DONE)
            .verificationDetails(UPDATED_VERIFICATION_DETAILS)
            .isRescheduled(UPDATED_IS_RESCHEDULED)
            .nextAttemptDate(UPDATED_NEXT_ATTEMPT_DATE)
            .nextAttemptTimeSlot(UPDATED_NEXT_ATTEMPT_TIME_SLOT)
            .rescheduleReason(UPDATED_RESCHEDULE_REASON)
            .customerRequestedReschedule(UPDATED_CUSTOMER_REQUESTED_RESCHEDULE)
            .maxAttemptsReached(UPDATED_MAX_ATTEMPTS_REACHED)
            .addressAccessible(UPDATED_ADDRESS_ACCESSIBLE)
            .buildingType(UPDATED_BUILDING_TYPE)
            .floorNumber(UPDATED_FLOOR_NUMBER)
            .hasElevator(UPDATED_HAS_ELEVATOR)
            .securityAvailable(UPDATED_SECURITY_AVAILABLE)
            .accessInstructions(UPDATED_ACCESS_INSTRUCTIONS)
            .landmarkNearby(UPDATED_LANDMARK_NEARBY)
            .customerNotified(UPDATED_CUSTOMER_NOTIFIED)
            .notificationMethod(UPDATED_NOTIFICATION_METHOD)
            .customerResponse(UPDATED_CUSTOMER_RESPONSE)
            .languageUsed(UPDATED_LANGUAGE_USED)
            .communicationBarrier(UPDATED_COMMUNICATION_BARRIER)
            .packageCondition(UPDATED_PACKAGE_CONDITION)
            .packageTampered(UPDATED_PACKAGE_TAMPERED)
            .tamperingDetails(UPDATED_TAMPERING_DETAILS)
            .weightVerified(UPDATED_WEIGHT_VERIFIED)
            .actualWeight(UPDATED_ACTUAL_WEIGHT)
            .expectedWeight(UPDATED_EXPECTED_WEIGHT)
            .weatherCondition(UPDATED_WEATHER_CONDITION)
            .trafficCondition(UPDATED_TRAFFIC_CONDITION)
            .holidayOrEvent(UPDATED_HOLIDAY_OR_EVENT)
            .areaRestrictions(UPDATED_AREA_RESTRICTIONS)
            .externalFactors(UPDATED_EXTERNAL_FACTORS)
            .attemptDuration(UPDATED_ATTEMPT_DURATION)
            .travelTimeToLocation(UPDATED_TRAVEL_TIME_TO_LOCATION)
            .waitingTime(UPDATED_WAITING_TIME)
            .returnJourneyTime(UPDATED_RETURN_JOURNEY_TIME)
            .fuelCost(UPDATED_FUEL_COST)
            .attemptCost(UPDATED_ATTEMPT_COST)
            .supervisorVerified(UPDATED_SUPERVISOR_VERIFIED)
            .supervisorComments(UPDATED_SUPERVISOR_COMMENTS)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .agentPerformanceRating(UPDATED_AGENT_PERFORMANCE_RATING)
            .qualityScore(UPDATED_QUALITY_SCORE)
            .followUpRequired(UPDATED_FOLLOW_UP_REQUIRED)
            .followUpDate(UPDATED_FOLLOW_UP_DATE)
            .followUpAssignedTo(UPDATED_FOLLOW_UP_ASSIGNED_TO)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .managerNotified(UPDATED_MANAGER_NOTIFIED)
            .appVersion(UPDATED_APP_VERSION)
            .deviceInfo(UPDATED_DEVICE_INFO)
            .internetConnectivity(UPDATED_INTERNET_CONNECTIVITY)
            .gpsAccuracy(UPDATED_GPS_ACCURACY)
            .batteryLevel(UPDATED_BATTERY_LEVEL)
            .dataSync(UPDATED_DATA_SYNC)
            .attemptStartTime(UPDATED_ATTEMPT_START_TIME)
            .attemptEndTime(UPDATED_ATTEMPT_END_TIME)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .ipAddress(UPDATED_IP_ADDRESS)
            .locationTracked(UPDATED_LOCATION_TRACKED)
            .complianceChecked(UPDATED_COMPLIANCE_CHECKED)
            .agentNotes(UPDATED_AGENT_NOTES)
            .customerComments(UPDATED_CUSTOMER_COMMENTS)
            .internalNotes(UPDATED_INTERNAL_NOTES)
            .attachments(UPDATED_ATTACHMENTS)
            .audioRecording(UPDATED_AUDIO_RECORDING)
            .videoRecording(UPDATED_VIDEO_RECORDING);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        deliveryAttempt.setCreatedBy(user);
        return deliveryAttempt;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        deliveryAttemptSearchRepository.deleteAll();
        assertThat(deliveryAttemptSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        deliveryAttempt = createEntity(em);
    }

    @Test
    @Transactional
    void createDeliveryAttempt() throws Exception {
        int databaseSizeBeforeCreate = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        // Create the DeliveryAttempt
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);
        restDeliveryAttemptMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isCreated());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        DeliveryAttempt testDeliveryAttempt = deliveryAttemptList.get(deliveryAttemptList.size() - 1);
        assertThat(testDeliveryAttempt.getAttemptNumber()).isEqualTo(DEFAULT_ATTEMPT_NUMBER);
        assertThat(testDeliveryAttempt.getAttemptDate()).isEqualTo(DEFAULT_ATTEMPT_DATE);
        assertThat(testDeliveryAttempt.getAttemptTime()).isEqualTo(DEFAULT_ATTEMPT_TIME);
        assertThat(testDeliveryAttempt.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testDeliveryAttempt.getdeliveryAgentNameName()).isEqualTo(DEFAULT_DELIVERY_AGENT_NAME);
        assertThat(testDeliveryAttempt.getAgentPhone()).isEqualTo(DEFAULT_AGENT_PHONE);
        assertThat(testDeliveryAttempt.getVehicleNumber()).isEqualTo(DEFAULT_VEHICLE_NUMBER);
        assertThat(testDeliveryAttempt.getAttemptLocation()).isEqualTo(DEFAULT_ATTEMPT_LOCATION);
        assertThat(testDeliveryAttempt.getGpsCoordinates()).isEqualTo(DEFAULT_GPS_COORDINATES);
        assertThat(testDeliveryAttempt.getFailureReason()).isEqualTo(DEFAULT_FAILURE_REASON);
        assertThat(testDeliveryAttempt.getFailureDescription()).isEqualTo(DEFAULT_FAILURE_DESCRIPTION);
        assertThat(testDeliveryAttempt.getCustomerAvailable()).isEqualTo(DEFAULT_CUSTOMER_AVAILABLE);
        assertThat(testDeliveryAttempt.getCustomerContactAttempts()).isEqualTo(DEFAULT_CUSTOMER_CONTACT_ATTEMPTS);
        assertThat(testDeliveryAttempt.getAlternatePersonReceived()).isEqualTo(DEFAULT_ALTERNATE_PERSON_RECEIVED);
        assertThat(testDeliveryAttempt.getAlternatePersonName()).isEqualTo(DEFAULT_ALTERNATE_PERSON_NAME);
        assertThat(testDeliveryAttempt.getAlternatePersonRelation()).isEqualTo(DEFAULT_ALTERNATE_PERSON_RELATION);
        assertThat(testDeliveryAttempt.getAlternatePersonId()).isEqualTo(DEFAULT_ALTERNATE_PERSON_ID);
        assertThat(testDeliveryAttempt.getDeliveryProofType()).isEqualTo(DEFAULT_DELIVERY_PROOF_TYPE);
        assertThat(testDeliveryAttempt.getSignatureImage()).isEqualTo(DEFAULT_SIGNATURE_IMAGE);
        assertThat(testDeliveryAttempt.getDeliveryPhoto()).isEqualTo(DEFAULT_DELIVERY_PHOTO);
        assertThat(testDeliveryAttempt.getOtpVerified()).isEqualTo(DEFAULT_OTP_VERIFIED);
        assertThat(testDeliveryAttempt.getIdVerificationDone()).isEqualTo(DEFAULT_ID_VERIFICATION_DONE);
        assertThat(testDeliveryAttempt.getVerificationDetails()).isEqualTo(DEFAULT_VERIFICATION_DETAILS);
        assertThat(testDeliveryAttempt.getIsRescheduled()).isEqualTo(DEFAULT_IS_RESCHEDULED);
        assertThat(testDeliveryAttempt.getNextAttemptDate()).isEqualTo(DEFAULT_NEXT_ATTEMPT_DATE);
        assertThat(testDeliveryAttempt.getNextAttemptTimeSlot()).isEqualTo(DEFAULT_NEXT_ATTEMPT_TIME_SLOT);
        assertThat(testDeliveryAttempt.getRescheduleReason()).isEqualTo(DEFAULT_RESCHEDULE_REASON);
        assertThat(testDeliveryAttempt.getCustomerRequestedReschedule()).isEqualTo(DEFAULT_CUSTOMER_REQUESTED_RESCHEDULE);
        assertThat(testDeliveryAttempt.getMaxAttemptsReached()).isEqualTo(DEFAULT_MAX_ATTEMPTS_REACHED);
        assertThat(testDeliveryAttempt.getAddressAccessible()).isEqualTo(DEFAULT_ADDRESS_ACCESSIBLE);
        assertThat(testDeliveryAttempt.getBuildingType()).isEqualTo(DEFAULT_BUILDING_TYPE);
        assertThat(testDeliveryAttempt.getFloorNumber()).isEqualTo(DEFAULT_FLOOR_NUMBER);
        assertThat(testDeliveryAttempt.getHasElevator()).isEqualTo(DEFAULT_HAS_ELEVATOR);
        assertThat(testDeliveryAttempt.getSecurityAvailable()).isEqualTo(DEFAULT_SECURITY_AVAILABLE);
        assertThat(testDeliveryAttempt.getAccessInstructions()).isEqualTo(DEFAULT_ACCESS_INSTRUCTIONS);
        assertThat(testDeliveryAttempt.getLandmarkNearby()).isEqualTo(DEFAULT_LANDMARK_NEARBY);
        assertThat(testDeliveryAttempt.getCustomerNotified()).isEqualTo(DEFAULT_CUSTOMER_NOTIFIED);
        assertThat(testDeliveryAttempt.getNotificationMethod()).isEqualTo(DEFAULT_NOTIFICATION_METHOD);
        assertThat(testDeliveryAttempt.getCustomerResponse()).isEqualTo(DEFAULT_CUSTOMER_RESPONSE);
        assertThat(testDeliveryAttempt.getLanguageUsed()).isEqualTo(DEFAULT_LANGUAGE_USED);
        assertThat(testDeliveryAttempt.getCommunicationBarrier()).isEqualTo(DEFAULT_COMMUNICATION_BARRIER);
        assertThat(testDeliveryAttempt.getPackageCondition()).isEqualTo(DEFAULT_PACKAGE_CONDITION);
        assertThat(testDeliveryAttempt.getPackageTampered()).isEqualTo(DEFAULT_PACKAGE_TAMPERED);
        assertThat(testDeliveryAttempt.getTamperingDetails()).isEqualTo(DEFAULT_TAMPERING_DETAILS);
        assertThat(testDeliveryAttempt.getWeightVerified()).isEqualTo(DEFAULT_WEIGHT_VERIFIED);
        assertThat(testDeliveryAttempt.getActualWeight()).isEqualTo(DEFAULT_ACTUAL_WEIGHT);
        assertThat(testDeliveryAttempt.getExpectedWeight()).isEqualTo(DEFAULT_EXPECTED_WEIGHT);
        assertThat(testDeliveryAttempt.getWeatherCondition()).isEqualTo(DEFAULT_WEATHER_CONDITION);
        assertThat(testDeliveryAttempt.getTrafficCondition()).isEqualTo(DEFAULT_TRAFFIC_CONDITION);
        assertThat(testDeliveryAttempt.getHolidayOrEvent()).isEqualTo(DEFAULT_HOLIDAY_OR_EVENT);
        assertThat(testDeliveryAttempt.getAreaRestrictions()).isEqualTo(DEFAULT_AREA_RESTRICTIONS);
        assertThat(testDeliveryAttempt.getExternalFactors()).isEqualTo(DEFAULT_EXTERNAL_FACTORS);
        assertThat(testDeliveryAttempt.getAttemptDuration()).isEqualTo(DEFAULT_ATTEMPT_DURATION);
        assertThat(testDeliveryAttempt.getTravelTimeToLocation()).isEqualTo(DEFAULT_TRAVEL_TIME_TO_LOCATION);
        assertThat(testDeliveryAttempt.getWaitingTime()).isEqualTo(DEFAULT_WAITING_TIME);
        assertThat(testDeliveryAttempt.getReturnJourneyTime()).isEqualTo(DEFAULT_RETURN_JOURNEY_TIME);
        assertThat(testDeliveryAttempt.getFuelCost()).isEqualByComparingTo(DEFAULT_FUEL_COST);
        assertThat(testDeliveryAttempt.getAttemptCost()).isEqualByComparingTo(DEFAULT_ATTEMPT_COST);
        assertThat(testDeliveryAttempt.getSupervisorVerified()).isEqualTo(DEFAULT_SUPERVISOR_VERIFIED);
        assertThat(testDeliveryAttempt.getSupervisorComments()).isEqualTo(DEFAULT_SUPERVISOR_COMMENTS);
        assertThat(testDeliveryAttempt.getCustomerSatisfactionRating()).isEqualTo(DEFAULT_CUSTOMER_SATISFACTION_RATING);
        assertThat(testDeliveryAttempt.getAgentPerformanceRating()).isEqualTo(DEFAULT_AGENT_PERFORMANCE_RATING);
        assertThat(testDeliveryAttempt.getQualityScore()).isEqualTo(DEFAULT_QUALITY_SCORE);
        assertThat(testDeliveryAttempt.getFollowUpRequired()).isEqualTo(DEFAULT_FOLLOW_UP_REQUIRED);
        assertThat(testDeliveryAttempt.getFollowUpDate()).isEqualTo(DEFAULT_FOLLOW_UP_DATE);
        assertThat(testDeliveryAttempt.getFollowUpAssignedTo()).isEqualTo(DEFAULT_FOLLOW_UP_ASSIGNED_TO);
        assertThat(testDeliveryAttempt.getEscalationLevel()).isEqualTo(DEFAULT_ESCALATION_LEVEL);
        assertThat(testDeliveryAttempt.getManagerNotified()).isEqualTo(DEFAULT_MANAGER_NOTIFIED);
        assertThat(testDeliveryAttempt.getAppVersion()).isEqualTo(DEFAULT_APP_VERSION);
        assertThat(testDeliveryAttempt.getDeviceInfo()).isEqualTo(DEFAULT_DEVICE_INFO);
        assertThat(testDeliveryAttempt.getInternetConnectivity()).isEqualTo(DEFAULT_INTERNET_CONNECTIVITY);
        assertThat(testDeliveryAttempt.getGpsAccuracy()).isEqualTo(DEFAULT_GPS_ACCURACY);
        assertThat(testDeliveryAttempt.getBatteryLevel()).isEqualTo(DEFAULT_BATTERY_LEVEL);
        assertThat(testDeliveryAttempt.getDataSync()).isEqualTo(DEFAULT_DATA_SYNC);
        assertThat(testDeliveryAttempt.getAttemptStartTime()).isEqualTo(DEFAULT_ATTEMPT_START_TIME);
        assertThat(testDeliveryAttempt.getAttemptEndTime()).isEqualTo(DEFAULT_ATTEMPT_END_TIME);
        assertThat(testDeliveryAttempt.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testDeliveryAttempt.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
        assertThat(testDeliveryAttempt.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testDeliveryAttempt.getLocationTracked()).isEqualTo(DEFAULT_LOCATION_TRACKED);
        assertThat(testDeliveryAttempt.getComplianceChecked()).isEqualTo(DEFAULT_COMPLIANCE_CHECKED);
        assertThat(testDeliveryAttempt.getAgentNotes()).isEqualTo(DEFAULT_AGENT_NOTES);
        assertThat(testDeliveryAttempt.getCustomerComments()).isEqualTo(DEFAULT_CUSTOMER_COMMENTS);
        assertThat(testDeliveryAttempt.getInternalNotes()).isEqualTo(DEFAULT_INTERNAL_NOTES);
        assertThat(testDeliveryAttempt.getAttachments()).isEqualTo(DEFAULT_ATTACHMENTS);
        assertThat(testDeliveryAttempt.getAudioRecording()).isEqualTo(DEFAULT_AUDIO_RECORDING);
        assertThat(testDeliveryAttempt.getVideoRecording()).isEqualTo(DEFAULT_VIDEO_RECORDING);
    }

    @Test
    @Transactional
    void createDeliveryAttemptWithExistingId() throws Exception {
        // Create the DeliveryAttempt with an existing ID
        deliveryAttempt.setId(1L);
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        int databaseSizeBeforeCreate = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restDeliveryAttemptMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAttemptNumberIsRequired() throws Exception {
        int databaseSizeBeforeTest = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        // set the field null
        deliveryAttempt.setAttemptNumber(null);

        // Create the DeliveryAttempt, which fails.
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        restDeliveryAttemptMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAttemptDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        // set the field null
        deliveryAttempt.setAttemptDate(null);

        // Create the DeliveryAttempt, which fails.
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        restDeliveryAttemptMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        // set the field null
        deliveryAttempt.setStatus(null);

        // Create the DeliveryAttempt, which fails.
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        restDeliveryAttemptMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPackageConditionIsRequired() throws Exception {
        int databaseSizeBeforeTest = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        // set the field null
        deliveryAttempt.setPackageCondition(null);

        // Create the DeliveryAttempt, which fails.
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        restDeliveryAttemptMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAttemptStartTimeIsRequired() throws Exception {
        int databaseSizeBeforeTest = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        // set the field null
        deliveryAttempt.setAttemptStartTime(null);

        // Create the DeliveryAttempt, which fails.
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        restDeliveryAttemptMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        // set the field null
        deliveryAttempt.setCreatedAt(null);

        // Create the DeliveryAttempt, which fails.
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        restDeliveryAttemptMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllDeliveryAttempts() throws Exception {
        // Initialize the database
        deliveryAttemptRepository.saveAndFlush(deliveryAttempt);

        // Get all the deliveryAttemptList
        restDeliveryAttemptMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(deliveryAttempt.getId().intValue())))
            .andExpect(jsonPath("$.[*].attemptNumber").value(hasItem(DEFAULT_ATTEMPT_NUMBER)))
            .andExpect(jsonPath("$.[*].attemptDate").value(hasItem(DEFAULT_ATTEMPT_DATE.toString())))
            .andExpect(jsonPath("$.[*].attemptTime").value(hasItem(DEFAULT_ATTEMPT_TIME)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].deliveryAgentName").value(hasItem(DEFAULT_DELIVERY_AGENT_NAME)))
            .andExpect(jsonPath("$.[*].agentPhone").value(hasItem(DEFAULT_AGENT_PHONE)))
            .andExpect(jsonPath("$.[*].vehicleNumber").value(hasItem(DEFAULT_VEHICLE_NUMBER)))
            .andExpect(jsonPath("$.[*].attemptLocation").value(hasItem(DEFAULT_ATTEMPT_LOCATION)))
            .andExpect(jsonPath("$.[*].gpsCoordinates").value(hasItem(DEFAULT_GPS_COORDINATES)))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON.toString())))
            .andExpect(jsonPath("$.[*].failureDescription").value(hasItem(DEFAULT_FAILURE_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].customerAvailable").value(hasItem(DEFAULT_CUSTOMER_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].customerContactAttempts").value(hasItem(DEFAULT_CUSTOMER_CONTACT_ATTEMPTS)))
            .andExpect(jsonPath("$.[*].alternatePersonReceived").value(hasItem(DEFAULT_ALTERNATE_PERSON_RECEIVED.booleanValue())))
            .andExpect(jsonPath("$.[*].alternatePersonName").value(hasItem(DEFAULT_ALTERNATE_PERSON_NAME)))
            .andExpect(jsonPath("$.[*].alternatePersonRelation").value(hasItem(DEFAULT_ALTERNATE_PERSON_RELATION)))
            .andExpect(jsonPath("$.[*].alternatePersonId").value(hasItem(DEFAULT_ALTERNATE_PERSON_ID)))
            .andExpect(jsonPath("$.[*].deliveryProofType").value(hasItem(DEFAULT_DELIVERY_PROOF_TYPE.toString())))
            .andExpect(jsonPath("$.[*].signatureImage").value(hasItem(DEFAULT_SIGNATURE_IMAGE)))
            .andExpect(jsonPath("$.[*].deliveryPhoto").value(hasItem(DEFAULT_DELIVERY_PHOTO)))
            .andExpect(jsonPath("$.[*].otpVerified").value(hasItem(DEFAULT_OTP_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].idVerificationDone").value(hasItem(DEFAULT_ID_VERIFICATION_DONE.booleanValue())))
            .andExpect(jsonPath("$.[*].verificationDetails").value(hasItem(DEFAULT_VERIFICATION_DETAILS)))
            .andExpect(jsonPath("$.[*].isRescheduled").value(hasItem(DEFAULT_IS_RESCHEDULED.booleanValue())))
            .andExpect(jsonPath("$.[*].nextAttemptDate").value(hasItem(DEFAULT_NEXT_ATTEMPT_DATE.toString())))
            .andExpect(jsonPath("$.[*].nextAttemptTimeSlot").value(hasItem(DEFAULT_NEXT_ATTEMPT_TIME_SLOT)))
            .andExpect(jsonPath("$.[*].rescheduleReason").value(hasItem(DEFAULT_RESCHEDULE_REASON)))
            .andExpect(jsonPath("$.[*].customerRequestedReschedule").value(hasItem(DEFAULT_CUSTOMER_REQUESTED_RESCHEDULE.booleanValue())))
            .andExpect(jsonPath("$.[*].maxAttemptsReached").value(hasItem(DEFAULT_MAX_ATTEMPTS_REACHED.booleanValue())))
            .andExpect(jsonPath("$.[*].addressAccessible").value(hasItem(DEFAULT_ADDRESS_ACCESSIBLE.booleanValue())))
            .andExpect(jsonPath("$.[*].buildingType").value(hasItem(DEFAULT_BUILDING_TYPE.toString())))
            .andExpect(jsonPath("$.[*].floorNumber").value(hasItem(DEFAULT_FLOOR_NUMBER)))
            .andExpect(jsonPath("$.[*].hasElevator").value(hasItem(DEFAULT_HAS_ELEVATOR.booleanValue())))
            .andExpect(jsonPath("$.[*].securityAvailable").value(hasItem(DEFAULT_SECURITY_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].accessInstructions").value(hasItem(DEFAULT_ACCESS_INSTRUCTIONS)))
            .andExpect(jsonPath("$.[*].landmarkNearby").value(hasItem(DEFAULT_LANDMARK_NEARBY)))
            .andExpect(jsonPath("$.[*].customerNotified").value(hasItem(DEFAULT_CUSTOMER_NOTIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].notificationMethod").value(hasItem(DEFAULT_NOTIFICATION_METHOD.toString())))
            .andExpect(jsonPath("$.[*].customerResponse").value(hasItem(DEFAULT_CUSTOMER_RESPONSE)))
            .andExpect(jsonPath("$.[*].languageUsed").value(hasItem(DEFAULT_LANGUAGE_USED)))
            .andExpect(jsonPath("$.[*].communicationBarrier").value(hasItem(DEFAULT_COMMUNICATION_BARRIER.booleanValue())))
            .andExpect(jsonPath("$.[*].packageCondition").value(hasItem(DEFAULT_PACKAGE_CONDITION.toString())))
            .andExpect(jsonPath("$.[*].packageTampered").value(hasItem(DEFAULT_PACKAGE_TAMPERED.booleanValue())))
            .andExpect(jsonPath("$.[*].tamperingDetails").value(hasItem(DEFAULT_TAMPERING_DETAILS)))
            .andExpect(jsonPath("$.[*].weightVerified").value(hasItem(DEFAULT_WEIGHT_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].actualWeight").value(hasItem(DEFAULT_ACTUAL_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].expectedWeight").value(hasItem(DEFAULT_EXPECTED_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].weatherCondition").value(hasItem(DEFAULT_WEATHER_CONDITION.toString())))
            .andExpect(jsonPath("$.[*].trafficCondition").value(hasItem(DEFAULT_TRAFFIC_CONDITION.toString())))
            .andExpect(jsonPath("$.[*].holidayOrEvent").value(hasItem(DEFAULT_HOLIDAY_OR_EVENT.booleanValue())))
            .andExpect(jsonPath("$.[*].areaRestrictions").value(hasItem(DEFAULT_AREA_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].externalFactors").value(hasItem(DEFAULT_EXTERNAL_FACTORS)))
            .andExpect(jsonPath("$.[*].attemptDuration").value(hasItem(DEFAULT_ATTEMPT_DURATION)))
            .andExpect(jsonPath("$.[*].travelTimeToLocation").value(hasItem(DEFAULT_TRAVEL_TIME_TO_LOCATION)))
            .andExpect(jsonPath("$.[*].waitingTime").value(hasItem(DEFAULT_WAITING_TIME)))
            .andExpect(jsonPath("$.[*].returnJourneyTime").value(hasItem(DEFAULT_RETURN_JOURNEY_TIME)))
            .andExpect(jsonPath("$.[*].fuelCost").value(hasItem(sameNumber(DEFAULT_FUEL_COST))))
            .andExpect(jsonPath("$.[*].attemptCost").value(hasItem(sameNumber(DEFAULT_ATTEMPT_COST))))
            .andExpect(jsonPath("$.[*].supervisorVerified").value(hasItem(DEFAULT_SUPERVISOR_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].supervisorComments").value(hasItem(DEFAULT_SUPERVISOR_COMMENTS)))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.[*].agentPerformanceRating").value(hasItem(DEFAULT_AGENT_PERFORMANCE_RATING)))
            .andExpect(jsonPath("$.[*].qualityScore").value(hasItem(DEFAULT_QUALITY_SCORE.doubleValue())))
            .andExpect(jsonPath("$.[*].followUpRequired").value(hasItem(DEFAULT_FOLLOW_UP_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].followUpDate").value(hasItem(DEFAULT_FOLLOW_UP_DATE.toString())))
            .andExpect(jsonPath("$.[*].followUpAssignedTo").value(hasItem(DEFAULT_FOLLOW_UP_ASSIGNED_TO)))
            .andExpect(jsonPath("$.[*].escalationLevel").value(hasItem(DEFAULT_ESCALATION_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].managerNotified").value(hasItem(DEFAULT_MANAGER_NOTIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].appVersion").value(hasItem(DEFAULT_APP_VERSION)))
            .andExpect(jsonPath("$.[*].deviceInfo").value(hasItem(DEFAULT_DEVICE_INFO)))
            .andExpect(jsonPath("$.[*].internetConnectivity").value(hasItem(DEFAULT_INTERNET_CONNECTIVITY.booleanValue())))
            .andExpect(jsonPath("$.[*].gpsAccuracy").value(hasItem(DEFAULT_GPS_ACCURACY.doubleValue())))
            .andExpect(jsonPath("$.[*].batteryLevel").value(hasItem(DEFAULT_BATTERY_LEVEL)))
            .andExpect(jsonPath("$.[*].dataSync").value(hasItem(DEFAULT_DATA_SYNC.booleanValue())))
            .andExpect(jsonPath("$.[*].attemptStartTime").value(hasItem(DEFAULT_ATTEMPT_START_TIME.toString())))
            .andExpect(jsonPath("$.[*].attemptEndTime").value(hasItem(DEFAULT_ATTEMPT_END_TIME.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].locationTracked").value(hasItem(DEFAULT_LOCATION_TRACKED.booleanValue())))
            .andExpect(jsonPath("$.[*].complianceChecked").value(hasItem(DEFAULT_COMPLIANCE_CHECKED.booleanValue())))
            .andExpect(jsonPath("$.[*].agentNotes").value(hasItem(DEFAULT_AGENT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].customerComments").value(hasItem(DEFAULT_CUSTOMER_COMMENTS.toString())))
            .andExpect(jsonPath("$.[*].internalNotes").value(hasItem(DEFAULT_INTERNAL_NOTES.toString())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].audioRecording").value(hasItem(DEFAULT_AUDIO_RECORDING)))
            .andExpect(jsonPath("$.[*].videoRecording").value(hasItem(DEFAULT_VIDEO_RECORDING)));
    }

    @Test
    @Transactional
    void getDeliveryAttempt() throws Exception {
        // Initialize the database
        deliveryAttemptRepository.saveAndFlush(deliveryAttempt);

        // Get the deliveryAttempt
        restDeliveryAttemptMockMvc
            .perform(get(ENTITY_API_URL_ID, deliveryAttempt.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(deliveryAttempt.getId().intValue()))
            .andExpect(jsonPath("$.attemptNumber").value(DEFAULT_ATTEMPT_NUMBER))
            .andExpect(jsonPath("$.attemptDate").value(DEFAULT_ATTEMPT_DATE.toString()))
            .andExpect(jsonPath("$.attemptTime").value(DEFAULT_ATTEMPT_TIME))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.deliveryAgentName").value(DEFAULT_DELIVERY_AGENT_NAME))
            .andExpect(jsonPath("$.agentPhone").value(DEFAULT_AGENT_PHONE))
            .andExpect(jsonPath("$.vehicleNumber").value(DEFAULT_VEHICLE_NUMBER))
            .andExpect(jsonPath("$.attemptLocation").value(DEFAULT_ATTEMPT_LOCATION))
            .andExpect(jsonPath("$.gpsCoordinates").value(DEFAULT_GPS_COORDINATES))
            .andExpect(jsonPath("$.failureReason").value(DEFAULT_FAILURE_REASON.toString()))
            .andExpect(jsonPath("$.failureDescription").value(DEFAULT_FAILURE_DESCRIPTION))
            .andExpect(jsonPath("$.customerAvailable").value(DEFAULT_CUSTOMER_AVAILABLE.booleanValue()))
            .andExpect(jsonPath("$.customerContactAttempts").value(DEFAULT_CUSTOMER_CONTACT_ATTEMPTS))
            .andExpect(jsonPath("$.alternatePersonReceived").value(DEFAULT_ALTERNATE_PERSON_RECEIVED.booleanValue()))
            .andExpect(jsonPath("$.alternatePersonName").value(DEFAULT_ALTERNATE_PERSON_NAME))
            .andExpect(jsonPath("$.alternatePersonRelation").value(DEFAULT_ALTERNATE_PERSON_RELATION))
            .andExpect(jsonPath("$.alternatePersonId").value(DEFAULT_ALTERNATE_PERSON_ID))
            .andExpect(jsonPath("$.deliveryProofType").value(DEFAULT_DELIVERY_PROOF_TYPE.toString()))
            .andExpect(jsonPath("$.signatureImage").value(DEFAULT_SIGNATURE_IMAGE))
            .andExpect(jsonPath("$.deliveryPhoto").value(DEFAULT_DELIVERY_PHOTO))
            .andExpect(jsonPath("$.otpVerified").value(DEFAULT_OTP_VERIFIED.booleanValue()))
            .andExpect(jsonPath("$.idVerificationDone").value(DEFAULT_ID_VERIFICATION_DONE.booleanValue()))
            .andExpect(jsonPath("$.verificationDetails").value(DEFAULT_VERIFICATION_DETAILS))
            .andExpect(jsonPath("$.isRescheduled").value(DEFAULT_IS_RESCHEDULED.booleanValue()))
            .andExpect(jsonPath("$.nextAttemptDate").value(DEFAULT_NEXT_ATTEMPT_DATE.toString()))
            .andExpect(jsonPath("$.nextAttemptTimeSlot").value(DEFAULT_NEXT_ATTEMPT_TIME_SLOT))
            .andExpect(jsonPath("$.rescheduleReason").value(DEFAULT_RESCHEDULE_REASON))
            .andExpect(jsonPath("$.customerRequestedReschedule").value(DEFAULT_CUSTOMER_REQUESTED_RESCHEDULE.booleanValue()))
            .andExpect(jsonPath("$.maxAttemptsReached").value(DEFAULT_MAX_ATTEMPTS_REACHED.booleanValue()))
            .andExpect(jsonPath("$.addressAccessible").value(DEFAULT_ADDRESS_ACCESSIBLE.booleanValue()))
            .andExpect(jsonPath("$.buildingType").value(DEFAULT_BUILDING_TYPE.toString()))
            .andExpect(jsonPath("$.floorNumber").value(DEFAULT_FLOOR_NUMBER))
            .andExpect(jsonPath("$.hasElevator").value(DEFAULT_HAS_ELEVATOR.booleanValue()))
            .andExpect(jsonPath("$.securityAvailable").value(DEFAULT_SECURITY_AVAILABLE.booleanValue()))
            .andExpect(jsonPath("$.accessInstructions").value(DEFAULT_ACCESS_INSTRUCTIONS))
            .andExpect(jsonPath("$.landmarkNearby").value(DEFAULT_LANDMARK_NEARBY))
            .andExpect(jsonPath("$.customerNotified").value(DEFAULT_CUSTOMER_NOTIFIED.booleanValue()))
            .andExpect(jsonPath("$.notificationMethod").value(DEFAULT_NOTIFICATION_METHOD.toString()))
            .andExpect(jsonPath("$.customerResponse").value(DEFAULT_CUSTOMER_RESPONSE))
            .andExpect(jsonPath("$.languageUsed").value(DEFAULT_LANGUAGE_USED))
            .andExpect(jsonPath("$.communicationBarrier").value(DEFAULT_COMMUNICATION_BARRIER.booleanValue()))
            .andExpect(jsonPath("$.packageCondition").value(DEFAULT_PACKAGE_CONDITION.toString()))
            .andExpect(jsonPath("$.packageTampered").value(DEFAULT_PACKAGE_TAMPERED.booleanValue()))
            .andExpect(jsonPath("$.tamperingDetails").value(DEFAULT_TAMPERING_DETAILS))
            .andExpect(jsonPath("$.weightVerified").value(DEFAULT_WEIGHT_VERIFIED.booleanValue()))
            .andExpect(jsonPath("$.actualWeight").value(DEFAULT_ACTUAL_WEIGHT.doubleValue()))
            .andExpect(jsonPath("$.expectedWeight").value(DEFAULT_EXPECTED_WEIGHT.doubleValue()))
            .andExpect(jsonPath("$.weatherCondition").value(DEFAULT_WEATHER_CONDITION.toString()))
            .andExpect(jsonPath("$.trafficCondition").value(DEFAULT_TRAFFIC_CONDITION.toString()))
            .andExpect(jsonPath("$.holidayOrEvent").value(DEFAULT_HOLIDAY_OR_EVENT.booleanValue()))
            .andExpect(jsonPath("$.areaRestrictions").value(DEFAULT_AREA_RESTRICTIONS))
            .andExpect(jsonPath("$.externalFactors").value(DEFAULT_EXTERNAL_FACTORS))
            .andExpect(jsonPath("$.attemptDuration").value(DEFAULT_ATTEMPT_DURATION))
            .andExpect(jsonPath("$.travelTimeToLocation").value(DEFAULT_TRAVEL_TIME_TO_LOCATION))
            .andExpect(jsonPath("$.waitingTime").value(DEFAULT_WAITING_TIME))
            .andExpect(jsonPath("$.returnJourneyTime").value(DEFAULT_RETURN_JOURNEY_TIME))
            .andExpect(jsonPath("$.fuelCost").value(sameNumber(DEFAULT_FUEL_COST)))
            .andExpect(jsonPath("$.attemptCost").value(sameNumber(DEFAULT_ATTEMPT_COST)))
            .andExpect(jsonPath("$.supervisorVerified").value(DEFAULT_SUPERVISOR_VERIFIED.booleanValue()))
            .andExpect(jsonPath("$.supervisorComments").value(DEFAULT_SUPERVISOR_COMMENTS))
            .andExpect(jsonPath("$.customerSatisfactionRating").value(DEFAULT_CUSTOMER_SATISFACTION_RATING))
            .andExpect(jsonPath("$.agentPerformanceRating").value(DEFAULT_AGENT_PERFORMANCE_RATING))
            .andExpect(jsonPath("$.qualityScore").value(DEFAULT_QUALITY_SCORE.doubleValue()))
            .andExpect(jsonPath("$.followUpRequired").value(DEFAULT_FOLLOW_UP_REQUIRED.booleanValue()))
            .andExpect(jsonPath("$.followUpDate").value(DEFAULT_FOLLOW_UP_DATE.toString()))
            .andExpect(jsonPath("$.followUpAssignedTo").value(DEFAULT_FOLLOW_UP_ASSIGNED_TO))
            .andExpect(jsonPath("$.escalationLevel").value(DEFAULT_ESCALATION_LEVEL.toString()))
            .andExpect(jsonPath("$.managerNotified").value(DEFAULT_MANAGER_NOTIFIED.booleanValue()))
            .andExpect(jsonPath("$.appVersion").value(DEFAULT_APP_VERSION))
            .andExpect(jsonPath("$.deviceInfo").value(DEFAULT_DEVICE_INFO))
            .andExpect(jsonPath("$.internetConnectivity").value(DEFAULT_INTERNET_CONNECTIVITY.booleanValue()))
            .andExpect(jsonPath("$.gpsAccuracy").value(DEFAULT_GPS_ACCURACY.doubleValue()))
            .andExpect(jsonPath("$.batteryLevel").value(DEFAULT_BATTERY_LEVEL))
            .andExpect(jsonPath("$.dataSync").value(DEFAULT_DATA_SYNC.booleanValue()))
            .andExpect(jsonPath("$.attemptStartTime").value(DEFAULT_ATTEMPT_START_TIME.toString()))
            .andExpect(jsonPath("$.attemptEndTime").value(DEFAULT_ATTEMPT_END_TIME.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()))
            .andExpect(jsonPath("$.ipAddress").value(DEFAULT_IP_ADDRESS))
            .andExpect(jsonPath("$.locationTracked").value(DEFAULT_LOCATION_TRACKED.booleanValue()))
            .andExpect(jsonPath("$.complianceChecked").value(DEFAULT_COMPLIANCE_CHECKED.booleanValue()))
            .andExpect(jsonPath("$.agentNotes").value(DEFAULT_AGENT_NOTES.toString()))
            .andExpect(jsonPath("$.customerComments").value(DEFAULT_CUSTOMER_COMMENTS.toString()))
            .andExpect(jsonPath("$.internalNotes").value(DEFAULT_INTERNAL_NOTES.toString()))
            .andExpect(jsonPath("$.attachments").value(DEFAULT_ATTACHMENTS))
            .andExpect(jsonPath("$.audioRecording").value(DEFAULT_AUDIO_RECORDING))
            .andExpect(jsonPath("$.videoRecording").value(DEFAULT_VIDEO_RECORDING));
    }

    @Test
    @Transactional
    void getNonExistingDeliveryAttempt() throws Exception {
        // Get the deliveryAttempt
        restDeliveryAttemptMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDeliveryAttempt() throws Exception {
        // Initialize the database
        deliveryAttemptRepository.saveAndFlush(deliveryAttempt);

        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();
        deliveryAttemptSearchRepository.save(deliveryAttempt);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());

        // Update the deliveryAttempt
        DeliveryAttempt updatedDeliveryAttempt = deliveryAttemptRepository.findById(deliveryAttempt.getId()).get();
        // Disconnect from session so that the updates on updatedDeliveryAttempt are not directly saved in db
        em.detach(updatedDeliveryAttempt);
        updatedDeliveryAttempt
            .attemptNumber(UPDATED_ATTEMPT_NUMBER)
            .attemptDate(UPDATED_ATTEMPT_DATE)
            .attemptTime(UPDATED_ATTEMPT_TIME)
            .status(UPDATED_STATUS)
            .deliveryAgentNameName(UPDATED_DELIVERY_AGENT_NAME_NAME)
            .agentPhone(UPDATED_AGENT_PHONE)
            .vehicleNumber(UPDATED_VEHICLE_NUMBER)
            .attemptLocation(UPDATED_ATTEMPT_LOCATION)
            .gpsCoordinates(UPDATED_GPS_COORDINATES)
            .failureReason(UPDATED_FAILURE_REASON)
            .failureDescription(UPDATED_FAILURE_DESCRIPTION)
            .customerAvailable(UPDATED_CUSTOMER_AVAILABLE)
            .customerContactAttempts(UPDATED_CUSTOMER_CONTACT_ATTEMPTS)
            .alternatePersonReceived(UPDATED_ALTERNATE_PERSON_RECEIVED)
            .alternatePersonName(UPDATED_ALTERNATE_PERSON_NAME)
            .alternatePersonRelation(UPDATED_ALTERNATE_PERSON_RELATION)
            .alternatePersonId(UPDATED_ALTERNATE_PERSON_ID)
            .deliveryProofType(UPDATED_DELIVERY_PROOF_TYPE)
            .signatureImage(UPDATED_SIGNATURE_IMAGE)
            .deliveryPhoto(UPDATED_DELIVERY_PHOTO)
            .otpVerified(UPDATED_OTP_VERIFIED)
            .idVerificationDone(UPDATED_ID_VERIFICATION_DONE)
            .verificationDetails(UPDATED_VERIFICATION_DETAILS)
            .isRescheduled(UPDATED_IS_RESCHEDULED)
            .nextAttemptDate(UPDATED_NEXT_ATTEMPT_DATE)
            .nextAttemptTimeSlot(UPDATED_NEXT_ATTEMPT_TIME_SLOT)
            .rescheduleReason(UPDATED_RESCHEDULE_REASON)
            .customerRequestedReschedule(UPDATED_CUSTOMER_REQUESTED_RESCHEDULE)
            .maxAttemptsReached(UPDATED_MAX_ATTEMPTS_REACHED)
            .addressAccessible(UPDATED_ADDRESS_ACCESSIBLE)
            .buildingType(UPDATED_BUILDING_TYPE)
            .floorNumber(UPDATED_FLOOR_NUMBER)
            .hasElevator(UPDATED_HAS_ELEVATOR)
            .securityAvailable(UPDATED_SECURITY_AVAILABLE)
            .accessInstructions(UPDATED_ACCESS_INSTRUCTIONS)
            .landmarkNearby(UPDATED_LANDMARK_NEARBY)
            .customerNotified(UPDATED_CUSTOMER_NOTIFIED)
            .notificationMethod(UPDATED_NOTIFICATION_METHOD)
            .customerResponse(UPDATED_CUSTOMER_RESPONSE)
            .languageUsed(UPDATED_LANGUAGE_USED)
            .communicationBarrier(UPDATED_COMMUNICATION_BARRIER)
            .packageCondition(UPDATED_PACKAGE_CONDITION)
            .packageTampered(UPDATED_PACKAGE_TAMPERED)
            .tamperingDetails(UPDATED_TAMPERING_DETAILS)
            .weightVerified(UPDATED_WEIGHT_VERIFIED)
            .actualWeight(UPDATED_ACTUAL_WEIGHT)
            .expectedWeight(UPDATED_EXPECTED_WEIGHT)
            .weatherCondition(UPDATED_WEATHER_CONDITION)
            .trafficCondition(UPDATED_TRAFFIC_CONDITION)
            .holidayOrEvent(UPDATED_HOLIDAY_OR_EVENT)
            .areaRestrictions(UPDATED_AREA_RESTRICTIONS)
            .externalFactors(UPDATED_EXTERNAL_FACTORS)
            .attemptDuration(UPDATED_ATTEMPT_DURATION)
            .travelTimeToLocation(UPDATED_TRAVEL_TIME_TO_LOCATION)
            .waitingTime(UPDATED_WAITING_TIME)
            .returnJourneyTime(UPDATED_RETURN_JOURNEY_TIME)
            .fuelCost(UPDATED_FUEL_COST)
            .attemptCost(UPDATED_ATTEMPT_COST)
            .supervisorVerified(UPDATED_SUPERVISOR_VERIFIED)
            .supervisorComments(UPDATED_SUPERVISOR_COMMENTS)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .agentPerformanceRating(UPDATED_AGENT_PERFORMANCE_RATING)
            .qualityScore(UPDATED_QUALITY_SCORE)
            .followUpRequired(UPDATED_FOLLOW_UP_REQUIRED)
            .followUpDate(UPDATED_FOLLOW_UP_DATE)
            .followUpAssignedTo(UPDATED_FOLLOW_UP_ASSIGNED_TO)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .managerNotified(UPDATED_MANAGER_NOTIFIED)
            .appVersion(UPDATED_APP_VERSION)
            .deviceInfo(UPDATED_DEVICE_INFO)
            .internetConnectivity(UPDATED_INTERNET_CONNECTIVITY)
            .gpsAccuracy(UPDATED_GPS_ACCURACY)
            .batteryLevel(UPDATED_BATTERY_LEVEL)
            .dataSync(UPDATED_DATA_SYNC)
            .attemptStartTime(UPDATED_ATTEMPT_START_TIME)
            .attemptEndTime(UPDATED_ATTEMPT_END_TIME)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .ipAddress(UPDATED_IP_ADDRESS)
            .locationTracked(UPDATED_LOCATION_TRACKED)
            .complianceChecked(UPDATED_COMPLIANCE_CHECKED)
            .agentNotes(UPDATED_AGENT_NOTES)
            .customerComments(UPDATED_CUSTOMER_COMMENTS)
            .internalNotes(UPDATED_INTERNAL_NOTES)
            .attachments(UPDATED_ATTACHMENTS)
            .audioRecording(UPDATED_AUDIO_RECORDING)
            .videoRecording(UPDATED_VIDEO_RECORDING);
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(updatedDeliveryAttempt);

        restDeliveryAttemptMockMvc
            .perform(
                put(ENTITY_API_URL_ID, deliveryAttemptDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isOk());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        DeliveryAttempt testDeliveryAttempt = deliveryAttemptList.get(deliveryAttemptList.size() - 1);
        assertThat(testDeliveryAttempt.getAttemptNumber()).isEqualTo(UPDATED_ATTEMPT_NUMBER);
        assertThat(testDeliveryAttempt.getAttemptDate()).isEqualTo(UPDATED_ATTEMPT_DATE);
        assertThat(testDeliveryAttempt.getAttemptTime()).isEqualTo(UPDATED_ATTEMPT_TIME);
        assertThat(testDeliveryAttempt.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testDeliveryAttempt.getdeliveryAgentNameName()).isEqualTo(UPDATED_DELIVERY_AGENT_NAME);
        assertThat(testDeliveryAttempt.getAgentPhone()).isEqualTo(UPDATED_AGENT_PHONE);
        assertThat(testDeliveryAttempt.getVehicleNumber()).isEqualTo(UPDATED_VEHICLE_NUMBER);
        assertThat(testDeliveryAttempt.getAttemptLocation()).isEqualTo(UPDATED_ATTEMPT_LOCATION);
        assertThat(testDeliveryAttempt.getGpsCoordinates()).isEqualTo(UPDATED_GPS_COORDINATES);
        assertThat(testDeliveryAttempt.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testDeliveryAttempt.getFailureDescription()).isEqualTo(UPDATED_FAILURE_DESCRIPTION);
        assertThat(testDeliveryAttempt.getCustomerAvailable()).isEqualTo(UPDATED_CUSTOMER_AVAILABLE);
        assertThat(testDeliveryAttempt.getCustomerContactAttempts()).isEqualTo(UPDATED_CUSTOMER_CONTACT_ATTEMPTS);
        assertThat(testDeliveryAttempt.getAlternatePersonReceived()).isEqualTo(UPDATED_ALTERNATE_PERSON_RECEIVED);
        assertThat(testDeliveryAttempt.getAlternatePersonName()).isEqualTo(UPDATED_ALTERNATE_PERSON_NAME);
        assertThat(testDeliveryAttempt.getAlternatePersonRelation()).isEqualTo(UPDATED_ALTERNATE_PERSON_RELATION);
        assertThat(testDeliveryAttempt.getAlternatePersonId()).isEqualTo(UPDATED_ALTERNATE_PERSON_ID);
        assertThat(testDeliveryAttempt.getDeliveryProofType()).isEqualTo(UPDATED_DELIVERY_PROOF_TYPE);
        assertThat(testDeliveryAttempt.getSignatureImage()).isEqualTo(UPDATED_SIGNATURE_IMAGE);
        assertThat(testDeliveryAttempt.getDeliveryPhoto()).isEqualTo(UPDATED_DELIVERY_PHOTO);
        assertThat(testDeliveryAttempt.getOtpVerified()).isEqualTo(UPDATED_OTP_VERIFIED);
        assertThat(testDeliveryAttempt.getIdVerificationDone()).isEqualTo(UPDATED_ID_VERIFICATION_DONE);
        assertThat(testDeliveryAttempt.getVerificationDetails()).isEqualTo(UPDATED_VERIFICATION_DETAILS);
        assertThat(testDeliveryAttempt.getIsRescheduled()).isEqualTo(UPDATED_IS_RESCHEDULED);
        assertThat(testDeliveryAttempt.getNextAttemptDate()).isEqualTo(UPDATED_NEXT_ATTEMPT_DATE);
        assertThat(testDeliveryAttempt.getNextAttemptTimeSlot()).isEqualTo(UPDATED_NEXT_ATTEMPT_TIME_SLOT);
        assertThat(testDeliveryAttempt.getRescheduleReason()).isEqualTo(UPDATED_RESCHEDULE_REASON);
        assertThat(testDeliveryAttempt.getCustomerRequestedReschedule()).isEqualTo(UPDATED_CUSTOMER_REQUESTED_RESCHEDULE);
        assertThat(testDeliveryAttempt.getMaxAttemptsReached()).isEqualTo(UPDATED_MAX_ATTEMPTS_REACHED);
        assertThat(testDeliveryAttempt.getAddressAccessible()).isEqualTo(UPDATED_ADDRESS_ACCESSIBLE);
        assertThat(testDeliveryAttempt.getBuildingType()).isEqualTo(UPDATED_BUILDING_TYPE);
        assertThat(testDeliveryAttempt.getFloorNumber()).isEqualTo(UPDATED_FLOOR_NUMBER);
        assertThat(testDeliveryAttempt.getHasElevator()).isEqualTo(UPDATED_HAS_ELEVATOR);
        assertThat(testDeliveryAttempt.getSecurityAvailable()).isEqualTo(UPDATED_SECURITY_AVAILABLE);
        assertThat(testDeliveryAttempt.getAccessInstructions()).isEqualTo(UPDATED_ACCESS_INSTRUCTIONS);
        assertThat(testDeliveryAttempt.getLandmarkNearby()).isEqualTo(UPDATED_LANDMARK_NEARBY);
        assertThat(testDeliveryAttempt.getCustomerNotified()).isEqualTo(UPDATED_CUSTOMER_NOTIFIED);
        assertThat(testDeliveryAttempt.getNotificationMethod()).isEqualTo(UPDATED_NOTIFICATION_METHOD);
        assertThat(testDeliveryAttempt.getCustomerResponse()).isEqualTo(UPDATED_CUSTOMER_RESPONSE);
        assertThat(testDeliveryAttempt.getLanguageUsed()).isEqualTo(UPDATED_LANGUAGE_USED);
        assertThat(testDeliveryAttempt.getCommunicationBarrier()).isEqualTo(UPDATED_COMMUNICATION_BARRIER);
        assertThat(testDeliveryAttempt.getPackageCondition()).isEqualTo(UPDATED_PACKAGE_CONDITION);
        assertThat(testDeliveryAttempt.getPackageTampered()).isEqualTo(UPDATED_PACKAGE_TAMPERED);
        assertThat(testDeliveryAttempt.getTamperingDetails()).isEqualTo(UPDATED_TAMPERING_DETAILS);
        assertThat(testDeliveryAttempt.getWeightVerified()).isEqualTo(UPDATED_WEIGHT_VERIFIED);
        assertThat(testDeliveryAttempt.getActualWeight()).isEqualTo(UPDATED_ACTUAL_WEIGHT);
        assertThat(testDeliveryAttempt.getExpectedWeight()).isEqualTo(UPDATED_EXPECTED_WEIGHT);
        assertThat(testDeliveryAttempt.getWeatherCondition()).isEqualTo(UPDATED_WEATHER_CONDITION);
        assertThat(testDeliveryAttempt.getTrafficCondition()).isEqualTo(UPDATED_TRAFFIC_CONDITION);
        assertThat(testDeliveryAttempt.getHolidayOrEvent()).isEqualTo(UPDATED_HOLIDAY_OR_EVENT);
        assertThat(testDeliveryAttempt.getAreaRestrictions()).isEqualTo(UPDATED_AREA_RESTRICTIONS);
        assertThat(testDeliveryAttempt.getExternalFactors()).isEqualTo(UPDATED_EXTERNAL_FACTORS);
        assertThat(testDeliveryAttempt.getAttemptDuration()).isEqualTo(UPDATED_ATTEMPT_DURATION);
        assertThat(testDeliveryAttempt.getTravelTimeToLocation()).isEqualTo(UPDATED_TRAVEL_TIME_TO_LOCATION);
        assertThat(testDeliveryAttempt.getWaitingTime()).isEqualTo(UPDATED_WAITING_TIME);
        assertThat(testDeliveryAttempt.getReturnJourneyTime()).isEqualTo(UPDATED_RETURN_JOURNEY_TIME);
        assertThat(testDeliveryAttempt.getFuelCost()).isEqualByComparingTo(UPDATED_FUEL_COST);
        assertThat(testDeliveryAttempt.getAttemptCost()).isEqualByComparingTo(UPDATED_ATTEMPT_COST);
        assertThat(testDeliveryAttempt.getSupervisorVerified()).isEqualTo(UPDATED_SUPERVISOR_VERIFIED);
        assertThat(testDeliveryAttempt.getSupervisorComments()).isEqualTo(UPDATED_SUPERVISOR_COMMENTS);
        assertThat(testDeliveryAttempt.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testDeliveryAttempt.getAgentPerformanceRating()).isEqualTo(UPDATED_AGENT_PERFORMANCE_RATING);
        assertThat(testDeliveryAttempt.getQualityScore()).isEqualTo(UPDATED_QUALITY_SCORE);
        assertThat(testDeliveryAttempt.getFollowUpRequired()).isEqualTo(UPDATED_FOLLOW_UP_REQUIRED);
        assertThat(testDeliveryAttempt.getFollowUpDate()).isEqualTo(UPDATED_FOLLOW_UP_DATE);
        assertThat(testDeliveryAttempt.getFollowUpAssignedTo()).isEqualTo(UPDATED_FOLLOW_UP_ASSIGNED_TO);
        assertThat(testDeliveryAttempt.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
        assertThat(testDeliveryAttempt.getManagerNotified()).isEqualTo(UPDATED_MANAGER_NOTIFIED);
        assertThat(testDeliveryAttempt.getAppVersion()).isEqualTo(UPDATED_APP_VERSION);
        assertThat(testDeliveryAttempt.getDeviceInfo()).isEqualTo(UPDATED_DEVICE_INFO);
        assertThat(testDeliveryAttempt.getInternetConnectivity()).isEqualTo(UPDATED_INTERNET_CONNECTIVITY);
        assertThat(testDeliveryAttempt.getGpsAccuracy()).isEqualTo(UPDATED_GPS_ACCURACY);
        assertThat(testDeliveryAttempt.getBatteryLevel()).isEqualTo(UPDATED_BATTERY_LEVEL);
        assertThat(testDeliveryAttempt.getDataSync()).isEqualTo(UPDATED_DATA_SYNC);
        assertThat(testDeliveryAttempt.getAttemptStartTime()).isEqualTo(UPDATED_ATTEMPT_START_TIME);
        assertThat(testDeliveryAttempt.getAttemptEndTime()).isEqualTo(UPDATED_ATTEMPT_END_TIME);
        assertThat(testDeliveryAttempt.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testDeliveryAttempt.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
        assertThat(testDeliveryAttempt.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testDeliveryAttempt.getLocationTracked()).isEqualTo(UPDATED_LOCATION_TRACKED);
        assertThat(testDeliveryAttempt.getComplianceChecked()).isEqualTo(UPDATED_COMPLIANCE_CHECKED);
        assertThat(testDeliveryAttempt.getAgentNotes()).isEqualTo(UPDATED_AGENT_NOTES);
        assertThat(testDeliveryAttempt.getCustomerComments()).isEqualTo(UPDATED_CUSTOMER_COMMENTS);
        assertThat(testDeliveryAttempt.getInternalNotes()).isEqualTo(UPDATED_INTERNAL_NOTES);
        assertThat(testDeliveryAttempt.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testDeliveryAttempt.getAudioRecording()).isEqualTo(UPDATED_AUDIO_RECORDING);
        assertThat(testDeliveryAttempt.getVideoRecording()).isEqualTo(UPDATED_VIDEO_RECORDING);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<DeliveryAttempt> deliveryAttemptSearchList = IterableUtils.toList(deliveryAttemptSearchRepository.findAll());
                DeliveryAttempt testDeliveryAttemptSearch = deliveryAttemptSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testDeliveryAttemptSearch.getAttemptNumber()).isEqualTo(UPDATED_ATTEMPT_NUMBER);
                assertThat(testDeliveryAttemptSearch.getAttemptDate()).isEqualTo(UPDATED_ATTEMPT_DATE);
                assertThat(testDeliveryAttemptSearch.getAttemptTime()).isEqualTo(UPDATED_ATTEMPT_TIME);
                assertThat(testDeliveryAttemptSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testDeliveryAttemptSearch.getdeliveryAgentNameName()).isEqualTo(UPDATED_DELIVERY_AGENT_NAME);
                assertThat(testDeliveryAttemptSearch.getAgentPhone()).isEqualTo(UPDATED_AGENT_PHONE);
                assertThat(testDeliveryAttemptSearch.getVehicleNumber()).isEqualTo(UPDATED_VEHICLE_NUMBER);
                assertThat(testDeliveryAttemptSearch.getAttemptLocation()).isEqualTo(UPDATED_ATTEMPT_LOCATION);
                assertThat(testDeliveryAttemptSearch.getGpsCoordinates()).isEqualTo(UPDATED_GPS_COORDINATES);
                assertThat(testDeliveryAttemptSearch.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
                assertThat(testDeliveryAttemptSearch.getFailureDescription()).isEqualTo(UPDATED_FAILURE_DESCRIPTION);
                assertThat(testDeliveryAttemptSearch.getCustomerAvailable()).isEqualTo(UPDATED_CUSTOMER_AVAILABLE);
                assertThat(testDeliveryAttemptSearch.getCustomerContactAttempts()).isEqualTo(UPDATED_CUSTOMER_CONTACT_ATTEMPTS);
                assertThat(testDeliveryAttemptSearch.getAlternatePersonReceived()).isEqualTo(UPDATED_ALTERNATE_PERSON_RECEIVED);
                assertThat(testDeliveryAttemptSearch.getAlternatePersonName()).isEqualTo(UPDATED_ALTERNATE_PERSON_NAME);
                assertThat(testDeliveryAttemptSearch.getAlternatePersonRelation()).isEqualTo(UPDATED_ALTERNATE_PERSON_RELATION);
                assertThat(testDeliveryAttemptSearch.getAlternatePersonId()).isEqualTo(UPDATED_ALTERNATE_PERSON_ID);
                assertThat(testDeliveryAttemptSearch.getDeliveryProofType()).isEqualTo(UPDATED_DELIVERY_PROOF_TYPE);
                assertThat(testDeliveryAttemptSearch.getSignatureImage()).isEqualTo(UPDATED_SIGNATURE_IMAGE);
                assertThat(testDeliveryAttemptSearch.getDeliveryPhoto()).isEqualTo(UPDATED_DELIVERY_PHOTO);
                assertThat(testDeliveryAttemptSearch.getOtpVerified()).isEqualTo(UPDATED_OTP_VERIFIED);
                assertThat(testDeliveryAttemptSearch.getIdVerificationDone()).isEqualTo(UPDATED_ID_VERIFICATION_DONE);
                assertThat(testDeliveryAttemptSearch.getVerificationDetails()).isEqualTo(UPDATED_VERIFICATION_DETAILS);
                assertThat(testDeliveryAttemptSearch.getIsRescheduled()).isEqualTo(UPDATED_IS_RESCHEDULED);
                assertThat(testDeliveryAttemptSearch.getNextAttemptDate()).isEqualTo(UPDATED_NEXT_ATTEMPT_DATE);
                assertThat(testDeliveryAttemptSearch.getNextAttemptTimeSlot()).isEqualTo(UPDATED_NEXT_ATTEMPT_TIME_SLOT);
                assertThat(testDeliveryAttemptSearch.getRescheduleReason()).isEqualTo(UPDATED_RESCHEDULE_REASON);
                assertThat(testDeliveryAttemptSearch.getCustomerRequestedReschedule()).isEqualTo(UPDATED_CUSTOMER_REQUESTED_RESCHEDULE);
                assertThat(testDeliveryAttemptSearch.getMaxAttemptsReached()).isEqualTo(UPDATED_MAX_ATTEMPTS_REACHED);
                assertThat(testDeliveryAttemptSearch.getAddressAccessible()).isEqualTo(UPDATED_ADDRESS_ACCESSIBLE);
                assertThat(testDeliveryAttemptSearch.getBuildingType()).isEqualTo(UPDATED_BUILDING_TYPE);
                assertThat(testDeliveryAttemptSearch.getFloorNumber()).isEqualTo(UPDATED_FLOOR_NUMBER);
                assertThat(testDeliveryAttemptSearch.getHasElevator()).isEqualTo(UPDATED_HAS_ELEVATOR);
                assertThat(testDeliveryAttemptSearch.getSecurityAvailable()).isEqualTo(UPDATED_SECURITY_AVAILABLE);
                assertThat(testDeliveryAttemptSearch.getAccessInstructions()).isEqualTo(UPDATED_ACCESS_INSTRUCTIONS);
                assertThat(testDeliveryAttemptSearch.getLandmarkNearby()).isEqualTo(UPDATED_LANDMARK_NEARBY);
                assertThat(testDeliveryAttemptSearch.getCustomerNotified()).isEqualTo(UPDATED_CUSTOMER_NOTIFIED);
                assertThat(testDeliveryAttemptSearch.getNotificationMethod()).isEqualTo(UPDATED_NOTIFICATION_METHOD);
                assertThat(testDeliveryAttemptSearch.getCustomerResponse()).isEqualTo(UPDATED_CUSTOMER_RESPONSE);
                assertThat(testDeliveryAttemptSearch.getLanguageUsed()).isEqualTo(UPDATED_LANGUAGE_USED);
                assertThat(testDeliveryAttemptSearch.getCommunicationBarrier()).isEqualTo(UPDATED_COMMUNICATION_BARRIER);
                assertThat(testDeliveryAttemptSearch.getPackageCondition()).isEqualTo(UPDATED_PACKAGE_CONDITION);
                assertThat(testDeliveryAttemptSearch.getPackageTampered()).isEqualTo(UPDATED_PACKAGE_TAMPERED);
                assertThat(testDeliveryAttemptSearch.getTamperingDetails()).isEqualTo(UPDATED_TAMPERING_DETAILS);
                assertThat(testDeliveryAttemptSearch.getWeightVerified()).isEqualTo(UPDATED_WEIGHT_VERIFIED);
                assertThat(testDeliveryAttemptSearch.getActualWeight()).isEqualTo(UPDATED_ACTUAL_WEIGHT);
                assertThat(testDeliveryAttemptSearch.getExpectedWeight()).isEqualTo(UPDATED_EXPECTED_WEIGHT);
                assertThat(testDeliveryAttemptSearch.getWeatherCondition()).isEqualTo(UPDATED_WEATHER_CONDITION);
                assertThat(testDeliveryAttemptSearch.getTrafficCondition()).isEqualTo(UPDATED_TRAFFIC_CONDITION);
                assertThat(testDeliveryAttemptSearch.getHolidayOrEvent()).isEqualTo(UPDATED_HOLIDAY_OR_EVENT);
                assertThat(testDeliveryAttemptSearch.getAreaRestrictions()).isEqualTo(UPDATED_AREA_RESTRICTIONS);
                assertThat(testDeliveryAttemptSearch.getExternalFactors()).isEqualTo(UPDATED_EXTERNAL_FACTORS);
                assertThat(testDeliveryAttemptSearch.getAttemptDuration()).isEqualTo(UPDATED_ATTEMPT_DURATION);
                assertThat(testDeliveryAttemptSearch.getTravelTimeToLocation()).isEqualTo(UPDATED_TRAVEL_TIME_TO_LOCATION);
                assertThat(testDeliveryAttemptSearch.getWaitingTime()).isEqualTo(UPDATED_WAITING_TIME);
                assertThat(testDeliveryAttemptSearch.getReturnJourneyTime()).isEqualTo(UPDATED_RETURN_JOURNEY_TIME);
                assertThat(testDeliveryAttemptSearch.getFuelCost()).isEqualByComparingTo(UPDATED_FUEL_COST);
                assertThat(testDeliveryAttemptSearch.getAttemptCost()).isEqualByComparingTo(UPDATED_ATTEMPT_COST);
                assertThat(testDeliveryAttemptSearch.getSupervisorVerified()).isEqualTo(UPDATED_SUPERVISOR_VERIFIED);
                assertThat(testDeliveryAttemptSearch.getSupervisorComments()).isEqualTo(UPDATED_SUPERVISOR_COMMENTS);
                assertThat(testDeliveryAttemptSearch.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
                assertThat(testDeliveryAttemptSearch.getAgentPerformanceRating()).isEqualTo(UPDATED_AGENT_PERFORMANCE_RATING);
                assertThat(testDeliveryAttemptSearch.getQualityScore()).isEqualTo(UPDATED_QUALITY_SCORE);
                assertThat(testDeliveryAttemptSearch.getFollowUpRequired()).isEqualTo(UPDATED_FOLLOW_UP_REQUIRED);
                assertThat(testDeliveryAttemptSearch.getFollowUpDate()).isEqualTo(UPDATED_FOLLOW_UP_DATE);
                assertThat(testDeliveryAttemptSearch.getFollowUpAssignedTo()).isEqualTo(UPDATED_FOLLOW_UP_ASSIGNED_TO);
                assertThat(testDeliveryAttemptSearch.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
                assertThat(testDeliveryAttemptSearch.getManagerNotified()).isEqualTo(UPDATED_MANAGER_NOTIFIED);
                assertThat(testDeliveryAttemptSearch.getAppVersion()).isEqualTo(UPDATED_APP_VERSION);
                assertThat(testDeliveryAttemptSearch.getDeviceInfo()).isEqualTo(UPDATED_DEVICE_INFO);
                assertThat(testDeliveryAttemptSearch.getInternetConnectivity()).isEqualTo(UPDATED_INTERNET_CONNECTIVITY);
                assertThat(testDeliveryAttemptSearch.getGpsAccuracy()).isEqualTo(UPDATED_GPS_ACCURACY);
                assertThat(testDeliveryAttemptSearch.getBatteryLevel()).isEqualTo(UPDATED_BATTERY_LEVEL);
                assertThat(testDeliveryAttemptSearch.getDataSync()).isEqualTo(UPDATED_DATA_SYNC);
                assertThat(testDeliveryAttemptSearch.getAttemptStartTime()).isEqualTo(UPDATED_ATTEMPT_START_TIME);
                assertThat(testDeliveryAttemptSearch.getAttemptEndTime()).isEqualTo(UPDATED_ATTEMPT_END_TIME);
                assertThat(testDeliveryAttemptSearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
                assertThat(testDeliveryAttemptSearch.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
                assertThat(testDeliveryAttemptSearch.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
                assertThat(testDeliveryAttemptSearch.getLocationTracked()).isEqualTo(UPDATED_LOCATION_TRACKED);
                assertThat(testDeliveryAttemptSearch.getComplianceChecked()).isEqualTo(UPDATED_COMPLIANCE_CHECKED);
                assertThat(testDeliveryAttemptSearch.getAgentNotes()).isEqualTo(UPDATED_AGENT_NOTES);
                assertThat(testDeliveryAttemptSearch.getCustomerComments()).isEqualTo(UPDATED_CUSTOMER_COMMENTS);
                assertThat(testDeliveryAttemptSearch.getInternalNotes()).isEqualTo(UPDATED_INTERNAL_NOTES);
                assertThat(testDeliveryAttemptSearch.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
                assertThat(testDeliveryAttemptSearch.getAudioRecording()).isEqualTo(UPDATED_AUDIO_RECORDING);
                assertThat(testDeliveryAttemptSearch.getVideoRecording()).isEqualTo(UPDATED_VIDEO_RECORDING);
            });
    }

    @Test
    @Transactional
    void putNonExistingDeliveryAttempt() throws Exception {
        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        deliveryAttempt.setId(count.incrementAndGet());

        // Create the DeliveryAttempt
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDeliveryAttemptMockMvc
            .perform(
                put(ENTITY_API_URL_ID, deliveryAttemptDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchDeliveryAttempt() throws Exception {
        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        deliveryAttempt.setId(count.incrementAndGet());

        // Create the DeliveryAttempt
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeliveryAttemptMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDeliveryAttempt() throws Exception {
        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        deliveryAttempt.setId(count.incrementAndGet());

        // Create the DeliveryAttempt
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeliveryAttemptMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateDeliveryAttemptWithPatch() throws Exception {
        // Initialize the database
        deliveryAttemptRepository.saveAndFlush(deliveryAttempt);

        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();

        // Update the deliveryAttempt using partial update
        DeliveryAttempt partialUpdatedDeliveryAttempt = new DeliveryAttempt();
        partialUpdatedDeliveryAttempt.setId(deliveryAttempt.getId());

        partialUpdatedDeliveryAttempt
            .attemptNumber(UPDATED_ATTEMPT_NUMBER)
            .attemptDate(UPDATED_ATTEMPT_DATE)
            .attemptTime(UPDATED_ATTEMPT_TIME)
            .deliveryAgentNameName(UPDATED_DELIVERY_AGENT_NAME_NAME)
            .agentPhone(UPDATED_AGENT_PHONE)
            .vehicleNumber(UPDATED_VEHICLE_NUMBER)
            .attemptLocation(UPDATED_ATTEMPT_LOCATION)
            .gpsCoordinates(UPDATED_GPS_COORDINATES)
            .customerAvailable(UPDATED_CUSTOMER_AVAILABLE)
            .alternatePersonId(UPDATED_ALTERNATE_PERSON_ID)
            .deliveryPhoto(UPDATED_DELIVERY_PHOTO)
            .idVerificationDone(UPDATED_ID_VERIFICATION_DONE)
            .verificationDetails(UPDATED_VERIFICATION_DETAILS)
            .nextAttemptTimeSlot(UPDATED_NEXT_ATTEMPT_TIME_SLOT)
            .rescheduleReason(UPDATED_RESCHEDULE_REASON)
            .customerRequestedReschedule(UPDATED_CUSTOMER_REQUESTED_RESCHEDULE)
            .addressAccessible(UPDATED_ADDRESS_ACCESSIBLE)
            .buildingType(UPDATED_BUILDING_TYPE)
            .hasElevator(UPDATED_HAS_ELEVATOR)
            .securityAvailable(UPDATED_SECURITY_AVAILABLE)
            .accessInstructions(UPDATED_ACCESS_INSTRUCTIONS)
            .notificationMethod(UPDATED_NOTIFICATION_METHOD)
            .customerResponse(UPDATED_CUSTOMER_RESPONSE)
            .languageUsed(UPDATED_LANGUAGE_USED)
            .packageCondition(UPDATED_PACKAGE_CONDITION)
            .tamperingDetails(UPDATED_TAMPERING_DETAILS)
            .actualWeight(UPDATED_ACTUAL_WEIGHT)
            .expectedWeight(UPDATED_EXPECTED_WEIGHT)
            .areaRestrictions(UPDATED_AREA_RESTRICTIONS)
            .attemptDuration(UPDATED_ATTEMPT_DURATION)
            .travelTimeToLocation(UPDATED_TRAVEL_TIME_TO_LOCATION)
            .returnJourneyTime(UPDATED_RETURN_JOURNEY_TIME)
            .fuelCost(UPDATED_FUEL_COST)
            .attemptCost(UPDATED_ATTEMPT_COST)
            .supervisorVerified(UPDATED_SUPERVISOR_VERIFIED)
            .agentPerformanceRating(UPDATED_AGENT_PERFORMANCE_RATING)
            .qualityScore(UPDATED_QUALITY_SCORE)
            .followUpRequired(UPDATED_FOLLOW_UP_REQUIRED)
            .followUpDate(UPDATED_FOLLOW_UP_DATE)
            .managerNotified(UPDATED_MANAGER_NOTIFIED)
            .internetConnectivity(UPDATED_INTERNET_CONNECTIVITY)
            .gpsAccuracy(UPDATED_GPS_ACCURACY)
            .batteryLevel(UPDATED_BATTERY_LEVEL)
            .dataSync(UPDATED_DATA_SYNC)
            .attemptStartTime(UPDATED_ATTEMPT_START_TIME)
            .locationTracked(UPDATED_LOCATION_TRACKED)
            .customerComments(UPDATED_CUSTOMER_COMMENTS)
            .internalNotes(UPDATED_INTERNAL_NOTES);

        restDeliveryAttemptMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDeliveryAttempt.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedDeliveryAttempt))
            )
            .andExpect(status().isOk());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        DeliveryAttempt testDeliveryAttempt = deliveryAttemptList.get(deliveryAttemptList.size() - 1);
        assertThat(testDeliveryAttempt.getAttemptNumber()).isEqualTo(UPDATED_ATTEMPT_NUMBER);
        assertThat(testDeliveryAttempt.getAttemptDate()).isEqualTo(UPDATED_ATTEMPT_DATE);
        assertThat(testDeliveryAttempt.getAttemptTime()).isEqualTo(UPDATED_ATTEMPT_TIME);
        assertThat(testDeliveryAttempt.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testDeliveryAttempt.getdeliveryAgentNameName()).isEqualTo(UPDATED_DELIVERY_AGENT_NAME);
        assertThat(testDeliveryAttempt.getAgentPhone()).isEqualTo(UPDATED_AGENT_PHONE);
        assertThat(testDeliveryAttempt.getVehicleNumber()).isEqualTo(UPDATED_VEHICLE_NUMBER);
        assertThat(testDeliveryAttempt.getAttemptLocation()).isEqualTo(UPDATED_ATTEMPT_LOCATION);
        assertThat(testDeliveryAttempt.getGpsCoordinates()).isEqualTo(UPDATED_GPS_COORDINATES);
        assertThat(testDeliveryAttempt.getFailureReason()).isEqualTo(DEFAULT_FAILURE_REASON);
        assertThat(testDeliveryAttempt.getFailureDescription()).isEqualTo(DEFAULT_FAILURE_DESCRIPTION);
        assertThat(testDeliveryAttempt.getCustomerAvailable()).isEqualTo(UPDATED_CUSTOMER_AVAILABLE);
        assertThat(testDeliveryAttempt.getCustomerContactAttempts()).isEqualTo(DEFAULT_CUSTOMER_CONTACT_ATTEMPTS);
        assertThat(testDeliveryAttempt.getAlternatePersonReceived()).isEqualTo(DEFAULT_ALTERNATE_PERSON_RECEIVED);
        assertThat(testDeliveryAttempt.getAlternatePersonName()).isEqualTo(DEFAULT_ALTERNATE_PERSON_NAME);
        assertThat(testDeliveryAttempt.getAlternatePersonRelation()).isEqualTo(DEFAULT_ALTERNATE_PERSON_RELATION);
        assertThat(testDeliveryAttempt.getAlternatePersonId()).isEqualTo(UPDATED_ALTERNATE_PERSON_ID);
        assertThat(testDeliveryAttempt.getDeliveryProofType()).isEqualTo(DEFAULT_DELIVERY_PROOF_TYPE);
        assertThat(testDeliveryAttempt.getSignatureImage()).isEqualTo(DEFAULT_SIGNATURE_IMAGE);
        assertThat(testDeliveryAttempt.getDeliveryPhoto()).isEqualTo(UPDATED_DELIVERY_PHOTO);
        assertThat(testDeliveryAttempt.getOtpVerified()).isEqualTo(DEFAULT_OTP_VERIFIED);
        assertThat(testDeliveryAttempt.getIdVerificationDone()).isEqualTo(UPDATED_ID_VERIFICATION_DONE);
        assertThat(testDeliveryAttempt.getVerificationDetails()).isEqualTo(UPDATED_VERIFICATION_DETAILS);
        assertThat(testDeliveryAttempt.getIsRescheduled()).isEqualTo(DEFAULT_IS_RESCHEDULED);
        assertThat(testDeliveryAttempt.getNextAttemptDate()).isEqualTo(DEFAULT_NEXT_ATTEMPT_DATE);
        assertThat(testDeliveryAttempt.getNextAttemptTimeSlot()).isEqualTo(UPDATED_NEXT_ATTEMPT_TIME_SLOT);
        assertThat(testDeliveryAttempt.getRescheduleReason()).isEqualTo(UPDATED_RESCHEDULE_REASON);
        assertThat(testDeliveryAttempt.getCustomerRequestedReschedule()).isEqualTo(UPDATED_CUSTOMER_REQUESTED_RESCHEDULE);
        assertThat(testDeliveryAttempt.getMaxAttemptsReached()).isEqualTo(DEFAULT_MAX_ATTEMPTS_REACHED);
        assertThat(testDeliveryAttempt.getAddressAccessible()).isEqualTo(UPDATED_ADDRESS_ACCESSIBLE);
        assertThat(testDeliveryAttempt.getBuildingType()).isEqualTo(UPDATED_BUILDING_TYPE);
        assertThat(testDeliveryAttempt.getFloorNumber()).isEqualTo(DEFAULT_FLOOR_NUMBER);
        assertThat(testDeliveryAttempt.getHasElevator()).isEqualTo(UPDATED_HAS_ELEVATOR);
        assertThat(testDeliveryAttempt.getSecurityAvailable()).isEqualTo(UPDATED_SECURITY_AVAILABLE);
        assertThat(testDeliveryAttempt.getAccessInstructions()).isEqualTo(UPDATED_ACCESS_INSTRUCTIONS);
        assertThat(testDeliveryAttempt.getLandmarkNearby()).isEqualTo(DEFAULT_LANDMARK_NEARBY);
        assertThat(testDeliveryAttempt.getCustomerNotified()).isEqualTo(DEFAULT_CUSTOMER_NOTIFIED);
        assertThat(testDeliveryAttempt.getNotificationMethod()).isEqualTo(UPDATED_NOTIFICATION_METHOD);
        assertThat(testDeliveryAttempt.getCustomerResponse()).isEqualTo(UPDATED_CUSTOMER_RESPONSE);
        assertThat(testDeliveryAttempt.getLanguageUsed()).isEqualTo(UPDATED_LANGUAGE_USED);
        assertThat(testDeliveryAttempt.getCommunicationBarrier()).isEqualTo(DEFAULT_COMMUNICATION_BARRIER);
        assertThat(testDeliveryAttempt.getPackageCondition()).isEqualTo(UPDATED_PACKAGE_CONDITION);
        assertThat(testDeliveryAttempt.getPackageTampered()).isEqualTo(DEFAULT_PACKAGE_TAMPERED);
        assertThat(testDeliveryAttempt.getTamperingDetails()).isEqualTo(UPDATED_TAMPERING_DETAILS);
        assertThat(testDeliveryAttempt.getWeightVerified()).isEqualTo(DEFAULT_WEIGHT_VERIFIED);
        assertThat(testDeliveryAttempt.getActualWeight()).isEqualTo(UPDATED_ACTUAL_WEIGHT);
        assertThat(testDeliveryAttempt.getExpectedWeight()).isEqualTo(UPDATED_EXPECTED_WEIGHT);
        assertThat(testDeliveryAttempt.getWeatherCondition()).isEqualTo(DEFAULT_WEATHER_CONDITION);
        assertThat(testDeliveryAttempt.getTrafficCondition()).isEqualTo(DEFAULT_TRAFFIC_CONDITION);
        assertThat(testDeliveryAttempt.getHolidayOrEvent()).isEqualTo(DEFAULT_HOLIDAY_OR_EVENT);
        assertThat(testDeliveryAttempt.getAreaRestrictions()).isEqualTo(UPDATED_AREA_RESTRICTIONS);
        assertThat(testDeliveryAttempt.getExternalFactors()).isEqualTo(DEFAULT_EXTERNAL_FACTORS);
        assertThat(testDeliveryAttempt.getAttemptDuration()).isEqualTo(UPDATED_ATTEMPT_DURATION);
        assertThat(testDeliveryAttempt.getTravelTimeToLocation()).isEqualTo(UPDATED_TRAVEL_TIME_TO_LOCATION);
        assertThat(testDeliveryAttempt.getWaitingTime()).isEqualTo(DEFAULT_WAITING_TIME);
        assertThat(testDeliveryAttempt.getReturnJourneyTime()).isEqualTo(UPDATED_RETURN_JOURNEY_TIME);
        assertThat(testDeliveryAttempt.getFuelCost()).isEqualByComparingTo(UPDATED_FUEL_COST);
        assertThat(testDeliveryAttempt.getAttemptCost()).isEqualByComparingTo(UPDATED_ATTEMPT_COST);
        assertThat(testDeliveryAttempt.getSupervisorVerified()).isEqualTo(UPDATED_SUPERVISOR_VERIFIED);
        assertThat(testDeliveryAttempt.getSupervisorComments()).isEqualTo(DEFAULT_SUPERVISOR_COMMENTS);
        assertThat(testDeliveryAttempt.getCustomerSatisfactionRating()).isEqualTo(DEFAULT_CUSTOMER_SATISFACTION_RATING);
        assertThat(testDeliveryAttempt.getAgentPerformanceRating()).isEqualTo(UPDATED_AGENT_PERFORMANCE_RATING);
        assertThat(testDeliveryAttempt.getQualityScore()).isEqualTo(UPDATED_QUALITY_SCORE);
        assertThat(testDeliveryAttempt.getFollowUpRequired()).isEqualTo(UPDATED_FOLLOW_UP_REQUIRED);
        assertThat(testDeliveryAttempt.getFollowUpDate()).isEqualTo(UPDATED_FOLLOW_UP_DATE);
        assertThat(testDeliveryAttempt.getFollowUpAssignedTo()).isEqualTo(DEFAULT_FOLLOW_UP_ASSIGNED_TO);
        assertThat(testDeliveryAttempt.getEscalationLevel()).isEqualTo(DEFAULT_ESCALATION_LEVEL);
        assertThat(testDeliveryAttempt.getManagerNotified()).isEqualTo(UPDATED_MANAGER_NOTIFIED);
        assertThat(testDeliveryAttempt.getAppVersion()).isEqualTo(DEFAULT_APP_VERSION);
        assertThat(testDeliveryAttempt.getDeviceInfo()).isEqualTo(DEFAULT_DEVICE_INFO);
        assertThat(testDeliveryAttempt.getInternetConnectivity()).isEqualTo(UPDATED_INTERNET_CONNECTIVITY);
        assertThat(testDeliveryAttempt.getGpsAccuracy()).isEqualTo(UPDATED_GPS_ACCURACY);
        assertThat(testDeliveryAttempt.getBatteryLevel()).isEqualTo(UPDATED_BATTERY_LEVEL);
        assertThat(testDeliveryAttempt.getDataSync()).isEqualTo(UPDATED_DATA_SYNC);
        assertThat(testDeliveryAttempt.getAttemptStartTime()).isEqualTo(UPDATED_ATTEMPT_START_TIME);
        assertThat(testDeliveryAttempt.getAttemptEndTime()).isEqualTo(DEFAULT_ATTEMPT_END_TIME);
        assertThat(testDeliveryAttempt.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testDeliveryAttempt.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
        assertThat(testDeliveryAttempt.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testDeliveryAttempt.getLocationTracked()).isEqualTo(UPDATED_LOCATION_TRACKED);
        assertThat(testDeliveryAttempt.getComplianceChecked()).isEqualTo(DEFAULT_COMPLIANCE_CHECKED);
        assertThat(testDeliveryAttempt.getAgentNotes()).isEqualTo(DEFAULT_AGENT_NOTES);
        assertThat(testDeliveryAttempt.getCustomerComments()).isEqualTo(UPDATED_CUSTOMER_COMMENTS);
        assertThat(testDeliveryAttempt.getInternalNotes()).isEqualTo(UPDATED_INTERNAL_NOTES);
        assertThat(testDeliveryAttempt.getAttachments()).isEqualTo(DEFAULT_ATTACHMENTS);
        assertThat(testDeliveryAttempt.getAudioRecording()).isEqualTo(DEFAULT_AUDIO_RECORDING);
        assertThat(testDeliveryAttempt.getVideoRecording()).isEqualTo(DEFAULT_VIDEO_RECORDING);
    }

    @Test
    @Transactional
    void fullUpdateDeliveryAttemptWithPatch() throws Exception {
        // Initialize the database
        deliveryAttemptRepository.saveAndFlush(deliveryAttempt);

        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();

        // Update the deliveryAttempt using partial update
        DeliveryAttempt partialUpdatedDeliveryAttempt = new DeliveryAttempt();
        partialUpdatedDeliveryAttempt.setId(deliveryAttempt.getId());

        partialUpdatedDeliveryAttempt
            .attemptNumber(UPDATED_ATTEMPT_NUMBER)
            .attemptDate(UPDATED_ATTEMPT_DATE)
            .attemptTime(UPDATED_ATTEMPT_TIME)
            .status(UPDATED_STATUS)
            .deliveryAgentNameName(UPDATED_DELIVERY_AGENT_NAME_NAME)
            .agentPhone(UPDATED_AGENT_PHONE)
            .vehicleNumber(UPDATED_VEHICLE_NUMBER)
            .attemptLocation(UPDATED_ATTEMPT_LOCATION)
            .gpsCoordinates(UPDATED_GPS_COORDINATES)
            .failureReason(UPDATED_FAILURE_REASON)
            .failureDescription(UPDATED_FAILURE_DESCRIPTION)
            .customerAvailable(UPDATED_CUSTOMER_AVAILABLE)
            .customerContactAttempts(UPDATED_CUSTOMER_CONTACT_ATTEMPTS)
            .alternatePersonReceived(UPDATED_ALTERNATE_PERSON_RECEIVED)
            .alternatePersonName(UPDATED_ALTERNATE_PERSON_NAME)
            .alternatePersonRelation(UPDATED_ALTERNATE_PERSON_RELATION)
            .alternatePersonId(UPDATED_ALTERNATE_PERSON_ID)
            .deliveryProofType(UPDATED_DELIVERY_PROOF_TYPE)
            .signatureImage(UPDATED_SIGNATURE_IMAGE)
            .deliveryPhoto(UPDATED_DELIVERY_PHOTO)
            .otpVerified(UPDATED_OTP_VERIFIED)
            .idVerificationDone(UPDATED_ID_VERIFICATION_DONE)
            .verificationDetails(UPDATED_VERIFICATION_DETAILS)
            .isRescheduled(UPDATED_IS_RESCHEDULED)
            .nextAttemptDate(UPDATED_NEXT_ATTEMPT_DATE)
            .nextAttemptTimeSlot(UPDATED_NEXT_ATTEMPT_TIME_SLOT)
            .rescheduleReason(UPDATED_RESCHEDULE_REASON)
            .customerRequestedReschedule(UPDATED_CUSTOMER_REQUESTED_RESCHEDULE)
            .maxAttemptsReached(UPDATED_MAX_ATTEMPTS_REACHED)
            .addressAccessible(UPDATED_ADDRESS_ACCESSIBLE)
            .buildingType(UPDATED_BUILDING_TYPE)
            .floorNumber(UPDATED_FLOOR_NUMBER)
            .hasElevator(UPDATED_HAS_ELEVATOR)
            .securityAvailable(UPDATED_SECURITY_AVAILABLE)
            .accessInstructions(UPDATED_ACCESS_INSTRUCTIONS)
            .landmarkNearby(UPDATED_LANDMARK_NEARBY)
            .customerNotified(UPDATED_CUSTOMER_NOTIFIED)
            .notificationMethod(UPDATED_NOTIFICATION_METHOD)
            .customerResponse(UPDATED_CUSTOMER_RESPONSE)
            .languageUsed(UPDATED_LANGUAGE_USED)
            .communicationBarrier(UPDATED_COMMUNICATION_BARRIER)
            .packageCondition(UPDATED_PACKAGE_CONDITION)
            .packageTampered(UPDATED_PACKAGE_TAMPERED)
            .tamperingDetails(UPDATED_TAMPERING_DETAILS)
            .weightVerified(UPDATED_WEIGHT_VERIFIED)
            .actualWeight(UPDATED_ACTUAL_WEIGHT)
            .expectedWeight(UPDATED_EXPECTED_WEIGHT)
            .weatherCondition(UPDATED_WEATHER_CONDITION)
            .trafficCondition(UPDATED_TRAFFIC_CONDITION)
            .holidayOrEvent(UPDATED_HOLIDAY_OR_EVENT)
            .areaRestrictions(UPDATED_AREA_RESTRICTIONS)
            .externalFactors(UPDATED_EXTERNAL_FACTORS)
            .attemptDuration(UPDATED_ATTEMPT_DURATION)
            .travelTimeToLocation(UPDATED_TRAVEL_TIME_TO_LOCATION)
            .waitingTime(UPDATED_WAITING_TIME)
            .returnJourneyTime(UPDATED_RETURN_JOURNEY_TIME)
            .fuelCost(UPDATED_FUEL_COST)
            .attemptCost(UPDATED_ATTEMPT_COST)
            .supervisorVerified(UPDATED_SUPERVISOR_VERIFIED)
            .supervisorComments(UPDATED_SUPERVISOR_COMMENTS)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .agentPerformanceRating(UPDATED_AGENT_PERFORMANCE_RATING)
            .qualityScore(UPDATED_QUALITY_SCORE)
            .followUpRequired(UPDATED_FOLLOW_UP_REQUIRED)
            .followUpDate(UPDATED_FOLLOW_UP_DATE)
            .followUpAssignedTo(UPDATED_FOLLOW_UP_ASSIGNED_TO)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .managerNotified(UPDATED_MANAGER_NOTIFIED)
            .appVersion(UPDATED_APP_VERSION)
            .deviceInfo(UPDATED_DEVICE_INFO)
            .internetConnectivity(UPDATED_INTERNET_CONNECTIVITY)
            .gpsAccuracy(UPDATED_GPS_ACCURACY)
            .batteryLevel(UPDATED_BATTERY_LEVEL)
            .dataSync(UPDATED_DATA_SYNC)
            .attemptStartTime(UPDATED_ATTEMPT_START_TIME)
            .attemptEndTime(UPDATED_ATTEMPT_END_TIME)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .ipAddress(UPDATED_IP_ADDRESS)
            .locationTracked(UPDATED_LOCATION_TRACKED)
            .complianceChecked(UPDATED_COMPLIANCE_CHECKED)
            .agentNotes(UPDATED_AGENT_NOTES)
            .customerComments(UPDATED_CUSTOMER_COMMENTS)
            .internalNotes(UPDATED_INTERNAL_NOTES)
            .attachments(UPDATED_ATTACHMENTS)
            .audioRecording(UPDATED_AUDIO_RECORDING)
            .videoRecording(UPDATED_VIDEO_RECORDING);

        restDeliveryAttemptMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDeliveryAttempt.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedDeliveryAttempt))
            )
            .andExpect(status().isOk());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        DeliveryAttempt testDeliveryAttempt = deliveryAttemptList.get(deliveryAttemptList.size() - 1);
        assertThat(testDeliveryAttempt.getAttemptNumber()).isEqualTo(UPDATED_ATTEMPT_NUMBER);
        assertThat(testDeliveryAttempt.getAttemptDate()).isEqualTo(UPDATED_ATTEMPT_DATE);
        assertThat(testDeliveryAttempt.getAttemptTime()).isEqualTo(UPDATED_ATTEMPT_TIME);
        assertThat(testDeliveryAttempt.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testDeliveryAttempt.getdeliveryAgentNameName()).isEqualTo(UPDATED_DELIVERY_AGENT_NAME);
        assertThat(testDeliveryAttempt.getAgentPhone()).isEqualTo(UPDATED_AGENT_PHONE);
        assertThat(testDeliveryAttempt.getVehicleNumber()).isEqualTo(UPDATED_VEHICLE_NUMBER);
        assertThat(testDeliveryAttempt.getAttemptLocation()).isEqualTo(UPDATED_ATTEMPT_LOCATION);
        assertThat(testDeliveryAttempt.getGpsCoordinates()).isEqualTo(UPDATED_GPS_COORDINATES);
        assertThat(testDeliveryAttempt.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testDeliveryAttempt.getFailureDescription()).isEqualTo(UPDATED_FAILURE_DESCRIPTION);
        assertThat(testDeliveryAttempt.getCustomerAvailable()).isEqualTo(UPDATED_CUSTOMER_AVAILABLE);
        assertThat(testDeliveryAttempt.getCustomerContactAttempts()).isEqualTo(UPDATED_CUSTOMER_CONTACT_ATTEMPTS);
        assertThat(testDeliveryAttempt.getAlternatePersonReceived()).isEqualTo(UPDATED_ALTERNATE_PERSON_RECEIVED);
        assertThat(testDeliveryAttempt.getAlternatePersonName()).isEqualTo(UPDATED_ALTERNATE_PERSON_NAME);
        assertThat(testDeliveryAttempt.getAlternatePersonRelation()).isEqualTo(UPDATED_ALTERNATE_PERSON_RELATION);
        assertThat(testDeliveryAttempt.getAlternatePersonId()).isEqualTo(UPDATED_ALTERNATE_PERSON_ID);
        assertThat(testDeliveryAttempt.getDeliveryProofType()).isEqualTo(UPDATED_DELIVERY_PROOF_TYPE);
        assertThat(testDeliveryAttempt.getSignatureImage()).isEqualTo(UPDATED_SIGNATURE_IMAGE);
        assertThat(testDeliveryAttempt.getDeliveryPhoto()).isEqualTo(UPDATED_DELIVERY_PHOTO);
        assertThat(testDeliveryAttempt.getOtpVerified()).isEqualTo(UPDATED_OTP_VERIFIED);
        assertThat(testDeliveryAttempt.getIdVerificationDone()).isEqualTo(UPDATED_ID_VERIFICATION_DONE);
        assertThat(testDeliveryAttempt.getVerificationDetails()).isEqualTo(UPDATED_VERIFICATION_DETAILS);
        assertThat(testDeliveryAttempt.getIsRescheduled()).isEqualTo(UPDATED_IS_RESCHEDULED);
        assertThat(testDeliveryAttempt.getNextAttemptDate()).isEqualTo(UPDATED_NEXT_ATTEMPT_DATE);
        assertThat(testDeliveryAttempt.getNextAttemptTimeSlot()).isEqualTo(UPDATED_NEXT_ATTEMPT_TIME_SLOT);
        assertThat(testDeliveryAttempt.getRescheduleReason()).isEqualTo(UPDATED_RESCHEDULE_REASON);
        assertThat(testDeliveryAttempt.getCustomerRequestedReschedule()).isEqualTo(UPDATED_CUSTOMER_REQUESTED_RESCHEDULE);
        assertThat(testDeliveryAttempt.getMaxAttemptsReached()).isEqualTo(UPDATED_MAX_ATTEMPTS_REACHED);
        assertThat(testDeliveryAttempt.getAddressAccessible()).isEqualTo(UPDATED_ADDRESS_ACCESSIBLE);
        assertThat(testDeliveryAttempt.getBuildingType()).isEqualTo(UPDATED_BUILDING_TYPE);
        assertThat(testDeliveryAttempt.getFloorNumber()).isEqualTo(UPDATED_FLOOR_NUMBER);
        assertThat(testDeliveryAttempt.getHasElevator()).isEqualTo(UPDATED_HAS_ELEVATOR);
        assertThat(testDeliveryAttempt.getSecurityAvailable()).isEqualTo(UPDATED_SECURITY_AVAILABLE);
        assertThat(testDeliveryAttempt.getAccessInstructions()).isEqualTo(UPDATED_ACCESS_INSTRUCTIONS);
        assertThat(testDeliveryAttempt.getLandmarkNearby()).isEqualTo(UPDATED_LANDMARK_NEARBY);
        assertThat(testDeliveryAttempt.getCustomerNotified()).isEqualTo(UPDATED_CUSTOMER_NOTIFIED);
        assertThat(testDeliveryAttempt.getNotificationMethod()).isEqualTo(UPDATED_NOTIFICATION_METHOD);
        assertThat(testDeliveryAttempt.getCustomerResponse()).isEqualTo(UPDATED_CUSTOMER_RESPONSE);
        assertThat(testDeliveryAttempt.getLanguageUsed()).isEqualTo(UPDATED_LANGUAGE_USED);
        assertThat(testDeliveryAttempt.getCommunicationBarrier()).isEqualTo(UPDATED_COMMUNICATION_BARRIER);
        assertThat(testDeliveryAttempt.getPackageCondition()).isEqualTo(UPDATED_PACKAGE_CONDITION);
        assertThat(testDeliveryAttempt.getPackageTampered()).isEqualTo(UPDATED_PACKAGE_TAMPERED);
        assertThat(testDeliveryAttempt.getTamperingDetails()).isEqualTo(UPDATED_TAMPERING_DETAILS);
        assertThat(testDeliveryAttempt.getWeightVerified()).isEqualTo(UPDATED_WEIGHT_VERIFIED);
        assertThat(testDeliveryAttempt.getActualWeight()).isEqualTo(UPDATED_ACTUAL_WEIGHT);
        assertThat(testDeliveryAttempt.getExpectedWeight()).isEqualTo(UPDATED_EXPECTED_WEIGHT);
        assertThat(testDeliveryAttempt.getWeatherCondition()).isEqualTo(UPDATED_WEATHER_CONDITION);
        assertThat(testDeliveryAttempt.getTrafficCondition()).isEqualTo(UPDATED_TRAFFIC_CONDITION);
        assertThat(testDeliveryAttempt.getHolidayOrEvent()).isEqualTo(UPDATED_HOLIDAY_OR_EVENT);
        assertThat(testDeliveryAttempt.getAreaRestrictions()).isEqualTo(UPDATED_AREA_RESTRICTIONS);
        assertThat(testDeliveryAttempt.getExternalFactors()).isEqualTo(UPDATED_EXTERNAL_FACTORS);
        assertThat(testDeliveryAttempt.getAttemptDuration()).isEqualTo(UPDATED_ATTEMPT_DURATION);
        assertThat(testDeliveryAttempt.getTravelTimeToLocation()).isEqualTo(UPDATED_TRAVEL_TIME_TO_LOCATION);
        assertThat(testDeliveryAttempt.getWaitingTime()).isEqualTo(UPDATED_WAITING_TIME);
        assertThat(testDeliveryAttempt.getReturnJourneyTime()).isEqualTo(UPDATED_RETURN_JOURNEY_TIME);
        assertThat(testDeliveryAttempt.getFuelCost()).isEqualByComparingTo(UPDATED_FUEL_COST);
        assertThat(testDeliveryAttempt.getAttemptCost()).isEqualByComparingTo(UPDATED_ATTEMPT_COST);
        assertThat(testDeliveryAttempt.getSupervisorVerified()).isEqualTo(UPDATED_SUPERVISOR_VERIFIED);
        assertThat(testDeliveryAttempt.getSupervisorComments()).isEqualTo(UPDATED_SUPERVISOR_COMMENTS);
        assertThat(testDeliveryAttempt.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testDeliveryAttempt.getAgentPerformanceRating()).isEqualTo(UPDATED_AGENT_PERFORMANCE_RATING);
        assertThat(testDeliveryAttempt.getQualityScore()).isEqualTo(UPDATED_QUALITY_SCORE);
        assertThat(testDeliveryAttempt.getFollowUpRequired()).isEqualTo(UPDATED_FOLLOW_UP_REQUIRED);
        assertThat(testDeliveryAttempt.getFollowUpDate()).isEqualTo(UPDATED_FOLLOW_UP_DATE);
        assertThat(testDeliveryAttempt.getFollowUpAssignedTo()).isEqualTo(UPDATED_FOLLOW_UP_ASSIGNED_TO);
        assertThat(testDeliveryAttempt.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
        assertThat(testDeliveryAttempt.getManagerNotified()).isEqualTo(UPDATED_MANAGER_NOTIFIED);
        assertThat(testDeliveryAttempt.getAppVersion()).isEqualTo(UPDATED_APP_VERSION);
        assertThat(testDeliveryAttempt.getDeviceInfo()).isEqualTo(UPDATED_DEVICE_INFO);
        assertThat(testDeliveryAttempt.getInternetConnectivity()).isEqualTo(UPDATED_INTERNET_CONNECTIVITY);
        assertThat(testDeliveryAttempt.getGpsAccuracy()).isEqualTo(UPDATED_GPS_ACCURACY);
        assertThat(testDeliveryAttempt.getBatteryLevel()).isEqualTo(UPDATED_BATTERY_LEVEL);
        assertThat(testDeliveryAttempt.getDataSync()).isEqualTo(UPDATED_DATA_SYNC);
        assertThat(testDeliveryAttempt.getAttemptStartTime()).isEqualTo(UPDATED_ATTEMPT_START_TIME);
        assertThat(testDeliveryAttempt.getAttemptEndTime()).isEqualTo(UPDATED_ATTEMPT_END_TIME);
        assertThat(testDeliveryAttempt.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testDeliveryAttempt.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
        assertThat(testDeliveryAttempt.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testDeliveryAttempt.getLocationTracked()).isEqualTo(UPDATED_LOCATION_TRACKED);
        assertThat(testDeliveryAttempt.getComplianceChecked()).isEqualTo(UPDATED_COMPLIANCE_CHECKED);
        assertThat(testDeliveryAttempt.getAgentNotes()).isEqualTo(UPDATED_AGENT_NOTES);
        assertThat(testDeliveryAttempt.getCustomerComments()).isEqualTo(UPDATED_CUSTOMER_COMMENTS);
        assertThat(testDeliveryAttempt.getInternalNotes()).isEqualTo(UPDATED_INTERNAL_NOTES);
        assertThat(testDeliveryAttempt.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testDeliveryAttempt.getAudioRecording()).isEqualTo(UPDATED_AUDIO_RECORDING);
        assertThat(testDeliveryAttempt.getVideoRecording()).isEqualTo(UPDATED_VIDEO_RECORDING);
    }

    @Test
    @Transactional
    void patchNonExistingDeliveryAttempt() throws Exception {
        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        deliveryAttempt.setId(count.incrementAndGet());

        // Create the DeliveryAttempt
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDeliveryAttemptMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, deliveryAttemptDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDeliveryAttempt() throws Exception {
        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        deliveryAttempt.setId(count.incrementAndGet());

        // Create the DeliveryAttempt
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeliveryAttemptMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDeliveryAttempt() throws Exception {
        int databaseSizeBeforeUpdate = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        deliveryAttempt.setId(count.incrementAndGet());

        // Create the DeliveryAttempt
        DeliveryAttemptDTO deliveryAttemptDTO = deliveryAttemptMapper.toDto(deliveryAttempt);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeliveryAttemptMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(deliveryAttemptDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the DeliveryAttempt in the database
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteDeliveryAttempt() throws Exception {
        // Initialize the database
        deliveryAttemptRepository.saveAndFlush(deliveryAttempt);
        deliveryAttemptRepository.save(deliveryAttempt);
        deliveryAttemptSearchRepository.save(deliveryAttempt);

        int databaseSizeBeforeDelete = deliveryAttemptRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the deliveryAttempt
        restDeliveryAttemptMockMvc
            .perform(delete(ENTITY_API_URL_ID, deliveryAttempt.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<DeliveryAttempt> deliveryAttemptList = deliveryAttemptRepository.findAll();
        assertThat(deliveryAttemptList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(deliveryAttemptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchDeliveryAttempt() throws Exception {
        // Initialize the database
        deliveryAttempt = deliveryAttemptRepository.saveAndFlush(deliveryAttempt);
        deliveryAttemptSearchRepository.save(deliveryAttempt);

        // Search the deliveryAttempt
        restDeliveryAttemptMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + deliveryAttempt.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(deliveryAttempt.getId().intValue())))
            .andExpect(jsonPath("$.[*].attemptNumber").value(hasItem(DEFAULT_ATTEMPT_NUMBER)))
            .andExpect(jsonPath("$.[*].attemptDate").value(hasItem(DEFAULT_ATTEMPT_DATE.toString())))
            .andExpect(jsonPath("$.[*].attemptTime").value(hasItem(DEFAULT_ATTEMPT_TIME)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].deliveryAgentName").value(hasItem(DEFAULT_DELIVERY_AGENT_NAME)))
            .andExpect(jsonPath("$.[*].agentPhone").value(hasItem(DEFAULT_AGENT_PHONE)))
            .andExpect(jsonPath("$.[*].vehicleNumber").value(hasItem(DEFAULT_VEHICLE_NUMBER)))
            .andExpect(jsonPath("$.[*].attemptLocation").value(hasItem(DEFAULT_ATTEMPT_LOCATION)))
            .andExpect(jsonPath("$.[*].gpsCoordinates").value(hasItem(DEFAULT_GPS_COORDINATES)))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON.toString())))
            .andExpect(jsonPath("$.[*].failureDescription").value(hasItem(DEFAULT_FAILURE_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].customerAvailable").value(hasItem(DEFAULT_CUSTOMER_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].customerContactAttempts").value(hasItem(DEFAULT_CUSTOMER_CONTACT_ATTEMPTS)))
            .andExpect(jsonPath("$.[*].alternatePersonReceived").value(hasItem(DEFAULT_ALTERNATE_PERSON_RECEIVED.booleanValue())))
            .andExpect(jsonPath("$.[*].alternatePersonName").value(hasItem(DEFAULT_ALTERNATE_PERSON_NAME)))
            .andExpect(jsonPath("$.[*].alternatePersonRelation").value(hasItem(DEFAULT_ALTERNATE_PERSON_RELATION)))
            .andExpect(jsonPath("$.[*].alternatePersonId").value(hasItem(DEFAULT_ALTERNATE_PERSON_ID)))
            .andExpect(jsonPath("$.[*].deliveryProofType").value(hasItem(DEFAULT_DELIVERY_PROOF_TYPE.toString())))
            .andExpect(jsonPath("$.[*].signatureImage").value(hasItem(DEFAULT_SIGNATURE_IMAGE)))
            .andExpect(jsonPath("$.[*].deliveryPhoto").value(hasItem(DEFAULT_DELIVERY_PHOTO)))
            .andExpect(jsonPath("$.[*].otpVerified").value(hasItem(DEFAULT_OTP_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].idVerificationDone").value(hasItem(DEFAULT_ID_VERIFICATION_DONE.booleanValue())))
            .andExpect(jsonPath("$.[*].verificationDetails").value(hasItem(DEFAULT_VERIFICATION_DETAILS)))
            .andExpect(jsonPath("$.[*].isRescheduled").value(hasItem(DEFAULT_IS_RESCHEDULED.booleanValue())))
            .andExpect(jsonPath("$.[*].nextAttemptDate").value(hasItem(DEFAULT_NEXT_ATTEMPT_DATE.toString())))
            .andExpect(jsonPath("$.[*].nextAttemptTimeSlot").value(hasItem(DEFAULT_NEXT_ATTEMPT_TIME_SLOT)))
            .andExpect(jsonPath("$.[*].rescheduleReason").value(hasItem(DEFAULT_RESCHEDULE_REASON)))
            .andExpect(jsonPath("$.[*].customerRequestedReschedule").value(hasItem(DEFAULT_CUSTOMER_REQUESTED_RESCHEDULE.booleanValue())))
            .andExpect(jsonPath("$.[*].maxAttemptsReached").value(hasItem(DEFAULT_MAX_ATTEMPTS_REACHED.booleanValue())))
            .andExpect(jsonPath("$.[*].addressAccessible").value(hasItem(DEFAULT_ADDRESS_ACCESSIBLE.booleanValue())))
            .andExpect(jsonPath("$.[*].buildingType").value(hasItem(DEFAULT_BUILDING_TYPE.toString())))
            .andExpect(jsonPath("$.[*].floorNumber").value(hasItem(DEFAULT_FLOOR_NUMBER)))
            .andExpect(jsonPath("$.[*].hasElevator").value(hasItem(DEFAULT_HAS_ELEVATOR.booleanValue())))
            .andExpect(jsonPath("$.[*].securityAvailable").value(hasItem(DEFAULT_SECURITY_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].accessInstructions").value(hasItem(DEFAULT_ACCESS_INSTRUCTIONS)))
            .andExpect(jsonPath("$.[*].landmarkNearby").value(hasItem(DEFAULT_LANDMARK_NEARBY)))
            .andExpect(jsonPath("$.[*].customerNotified").value(hasItem(DEFAULT_CUSTOMER_NOTIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].notificationMethod").value(hasItem(DEFAULT_NOTIFICATION_METHOD.toString())))
            .andExpect(jsonPath("$.[*].customerResponse").value(hasItem(DEFAULT_CUSTOMER_RESPONSE)))
            .andExpect(jsonPath("$.[*].languageUsed").value(hasItem(DEFAULT_LANGUAGE_USED)))
            .andExpect(jsonPath("$.[*].communicationBarrier").value(hasItem(DEFAULT_COMMUNICATION_BARRIER.booleanValue())))
            .andExpect(jsonPath("$.[*].packageCondition").value(hasItem(DEFAULT_PACKAGE_CONDITION.toString())))
            .andExpect(jsonPath("$.[*].packageTampered").value(hasItem(DEFAULT_PACKAGE_TAMPERED.booleanValue())))
            .andExpect(jsonPath("$.[*].tamperingDetails").value(hasItem(DEFAULT_TAMPERING_DETAILS)))
            .andExpect(jsonPath("$.[*].weightVerified").value(hasItem(DEFAULT_WEIGHT_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].actualWeight").value(hasItem(DEFAULT_ACTUAL_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].expectedWeight").value(hasItem(DEFAULT_EXPECTED_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].weatherCondition").value(hasItem(DEFAULT_WEATHER_CONDITION.toString())))
            .andExpect(jsonPath("$.[*].trafficCondition").value(hasItem(DEFAULT_TRAFFIC_CONDITION.toString())))
            .andExpect(jsonPath("$.[*].holidayOrEvent").value(hasItem(DEFAULT_HOLIDAY_OR_EVENT.booleanValue())))
            .andExpect(jsonPath("$.[*].areaRestrictions").value(hasItem(DEFAULT_AREA_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].externalFactors").value(hasItem(DEFAULT_EXTERNAL_FACTORS)))
            .andExpect(jsonPath("$.[*].attemptDuration").value(hasItem(DEFAULT_ATTEMPT_DURATION)))
            .andExpect(jsonPath("$.[*].travelTimeToLocation").value(hasItem(DEFAULT_TRAVEL_TIME_TO_LOCATION)))
            .andExpect(jsonPath("$.[*].waitingTime").value(hasItem(DEFAULT_WAITING_TIME)))
            .andExpect(jsonPath("$.[*].returnJourneyTime").value(hasItem(DEFAULT_RETURN_JOURNEY_TIME)))
            .andExpect(jsonPath("$.[*].fuelCost").value(hasItem(sameNumber(DEFAULT_FUEL_COST))))
            .andExpect(jsonPath("$.[*].attemptCost").value(hasItem(sameNumber(DEFAULT_ATTEMPT_COST))))
            .andExpect(jsonPath("$.[*].supervisorVerified").value(hasItem(DEFAULT_SUPERVISOR_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].supervisorComments").value(hasItem(DEFAULT_SUPERVISOR_COMMENTS)))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.[*].agentPerformanceRating").value(hasItem(DEFAULT_AGENT_PERFORMANCE_RATING)))
            .andExpect(jsonPath("$.[*].qualityScore").value(hasItem(DEFAULT_QUALITY_SCORE.doubleValue())))
            .andExpect(jsonPath("$.[*].followUpRequired").value(hasItem(DEFAULT_FOLLOW_UP_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].followUpDate").value(hasItem(DEFAULT_FOLLOW_UP_DATE.toString())))
            .andExpect(jsonPath("$.[*].followUpAssignedTo").value(hasItem(DEFAULT_FOLLOW_UP_ASSIGNED_TO)))
            .andExpect(jsonPath("$.[*].escalationLevel").value(hasItem(DEFAULT_ESCALATION_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].managerNotified").value(hasItem(DEFAULT_MANAGER_NOTIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].appVersion").value(hasItem(DEFAULT_APP_VERSION)))
            .andExpect(jsonPath("$.[*].deviceInfo").value(hasItem(DEFAULT_DEVICE_INFO)))
            .andExpect(jsonPath("$.[*].internetConnectivity").value(hasItem(DEFAULT_INTERNET_CONNECTIVITY.booleanValue())))
            .andExpect(jsonPath("$.[*].gpsAccuracy").value(hasItem(DEFAULT_GPS_ACCURACY.doubleValue())))
            .andExpect(jsonPath("$.[*].batteryLevel").value(hasItem(DEFAULT_BATTERY_LEVEL)))
            .andExpect(jsonPath("$.[*].dataSync").value(hasItem(DEFAULT_DATA_SYNC.booleanValue())))
            .andExpect(jsonPath("$.[*].attemptStartTime").value(hasItem(DEFAULT_ATTEMPT_START_TIME.toString())))
            .andExpect(jsonPath("$.[*].attemptEndTime").value(hasItem(DEFAULT_ATTEMPT_END_TIME.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].locationTracked").value(hasItem(DEFAULT_LOCATION_TRACKED.booleanValue())))
            .andExpect(jsonPath("$.[*].complianceChecked").value(hasItem(DEFAULT_COMPLIANCE_CHECKED.booleanValue())))
            .andExpect(jsonPath("$.[*].agentNotes").value(hasItem(DEFAULT_AGENT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].customerComments").value(hasItem(DEFAULT_CUSTOMER_COMMENTS.toString())))
            .andExpect(jsonPath("$.[*].internalNotes").value(hasItem(DEFAULT_INTERNAL_NOTES.toString())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].audioRecording").value(hasItem(DEFAULT_AUDIO_RECORDING)))
            .andExpect(jsonPath("$.[*].videoRecording").value(hasItem(DEFAULT_VIDEO_RECORDING)));
    }
}
