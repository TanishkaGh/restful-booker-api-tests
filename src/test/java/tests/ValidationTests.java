package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ValidationTests {

    static int bookingId;

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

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
                .extract().path("bookingid");
    }

    @Test
    public void pingRespondsUnder2Seconds() {
        given().when().get("/ping")
                .then().time(lessThan(2000L));
    }

    @Test
    public void getAllBookingsRespondsUnder2Seconds() {
        given().when().get("/booking")
                .then().time(lessThan(2000L));
    }

    @Test
    public void getBookingByIdRespondsUnder2Seconds() {
        given().when().get("/booking/" + bookingId)
                .then().time(lessThan(2000L));
    }

    @Test
    public void getAllBookingsReturnsJson() {
        given().when().get("/booking")
                .then().contentType(ContentType.JSON);
    }

    @Test
    public void getAllBookingsIsNotEmpty() {
        given().when().get("/booking")
                .then().body("size()", greaterThan(0));
    }

    @Test
    public void everyBookingInListHasAnId() {
        given().when().get("/booking")
                .then().body("bookingid", everyItem(notNullValue()));
    }

    @Test
    public void bookingHasAllFields() {
        given().when().get("/booking/" + bookingId)
                .then()
                .body("$", hasKey("firstname"))
                .body("$", hasKey("lastname"))
                .body("$", hasKey("totalprice"))
                .body("$", hasKey("depositpaid"))
                .body("$", hasKey("bookingdates"));
    }

    @Test
    public void totalPriceIsANumber() {
        given().when().get("/booking/" + bookingId)
                .then().body("totalprice", instanceOf(Integer.class));
    }

    @Test
    public void depositPaidIsTrueOrFalse() {
        given().when().get("/booking/" + bookingId)
                .then().body("depositpaid", instanceOf(Boolean.class));
    }

    @Test
    public void bookingDatesAreSavedCorrectly() {
        given().when().get("/booking/" + bookingId)
                .then()
                .body("bookingdates.checkin", equalTo("2027-01-01"))
                .body("bookingdates.checkout", equalTo("2027-01-05"));
    }

    @Test
    public void searchByNameReturnsList() {
        given()
                .queryParam("firstname", "Tanishka")
                .queryParam("lastname", "Choudhary")
                .when()
                .get("/booking")
                .then()
                .statusCode(200)
                .body("bookingid", hasItem(bookingId));
    }

    @Test
    public void searchByUnknownNameReturnsEmptyList() {
        given()
                .queryParam("firstname", "NoSuchPersonXYZ123")
                .when()
                .get("/booking")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }
}
