package tests;

import clients.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import models.Courier;
import models.CourierCredentials;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.BaseTest;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierCreateTest extends BaseTest {
    private CourierClient courierClient;
    private Courier courier;
    private Integer courierId;

    @Before
    public void setUp() {
        courierClient = new CourierClient();
    }

    @After
    public void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Создание курьера с валидными данными")
    @Description("Проверка, что курьера можно создать с валидными данными")
    public void createCourierWithValidDataReturnsOkTrue() {
        courier = new Courier("testLogin" + System.currentTimeMillis(), "password123", "TestName");

        Response response = courierClient.createCourier(courier);

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Получаем ID для очистки
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), courier.getPassword());
        Response loginResponse = courierClient.loginCourier(credentials);
        courierId = loginResponse.then().extract().path("id");
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Проверка, что создание двух курьеров с одинаковым логином возвращает ошибку")
    public void createDuplicateCourierReturnsError() {
        courier = new Courier("duplicateLogin" + System.currentTimeMillis(), "password123", "TestName");

        // Создаем первого курьера
        courierClient.createCourier(courier);

        // Пытаемся создать второго с тем же логином
        Response response = courierClient.createCourier(courier);

        response.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        // Получаем ID для очистки
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), courier.getPassword());
        Response loginResponse = courierClient.loginCourier(credentials);
        courierId = loginResponse.then().extract().path("id");
    }

    @Test
    @DisplayName("Создание курьера без логина возвращает ошибку")
    @Description("Проверка, что нельзя создать курьера без обязательного поля логин")
    public void createCourierWithoutLoginReturnsError() {
        courier = new Courier(null, "password123", "TestName");

        Response response = courierClient.createCourier(courier);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без пароля возвращает ошибку")
    @Description("Проверка, что нельзя создать курьера без обязательного поля пароль")
    public void createCourierWithoutPasswordReturnsError() {
        courier = new Courier("testLogin" + System.currentTimeMillis(), null, "TestName");

        Response response = courierClient.createCourier(courier);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Успешное создание курьера возвращает ok: true")
    @Description("Проверка, что успешный запрос создания курьера возвращает ok: true")
    public void successfulCourierCreationReturnsOkTrue() {
        courier = new Courier("okTrueTest" + System.currentTimeMillis(), "password123", "TestName");

        Response response = courierClient.createCourier(courier);

        response.then()
                .statusCode(201)
                .body("ok", notNullValue())
                .body("ok", equalTo(true));

        // Получаем ID для очистки
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), courier.getPassword());
        Response loginResponse = courierClient.loginCourier(credentials);
        courierId = loginResponse.then().extract().path("id");
    }

    @Test
    @DisplayName("Создание курьера с существующим логином возвращает ошибку")
    @Description("Проверка, что если создать пользователя с логином, который уже есть, возвращается ошибка")
    public void createCourierWithExistingLoginReturnsError() {
        String existingLogin = "existingLogin" + System.currentTimeMillis();
        courier = new Courier(existingLogin, "password123", "FirstCourier");

        // Создаем первого курьера
        courierClient.createCourier(courier);

        // Пытаемся создать второго с таким же логином, но другими данными
        Courier duplicateCourier = new Courier(existingLogin, "differentPassword", "SecondCourier");
        Response response = courierClient.createCourier(duplicateCourier);

        response.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        // Получаем ID для очистки
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), courier.getPassword());
        Response loginResponse = courierClient.loginCourier(credentials);
        courierId = loginResponse.then().extract().path("id");
    }
}
