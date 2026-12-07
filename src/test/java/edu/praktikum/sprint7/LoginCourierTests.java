package edu.praktikum.sprint7;

import edu.praktikum.sprint7.client.CourierClient;
import edu.praktikum.sprint7.models.Courier;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static edu.praktikum.sprint7.models.CourierCreds.creds;
import static edu.praktikum.sprint7.models.CourierCreds.credsFromCourier;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    public void loginCourierTest() {
        Response loginResponse = courierClient.loginCourier(credsFromCourier(courier));

        assertEquals(200, loginResponse.statusCode());
        assertTrue(loginResponse.jsonPath().getInt("id") > 0);
    }

    @Test
    public void loginWithWrongLoginTest() {
        Response loginResponse = courierClient.loginCourier(creds("wrong_" + courier.getLogin(), courier.getPassword()));

        assertEquals(404, loginResponse.statusCode());
        assertEquals("Учетная запись не найдена", loginResponse.jsonPath().getString("message"));
    }

    @Test
    public void loginWithWrongPasswordTest() {
        Response loginResponse = courierClient.loginCourier(creds(courier.getLogin(), "wrongPassword"));

        assertEquals(404, loginResponse.statusCode());
        assertEquals("Учетная запись не найдена", loginResponse.jsonPath().getString("message"));
    }

    @Test
    public void loginWithoutLoginTest() {
        Response loginResponse = courierClient.loginCourier(creds(null, courier.getPassword()));

        assertEquals(400, loginResponse.statusCode());
        assertEquals("Недостаточно данных для входа", loginResponse.jsonPath().getString("message"));
    }

    @Test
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
