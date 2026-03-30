package ru.praktikum.yandex;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BaseCourier {

    private static final String COURIER = "/api/v1/courier";
    private static final String LOGIN_COURIER = "/api/v1/courier/login";

    @Step("Cоздание курьера")
    public Response createCourier(Courier courier) {

        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(COURIER);
    }

    @Step("Получение ID курьера")
    public Integer getIdCourier(Courier courier) {
        Login login = new Login(courier.getLogin(), courier.getPassword());

        return given()
                .header("Content-type", "application/json")
                .body(login)
                .when()
                .post(LOGIN_COURIER)
                .then()
                .extract()
                .path("id");
    }

    @Step("Логин курьера в систему")
    public Response loginCourier(Login login) {
        return given()
                .header("Content-type", "application/json")
                .body(login)
                .when()
                .post(LOGIN_COURIER);
    }

    @Step("Удаление курьера по ID")
    public void deleteCourier(Integer id) {
        given()
                .header("Content-type", "application/json")
                .when()
                .delete(COURIER + "/" + id)
                .then()
                .statusCode(200);
    }
}