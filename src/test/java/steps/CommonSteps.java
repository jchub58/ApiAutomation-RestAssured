package steps;

import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import org.testng.Assert;

/**
 * Holds step definitions that are generic and shared across multiple feature files.
 * Cucumber discovers all classes in the glue path, so these steps are
 * automatically available to Pet, User and Store scenarios.
 */
public class CommonSteps {

    /**
     * The shared response is injected via the ScenarioContext so all step classes
     * can both write and read the latest response without coupling to each other.
     */
    private final ScenarioContext context;

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatusCode) {
        Response response = context.getResponse();
        Assert.assertNotNull(response, "No response found in ScenarioContext");
        Assert.assertEquals(response.getStatusCode(), expectedStatusCode,
                "Unexpected status code. Body: " + response.getBody().asString());
    }
}
