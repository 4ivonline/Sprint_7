import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CreateOrderTest {

    private Integer track;

    @BeforeEach
    public void setUp() {

        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru/";
    }

    //Отменить заказа по значению track
    @AfterEach
    void tearDown() {
        if (track != null) {
            cancelOrder(track);
        }
    }

    @ParameterizedTest
    @MethodSource("createNewOrder")
    @DisplayName("Создание заказа - успешное создание заказов с цветами и получением id")
    public void createdOrderSuccesTest(Order order) {

        Response response = createOrder(order);

        response.then()
                .statusCode(201)
                .body("track", notNullValue())
                .extract()
                .path("track");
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

    @Step("Создание заказа")
    private Response createOrder(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/v1/orders");
    }

    @Step("Отмена заказа через track")
    private void cancelOrder(int track) {
        given()
                .header("Content-type", "application/json")
                .queryParam("track", track)
                .when()
                .put("/api/v1/orders/cancel");
}
}