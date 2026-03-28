import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;


public class LoginCourierTest {

    private Courier courier;


    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru/";

        //Создание курьера
        courier = new Courier(
                "courierXXXYYY",
                "1234",
                "Ахилес");

        createCourier(courier)
                .then().statusCode(201);
    }

    @AfterEach
    void tearDown() {

        //Удалить созданного курьера по id
        if (courier != null && courier.getLogin() != null && courier.getPassword() != null) {

            Integer id = getIDCourier(courier);

            if (id != null && id != 0) {
                deleteCourier(id);
            }
        }
    }

    @Test
    @DisplayName("Логин курьера - успешно")
    public void loginCourierSucces() {

       Login login = new Login(courier.getLogin(), courier.getPassword());

        loginCourier(login)
                .then().statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Логин курьера - несуществующий логин - ошибка: 404")
    public void loginCourierInvalidUsername() {

     Login login = new Login("notfoundcourie404", courier.getPassword());

        loginCourier(login)
                .then().statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Логин курьера - несуществующий пароль - ошибка: 404")
    public void loginCourierInvalidPassword() {

      Login login = new Login(courier.getLogin(), "xrycuvibno0pm!a");

        loginCourier(login)
                .then().statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @ParameterizedTest
    @DisplayName("Логин курьера - отсутствие обязательных полей - ошибка: 400")
    @CsvSource ({
            "true, false",
            "false, true",
            "false, false"
    })

    void loginCourierEmptyRequiredField (boolean valueLogin, boolean valuePassword) {

        String useLogin;
        String usePassword;

        if(valueLogin) {
            useLogin = courier.getLogin();
        }
        else {
            useLogin = null;
        }

        if(valuePassword) {
            usePassword = courier.getPassword();
        }
        else {
            usePassword = null;
        }

        Login login = new Login(useLogin, usePassword);

        loginCourier(login)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Step("Логин курьера в систему")
    private Response loginCourier(Login login) {
        return given()
                .header("Content-type", "application/json")
                .body(login)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Получение ID курьера")
    public Integer getIDCourier(Courier courier) {
        Login login = new Login(courier.getLogin(), courier.getPassword());

        return given()
                .header("Content-type", "application/json")
                .body(login)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .extract()
                .path("id");
    }

    @Step("Cоздание курьера")
    private Response createCourier(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Удаление курьера по ID")
    public void deleteCourier(Integer id) {
        given()
                .header("Content-type", "application/json")
                .when()
                .delete("/api/v1/courier/" + id)
                .then()
                .statusCode(200);
    }
}