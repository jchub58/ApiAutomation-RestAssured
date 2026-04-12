# Pet API Examples

This document provides comprehensive examples of testing the Pet API using the RestAssured framework.

## Basic CRUD Operations

### Example 1: Create a Pet

```java
package tests;

import base.BaseTest;
import client.PetClient;
import io.qameta.allure.*;
import models.Pet;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.TestDataBuilder;

@Epic("Petstore Management")
@Feature("Pet API Tests")
public class PetCreateTest extends BaseTest {
    
    @Test
    @Story("Create a new Pet")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Test creating a pet with valid data")
    public void testCreatePetWithValidData() {
        // Arrange
        PetClient petClient = new PetClient();
        Pet petPayload = TestDataBuilder.buildPetPayload();
        
        // Act
        Response response = petClient.createPet(petPayload);
        
        // Assert
        Assert.assertEquals(response.getStatusCode(), 200, "Pet creation should succeed");
        Assert.assertEquals(response.jsonPath().getLong("id"), petPayload.getId());
        Assert.assertEquals(response.jsonPath().getString("name"), petPayload.getName());
        Assert.assertEquals(response.jsonPath().getString("status"), petPayload.getStatus());
        
        // Log success
        System.out.println("Pet created successfully with ID: " + response.jsonPath().getLong("id"));
    }
}
```

### Example 2: Get Pet by ID

```java
@Test
@Story("Get Pet Details")
@Severity(SeverityLevel.CRITICAL)
@Description("Test retrieving a pet by its ID")
public void testGetPetById() {
    // Arrange
    PetClient petClient = new PetClient();
    Pet createdPet = createTestPet(); // Helper method to create a pet
    
    // Act
    Response response = petClient.getPetById(createdPet.getId());
    
    // Assert
    Assert.assertEquals(response.getStatusCode(), 200, "Pet retrieval should succeed");
    Assert.assertEquals(response.jsonPath().getLong("id"), createdPet.getId());
    Assert.assertEquals(response.jsonPath().getString("name"), createdPet.getName());
    Assert.assertEquals(response.jsonPath().getString("status"), createdPet.getStatus());
    
    // Verify category
    Assert.assertEquals(response.jsonPath().getString("category.name"), 
                       createdPet.getCategory().getName());
}

// Helper method
private Pet createTestPet() {
    PetClient petClient = new PetClient();
    Pet pet = TestDataBuilder.buildPetPayload();
    Response createResponse = petClient.createPet(pet);
    return createResponse.as(Pet.class);
}
```

### Example 3: Update Pet Information

```java
@Test
@Story("Update Pet Information")
@Severity(SeverityLevel.NORMAL)
@Description("Test updating an existing pet's information")
public void testUpdatePet() {
    // Arrange
    PetClient petClient = new PetClient();
    Pet createdPet = createTestPet();
    
    // Modify pet data
    createdPet.setStatus("sold");
    createdPet.setName("Updated_" + createdPet.getName());
    
    // Act
    Response response = petClient.updatePet(createdPet);
    
    // Assert
    Assert.assertEquals(response.getStatusCode(), 200, "Pet update should succeed");
    Assert.assertEquals(response.jsonPath().getString("status"), "sold");
    Assert.assertEquals(response.jsonPath().getString("name"), createdPet.getName());
    
    // Verify update by getting the pet again
    Response getResponse = petClient.getPetById(createdPet.getId());
    Assert.assertEquals(getResponse.jsonPath().getString("status"), "sold");
}
```

### Example 4: Delete Pet

```java
@Test
@Story("Delete Pet")
@Severity(SeverityLevel.CRITICAL)
@Description("Test deleting a pet from the system")
public void testDeletePet() {
    // Arrange
    PetClient petClient = new PetClient();
    Pet createdPet = createTestPet();
    long petId = createdPet.getId();
    
    // Act
    Response response = petClient.deletePet(petId);
    
    // Assert
    Assert.assertEquals(response.getStatusCode(), 200, "Pet deletion should succeed");
    
    // Verify deletion
    Response getResponse = petClient.getPetById(petId);
    Assert.assertEquals(getResponse.getStatusCode(), 404, "Pet should not exist after deletion");
}
```

## Advanced Examples

### Example 5: Complete CRUD Workflow

