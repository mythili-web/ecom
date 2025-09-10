import _root_.io.gatling.core.scenario.Simulation
import ch.qos.logback.classic.{Level, LoggerContext}
import io.gatling.core.Predef._
import io.gatling.http.Predef._
import org.slf4j.LoggerFactory

import scala.concurrent.duration._

/**
 * Performance test for the Pincode entity.
 */
class PincodeGatlingTest extends Simulation {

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

    val scn = scenario("Test the Pincode entity")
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
            exec(http("Get all pincodes")
            .get("/api/pincodes")
            .headers(headers_http_authenticated)
            .check(status.is(200)))
            .pause(10 seconds, 20 seconds)
            .exec(http("Create new pincode")
            .post("/api/pincodes")
            .headers(headers_http_authenticated)
            .body(StringBody("""{
                "code":"SAMPLE_TEXT"
                , "area":"SAMPLE_TEXT"
                , "district":"SAMPLE_TEXT"
                , "isActive":null
                , "deliveryAvailable":null
                , "expressDeliveryAvailable":null
                , "sameDayDeliveryAvailable":null
                , "codAvailable":null
                , "standardDeliveryDays":"0"
                , "expressDeliveryDays":"0"
                , "sameDayDeliveryCutoff":"SAMPLE_TEXT"
                , "isUrban":null
                , "serviceLevel":"PREMIUM"
                , "lastMilePartner":"SAMPLE_TEXT"
                , "hubDistance":"0"
                , "standardDeliveryCharge":"0"
                , "expressDeliveryCharge":"0"
                , "sameDayDeliveryCharge":"0"
                , "freeDeliveryThreshold":"0"
                , "codCharge":"0"
                , "latitude":"0"
                , "longitude":"0"
                , "deliveryRestrictions":"SAMPLE_TEXT"
                , "specialInstructions":"SAMPLE_TEXT"
                , "blacklistedCategories":"SAMPLE_TEXT"
                , "holidayDelivery":null
                , "weekendDelivery":null
                , "deliveryTimeSlots":"SAMPLE_TEXT"
                , "highRiskArea":null
                , "securityDeposit":"0"
                , "verificationRequired":null
                , "averageDeliveryRating":"0"
                , "deliveryAttempts":"0"
                , "successfulDeliveries":"0"
                , "rtoRate":"0"
                , "customerComplaintRate":"0"
                , "createdDate":"2020-01-01T00:00:00.000Z"
                , "modifiedDate":"2020-01-01T00:00:00.000Z"
                }""")).asJson
            .check(status.is(201))
            .check(headerRegex("Location", "(.*)").saveAs("new_pincode_url"))).exitHereIfFailed
            .pause(10)
            .repeat(5) {
                exec(http("Get created pincode")
                .get("${new_pincode_url}")
                .headers(headers_http_authenticated))
                .pause(10)
            }
            .exec(http("Delete created pincode")
            .delete("${new_pincode_url}")
            .headers(headers_http_authenticated))
            .pause(10)
        }

    val users = scenario("Users").exec(scn)

    setUp(
        users.inject(rampUsers(Integer.getInteger("users", 100)) during (Integer.getInteger("ramp", 1) minutes))
    ).protocols(httpConf)
}
