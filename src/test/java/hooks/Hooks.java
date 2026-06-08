package hooks;

import base.BaseAPI;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;

public class Hooks {

    /**
     * Runs before each Cucumber scenario.
     * Initialises RestAssured with the shared RequestSpecification
     * (base URI, content-type, Allure + console logging filters).
     */
    @Before
    public void beforeScenario(Scenario scenario) {
        RestAssured.requestSpecification = BaseAPI.getRequestSpec();
        RestAssured.responseSpecification = BaseAPI.getResponseSpec();
    }

    /**
     * Runs after each Cucumber scenario.
     * Attach the scenario status to the log; add cleanup hooks here if needed.
     */
    @After
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            System.out.println("Scenario FAILED: " + scenario.getName());
        }
    }
}
