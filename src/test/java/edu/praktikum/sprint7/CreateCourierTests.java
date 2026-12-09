package edu.praktikum.sprint7;

import edu.praktikum.sprint7.client.CourierClient;
import edu.praktikum.sprint7.models.Courier;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static edu.praktikum.sprint7.models.CourierCreds.credsFromCourier;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Sprint7. Самокат API")
@Feature("Курьеры")
@Story("Создание курьера")
public class CreateCourierTests {

    private final CourierClient courierClient = new CourierClient();
    private Courier courier;

    @Test
    @DisplayName("Создание курьера с корректными данными")
    @Description("POST /api/v1/courier с уникальным логином, паролем и именем возвращает 201 и ok=true")
    @Severity(SeverityLevel.CRITICAL)
    public void createCourierTest() {
        courier = uniqueCourier();

        Response response = courierClient.createCourier(courier);

        assertEquals(201, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("ok"));
    }

    @Test
    @DisplayName("Создание курьера без имени")
    @Description("Курьер создаётся, если не передан firstName: POST /api/v1/courier возвращает 201 и ok=true")
    @Severity(SeverityLevel.NORMAL)
    public void createCourierWithoutFirstNameTest() {
        courier = uniqueCourier().setFirstName(null);

        Response response = courierClient.createCourier(courier);

        assertEquals(201, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("ok"));
    }

    @Test
    @DisplayName("Нельзя создать двух курьеров с одинаковым логином")
    @Description("Повторный POST /api/v1/courier с тем же логином возвращает 409 и сообщение «Этот логин уже используется»")
    @Severity(SeverityLevel.NORMAL)
    public void cantCreateTwoIdenticalCouriersTest() {
        courier = uniqueCourier();

        assertEquals(201, courierClient.createCourier(courier).statusCode());

        Response duplicateResponse = courierClient.createCourier(courier);

        assertEquals(409, duplicateResponse.statusCode());
        assertEquals("Этот логин уже используется", duplicateResponse.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Создание курьера без логина")
    @Description("POST /api/v1/courier без логина возвращает 400 и сообщение «Недостаточно данных для создания учетной записи»")
    @Severity(SeverityLevel.NORMAL)
    public void createCourierWithoutLoginTest() {
        courier = uniqueCourier().setLogin(null);

        Response response = courierClient.createCourier(courier);

        assertInsufficientDataError(response);
    }

    @Test
    @DisplayName("Создание курьера без пароля")
    @Description("POST /api/v1/courier без пароля возвращает 400 и сообщение «Недостаточно данных для создания учетной записи»")
    @Severity(SeverityLevel.NORMAL)
    public void createCourierWithoutPasswordTest() {
        courier = uniqueCourier().setPassword(null);

        Response response = courierClient.createCourier(courier);

        assertInsufficientDataError(response);
    }

    private void assertInsufficientDataError(Response response) {
        assertEquals(400, response.statusCode());
        assertEquals("Недостаточно данных для создания учетной записи", response.jsonPath().getString("message"));
    }

    private Courier uniqueCourier() {
        return new Courier()
                .setLogin("Tanya_" + System.currentTimeMillis())
                .setPassword("Zxcvb")
                .setFirstName("Testovaй");
    }

    @AfterEach
    public void deleteCourier() {
        Integer id = courierClient.loginCourier(credsFromCourier(courier)).path("id");
        if (id != null) {
            courierClient.delete(id);
        }
    }
}
