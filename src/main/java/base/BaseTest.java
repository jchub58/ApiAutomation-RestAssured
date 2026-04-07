package base;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeSuite;
import utils.ConfigReader;

public class BaseTest {

    @BeforeSuite
    public void setupSuite() {
        // Initialize specifications before tests run
        RestAssured.requestSpecification = BaseAPI.getRequestSpec();
        RestAssured.responseSpecification = BaseAPI.getResponseSpec();
    }
}
