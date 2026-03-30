package ru.praktikum.yandex;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CreateOrderTest extends BaseTest {

    private Integer track;
    private BaseOrder baseOrder = new BaseOrder();


    //Отменить заказа по значению track
    @AfterEach
    void tearDown() {
        if (track != null) {
            baseOrder.cancelOrder(track);
        }
    }

    @ParameterizedTest
    @MethodSource("createNewOrder")
    @DisplayName("Создание заказа - успешное создание заказов с цветами и получением id")
    public void createdOrderSuccesTest(Order order) {

        Response response = baseOrder.createOrder(order);

       track = response.then()
                .extract()
                .path("track");

       response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }

    private static Stream<Order> createNewOrder () {

        return Stream.of(
                new Order(
                        "Naruto",
                        "Uchiha",
                        "Konoha, 142 apt.",
                        "4",
                        "+78003553535",
                        5,
                        "2020-06-06",
                        "Saske, come back",
                        new String[]{"BLACK"}
                ),
                new Order(
                        "Naruto",
                         "Uchiha",
                        "Konoha, 142 apt.",
                        "4",
                         "+78003553535",
                        5,
                        "2020-06-06",
                        "Saske, come back",
                        new String[]{"GREY"}
                ),
                new Order(
                        "Naruto",
                        "Uchiha",
                        "Konoha, 142 apt.",
                        "4",
                        "+78003553535",
                        5,
                        "2020-06-06",
                        "Saske, come back",
                        new String[]{"GREY", "BLACK"}
                ),
                new Order(
                        "Naruto",
                        "Uchiha",
                        "Konoha, 142 apt.",
                        "4",
                        "+78003553535",
                        5,
                        "2020-06-06",
                        "Saske, come back",
                        new String[]{}
                )
        );
    }
}