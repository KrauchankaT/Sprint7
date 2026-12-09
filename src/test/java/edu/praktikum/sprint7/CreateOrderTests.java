package edu.praktikum.sprint7;

import edu.praktikum.sprint7.client.OrderClient;
import edu.praktikum.sprint7.models.Order;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Sprint7. Самокат API")
@Feature("Заказы")
@Story("Создание заказа")
public class CreateOrderTests {

    private final OrderClient orderClient = new OrderClient();
    private Integer track;

    static Stream<Arguments> orderColorVariants() {
        return Stream.of(
                Arguments.of(List.of("BLACK")),
                Arguments.of(List.of("GREY")),
                Arguments.of(List.of("BLACK", "GREY")),
                Arguments.of((Object) null)
        );
    }

    @ParameterizedTest(name = "Создание заказа, цвета: {0}")
    @Description("Заказ создаётся с любым набором цветов: BLACK, GREY, BLACK+GREY и без указания цвета")
    @Severity(SeverityLevel.CRITICAL)
    @MethodSource("orderColorVariants")
    public void createOrderTest(List<String> color) {
        Order order = defaultOrder().setColor(color);

        Response response = orderClient.createOrder(order);

        assertEquals(201, response.statusCode());
        track = response.jsonPath().getInt("track");
        assertTrue(track > 0);
    }

    @AfterEach
    public void cancelOrder() {
        if (track != null) {
            orderClient.cancelOrder(track);
        }
    }

    private Order defaultOrder() {
        return new Order()
                .setFirstName("Tanya")
                .setLastName("Testova")
                .setAddress("Moscow, Tverskaya st., 1")
                .setMetroStation("1")
                .setPhone("+79990000000")
                .setRentTime(1)
                .setDeliveryDate(LocalDate.now().plusDays(1).toString())
                .setComment("Test order");
    }
}
