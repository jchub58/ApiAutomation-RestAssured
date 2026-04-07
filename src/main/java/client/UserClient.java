package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import base.BaseAPI;
import models.User;
import utils.APIConstants;

import static io.restassured.RestAssured.given;

public class UserClient {
    
    @Step("Create a new user")
    public Response createUser(User userPayload) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .body(userPayload)
                .when()
                .post(APIConstants.USER_ENDPOINT);
    }

    @Step("Get user by username: {username}")
    public Response getUserByUsername(String username) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .pathParam("username", username)
                .when()
                .get(APIConstants.USER_ENDPOINT + "/{username}");
    }

    @Step("Delete user by username: {username}")
    public Response deleteUser(String username) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .pathParam("username", username)
                .when()
                .delete(APIConstants.USER_ENDPOINT + "/{username}");
    }
}