```java
@Test(description = "Complete CRUD workflow for Pet API")
@Severity(SeverityLevel.BLOCKER)
public void testCompletePetWorkflow() {
    PetClient petClient = new PetClient();
    long petId = System.currentTimeMillis();
    
    // CREATE
    Pet newPet = TestDataBuilder.buildPetPayload();
    newPet.setId(petId);
    newPet.setName("WorkflowTest_" + petId);
    
    Response createResponse = petClient.createPet(newPet);
    Assert.assertEquals(createResponse.getStatusCode(), 200, "Pet creation should succeed");
    System.out.println("Created pet with ID: " + petId);
    
    // READ
    Response getResponse = petClient.getPetById(petId);
    Assert.assertEquals(getResponse.getStatusCode(), 200, "Pet retrieval should succeed");
    Assert.assertEquals(getResponse.jsonPath().getString("name"), newPet.getName());
    System.out.println("Retrieved pet: " + getResponse.jsonPath().getString("name"));
    
    // UPDATE
    newPet.setStatus("sold");
    Response updateResponse = petClient.updatePet(newPet);
    Assert.assertEquals(updateResponse.getStatusCode(), 200, "Pet update should succeed");
    Assert.assertEquals(updateResponse.jsonPath().getString("status"), "sold");
    System.out.println("Updated pet status to: sold");
    
    // DELETE
    Response deleteResponse = petClient.deletePet(petId);
    Assert.assertEquals(deleteResponse.getStatusCode(), 200, "Pet deletion should succeed");
    System.out.println("Deleted pet with ID: " + petId);
    
    // VERIFY DELETION
    Response verifyResponse = petClient.getPetById(petId);
    Assert.assertEquals(verifyResponse.getStatusCode(), 404, "Pet should be deleted");
    System.out.println("Verified pet deletion - pet not found");
}
```

### Example 6: Data-Driven Testing

```java
public class PetDataDrivenTest extends BaseTest {
    
    @DataProvider(name = "petStatusData")
    public Object[][] petStatusData() {
        return new Object[][] {
            {"available", 200},
            {"pending", 200},
            {"sold", 200}
        };
    }
    
    @Test(dataProvider = "petStatusData", 
          description = "Test pet creation with different statuses")
    @Severity(SeverityLevel.NORMAL)
    public void testCreatePetWithDifferentStatuses(String status, int expectedStatusCode) {
        PetClient petClient = new PetClient();
        Pet pet = TestDataBuilder.buildPetPayload();
        pet.setStatus(status);
        pet.setName("StatusTest_" + status + "_" + System.currentTimeMillis());
        
        Response response = petClient.createPet(pet);
        
        Assert.assertEquals(response.getStatusCode(), expectedStatusCode, 
            "Status '" + status + "' should return " + expectedStatusCode);
        
        if (expectedStatusCode == 200) {
            Assert.assertEquals(response.jsonPath().getString("status"), status,
                "Pet status should match input");
        }
        
        System.out.println("Tested status '" + status + "': " + 
                          (response.getStatusCode() == expectedStatusCode ? "PASS" : "FAIL"));
    }
}
```

### Example 7: Error Handling and Validation

```java
@Test
@Story("Error Handling")
@Severity(SeverityLevel.NORMAL)
@Description("Test API error handling with invalid data")
public void testErrorHandling() {
    PetClient petClient = new PetClient();
    
    // Test 1: Invalid pet ID (negative)
    Response negativeIdResponse = petClient.getPetById(-1);
    Assert.assertTrue(negativeIdResponse.getStatusCode() >= 400, 
        "Negative ID should return error status");
    System.out.println("Negative ID test: " + negativeIdResponse.getStatusCode());
    
    // Test 2: Non-existent pet
    Response notFoundResponse = petClient.getPetById(999999999L);
    Assert.assertEquals(notFoundResponse.getStatusCode(), 404, 
        "Non-existent pet should return 404");
    System.out.println("Non-existent pet test: " + notFoundResponse.getStatusCode());
    
    // Test 3: Invalid pet data (empty name)
    Pet invalidPet = new Pet();
    invalidPet.setId(System.currentTimeMillis());
    invalidPet.setName(""); // Empty name
    invalidPet.setStatus("available");
    
    Response invalidDataResponse = petClient.createPet(invalidPet);
    Assert.assertTrue(invalidDataResponse.getStatusCode() >= 400, 
        "Invalid data should return error status");
    System.out.println("Invalid data test: " + invalidDataResponse.getStatusCode());
    
    // Test 4: Missing required fields
    Pet incompletePet = new Pet();
    incompletePet.setId(System.currentTimeMillis());
    // Missing name and status
    
    Response incompleteResponse = petClient.createPet(incompletePet);
    Assert.assertTrue(incompleteResponse.getStatusCode() >= 400, 
        "Incomplete data should return error status");
    System.out.println("Incomplete data test: " + incompleteResponse.getStatusCode());
}
```

