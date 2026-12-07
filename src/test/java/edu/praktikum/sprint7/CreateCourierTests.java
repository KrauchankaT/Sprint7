package edu.praktikum.sprint7;

import edu.praktikum.sprint7.client.CourierClient;
import edu.praktikum.sprint7.models.Courier;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static edu.praktikum.sprint7.models.CourierCreds.credsFromCourier;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CreateCourierTests {

    private final CourierClient courierClient = new CourierClient();
    private Courier courier;

    @Test
    public void createCourierTest() {
        courier = uniqueCourier();

        Response response = courierClient.createCourier(courier);

        assertEquals(201, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("ok"));
    }

    @Test
    public void createCourierWithoutFirstNameTest() {
        courier = uniqueCourier().setFirstName(null);

        Response response = courierClient.createCourier(courier);

        assertEquals(201, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("ok"));
    }

    @Test
    public void cantCreateTwoIdenticalCouriersTest() {
        courier = uniqueCourier();

        assertEquals(201, courierClient.createCourier(courier).statusCode());

        Response duplicateResponse = courierClient.createCourier(courier);

        assertEquals(409, duplicateResponse.statusCode());
        assertEquals("Этот логин уже используется", duplicateResponse.jsonPath().getString("message"));
    }

    @Test
    public void createCourierWithoutLoginTest() {
        courier = uniqueCourier().setLogin(null);

        Response response = courierClient.createCourier(courier);

        assertInsufficientDataError(response);
    }

    @Test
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
