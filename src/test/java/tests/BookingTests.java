package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class BookingTests {

    static String token;
    static int bookingId;

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test
    public void healthCheckReturns201() {
        given()
                .when()
                .get("/ping")
                .then()
                .statusCode(201);
    }

    @Test
    public void getAllBookingsReturns200() {
        given()
                .when()
                .get("/booking")
                .then()
                .statusCode(200);
    }

    @Test(priority = 1)
    public void createTokenReturnsToken() {
        token = given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"admin\",\"password\":\"password123\"}")
                .when()
                .post("/auth")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract().path("token");
    }

    @Test(priority = 2)
    public void createBookingReturnsId() {
        String body = "{"
                + "\"firstname\":\"Tanishka\","
                + "\"lastname\":\"Choudhary\","
                + "\"totalprice\":500,"
                + "\"depositpaid\":true,"
                + "\"bookingdates\":{\"checkin\":\"2027-01-01\",\"checkout\":\"2027-01-05\"},"
                + "\"additionalneeds\":\"Breakfast\""
                + "}";

        bookingId = given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .body("booking.firstname", equalTo("Tanishka"))
                .extract().path("bookingid");
    }

    @Test(priority = 3)
    public void getBookingByIdReturnsCorrectData() {
        given()
                .when()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .body("firstname", equalTo("Tanishka"))
                .body("lastname", equalTo("Choudhary"))
                .body("totalprice", equalTo(500));
    }

    @Test(priority = 4)
    public void updateBookingChangesAllFields() {
        String body = "{"
                + "\"firstname\":\"Tanishka\","
                + "\"lastname\":\"Choudhary\","
                + "\"totalprice\":800,"
                + "\"depositpaid\":false,"
                + "\"bookingdates\":{\"checkin\":\"2027-02-01\",\"checkout\":\"2027-02-07\"},"
                + "\"additionalneeds\":\"Dinner\""
                + "}";

        given()
                .contentType(ContentType.JSON)
                .cookie("token", token)
                .body(body)
                .when()
                .put("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .body("totalprice", equalTo(800))
                .body("additionalneeds", equalTo("Dinner"));
    }

    @Test(priority = 5)
    public void partialUpdateChangesOnlySentFields() {
        given()
                .contentType(ContentType.JSON)
                .cookie("token", token)
                .body("{\"firstname\":\"Tanu\",\"totalprice\":999}")
                .when()
                .patch("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .body("firstname", equalTo("Tanu"))
                .body("totalprice", equalTo(999))
                .body("lastname", equalTo("Choudhary"));
    }

    @Test(priority = 6)
    public void deleteBookingReturns201() {
        given()
                .cookie("token", token)
                .when()
                .delete("/booking/" + bookingId)
                .then()
                .statusCode(201);
    }

    @Test(priority = 7)
    public void deletedBookingReturns404() {
        given()
                .when()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(404);
    }
}