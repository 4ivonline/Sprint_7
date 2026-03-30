package ru.praktikum.yandex;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CreateCourierTest extends BaseTest {

    private Courier courier;
    private BaseCourier baseCourier = new BaseCourier();

        @AfterEach
        void tearDown () {

                //Удалить созданного курьера по id
                if (courier != null && courier.getLogin() != null && courier.getPassword() != null)
                {
                        Integer id = baseCourier.getIdCourier(courier);

                        if (id != null && id != 0) {
                            baseCourier.deleteCourier(id);
                        }
                }
        }

    @Test
    @DisplayName("Создание нового курьера - успешно")
    public void createCourierSucces() {
        courier = new Courier(
                "courier505",
                "1234",
                "Ахилес");

        baseCourier.createCourier(courier)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Создание нового курьера - только обязательные поля - успешно")
    public void createCourierRequiredFieldSucces() {
        courier = new Courier(
                "courier505",
                "1234",
                null);

        baseCourier.createCourier(courier)
                .then().statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Создание курьера - курьер с такими данными уже существует - ошибка: 409")
    public void createDupclicateCourierFail() {
        courier = new Courier(
                "courier505",
                "1234",
                "Ахилес");

        baseCourier.createCourier(courier)
                .then().statusCode(201);

        Courier duplicateCourier = new Courier("courier505", "1234", "Ахилес");
        baseCourier.createCourier(duplicateCourier)
                .then().statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
    }

    @ParameterizedTest
    @MethodSource("failRegisterData")
    @DisplayName("Создание курьера - отсутствие обязательных полей - ошибка: 400")
    public void createCourierNoRequiredFieldsFail(String login, String password) {
        courier = new Courier(login, password, "Ахилес");

        baseCourier.createCourier(courier)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    private static Stream<Arguments> failRegisterData () {

        return Stream.of(
                Arguments.of(null,"1234"),
                Arguments.of("courier_param", null),
                Arguments.of(null, null)
        );
    }
}