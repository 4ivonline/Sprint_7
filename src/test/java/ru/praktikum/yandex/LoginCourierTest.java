package ru.praktikum.yandex;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;


public class LoginCourierTest extends BaseTest {

    private Courier courier;
    private BaseCourier baseCourier = new BaseCourier();


    @BeforeEach
    public void setUp() {

        //Создание курьера
        courier = new Courier(
                "courierXXXYOO",
                "1234",
                "Ахилес");

        baseCourier.createCourier(courier)
                .then().statusCode(201);
    }

    @AfterEach
    void tearDown() {

        //Удалить созданного курьера по id
        if (courier != null && courier.getLogin() != null && courier.getPassword() != null) {

            Integer id = baseCourier.getIdCourier(courier);

            if (id != null && id != 0) {
                baseCourier.deleteCourier(id);
            }
        }
    }

    @Test
    @DisplayName("Логин курьера - успешно")
    public void loginCourierSucces() {

       Login login = new Login(courier.getLogin(), courier.getPassword());

        baseCourier.loginCourier(login)
                .then().statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Логин курьера - несуществующий логин - ошибка: 404")
    public void loginCourierInvalidUsername() {

     Login login = new Login("notfoundcourie404", courier.getPassword());

        baseCourier.loginCourier(login)
                .then().statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Логин курьера - несуществующий пароль - ошибка: 404")
    public void loginCourierInvalidPassword() {

      Login login = new Login(courier.getLogin(), "xrycuvibno0pm!a");

        baseCourier.loginCourier(login)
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

        baseCourier.loginCourier(login)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }
}