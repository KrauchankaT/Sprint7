package edu.praktikum.sprint7.client;

import edu.praktikum.sprint7.models.Order;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class OrderClient {

    private static final String API_V1_ORDERS = "/api/v1/orders";
    private static final String API_V1_ORDERS_ACCEPT = "/api/v1/orders/accept/";
    private static final String API_V1_ORDERS_TRACK = "/api/v1/orders/track";
    private static final String API_V1_ORDERS_CANCEL = "/api/v1/orders/cancel";

    public OrderClient() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru/";
    }

    @Step("Создание заказа")
    public Response createOrder(Order order) {
        return given()
                .contentType(JSON)
                .and()
                .body(order)
                .when()
                .post(API_V1_ORDERS);
    }

    @Step("Получение списка заказов")
    public Response getOrders() {
        return given()
                .contentType(JSON)
                .when()
                .get(API_V1_ORDERS);
    }

    @Step("Получение списка заказов с параметрами limit={limit}, page={page}")
    public Response getOrders(@Param("limit") int limit, @Param("page") int page) {
        return given()
                .contentType(JSON)
                .queryParam("limit", limit)
                .queryParam("page", page)
                .when()
                .get(API_V1_ORDERS);
    }

    @Step("Получение заказов курьера с ID={courierId}")
    public Response getOrdersByCourier(@Param("courierId") int courierId) {
        return given()
                .contentType(JSON)
                .queryParam("courierId", courierId)
                .when()
                .get(API_V1_ORDERS);
    }

    @Step("Получение заказов курьера с ID={courierId} на станциях {nearestStation}")
    public Response getOrdersByCourierAndStations(@Param("courierId") int courierId,
                                                  @Param("nearestStation") String nearestStation) {
        return given()
                .contentType(JSON)
                .queryParam("courierId", courierId)
                .queryParam("nearestStation", nearestStation)
                .when()
                .get(API_V1_ORDERS);
    }

    @Step("Получение заказа по треку {track}")
    public Response getOrderByTrack(@Param("track") int track) {
        return given()
                .contentType(JSON)
                .queryParam("t", track)
                .when()
                .get(API_V1_ORDERS_TRACK);
    }

    @Step("Принятие заказа с ID={orderId} курьером с ID={courierId}")
    public Response acceptOrder(@Param("orderId") int orderId, @Param("courierId") int courierId) {
        return given()
                .contentType(JSON)
                .queryParam("courierId", courierId)
                .when()
                .put(API_V1_ORDERS_ACCEPT + orderId);
    }

    @Step("Отмена заказа по треку {track}")
    public Response cancelOrder(@Param("track") int track) {
        return given()
                .contentType(JSON)
                .body(Map.of("track", track))
                .when()
                .put(API_V1_ORDERS_CANCEL);
    }
}
