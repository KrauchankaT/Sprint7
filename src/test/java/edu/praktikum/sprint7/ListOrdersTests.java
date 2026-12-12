package edu.praktikum.sprint7;

import edu.praktikum.sprint7.client.CourierClient;
import edu.praktikum.sprint7.client.OrderClient;
import edu.praktikum.sprint7.models.Courier;
import edu.praktikum.sprint7.models.Order;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static edu.praktikum.sprint7.models.CourierCreds.credsFromCourier;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Sprint7. Самокат API")
@Feature("Заказы")
@Story("Получение списка заказов")
public class ListOrdersTests {

    private final OrderClient orderClient = new OrderClient();
    private final CourierClient courierClient = new CourierClient();
    private final List<Integer> createdTracks = new ArrayList<>();

    private Courier courier;
    private int courierId;

    @BeforeEach
    public void createOrder() {
        createOrderAtStation("1");
    }

    @Test
    @DisplayName("Получение списка заказов")
    @Description("GET /api/v1/orders возвращает 200 и непустой список заказов")
    @Severity(SeverityLevel.CRITICAL)
    public void listOrdersTest() {
        Response response = orderClient.getOrders();

        assertEquals(200, response.statusCode());
        assertFalse(response.jsonPath().getList("orders").isEmpty());
    }

    @Test
    @DisplayName("Получение списка заказов с limit и page")
    @Description("GET /api/v1/orders?limit=10&page=0 возвращает 200 и не более 10 заказов")
    @Severity(SeverityLevel.NORMAL)
    public void listOrdersWithLimitAndPageTest() {
        Response response = orderClient.getOrders(10, 0);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getList("orders").size() <= 10);
    }

    @Test
    @DisplayName("Получение заказов курьера")
    @Description("GET /api/v1/orders?courierId={id} возвращает 200 и содержит принятый курьером заказ")
    @Severity(SeverityLevel.CRITICAL)
    public void listOrdersByCourierTest() {
        int orderId = acceptOrderForNewCourier("1");

        Response response = orderClient.getOrdersByCourier(courierId);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getList("orders.id").contains(orderId));
    }

    @Test
    @DisplayName("Получение заказов несуществующего курьера")
    @Description("GET /api/v1/orders с несуществующим courierId возвращает 404 и сообщение о ненайденном курьере")
    @Severity(SeverityLevel.NORMAL)
    public void listOrdersByNotExistingCourierTest() {
        int notExistingCourierId = Integer.MAX_VALUE;

        Response response = orderClient.getOrdersByCourier(notExistingCourierId);

        assertEquals(404, response.statusCode());
        assertEquals("Курьер с идентификатором " + notExistingCourierId + " не найден",
                response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Получение заказов курьера по станции метро")
    @Description("Заказ, принятый курьером, возвращается для станции «1» и не возвращается для станции «2»")
    @Severity(SeverityLevel.NORMAL)
    public void listOrdersByCourierAndNearestStationTest() {
        int orderId = acceptOrderForNewCourier("1");

        Response orderAtStationOne = orderClient.getOrdersByCourierAndStations(courierId, "[\"1\"]");
        assertEquals(200, orderAtStationOne.statusCode());
        assertTrue(orderAtStationOne.jsonPath().getList("orders.id").contains(orderId));

        Response orderAtStationTwo = orderClient.getOrdersByCourierAndStations(courierId, "[\"2\"]");
        assertEquals(200, orderAtStationTwo.statusCode());
        assertFalse(orderAtStationTwo.jsonPath().getList("orders.id").contains(orderId));
    }

    private int createOrderAtStation(String metroStation) {
        Response response = orderClient.createOrder(defaultOrder(metroStation));

        assertEquals(201, response.statusCode());
        int track = response.jsonPath().getInt("track");
        createdTracks.add(track);
        return track;
    }

    private int acceptOrderForNewCourier(String metroStation) {
        courier = new Courier()
                .setLogin("Tanya_" + System.currentTimeMillis())
                .setPassword("Zxcvb")
                .setFirstName("Testovaй");
        courierClient.createCourier(courier);
        courierId = courierClient.loginCourier(credsFromCourier(courier)).path("id");

        int track = createOrderAtStation(metroStation);
        int orderId = orderClient.getOrderByTrack(track).jsonPath().getInt("order.id");

        assertEquals(200, orderClient.acceptOrder(orderId, courierId).statusCode());
        return orderId;
    }

    private Order defaultOrder(String metroStation) {
        return new Order()
                .setFirstName("Tanya")
                .setLastName("Testova")
                .setAddress("Moscow, Tverskaya st., 1")
                .setMetroStation(metroStation)
                .setPhone("+79990000000")
                .setRentTime(1)
                .setDeliveryDate(LocalDate.now().plusDays(1).toString())
                .setComment("Test order for list");
    }

    @AfterEach
    public void deleteTestData() {
        createdTracks.forEach(orderClient::cancelOrder);
        if (courier != null) {
            courierClient.delete(courierId);
        }
    }
}
