# Writing Tests Guide

This guide provides comprehensive instructions for writing effective API tests using the RestAssured framework.

## Test Structure Overview

### Basic Test Class Structure

```java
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
}
```

## TestNG Annotations

### Essential Annotations

| Annotation | Purpose | Usage |
|------------|---------|-------|
| `@Test` | Marks a method as a test method | `@Test public void testMethod()` |
| `@BeforeClass` | Runs once before each test class | `@BeforeClass public void setup()` |
| `@BeforeMethod` | Runs before each test method | `@BeforeMethod public void setupMethod()` |
| `@AfterClass` | Runs once after each test class | `@AfterClass public void cleanup()` |
| `@BeforeSuite` | Runs once before entire test suite | Used in BaseTest |
| `@Parameters` | Pass parameters to test methods | `@Parameters({"env"})` |

### Test Configuration

```java
public class PetTests extends BaseTest {
    
    @Parameters({"environment", "timeout"})
    @BeforeClass
    public void setup(String environment, int timeout) {
        this.environment = environment;
        this.timeout = timeout;
        petClient = new PetClient();
    }
    
    @Test(groups = {"smoke", "regression"})
    public void testCreatePet() {
        // Test implementation
    }
}
```

## Allure Annotations

### Hierarchy Annotations

```java
@Epic("Petstore Management")        // Highest level
@Feature("Pet API Tests")          // Major feature
@Story("Create a new Pet")         // User story
@Severity(SeverityLevel.BLOCKER)   // Priority level
@Description("Test description") // Detailed description
```

### Severity Levels

| Level | When to Use |
|-------|-------------|
| `BLOCKER` | Critical functionality that blocks other features |
| `CRITICAL` | Important features that must work |
| `NORMAL` | Standard functionality |
| `MINOR` | Nice-to-have features |
| `TRIVIAL` | Cosmetic issues |

### Link Annotations

```java
@Link(name = "JIRA Ticket", url = "https://jira.company.com/TICKET-123")
@Issue("TICKET-123")
@TmsLink("TEST-123")
@Test
public void testCreatePet() {
    // Test implementation
}
```

## Test Data Management

### Using TestDataBuilder

```java
public class PetTests extends BaseTest {
    
    @BeforeClass
    public void setup() {
        petClient = new PetClient();
        // Use TestDataBuilder for consistent test data
        petPayload = TestDataBuilder.buildPetPayload();
    }
    
    @Test
    public void testCreatePet() {
        // Test with built data
        Response response = petClient.createPet(petPayload);
        Assert.assertEquals(response.getStatusCode(), 200);
    }
}
```

### Custom Test Data

```java
@Test
public void testCreatePetWithCustomData() {
    // Create custom pet data
    Pet customPet = new Pet();
    customPet.setId(99999L);
    customPet.setName("TestPet_" + System.currentTimeMillis());
    customPet.setStatus("available");
    
    // Set category
    Category category = new Category();
    category.setId(1L);
    category.setName("Test Category");
    customPet.setCategory(category);
    
    Response response = petClient.createPet(customPet);
    Assert.assertEquals(response.getStatusCode(), 200);
}
```

### Random Data Generation

```java
@Test
public void testCreatePetWithRandomData() {
    // Generate random test data
    Pet randomPet = new Pet();
    randomPet.setId(RandomDataGenerator.generateRandomId());
    randomPet.setName(RandomDataGenerator.generateRandomPetName());
    randomPet.setStatus(RandomDataGenerator.generateRandomStatus());
    
    Response response = petClient.createPet(randomPet);
    Assert.assertEquals(response.getStatusCode(), 200);
}
```

## Assertion Strategies

### Basic Assertions

```java
@Test
public void testBasicAssertions() {
    Response response = petClient.createPet(petPayload);
    
    // Status code assertion
    Assert.assertEquals(response.getStatusCode(), 200);
    
    // Response body assertions
    Assert.assertEquals(response.jsonPath().getString("name"), petPayload.getName());
    Assert.assertEquals(response.jsonPath().getLong("id"), petPayload.getId());
    
    // Header assertions
    Assert.assertEquals(response.getHeader("Content-Type"), "application/json");
}
```

### Advanced Assertions

