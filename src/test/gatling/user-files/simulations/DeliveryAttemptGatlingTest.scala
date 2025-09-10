import _root_.io.gatling.core.scenario.Simulation
import ch.qos.logback.classic.{Level, LoggerContext}
import io.gatling.core.Predef._
import io.gatling.http.Predef._
import org.slf4j.LoggerFactory

import scala.concurrent.duration._

/**
 * Performance test for the DeliveryAttempt entity.
 */
class DeliveryAttemptGatlingTest extends Simulation {

    val context: LoggerContext = LoggerFactory.getILoggerFactory.asInstanceOf[LoggerContext]
    // Log all HTTP requests
    //context.getLogger("io.gatling.http").setLevel(Level.valueOf("TRACE"))
    // Log failed HTTP requests
    //context.getLogger("io.gatling.http").setLevel(Level.valueOf("DEBUG"))

    val baseURL = Option(System.getProperty("baseURL")) getOrElse """http://localhost:8080"""

    val httpConf = http
        .baseUrl(baseURL)
        .inferHtmlResources()
        .acceptHeader("*/*")
        .acceptEncodingHeader("gzip, deflate")
        .acceptLanguageHeader("fr,fr-fr;q=0.8,en-us;q=0.5,en;q=0.3")
        .connectionHeader("keep-alive")
        .userAgentHeader("Mozilla/5.0 (Macintosh; Intel Mac OS X 10.10; rv:33.0) Gecko/20100101 Firefox/33.0")
        .silentResources // Silence all resources like css or css so they don't clutter the results

    val headers_http = Map(
        "Accept" -> """application/json"""
    )

    val headers_http_authentication = Map(
        "Content-Type" -> """application/json""",
        "Accept" -> """application/json"""
    )

    val headers_http_authenticated = Map(
        "Accept" -> """application/json""",
        "Authorization" -> "${access_token}"
    )

