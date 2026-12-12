package edu.praktikum.sprint7.client;

import edu.praktikum.sprint7.models.Courier;
import edu.praktikum.sprint7.models.CourierCreds;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class CourierClient {

    private static final String API_V1_COURIER = "/api/v1/courier";
    private static final String API_V1_COURIER_LOGIN = "/api/v1/courier/login";

    public CourierClient() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru/";
    }

    @Step("Создание курьера")
    public Response createCourier(Courier courier) {
        return given()
                .contentType(JSON)
                .and()
                .body(courier)
                .when()
                .post(API_V1_COURIER);

    }

    @Step("Логин курьера")
    public Response loginCourier(CourierCreds creds) {
        return given()
                .contentType(JSON)
                .and()
                .body(creds)
                .when()
                .post(API_V1_COURIER_LOGIN);
    }

    @Step("Удаление курьера по ID")
    public void delete(int id) {
        given()
                .delete(API_V1_COURIER + "/" + id);
    }
}

