package io.github.silius124.booker;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

public class BookingApiTest {
    private static final String JSON = "application/json";

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    void pingReturnsCreated() {
        given()
                .when()
                .get("/ping")
                .then()
                .statusCode(201);
    }

    @Test
    void bookingListIsNotEmpty() {
        given()
                .accept(JSON)
                .when()
                .get("/booking")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThan(0))
                .body("bookingid", everyItem(notNullValue()));
    }

    @Test
    void createdBookingIsSavedAndCanBeFetched() {
        Booking booking = new Booking("Test", "User", 111, true,
                new BookingDates("2027-01-01", "2027-01-05"), "Breakfast");

        CreateBookingResponse created = given()
                .contentType(ContentType.JSON)
                .accept(JSON)
                .body(booking)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .extract().as(CreateBookingResponse.class);

        assertThat(created.bookingid()).isPositive();
        assertThat(created.booking()).isEqualTo(booking);


        Booking fetch = given()
                .accept(JSON)
                .when()
                .get("/booking/{id}", created.bookingid())
                .then()
                .statusCode(200)
                .extract().as(Booking.class);

        assertThat(fetch).isEqualTo(booking);
    }

    @Test
    @Disabled("BUG: POST /booking без firstname возвращает 500, ожидается 4xx")
    void createdBookingWithoutFirstnameReturnsClientError() {
        String booking = """
                 {
                              "lastname": "User",
                              "totalprice": 111,
                              "depositpaid": true,
                              "bookingdates": {"checkin": "2027-01-01", "checkout": "2027-01-05"},
                              "additionalneeds": "Breakfast"
                            }
                """;

         given()
                .contentType(ContentType.JSON)
                .accept(JSON)
                .body(booking)
                .when()
                .post("/booking")
                .then().log().all()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));

    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 999999999})
    void bookingWithNegativeAndNotExistingIdReturnsNotFound(int id) {
        given()
                .accept(JSON)
                .when()
                .get("/booking/{id}", id)
                .then()
                .statusCode(404);
    }
}
