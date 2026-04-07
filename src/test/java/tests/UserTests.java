package tests;

import base.BaseTest;
import client.UserClient;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.User;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.TestDataBuilder;

@Epic("Petstore Management")
@Feature("User API Tests")
public class UserTests extends BaseTest {

    private UserClient userClient;
    private User userPayload;

    @BeforeClass
    public void setup() {
        userClient = new UserClient();
        userPayload = TestDataBuilder.buildUserPayload();
    }

    @Test(priority = 1)
    @Story("Create a new User")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Test to verify that a user can be successfully created")
    public void testCreateUser() {
        Response response = userClient.createUser(userPayload);
        
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertNotNull(response.jsonPath().getString("message"));
    }

    @Test(priority = 2)
    @Story("Retrieve an existing User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test to verify fetching a user utilizing the username")
    public void testGetUserByUsername() {
        Response response = userClient.getUserByUsername(userPayload.getUsername());
        
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("username"), userPayload.getUsername());
        Assert.assertEquals(response.jsonPath().getString("email"), userPayload.getEmail());
    }

    @Test(priority = 3)
    @Story("Delete an existing User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test to verify that a user can be successfully deleted")
    public void testDeleteUser() {
        Response response = userClient.deleteUser(userPayload.getUsername());
        
        Assert.assertEquals(response.getStatusCode(), 200);
        
        Response getResponse = userClient.getUserByUsername(userPayload.getUsername());
        Assert.assertEquals(getResponse.getStatusCode(), 404);
    }
}
