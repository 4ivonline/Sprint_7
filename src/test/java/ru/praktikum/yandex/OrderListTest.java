package ru.praktikum.yandex;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class OrderListTest extends BaseTest {

    private BaseOrder baseOrder = new BaseOrder();

    @Test
    @DisplayName("Вызов списка заказов - успешно")
    public void getListOrdersSuccess() {

        baseOrder.listOrders()
                .then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("orders", instanceOf(List.class));
    }
}