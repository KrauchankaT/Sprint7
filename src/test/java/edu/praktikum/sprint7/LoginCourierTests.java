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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static edu.praktikum.sprint7.models.CourierCreds.creds;
import static edu.praktikum.sprint7.models.CourierCreds.credsFromCourier;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Sprint7. Самокат API")
@Feature("Курьеры")
@Story("Логин курьера")
public class LoginCourierTests {

    private final CourierClient courierClient = new CourierClient();
    private Courier courier;

    @BeforeEach
    public void createCourier() {
        courier = new Courier()
                .setLogin("Tanya_" + System.currentTimeMillis())
                .setPassword("Zxcvb")
                .setFirstName("Testovaй");

        assertEquals(201, courierClient.createCourier(courier).statusCode());
    }

    @Test
    @DisplayName("Логин курьера с корректными данными")
    @Description("POST /api/v1/courier/login с верными учётными данными возвращает 200 и непустой id курьера")
    @Severity(SeverityLevel.CRITICAL)
    public void loginCourierTest() {
        Response loginResponse = courierClient.loginCourier(credsFromCourier(courier));

        assertEquals(200, loginResponse.statusCode());
        assertTrue(loginResponse.jsonPath().getInt("id") > 0);
    }

    @Test
    @DisplayName("Логин с несуществующим логином")
    @Description("POST /api/v1/courier/login с неверным логином возвращает 404 и сообщение «Учетная запись не найдена»")
    @Severity(SeverityLevel.NORMAL)
    public void loginWithWrongLoginTest() {
        Response loginResponse = courierClient.loginCourier(creds("wrong_" + courier.getLogin(), courier.getPassword()));

        assertEquals(404, loginResponse.statusCode());
        assertEquals("Учетная запись не найдена", loginResponse.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    @Description("POST /api/v1/courier/login с неверным паролем возвращает 404 и сообщение «Учетная запись не найдена»")
    @Severity(SeverityLevel.NORMAL)
    public void loginWithWrongPasswordTest() {
        Response loginResponse = courierClient.loginCourier(creds(courier.getLogin(), "wrongPassword"));

        assertEquals(404, loginResponse.statusCode());
        assertEquals("Учетная запись не найдена", loginResponse.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Логин без логина")
    @Description("POST /api/v1/courier/login без логина возвращает 400 и сообщение «Недостаточно данных для входа»")
    @Severity(SeverityLevel.NORMAL)
    public void loginWithoutLoginTest() {
        Response loginResponse = courierClient.loginCourier(creds(null, courier.getPassword()));

        assertEquals(400, loginResponse.statusCode());
        assertEquals("Недостаточно данных для входа", loginResponse.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Логин без пароля")
    @Description("POST /api/v1/courier/login без пароля возвращает 400 и сообщение «Недостаточно данных для входа»")
    @Severity(SeverityLevel.NORMAL)
    public void loginWithoutPasswordTest() {
        Response loginResponse = courierClient.loginCourier(creds(courier.getLogin(), null));

        assertEquals(400, loginResponse.statusCode());
        assertEquals("Недостаточно данных для входа", loginResponse.jsonPath().getString("message"));
    }

    @AfterEach
    public void deleteCourier() {
        Integer id = courierClient.loginCourier(credsFromCourier(courier)).path("id");
        if (id != null) {
            courierClient.delete(id);
        }
    }
}