    val scn = scenario("Test the DeliveryAttempt entity")
        .exec(http("First unauthenticated request")
        .get("/api/account")
        .headers(headers_http)
        .check(status.is(401))
        ).exitHereIfFailed
        .pause(10)
        .exec(http("Authentication")
        .post("/api/authenticate")
        .headers(headers_http_authentication)
        .body(StringBody("""{"username":"admin", "password":"admin"}""")).asJson
        .check(header("Authorization").saveAs("access_token"))).exitHereIfFailed
        .pause(2)
        .exec(http("Authenticated request")
        .get("/api/account")
        .headers(headers_http_authenticated)
        .check(status.is(200)))
        .pause(10)
        .repeat(2) {
            exec(http("Get all deliveryAttempts")
            .get("/api/delivery-attempts")
            .headers(headers_http_authenticated)
            .check(status.is(200)))
            .pause(10 seconds, 20 seconds)
            .exec(http("Create new deliveryAttempt")
            .post("/api/delivery-attempts")
            .headers(headers_http_authenticated)
            .body(StringBody("""{
                "attemptNumber":"0"
                , "attemptDate":"2020-01-01T00:00:00.000Z"
                , "attemptTime":"SAMPLE_TEXT"
                , "status":"SUCCESS"
                , "deliveryAgent":"SAMPLE_TEXT"
                , "agentPhone":"SAMPLE_TEXT"
                , "vehicleNumber":"SAMPLE_TEXT"
                , "attemptLocation":"SAMPLE_TEXT"
                , "gpsCoordinates":"SAMPLE_TEXT"
                , "failureReason":"CUSTOMER_NOT_AVAILABLE"
                , "failureDescription":"SAMPLE_TEXT"
                , "customerAvailable":null
                , "customerContactAttempts":"0"
                , "alternatePersonReceived":null
                , "alternatePersonName":"SAMPLE_TEXT"
                , "alternatePersonRelation":"SAMPLE_TEXT"
                , "alternatePersonId":"SAMPLE_TEXT"
                , "deliveryProofType":"DIGITAL_SIGNATURE"
                , "signatureImage":"SAMPLE_TEXT"
                , "deliveryPhoto":"SAMPLE_TEXT"
                , "otpVerified":null
                , "idVerificationDone":null
                , "verificationDetails":"SAMPLE_TEXT"
                , "isRescheduled":null
                , "nextAttemptDate":"2020-01-01T00:00:00.000Z"
                , "nextAttemptTimeSlot":"SAMPLE_TEXT"
                , "rescheduleReason":"SAMPLE_TEXT"
                , "customerRequestedReschedule":null
                , "maxAttemptsReached":null
                , "addressAccessible":null
                , "buildingType":"APARTMENT"
                , "floorNumber":"SAMPLE_TEXT"
                , "hasElevator":null
                , "securityAvailable":null
                , "accessInstructions":"SAMPLE_TEXT"
                , "landmarkNearby":"SAMPLE_TEXT"
                , "customerNotified":null
                , "notificationMethod":"EMAIL"
                , "customerResponse":"SAMPLE_TEXT"
                , "languageUsed":"SAMPLE_TEXT"
                , "communicationBarrier":null
                , "packageCondition":"PERFECT"
                , "packageTampered":null
                , "tamperingDetails":"SAMPLE_TEXT"
                , "weightVerified":null
                , "actualWeight":"0"
                , "expectedWeight":"0"
                , "weatherCondition":"SUNNY"
                , "trafficCondition":"LIGHT"
                , "holidayOrEvent":null
                , "areaRestrictions":"SAMPLE_TEXT"
                , "externalFactors":"SAMPLE_TEXT"
                , "attemptDuration":"0"
                , "travelTimeToLocation":"0"
                , "waitingTime":"0"
                , "returnJourneyTime":"0"
                , "fuelCost":"0"
                , "attemptCost":"0"
                , "supervisorVerified":null
                , "supervisorComments":"SAMPLE_TEXT"
                , "customerSatisfactionRating":"0"
                , "agentPerformanceRating":"0"
                , "qualityScore":"0"
                , "followUpRequired":null
                , "followUpDate":"2020-01-01T00:00:00.000Z"
                , "followUpAssignedTo":"SAMPLE_TEXT"
                , "escalationLevel":"NONE"
                , "managerNotified":null
                , "appVersion":"SAMPLE_TEXT"
                , "deviceInfo":"SAMPLE_TEXT"
                , "internetConnectivity":null
                , "gpsAccuracy":"0"
                , "batteryLevel":"0"
                , "dataSync":null
                , "attemptStartTime":"2020-01-01T00:00:00.000Z"
                , "attemptEndTime":"2020-01-01T00:00:00.000Z"
                , "createdAt":"2020-01-01T00:00:00.000Z"
                , "updatedAt":"2020-01-01T00:00:00.000Z"
                , "ipAddress":"SAMPLE_TEXT"
                , "locationTracked":null
                , "complianceChecked":null
                , "agentNotes":null
                , "customerComments":null
                , "internalNotes":null
                , "attachments":"SAMPLE_TEXT"
                , "audioRecording":"SAMPLE_TEXT"
                , "videoRecording":"SAMPLE_TEXT"
                }""")).asJson
            .check(status.is(201))
            .check(headerRegex("Location", "(.*)").saveAs("new_deliveryAttempt_url"))).exitHereIfFailed
            .pause(10)
            .repeat(5) {
                exec(http("Get created deliveryAttempt")
                .get("${new_deliveryAttempt_url}")
                .headers(headers_http_authenticated))
                .pause(10)
            }
            .exec(http("Delete created deliveryAttempt")
            .delete("${new_deliveryAttempt_url}")
            .headers(headers_http_authenticated))
            .pause(10)
        }

    val users = scenario("Users").exec(scn)

    setUp(
        users.inject(rampUsers(Integer.getInteger("users", 100)) during (Integer.getInteger("ramp", 1) minutes))
    ).protocols(httpConf)
}
