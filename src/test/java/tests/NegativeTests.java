package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class NegativeTests {

    static int bookingId;

    String validBody = "{"
            + "\"firstname\":\"Tanishka\","
            + "\"lastname\":\"Choudhary\","
            + "\"totalprice\":500,"
            + "\"depositpaid\":true,"
            + "\"bookingdates\":{\"checkin\":\"2027-01-01\",\"checkout\":\"2027-01-05\"},"
            + "\"additionalneeds\":\"Breakfast\""
            + "}";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

        bookingId = given()
                .contentType(ContentType.JSON)
                .body(validBody)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .extract().path("bookingid");
    }

    @Test
    public void updateWithoutTokenReturns403() {
        given()
                .contentType(ContentType.JSON)
                .body(validBody)
                .when()
                .put("/booking/" + bookingId)
                .then()
                .statusCode(403);
    }

    @Test
    public void updateWithWrongTokenReturns403() {
        given()
                .contentType(ContentType.JSON)
                .cookie("token", "abc123")
                .body(validBody)
                .when()
                .put("/booking/" + bookingId)
                .then()
                .statusCode(403);
    }

    @Test
    public void patchWithoutTokenReturns403() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"firstname\":\"Hacker\"}")
                .when()
                .patch("/booking/" + bookingId)
                .then()
                .statusCode(403);
    }

    @Test
    public void deleteWithoutTokenReturns403() {
        given()
                .when()
                .delete("/booking/" + bookingId)
                .then()
                .statusCode(403);
    }

    @Test
    public void getInvalidIdReturns404() {
        given()
                .when()
                .get("/booking/999999999")
                .then()
                .statusCode(404);
    }

    @Test
    public void loginWithWrongPasswordGivesNoToken() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"admin\",\"password\":\"wrongpass\"}")
                .when()
                .post("/auth")
                .then()
                .body("token", nullValue())
                .body("reason", equalTo("Bad credentials"));
    }

    @Test
    public void loginWithEmptyBodyGivesNoToken() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .post("/auth")
                .then()
                .body("token", nullValue());
    }

    @Test
    public void createBookingWithMissingFieldsIsRejected() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"firstname\":\"Tanishka\"}")
                .when()
                .post("/booking")
                .then()
                .statusCode(anyOf(is(400), is(500)));
    }

    @Test
    public void createBookingWithEmptyBodyIsRejected() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .post("/booking")
                .then()
                .statusCode(anyOf(is(400), is(500)));
    }

    @Test
    public void wrongPatchOnPatchedFieldStillNeedsAuth() {
        given()
                .contentType(ContentType.JSON)
                .cookie("token", "")
                .body("{\"totalprice\":1}")
                .when()
                .patch("/booking/" + bookingId)
                .then()
                .statusCode(403);
    }
}