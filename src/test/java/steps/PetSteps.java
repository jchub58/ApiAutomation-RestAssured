package steps;

import client.PetClient;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import models.Pet;
import org.testng.Assert;
import utils.TestDataBuilder;

public class PetSteps {

    private final PetClient petClient = new PetClient();
    private final ScenarioContext context;

    private Pet petPayload;

    public PetSteps(ScenarioContext context) {
        this.context = context;
    }

    // ─── Given ────────────────────────────────────────────────────────────────

    @Given("I have a valid pet payload")
    public void iHaveAValidPetPayload() {
        petPayload = TestDataBuilder.buildPetPayload();
    }

    @Given("a pet already exists in the system")
    public void aPetAlreadyExistsInTheSystem() {
        petPayload = TestDataBuilder.buildPetPayload();
        petClient.createPet(petPayload);
    }

    // ─── When ─────────────────────────────────────────────────────────────────

    @When("I send a POST request to create the pet")
    public void iSendAPostRequestToCreateThePet() {
        context.setResponse(petClient.createPet(petPayload));
    }

    @When("I send a GET request to retrieve the pet by id")
    public void iSendAGetRequestToRetrieveThePetById() {
        context.setResponse(petClient.getPetById(petPayload.getId()));
    }

    @When("I update the pet status to {string}")
    public void iUpdateThePetStatusTo(String newStatus) {
        petPayload.setStatus(newStatus);
        context.setResponse(petClient.updatePet(petPayload));
    }

    @When("I send a DELETE request for the pet")
    public void iSendADeleteRequestForThePet() {
        context.setResponse(petClient.deletePet(petPayload.getId()));
    }

    // ─── And ──────────────────────────────────────────────────────────────────

    @And("the response should contain the correct pet id")
    public void theResponseShouldContainTheCorrectPetId() {
        Assert.assertEquals(context.getResponse().jsonPath().getLong("id"), petPayload.getId());
    }

    @And("the response should contain the correct pet name")
    public void theResponseShouldContainTheCorrectPetName() {
        Assert.assertEquals(context.getResponse().jsonPath().getString("name"), petPayload.getName());
    }

    @And("the response should return the correct pet name")
    public void theResponseShouldReturnTheCorrectPetName() {
        Assert.assertEquals(context.getResponse().jsonPath().getString("name"), petPayload.getName());
    }

    @And("the pet status in the response should be {string}")
    public void thePetStatusInTheResponseShouldBe(String expectedStatus) {
        Assert.assertEquals(context.getResponse().jsonPath().getString("status"), expectedStatus);
    }

    @And("a GET request for the deleted pet should return 404")
    public void aGetRequestForTheDeletedPetShouldReturn404() {
        Response getResponse = petClient.getPetById(petPayload.getId());
        Assert.assertEquals(getResponse.getStatusCode(), 404);
    }
}
