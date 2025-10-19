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

import static org.hamcrest.Matchers.*;

public class CourierLoginTest extends BaseTest {
    private CourierClient courierClient;
    private Courier courier;
    private Integer courierId;

    @Before
    public void setUp() {
        courierClient = new CourierClient();
        // Создаем курьера перед каждым тестом
        courier = new Courier("loginTest" + System.currentTimeMillis(), "password123", "TestName");
        courierClient.createCourier(courier);
    }

    @After
    public void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Курьер может авторизоваться с валидными данными")
    @Description("Проверка, что курьер может успешно авторизоваться с правильными логином и паролем")
    public void courierCanLoginWithValidCredentials() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), courier.getPassword());

        Response response = courierClient.loginCourier(credentials);

        response.then()
                .statusCode(200)
                .body("id", notNullValue());

        courierId = response.then().extract().path("id");
    }

    @Test
    @DisplayName("Для авторизации нужны все обязательные поля")
    @Description("Проверка, что нельзя авторизоваться без логина")
    public void loginWithoutLoginReturnsError() {
        CourierCredentials credentials = new CourierCredentials(null, courier.getPassword());

        Response response = courierClient.loginCourier(credentials);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Для авторизации нужны все обязательные поля - без пароля")
    @Description("Проверка, что нельзя авторизоваться без пароля")
    public void loginWithoutPasswordReturnsError() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), null);

        Response response = courierClient.loginCourier(credentials);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка при неправильном логине")
    @Description("Проверка, что система вернет ошибку при неправильном логине")
    public void loginWithIncorrectLoginReturnsError() {
        CourierCredentials credentials = new CourierCredentials("wrongLogin123", courier.getPassword());

        Response response = courierClient.loginCourier(credentials);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при неправильном пароле")
    @Description("Проверка, что система вернет ошибку при неправильном пароле")
    public void loginWithIncorrectPasswordReturnsError() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), "wrongPassword");

        Response response = courierClient.loginCourier(credentials);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация под несуществующим пользователем возвращает ошибку")
    @Description("Проверка, что если авторизоваться под несуществующим пользователем, запрос возвращает ошибку")
    public void loginWithNonExistentUserReturnsError() {
        CourierCredentials credentials = new CourierCredentials("nonExistentUser" + System.currentTimeMillis(), "password123");

        Response response = courierClient.loginCourier(credentials);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Успешный запрос возвращает id")
    @Description("Проверка, что успешный запрос авторизации возвращает id курьера")
    public void successfulLoginReturnsId() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), courier.getPassword());

        Response response = courierClient.loginCourier(credentials);

        response.then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("id", isA(Integer.class));

        courierId = response.then().extract().path("id");
    }
}
