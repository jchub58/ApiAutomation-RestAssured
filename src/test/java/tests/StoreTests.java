package tests;

import base.BaseTest;
import client.PetClient;
import client.StoreClient;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.Order;
import models.Pet;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.TestDataBuilder;

@Epic("Petstore Management")
@Feature("Store API Tests")
public class StoreTests extends BaseTest {

    private StoreClient storeClient;
    private PetClient petClient;
    private Pet petPayload;
    private Order orderPayload;

    @BeforeClass
    public void setup() {
        storeClient = new StoreClient();
        petClient = new PetClient();
        
        // Create a pet first to be ordered
        petPayload = TestDataBuilder.buildPetPayload();
        petClient.createPet(petPayload);
        
        orderPayload = TestDataBuilder.buildOrderPayload(petPayload.getId());
    }

    @Test(priority = 1)
    @Story("Place an Order")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Test to verify placing an order for a valid pet")
    public void testPlaceOrder() {
        Response response = storeClient.placeOrder(orderPayload);
        
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getLong("id"), orderPayload.getId());
        Assert.assertEquals(response.jsonPath().getLong("petId"), orderPayload.getPetId());
        Assert.assertEquals(response.jsonPath().getString("status"), "placed");
    }

    @Test(priority = 2)
    @Story("Get an Order")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test to verify fetching an order by its ID")
    public void testGetOrderById() {
        Response response = storeClient.getOrderById(orderPayload.getId());
        
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getLong("petId"), orderPayload.getPetId());
    }

    @Test(priority = 3)
    @Story("Delete an Order")
    @Severity(SeverityLevel.NORMAL)
    @Description("Test to verify deleting an order by ID")
    public void testDeleteOrder() {
        Response response = storeClient.deleteOrder(orderPayload.getId());
        
        Assert.assertEquals(response.getStatusCode(), 200);
        
        Response getResponse = storeClient.getOrderById(orderPayload.getId());
        Assert.assertEquals(getResponse.getStatusCode(), 404);
    }
}
