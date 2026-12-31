package steps;

import client.PetClient;
import client.StoreClient;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import models.Order;
import models.Pet;
import org.testng.Assert;
import utils.TestDataBuilder;

import java.util.Map;

public class StoreSteps {

    private final StoreClient storeClient = new StoreClient();
    private final PetClient petClient = new PetClient();
    private final ScenarioContext context;

    private Pet petPayload;
    private Order orderPayload;

    public StoreSteps(ScenarioContext context) {
        this.context = context;
    }

    // ─── Given ────────────────────────────────────────────────────────────────

    @Given("a pet exists for ordering")
    public void aPetExistsForOrdering() {
        petPayload = TestDataBuilder.buildPetPayload();
        petClient.createPet(petPayload);
    }

    @Given("I have a valid order payload for that pet")
    public void iHaveAValidOrderPayloadForThatPet() {
        orderPayload = TestDataBuilder.buildOrderPayload(petPayload.getId());
    }

    @Given("a store order already exists in the system")
    public void aStoreOrderAlreadyExistsInTheSystem() {
        petPayload = TestDataBuilder.buildPetPayload();
        petClient.createPet(petPayload);
        orderPayload = TestDataBuilder.buildOrderPayload(petPayload.getId());
        storeClient.placeOrder(orderPayload);
    }

    // ─── When ─────────────────────────────────────────────────────────────────

    @When("I send a POST request to place the order")
    public void iSendAPostRequestToPlaceTheOrder() {
        context.setResponse(storeClient.placeOrder(orderPayload));
    }

    @When("I send a GET request to retrieve the order by id")
    public void iSendAGetRequestToRetrieveTheOrderById() {
        context.setResponse(storeClient.getOrderById(orderPayload.getId()));
    }

    @When("I send a DELETE request for the order")
    public void iSendADeleteRequestForTheOrder() {
        context.setResponse(storeClient.deleteOrder(orderPayload.getId()));
    }

    @When("I send a GET request to retrieve store inventory")
    public void iSendAGetRequestToRetrieveStoreInventory() {
        context.setResponse(storeClient.getInventory());
    }

    @When("I send a GET request for a non-existent order id")
    public void iSendAGetRequestForANonExistentOrderId() {
        context.setResponse(storeClient.getOrderById(999999999999L));
    }

    // ─── And ──────────────────────────────────────────────────────────────────

    @And("the response should contain the correct order id")
    public void theResponseShouldContainTheCorrectOrderId() {
        Assert.assertEquals(context.getResponse().jsonPath().getLong("id"), orderPayload.getId());
    }

    @And("the order status in the response should be {string}")
    public void theOrderStatusInTheResponseShouldBe(String expectedStatus) {
        Assert.assertEquals(context.getResponse().jsonPath().getString("status"), expectedStatus);
    }

    @And("the response should contain the correct pet id in the order")
    public void theResponseShouldContainTheCorrectPetIdInTheOrder() {
        Assert.assertEquals(context.getResponse().jsonPath().getLong("petId"), orderPayload.getPetId());
    }

    @And("a GET request for the deleted order should return 404")
    public void aGetRequestForTheDeletedOrderShouldReturn404() {
        Response getResponse = storeClient.getOrderById(orderPayload.getId());
        Assert.assertEquals(getResponse.getStatusCode(), 404);
    }

    @And("the inventory response should not be empty")
    public void theInventoryResponseShouldNotBeEmpty() {
        Map<String, Integer> inventory = context.getResponse().jsonPath().getMap("$");
        Assert.assertNotNull(inventory, "Inventory map should not be null");
        Assert.assertFalse(inventory.isEmpty(), "Inventory map should not be empty");
    }
}
