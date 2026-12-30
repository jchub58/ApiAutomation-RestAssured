package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import base.BaseAPI;
import models.Pet;
import utils.APIConstants;

import static io.restassured.RestAssured.given;

public class PetClient {
    
    @Step("Create a new pet")
    public Response createPet(Pet petPayload) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .body(petPayload)
                .when()
                .post(APIConstants.PET_ENDPOINT);
    }

    @Step("Get pet by id: {petId}")
    public Response getPetById(long petId) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .pathParam("petId", petId)
                .when()
                .get(APIConstants.PET_ENDPOINT + "/{petId}");
    }

    @Step("Update an existing pet")
    public Response updatePet(Pet petPayload) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .body(petPayload)
                .when()
                .put(APIConstants.PET_ENDPOINT);
    }

    @Step("Delete pet by id: {petId}")
    public Response deletePet(long petId) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .pathParam("petId", petId)
                .when()
                .delete(APIConstants.PET_ENDPOINT + "/{petId}");
    }

    @Step("Find pets by status: {status}")
    public Response findPetsByStatus(String status) {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .queryParam("status", status)
                .when()
                .get(APIConstants.PET_FIND_BY_STATUS_ENDPOINT);
    }
}
