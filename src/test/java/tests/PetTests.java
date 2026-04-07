package tests;

import base.BaseTest;
import client.PetClient;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.Pet;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.TestDataBuilder;

@Epic("Petstore Management")
@Feature("Pet API Tests")
public class PetTests extends BaseTest {
    
    private PetClient petClient;
    private Pet petPayload;

    @BeforeClass
    public void setup() {
        petClient = new PetClient();
        petPayload = TestDataBuilder.buildPetPayload();
    }

    @Test(priority = 1)
    @Story("Create a new Pet")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Test to verify that a new pet can be successfully created via API")
    public void testCreatePet() {
        Response response = petClient.createPet(petPayload);
        
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getLong("id"), petPayload.getId());
        Assert.assertEquals(response.jsonPath().getString("name"), petPayload.getName());
    }

    @Test(priority = 2)
    @Story("Get an existing Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test to verify that an existing pet can be fetched utilizing the pet ID")
    public void testGetPetById() {
        Response response = petClient.getPetById(petPayload.getId());
        
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("name"), petPayload.getName());
    }

    @Test(priority = 3)
    @Story("Update an existing Pet")
    @Severity(SeverityLevel.NORMAL)
    @Description("Test to verify that an existing pet's status can be updated")
    public void testUpdatePet() {
        petPayload.setStatus("sold");
        Response response = petClient.updatePet(petPayload);
        
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("status"), "sold");
    }

    @Test(priority = 4)
    @Story("Delete an existing Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test to verify that a pet can be successfully deleted")
    public void testDeletePet() {
        Response response = petClient.deletePet(petPayload.getId());
        
        Assert.assertEquals(response.getStatusCode(), 200);
        
        // Ensure it's deleted
        Response getResponse = petClient.getPetById(petPayload.getId());
        Assert.assertEquals(getResponse.getStatusCode(), 404);
    }
}
