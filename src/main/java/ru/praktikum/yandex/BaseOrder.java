package ru.praktikum.yandex;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BaseOrder {

    private static final String ORDERS = "/api/v1/orders";
    private static final String CANCEL_ORDER = "/api/v1/orders/cancel";

    @Step("Создание заказа")
    public Response createOrder(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post(ORDERS);
    }

    @Step("Отмена заказа через track")
    public void cancelOrder(int track) {
        given()
                .header("Content-type", "application/json")
                .queryParam("track", track)
                .when()
                .put(CANCEL_ORDER);
    }

    @Step("Список заказов")
    public Response listOrders() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .get(ORDERS);
    }
}