### Example 8: Performance Testing

```java
@Test
@Story("Performance")
@Severity(SeverityLevel.MINOR)
@Description("Test API response time performance")
public void testPetApiPerformance() {
    PetClient petClient = new PetClient();
    long maxResponseTime = 5000; // 5 seconds
    
    // Test create performance
    long startTime = System.currentTimeMillis();
    Pet pet = TestDataBuilder.buildPetPayload();
    Response createResponse = petClient.createPet(pet);
    long createDuration = System.currentTimeMillis() - startTime;
    
    Assert.assertTrue(createDuration < maxResponseTime, 
        "Create response time should be less than " + maxResponseTime + "ms");
    System.out.println("Create response time: " + createDuration + "ms");
    
    // Test get performance
    startTime = System.currentTimeMillis();
    Response getResponse = petClient.getPetById(pet.getId());
    long getDuration = System.currentTimeMillis() - startTime;
    
    Assert.assertTrue(getDuration < maxResponseTime, 
        "Get response time should be less than " + maxResponseTime + "ms");
    System.out.println("Get response time: " + getDuration + "ms");
    
    // Cleanup
    petClient.deletePet(pet.getId());
}
```

## Integration Examples

### Example 9: Test with Custom Assertions

```java
public class CustomAssertions {
    
    public static void assertPetExists(PetClient petClient, long petId) {
        Response response = petClient.getPetById(petId);
        Assert.assertEquals(response.getStatusCode(), 200, 
            "Pet with ID " + petId + " should exist");
    }
    
    public static void assertPetStatus(PetClient petClient, long petId, String expectedStatus) {
        Response response = petClient.getPetById(petId);
        Assert.assertEquals(response.getStatusCode(), 200, 
            "Pet should exist for status check");
        Assert.assertEquals(response.jsonPath().getString("status"), expectedStatus,
            "Pet status should be " + expectedStatus);
    }
    
    public static void assertPetDeleted(PetClient petClient, long petId) {
        Response response = petClient.getPetById(petId);
        Assert.assertEquals(response.getStatusCode(), 404, 
            "Pet with ID " + petId + " should be deleted");
    }
}

@Test
public void testWithCustomAssertions() {
    PetClient petClient = new PetClient();
    Pet pet = TestDataBuilder.buildPetPayload();
    
    // Create and verify
    Response createResponse = petClient.createPet(pet);
    Assert.assertEquals(createResponse.getStatusCode(), 200);
    CustomAssertions.assertPetExists(petClient, pet.getId());
    
    // Update and verify
    pet.setStatus("sold");
    petClient.updatePet(pet);
    CustomAssertions.assertPetStatus(petClient, pet.getId(), "sold");
    
    // Delete and verify
    petClient.deletePet(pet.getId());
    CustomAssertions.assertPetDeleted(petClient, pet.getId());
}
```

### Example 10: Test with Test Listeners

```java
public class PetTestListener implements IInvokedMethodListener {
    
    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        if (method.getTestMethod().getMethodName().contains("Pet")) {
            System.out.println("Starting Pet test: " + method.getTestMethod().getMethodName());
        }
    }
    
    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        if (method.getTestMethod().getMethodName().contains("Pet")) {
            String status = testResult.isSuccess() ? "PASSED" : "FAILED";
            System.out.println("Pet test " + method.getTestMethod().getMethodName() + ": " + status);
        }
    }
}

@Listeners(PetTestListener.class)
public class PetTestWithListener extends BaseTest {
    
    @Test
    public void testWithListener() {
        PetClient petClient = new PetClient();
        Pet pet = TestDataBuilder.buildPetPayload();
        
        Response response = petClient.createPet(pet);
        Assert.assertEquals(response.getStatusCode(), 200);
        
        petClient.deletePet(pet.getId());
    }
}
```

