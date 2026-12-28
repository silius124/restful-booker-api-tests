package io.github.silius124.booker;

import io.github.silius124.booker.api.BookingClient;
import io.github.silius124.booker.api.Specs;
import io.github.silius124.booker.config.Config;
import io.github.silius124.booker.data.TestData;
import io.github.silius124.booker.model.Booking;
import io.github.silius124.booker.model.CreateBookingResponse;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

public class BookingApiTest {
    private final BookingClient client = new BookingClient();

    static Stream<Arguments> invalidCredentials() {
        return Stream.of(
                Arguments.of(Config.USERNAME, "wrongPassword"),
                Arguments.of("wrongUsername", Config.PASSWORD)
        );
    }


    @BeforeAll
    static void setUp() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    static Stream<Arguments> invalidFieldValue() {
        return Stream.of(
                Arguments.of("firstname", 12),
                Arguments.of("totalprice", "wrong"),
                Arguments.of("depositpaid", 0),
                Arguments.of("bookingdates", Map.of("checkin", "2027-02-02", "checkout", "2027-01-01"))
        );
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

    @Test
    void updatedBookingReplacesAllFields() {
        int id = client.create(TestData.sampleBooking()).bookingid();
        Booking update = TestData.updateBooking();

        Booking responseBody = client.update(id, update)
                .then().statusCode(200)
                .extract().as(Booking.class);

        assertThat(responseBody).isEqualTo(update);
        assertThat(client.get(id)).isEqualTo(update);
    }

    @Test
    void patchChangesOnlyProvidedField() {
        Booking original = TestData.sampleBooking();
        int id = client.create(original).bookingid();

        client.patch(id, Map.of("firstname", "Patched")).then().statusCode(200);

        Booking fetched = client.get(id);
        assertThat(fetched.firstname()).isEqualTo("Patched");
        assertThat(fetched)
                .usingRecursiveComparison()
                .ignoringFields("firstname")
                .isEqualTo(original);
    }

    @Test
    void repeatedPutGivesSameResult() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        Booking update = TestData.updateBooking();

        client.update(id, update).then().statusCode(200);
        Booking afterFirst = client.get(id);

        client.update(id, update).then().statusCode(200);
        Booking afterSecond = client.get(id);

        assertThat(afterSecond).isEqualTo(afterFirst).isEqualTo(update);
    }

    @Test
    void updateBookingWithoutTokenReturnsForbidden() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        Booking update = TestData.updateBooking();

        client.update(id, update, null).then().statusCode(403);
    }

    @Test
    void updateWithWrongTokenReturnsForbidden() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        Booking update = TestData.updateBooking();


        client.update(id, update, "1234few").then().statusCode(403);

    }

    @Test
    void patchWithWrongTokenReturnsForbidden() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        client.patch(id, Map.of("firstname", "Patch"), "123412dv").then().statusCode(403);
    }

    @Test
    void patchBookingWithoutTokenReturnsForbidden() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        client.patch(id, Map.of("firstname", "Patch"), null).then().statusCode(403);

    }

    @Disabled("[BUG #12]PUT с несуществующим id возвращает 405 Method Not Allowed, хотя должен 404.")
    @ParameterizedTest(name = "id = {0}")
    @ValueSource(ints = {-1, 0, 999999999})
    void updateWithNonExistingIdReturnsNotFound(int id) {
        Booking update = TestData.updateBooking();

        client.update(id, update).then().statusCode(404);
    }

    @Disabled("[BUG #12]PATCH с несуществующим id возвращает 405 Method Not Allowed, хотя должен 404.")
    @ParameterizedTest(name = "id = {0}")
    @ValueSource(ints = {-1, 0, 999999999})
    void patchWithNonExistingIdReturnsNotFound(int id) {

        client.patch(id, Map.of("firstname", "PATCH")).then().statusCode(404);
    }

    @Test
    void updateWithNotFullBodyReturnsClientError() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        client.update(id, Map.of("firstname", "PUT"), client.auth(Config.USERNAME, Config.PASSWORD).then().extract().path("token"))
                .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }

    @Test
    void bookingResponseMatchesSchema() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        client.getRaw(id)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
    }

    @Test
    void schemaRejectsStringTotalprice() {
        String wrong = """
                {"firstname": "A", "lastname": "B", "totalprice":"wrong", "depositpaid": true,"bookingdates":{"checkin": "2027-01-01", "checkout":"2027-02-02"}}
                """;

        assertThat(matchesJsonSchemaInClasspath("schemas/booking-schema.json").matches(wrong)).isFalse();
    }

    @Disabled("[BUG #11] PATCH /booking/:id с невалидными данными возвращает 200 и, никак не реагируя, изменяет данные")
    @ParameterizedTest(name = "field={0}; value={1}")
    @MethodSource("invalidFieldValue")
    void notValidDataInPatchReturnsClientError(String field, Object value) {
        int id = client.create(TestData.sampleBooking()).bookingid();

        client.patch(id, Map.of(field, value)).then().statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }

    @Test
    @Disabled("[BUG #11] PUT /booking/:id с невалидными данными возвращает 200 и, никак не реагируя, изменяет данные")
    void notValidDataInUpdateReturnsClientError() {
        int id = client.create(TestData.sampleBooking()).bookingid();

        Map<String, Object> update = Map.of("firstname", 12, "lastname", "lastname", "totalprice", 12, "depositpaid", true, "bookingdates", Map.of("checkin", "2027-01-01", "checkout", "2027-01-02"), "additionalneeds", "Dinner");

        client.update(id, update, client.auth(Config.USERNAME, Config.PASSWORD).then().statusCode(200).extract().path("token")).then().statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }

}
