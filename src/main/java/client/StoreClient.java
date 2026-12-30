package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import base.BaseAPI;
import models.Order;
import utils.APIConstants;

import static io.restassured.RestAssured.given;

public class StoreClient {

    @Step("Place an order for a pet")
    public Response placeOrder(Order orderPayload) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .body(orderPayload)
                .when()
                .post(APIConstants.STORE_ORDER_ENDPOINT);
    }

    @Step("Get order by id: {orderId}")
    public Response getOrderById(long orderId) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .pathParam("orderId", orderId)
                .when()
                .get(APIConstants.STORE_ORDER_ENDPOINT + "/{orderId}");
    }

    @Step("Delete order by id: {orderId}")
    public Response deleteOrder(long orderId) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .pathParam("orderId", orderId)
                .when()
                .delete(APIConstants.STORE_ORDER_ENDPOINT + "/{orderId}");
    }

    @Step("Get store inventory")
    public Response getInventory() {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .when()
                .get(APIConstants.STORE_INVENTORY_ENDPOINT);
    }
}
