package steps;

import io.restassured.response.Response;

/**
 * Lightweight context object shared across step definition classes within a single scenario.
 * Cucumber-TestNG instantiates a new instance per scenario, so no cross-scenario leakage.
 *
 * Usage: declare as a constructor parameter in any step class — Cucumber's built-in
 * PicoContainer integration handles the injection automatically.
 */
public class ScenarioContext {

    private Response response;

    public Response getResponse() {
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }
}