```java
@Test
public void testAdvancedAssertions() {
    Response response = petClient.createPet(petPayload);
    
    // Response time assertion
    Assert.assertTrue(response.getTime() < 5000, "Response time should be less than 5 seconds");
    
    // Schema validation (if JSON schema is available)
    response.then().assertThat().body(matchesJsonSchema("pet-schema.json"));
    
    // Complex object assertion
    Pet createdPet = response.as(Pet.class);
    Assert.assertEquals(createdPet.getName(), petPayload.getName());
    Assert.assertEquals(createdPet.getCategory().getName(), petPayload.getCategory().getName());
}
```

### Soft Assertions

```java
@Test
public void testSoftAssertions() {
    SoftAssert softAssert = new SoftAssert();
    Response response = petClient.createPet(petPayload);
    
    // Multiple assertions that all run even if one fails
    softAssert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
    softAssert.assertEquals(response.jsonPath().getString("name"), petPayload.getName(), "Pet name should match");
    softAssert.assertEquals(response.jsonPath().getString("status"), petPayload.getStatus(), "Pet status should match");
    
    // Report all failures
    softAssert.assertAll();
}
```

## Test Scenarios

### CRUD Operations Test

```java
@Test(description = "Complete CRUD workflow for Pet API")
public void testPetCRUDWorkflow() {
    PetClient petClient = new PetClient();
    long petId = System.currentTimeMillis();
    
    // CREATE
    Pet newPet = TestDataBuilder.buildPetPayload();
    newPet.setId(petId);
    Response createResponse = petClient.createPet(newPet);
    Assert.assertEquals(createResponse.getStatusCode(), 200, "Pet creation should succeed");
    
    // READ
    Response getResponse = petClient.getPetById(petId);
    Assert.assertEquals(getResponse.getStatusCode(), 200, "Pet retrieval should succeed");
    Assert.assertEquals(getResponse.jsonPath().getString("name"), newPet.getName(), "Retrieved pet name should match");
    
    // UPDATE
    newPet.setStatus("sold");
    Response updateResponse = petClient.updatePet(newPet);
    Assert.assertEquals(updateResponse.getStatusCode(), 200, "Pet update should succeed");
    Assert.assertEquals(updateResponse.jsonPath().getString("status"), "sold", "Pet status should be updated");
    
    // DELETE
    Response deleteResponse = petClient.deletePet(petId);
    Assert.assertEquals(deleteResponse.getStatusCode(), 200, "Pet deletion should succeed");
    
    // VERIFY DELETION
    Response verifyResponse = petClient.getPetById(petId);
    Assert.assertEquals(verifyResponse.getStatusCode(), 404, "Pet should be deleted");
}
```

### Negative Testing

```java
@Test(description = "Test error handling for invalid requests")
public void testNegativeScenarios() {
    PetClient petClient = new PetClient();
    
    // Test with invalid pet ID
    Response invalidIdResponse = petClient.getPetById(-1);
    Assert.assertEquals(invalidIdResponse.getStatusCode(), 400, "Invalid ID should return 400");
    
    // Test with non-existent pet
    Response notFoundResponse = petClient.getPetById(999999999L);
    Assert.assertEquals(notFoundResponse.getStatusCode(), 404, "Non-existent pet should return 404");
    
    // Test with invalid data
    Pet invalidPet = new Pet();
    invalidPet.setId(0);  // Invalid ID
    invalidPet.setName("");  // Empty name
    Response invalidDataResponse = petClient.createPet(invalidPet);
    Assert.assertTrue(invalidDataResponse.getStatusCode() >= 400, "Invalid data should return error");
}
```

### Data-Driven Testing

```java
@DataProvider(name = "petStatusData")
public Object[][] petStatusData() {
    return new Object[][] {
        {"available", 200},
        {"pending", 200},
        {"sold", 200},
        {"invalid", 400}
    };
}

@Test(dataProvider = "petStatusData", description = "Test pet creation with different statuses")
public void testCreatePetWithStatus(String status, int expectedStatusCode) {
    Pet pet = TestDataBuilder.buildPetPayload();
    pet.setStatus(status);
    
    Response response = petClient.createPet(pet);
    Assert.assertEquals(response.getStatusCode(), expectedStatusCode, 
        "Status " + status + " should return " + expectedStatusCode);
}
```

