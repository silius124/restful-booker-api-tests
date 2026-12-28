package io.github.silius124.booker.api;

import io.github.silius124.booker.model.Booking;
import io.github.silius124.booker.model.CreateBookingResponse;
import io.github.silius124.booker.config.Config;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingClient {
    private final List<Integer> createdIds = new ArrayList<>();
    private String token;

    public Response ping(){
        return given()
                .spec(Specs.request())
                .when()
                .get("/ping");
    }

    public CreateBookingResponse create(Booking booking){
        CreateBookingResponse created = given()
                .spec(Specs.request())
                .body(booking)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .extract().as(CreateBookingResponse.class);

        createdIds.add(created.bookingid());
        return created;
    }

    public Response getBookings(){
        return given()
                .spec(Specs.request())
                .when()
                .get("/booking");
    }

    public Response getRaw(int id){
        return given()
                .spec(Specs.request())
                .when()
                .get("/booking/{id}", id);
    }

    public Booking get(int id){
        return getRaw(id).then().statusCode(200).extract().as(Booking.class);
    }

    public Response deleteRaw(int id){
        return given()
                .spec(Specs.request())
                .cookie("token", token())
                .when()
                .delete("/booking/{id}", id);
    }

    public void deleteCreated(){
        createdIds.forEach(this::deleteRaw);
        createdIds.clear();
    }

    private String token(){
        if(token == null){
            token = given()
                    .spec(Specs.request())
                    .body(Map.of("username", Config.USERNAME, "password", Config.PASSWORD))
                    .when()
                    .post("/auth")
                    .then()
                    .statusCode(200)
                    .extract().path("token");
            if(token == null){
                throw new IllegalStateException("Токен не получен: проверь логин и пароль");
            }
        }
        return token;
    }
    public Response auth(String username, String password){
        return given()
                .spec(Specs.request())
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/auth");

    }

    public Response update(int id, Booking booking) {
        return given()
                .spec(Specs.request())
                .cookie("token", token())
                .body(booking)
                .when()
                .put("/booking/{id}", id);
    }

    public Response update(int id, Object body, String token){
        return given()
                .spec(Specs.request())
                .cookie("token", token)
                .body(body)
                .when()
                .put("/booking/{id}", id);
    }
    public Response patch(int id, Object body, String token){
        return given()
                .spec(Specs.request())
                .cookie("token", token)
                .body(body)
                .when()
                .patch("/booking/{id}", id);
    }

    public Response patch(int id, Map<String, Object> fields) {
        return given()
                .spec(Specs.request())
                .cookie("token", token())
                .body(fields)
                .when()
                .patch("/booking/{id}", id);
    }
}
