package steps;

import client.UserClient;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import models.User;
import org.testng.Assert;
import utils.TestDataBuilder;

public class UserSteps {

    private final UserClient userClient = new UserClient();
    private final ScenarioContext context;

    private User userPayload;

    public UserSteps(ScenarioContext context) {
        this.context = context;
    }

    // ─── Given ────────────────────────────────────────────────────────────────

    @Given("I have a valid user payload")
    public void iHaveAValidUserPayload() {
        userPayload = TestDataBuilder.buildUserPayload();
    }

    @Given("a user already exists in the system")
    public void aUserAlreadyExistsInTheSystem() {
        userPayload = TestDataBuilder.buildUserPayload();
        userClient.createUser(userPayload);
    }

    // ─── When ─────────────────────────────────────────────────────────────────

    @When("I send a POST request to create the user")
    public void iSendAPostRequestToCreateTheUser() {
        context.setResponse(userClient.createUser(userPayload));
    }

    @When("I send a GET request to retrieve the user by username")
    public void iSendAGetRequestToRetrieveTheUserByUsername() {
        context.setResponse(userClient.getUserByUsername(userPayload.getUsername()));
    }

    @When("I send a DELETE request for the user")
    public void iSendADeleteRequestForTheUser() {
        context.setResponse(userClient.deleteUser(userPayload.getUsername()));
    }

    // ─── And ──────────────────────────────────────────────────────────────────

    @And("the response message should not be null")
    public void theResponseMessageShouldNotBeNull() {
        Assert.assertNotNull(context.getResponse().jsonPath().getString("message"),
                "Expected a message field in the response");
    }

    @And("the response username should match the created username")
    public void theResponseUsernameShouldMatchTheCreatedUsername() {
        Assert.assertEquals(context.getResponse().jsonPath().getString("username"), userPayload.getUsername());
    }

    @And("the response email should match the created email")
    public void theResponseEmailShouldMatchTheCreatedEmail() {
        Assert.assertEquals(context.getResponse().jsonPath().getString("email"), userPayload.getEmail());
    }

    @And("a GET request for the deleted user should return 404")
    public void aGetRequestForTheDeletedUserShouldReturn404() {
        Response getResponse = userClient.getUserByUsername(userPayload.getUsername());
        Assert.assertEquals(getResponse.getStatusCode(), 404);
    }
}