## Error Handling

### Try-Catch Patterns

```java
@Test
public void testErrorHandling() {
    try {
        PetClient petClient = new PetClient();
        Response response = petClient.getPetById(-1);
        
        // Handle expected errors
        if (response.getStatusCode() >= 400) {
            String errorMessage = response.jsonPath().getString("message");
            System.out.println("Expected error: " + errorMessage);
        }
        
        Assert.assertTrue(response.getStatusCode() >= 400, "Should return error for invalid ID");
        
    } catch (Exception e) {
        Assert.fail("Unexpected exception: " + e.getMessage());
    }
}
```

### Custom Exception Handling

```java
@Test(expectedExceptions = IllegalArgumentException.class)
public void testExpectedException() {
    PetClient petClient = new PetClient();
    // This should throw IllegalArgumentException
    petClient.getPetById(-1);
}
```

## Test Organization

### Test Groups

```java
@Test(groups = {"smoke"}, priority = 1)
public void testCreatePet() {
    // Quick smoke test
}

@Test(groups = {"regression"}, priority = 2)
public void testPetCRUDWorkflow() {
    // Full regression test
}

@Test(groups = {"integration"}, priority = 3)
public void testPetIntegration() {
    // Integration test
}
```

### Test Dependencies

```java
@Test(priority = 1)
public void testCreatePet() {
    // Create pet
}

@Test(dependsOnMethods = "testCreatePet", priority = 2)
public void testGetPetById() {
    // Depends on successful pet creation
}

@Test(dependsOnMethods = {"testCreatePet", "testGetPetById"}, priority = 3)
public void testDeletePet() {
    // Depends on previous tests
}
```

## Best Practices

### 1. Test Naming Conventions

```java
// Good naming
@Test
public void testCreatePet_WithValidData_ShouldReturn200() {
}

@Test
public void testGetPetById_WithInvalidId_ShouldReturn404() {
}

// Avoid
@Test
public void test1() {
}

@Test
public void petTest() {
}
```

### 2. Test Data Isolation

```java
public class PetTests extends BaseTest {
    
    private static final long TEST_PET_ID = 12345L;
    
    @BeforeClass
    public void setup() {
        // Setup once per class
    }
    
    @BeforeMethod
    public void setupMethod() {
        // Setup before each test
        // Clean up any existing test data
        try {
            petClient.deletePet(TEST_PET_ID);
        } catch (Exception e) {
            // Ignore if pet doesn't exist
        }
    }
    
    @AfterMethod
    public void cleanupMethod() {
        // Clean up after each test
        try {
            petClient.deletePet(TEST_PET_ID);
        } catch (Exception e) {
            // Ignore cleanup failures
        }
    }
}
```

### 3. Assertion Messages

```java
@Test
public void testWithDescriptiveAssertions() {
    Response response = petClient.createPet(petPayload);
    
    // Good: Descriptive assertion messages
    Assert.assertEquals(response.getStatusCode(), 200, 
        "Pet creation should succeed with status 200");
    Assert.assertEquals(response.jsonPath().getString("name"), petPayload.getName(), 
        "Created pet name should match input name");
    
    // Avoid: Non-descriptive messages
    Assert.assertEquals(response.getStatusCode(), 200);
}
```

### 4. Test Documentation

```java
@Test(description = """
    Test the complete pet creation workflow:
    1. Create a new pet with valid data
    2. Verify the pet is created successfully
    3. Validate all fields are correctly stored
    """)
@Story("Pet Creation")
@Severity(SeverityLevel.BLOCKER)
public void testCreatePetCompleteWorkflow() {
    // Implementation
}
```

## Running Tests

### Command Line

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=PetTests

# Run specific test method
mvn test -Dtest=PetTests#testCreatePet

# Run with specific groups
mvn test -Dgroups=smoke

# Run excluding groups
mvn test -DexcludedGroups=broken
```

### IDE Integration

Most IDEs (IntelliJ, Eclipse) provide TestNG integration:
- Right-click on test class/method
- Select "Run" or "Debug"
- View results in test runner window

!!! success "Test Writing Complete!"
    You now have comprehensive knowledge for writing effective API tests using this framework.

!!! tip "Continuous Improvement"
    Regularly review and refactor your tests to maintain quality and readability.