## Real-World Scenarios

### Example 11: Bulk Operations

```java
@Test
@Story("Bulk Operations")
@Severity(SeverityLevel.NORMAL)
@Description("Test creating and managing multiple pets")
public void testBulkOperations() {
    PetClient petClient = new PetClient();
    List<Long> createdPetIds = new ArrayList<>();
    
    try {
        // Create multiple pets
        for (int i = 1; i <= 5; i++) {
            Pet pet = TestDataBuilder.buildPetPayload();
            pet.setId(System.currentTimeMillis() + i);
            pet.setName("BulkPet_" + i);
            
            Response response = petClient.createPet(pet);
            Assert.assertEquals(response.getStatusCode(), 200, "Pet " + i + " creation should succeed");
            createdPetIds.add(pet.getId());
            System.out.println("Created pet " + i + " with ID: " + pet.getId());
        }
        
        // Verify all pets exist
        for (Long petId : createdPetIds) {
            Response response = petClient.getPetById(petId);
            Assert.assertEquals(response.getStatusCode(), 200, "Pet " + petId + " should exist");
        }
        
        // Update all pets to "sold" status
        for (Long petId : createdPetIds) {
            Pet pet = petClient.getPetById(petId).as(Pet.class);
            pet.setStatus("sold");
            Response updateResponse = petClient.updatePet(pet);
            Assert.assertEquals(updateResponse.getStatusCode(), 200, "Pet " + petId + " update should succeed");
        }
        
        System.out.println("Updated all " + createdPetIds.size() + " pets to 'sold' status");
        
    } finally {
        // Cleanup all created pets
        for (Long petId : createdPetIds) {
            try {
                petClient.deletePet(petId);
                System.out.println("Cleaned up pet: " + petId);
            } catch (Exception e) {
                System.err.println("Failed to cleanup pet " + petId + ": " + e.getMessage());
            }
        }
    }
}
```

### Example 12: Concurrent Testing

```java
@Test(invocationCount = 5, threadPoolSize = 3,
      description = "Test concurrent pet creation")
@Severity(SeverityLevel.MINOR)
public void testConcurrentPetCreation() {
    PetClient petClient = new PetClient();
    Pet pet = TestDataBuilder.buildPetPayload();
    pet.setId(System.currentTimeMillis() + Thread.currentThread().getId());
    pet.setName("ConcurrentPet_" + Thread.currentThread().getId());
    
    Response response = petClient.createPet(pet);
    Assert.assertEquals(response.getStatusCode(), 200, 
        "Concurrent pet creation should succeed");
    
    System.out.println("Thread " + Thread.currentThread().getId() + 
                      " created pet: " + pet.getId());
    
    // Cleanup
    petClient.deletePet(pet.getId());
}
```

## Best Practices in Examples

### 1. Test Data Management

```java
public class PetTestDataFactory {
    
    public static Pet createValidPet() {
        return TestDataBuilder.buildPetPayload();
    }
    
    public static Pet createPetWithStatus(String status) {
        Pet pet = TestDataBuilder.buildPetPayload();
        pet.setStatus(status);
        return pet;
    }
    
    public static Pet createPetWithName(String name) {
        Pet pet = TestDataBuilder.buildPetPayload();
        pet.setName(name);
        return pet;
    }
}
```

### 2. Test Utilities

```java
public class PetTestUtils {
    
    public static Pet createAndVerifyPet(PetClient petClient, Pet pet) {
        Response response = petClient.createPet(pet);
        Assert.assertEquals(response.getStatusCode(), 200, "Pet creation should succeed");
        return response.as(Pet.class);
    }
    
    public static void cleanupPet(PetClient petClient, long petId) {
        try {
            petClient.deletePet(petId);
        } catch (Exception e) {
            System.err.println("Failed to cleanup pet " + petId + ": " + e.getMessage());
        }
    }
}
```

!!! success "Examples Complete!"
    These examples demonstrate various testing scenarios and best practices for the Pet API.

!!! tip "Adapt and Extend"
    Use these examples as templates for your own test scenarios, adapting them to your specific requirements.
