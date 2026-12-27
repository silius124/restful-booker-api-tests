package io.github.silius124.booker;

import io.github.silius124.booker.api.BookingClient;
import io.github.silius124.booker.api.Specs;
import io.github.silius124.booker.config.Config;
import io.github.silius124.booker.data.TestData;
import io.github.silius124.booker.model.Booking;
import io.github.silius124.booker.model.BookingDates;
import io.github.silius124.booker.model.CreateBookingResponse;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

public class BookingApiTest {
    private final BookingClient client = new BookingClient();

    static Stream<Arguments> invalidCredentials(){
        return Stream.of(
                Arguments.of(Config.USERNAME, "wrongPassword"),
                Arguments.of("wrongUsername", Config.PASSWORD)
        );
    }


    @BeforeAll
    static void setUp() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @AfterEach
    void cleanUp() {
        client.deleteCreated();
    }

    @Test
    void pingReturnsCreated() {
        client.ping().then().statusCode(201);
    }

    @Test
    void bookingListIsNotEmpty() {
        client.getBookings()
                .then()
                .statusCode(200)
                .spec(Specs.jsonResponse())
                .body("size()", greaterThan(0))
                .body("bookingid", everyItem(notNullValue()));
    }

    @Test
    void createdBookingIsSavedAndCanBeFetched() {
        Booking booking = TestData.sampleBooking();

        CreateBookingResponse created = client.create(booking);

        assertThat(created.bookingid()).isPositive();
        assertThat(created.booking()).isEqualTo(booking);
        assertThat(client.get(created.bookingid())).isEqualTo(booking);
    }

    @Test
    @Disabled("BUG #6: POST /booking без firstname возвращает 500, ожидается 4xx")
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
                .spec(Specs.request())
                .body(booking)
                .when()
                .post("/booking")
                .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));

    }

    @ParameterizedTest(name = "id {0} - 404")
    @ValueSource(ints = {-1, 0, 999999999})
    void bookingWithNegativeAndNotExistingIdReturnsNotFound(int id) {
        client.getRaw(id)
                .then()
                .statusCode(404);
    }

    @Test
    void deleteBookingIsNotFoundAnymore() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        client.deleteRaw(id).then().statusCode(201);
        client.getRaw(id).then().statusCode(404);
    }

    @Test
    void getAuthReturnToken() {
        client.auth(Config.USERNAME, Config.PASSWORD)
                .then()
                .statusCode(200)
                .body("token", notNullValue());
    }

    @ParameterizedTest(name = "{0} / {1} -> токена нет")
    @MethodSource("invalidCredentials")
    void getTokenAuthWithWrongPasswordOrUsernameNotReturnToken(String username, String password) {
        client.auth(username, password)
                .then()
                .statusCode(200)
                .body("token", nullValue())
                .body("reason", equalTo("Bad credentials"));
    }


}
