# Client Classes API Reference

This document provides detailed API reference for the client classes in the RestAssured framework.

## PetClient

**Package**: `client`  
**Location**: `src/main/java/client/PetClient.java`  
**Purpose**: Handles all Pet API operations with comprehensive CRUD functionality

### Overview

`PetClient` provides methods for interacting with the Pet API endpoints. It encapsulates all HTTP request logic and provides a clean interface for pet-related operations.

### Dependencies

- `io.qameta.allure.Step` - For step reporting in Allure
- `io.restassured.response.Response` - For handling API responses
- `base.BaseAPI` - For request specifications
- `models.Pet` - For pet data model
- `utils.APIConstants` - For endpoint constants
- `static io.restassured.RestAssured.given` - For REST calls

### Methods

#### `createPet(Pet petPayload)`

**Signature**: `@Step("Create a new pet") public Response createPet(Pet petPayload)`

**Description**: Creates a new pet in the system using the Pet API.

**Parameters**:
- `petPayload` (Pet): The pet object containing all pet details

**Returns**: `Response` - HTTP response from the API

**HTTP Method**: POST  
**Endpoint**: `/pet`

**Example Usage**:
```java
PetClient petClient = new PetClient();
Pet pet = TestDataBuilder.buildPetPayload();
Response response = petClient.createPet(pet);

// Validate response
Assert.assertEquals(response.getStatusCode(), 200);
Assert.assertEquals(response.jsonPath().getString("name"), pet.getName());
```

**Implementation**:
```java
@Step("Create a new pet")
public Response createPet(Pet petPayload) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .body(petPayload)
            .when()
            .post(APIConstants.PET_ENDPOINT);
}
```

#### `getPetById(long petId)`

**Signature**: `@Step("Get pet by id: {petId}") public Response getPetById(long petId)`

**Description**: Retrieves a specific pet by its unique identifier.

**Parameters**:
- `petId` (long): The unique identifier of the pet

**Returns**: `Response` - HTTP response containing pet details

**HTTP Method**: GET  
**Endpoint**: `/pet/{petId}`

**Example Usage**:
```java
PetClient petClient = new PetClient();
long petId = 12345L;
Response response = petClient.getPetById(petId);

// Validate response
Assert.assertEquals(response.getStatusCode(), 200);
String petName = response.jsonPath().getString("name");
```

**Implementation**:
```java
@Step("Get pet by id: {petId}")
public Response getPetById(long petId) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .pathParam("petId", petId)
            .when()
            .get(APIConstants.PET_ENDPOINT + "/{petId}");
}
```

#### `updatePet(Pet petPayload)`

**Signature**: `@Step("Update an existing pet") public Response updatePet(Pet petPayload)`

**Description**: Updates an existing pet's information in the system.

**Parameters**:
- `petPayload` (Pet): The updated pet object with new details

**Returns**: `Response` - HTTP response from the update operation

**HTTP Method**: PUT  
**Endpoint**: `/pet`

**Example Usage**:
```java
PetClient petClient = new PetClient();
Pet existingPet = petClient.getPetById(12345L).as(Pet.class);
existingPet.setStatus("sold");

Response response = petClient.updatePet(existingPet);
Assert.assertEquals(response.getStatusCode(), 200);
```

**Implementation**:
```java
@Step("Update an existing pet")
public Response updatePet(Pet petPayload) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .body(petPayload)
            .when()
            .put(APIConstants.PET_ENDPOINT);
}
```

#### `deletePet(long petId)`

**Signature**: `@Step("Delete pet by id: {petId}") public Response deletePet(long petId)`

**Description**: Deletes a pet from the system using its unique identifier.

**Parameters**:
- `petId` (long): The unique identifier of the pet to delete

**Returns**: `Response` - HTTP response from the delete operation

**HTTP Method**: DELETE  
**Endpoint**: `/pet/{petId}`

**Example Usage**:
```java
PetClient petClient = new PetClient();
long petId = 12345L;

Response response = petClient.deletePet(petId);
Assert.assertEquals(response.getStatusCode(), 200);

// Verify deletion
Response getResponse = petClient.getPetById(petId);
Assert.assertEquals(getResponse.getStatusCode(), 404);
```

**Implementation**:
```java
@Step("Delete pet by id: {petId}")
public Response deletePet(long petId) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .pathParam("petId", petId)
            .when()
            .delete(APIConstants.PET_ENDPOINT + "/{petId}");
}
```

### Usage Examples

#### Complete CRUD Workflow
```java
public class PetWorkflowTest extends BaseTest {
    
    @Test
    public void testCompletePetWorkflow() {
        PetClient petClient = new PetClient();
        
        // 1. Create a pet
        Pet newPet = TestDataBuilder.buildPetPayload();
        Response createResponse = petClient.createPet(newPet);
        Assert.assertEquals(createResponse.getStatusCode(), 200);
        
        long petId = createResponse.jsonPath().getLong("id");
        
        // 2. Get the pet
        Response getResponse = petClient.getPetById(petId);
        Assert.assertEquals(getResponse.getStatusCode(), 200);
        Assert.assertEquals(getResponse.jsonPath().getString("name"), newPet.getName());
        
        // 3. Update the pet
        newPet.setId(petId);
        newPet.setStatus("sold");
        Response updateResponse = petClient.updatePet(newPet);
        Assert.assertEquals(updateResponse.getStatusCode(), 200);
        
        // 4. Delete the pet
        Response deleteResponse = petClient.deletePet(petId);
        Assert.assertEquals(deleteResponse.getStatusCode(), 200);
    }
}
```

#### Error Handling
```java
@Test
public void testGetNonExistentPet() {
    PetClient petClient = new PetClient();
    
    // Try to get a pet that doesn't exist
    Response response = petClient.getPetById(999999L);
    
    // Should return 404
    Assert.assertEquals(response.getStatusCode(), 404);
}

@Test
public void testDeleteNonExistentPet() {
    PetClient petClient = new PetClient();
    
    // Try to delete a pet that doesn't exist
    Response response = petClient.deletePet(999999L);
    
    // Should return 404
    Assert.assertEquals(response.getStatusCode(), 404);
}
```

---

## UserClient

**Package**: `client`  
**Location**: `src/main/java/client/UserClient.java`  
**Purpose**: Handles User API operations for user management and authentication

### Overview

`UserClient` provides methods for user registration, authentication, profile management, and user-related operations in the Petstore API.

### Key Methods (Based on Common User API Patterns)

#### `createUser(User user)`

**Signature**: `@Step("Create a new user") public Response createUser(User user)`

**Description**: Creates a new user account in the system.

**Parameters**:
- `user` (User): The user object containing user details

**Returns**: `Response` - HTTP response from user creation

**HTTP Method**: POST  
**Endpoint**: `/user`

#### `getUserByUsername(String username)`

**Signature**: `@Step("Get user by username: {username}") public Response getUserByUsername(String username)`

**Description**: Retrieves user information by username.

**Parameters**:
- `username` (String): The username to retrieve

**Returns**: `Response` - HTTP response containing user details

**HTTP Method**: GET  
**Endpoint**: `/user/{username}`

#### `updateUser(String username, User user)`

**Signature**: `@Step("Update user: {username}") public Response updateUser(String username, User user)`

**Description**: Updates an existing user's information.

**Parameters**:
- `username` (String): The username to update
- `user` (User): The updated user information

**Returns**: `Response` - HTTP response from update operation

**HTTP Method**: PUT  
**Endpoint**: `/user/{username}`

#### `deleteUser(String username)`

**Signature**: `@Step("Delete user: {username}") public Response deleteUser(String username)`

**Description**: Deletes a user account from the system.

**Parameters**:
- `username` (String): The username to delete

**Returns**: `Response` - HTTP response from delete operation

**HTTP Method**: DELETE  
**Endpoint**: `/user/{username}`

#### `loginUser(String username, String password)`

**Signature**: `@Step("Login user: {username}") public Response loginUser(String username, String password)`

**Description**: Authenticates a user with username and password.

**Parameters**:
- `username` (String): The username for authentication
- `password` (String): The password for authentication

**Returns**: `Response` - HTTP response containing session token

**HTTP Method**: GET  
**Endpoint**: `/user/login`

#### `logoutUser()`

**Signature**: `@Step("Logout user") public Response logoutUser()`

**Description**: Logs out the current user session.

**Returns**: `Response` - HTTP response from logout operation

**HTTP Method**: GET  
**Endpoint**: `/user/logout`

### Usage Examples

#### User Registration and Login
```java
@Test
public void testUserRegistrationAndLogin() {
    UserClient userClient = new UserClient();
    
    // Create user
    User newUser = TestDataBuilder.buildUserPayload();
    Response createResponse = userClient.createUser(newUser);
    Assert.assertEquals(createResponse.getStatusCode(), 200);
    
    // Login
    Response loginResponse = userClient.loginUser(
        newUser.getUsername(), 
        newUser.getPassword()
    );
    Assert.assertEquals(loginResponse.getStatusCode(), 200);
    
    // Get user info
    Response getUserResponse = userClient.getUserByUsername(newUser.getUsername());
    Assert.assertEquals(getUserResponse.getStatusCode(), 200);
    
    // Logout
    Response logoutResponse = userClient.logoutUser();
    Assert.assertEquals(logoutResponse.getStatusCode(), 200);
    
    // Delete user
    Response deleteResponse = userClient.deleteUser(newUser.getUsername());
    Assert.assertEquals(deleteResponse.getStatusCode(), 200);
}
```

---

## StoreClient

**Package**: `client`  
**Location**: `src/main/java/client/StoreClient.java`  
**Purpose**: Handles Store API operations for inventory and order management

### Overview

`StoreClient` provides methods for managing store inventory, creating and managing orders, and accessing store-related information.

### Key Methods (Based on Common Store API Patterns)

#### `createOrder(Order order)`

**Signature**: `@Step("Create a new order") public Response createOrder(Order order)`

**Description**: Creates a new order in the store system.

**Parameters**:
- `order` (Order): The order object containing order details

**Returns**: `Response` - HTTP response from order creation

**HTTP Method**: POST  
**Endpoint**: `/store/order`

#### `getOrderById(long orderId)`

**Signature**: `@Step("Get order by id: {orderId}") public Response getOrderById(long orderId)`

**Description**: Retrieves order information by order ID.

**Parameters**:
- `orderId` (long): The unique identifier of the order

**Returns**: `Response` - HTTP response containing order details

**HTTP Method**: GET  
**Endpoint**: `/store/order/{orderId}`

#### `deleteOrder(long orderId)`

**Signature**: `@Step("Delete order by id: {orderId}") public Response deleteOrder(long orderId)`

**Description**: Deletes an order from the system.

**Parameters**:
- `orderId` (long): The unique identifier of the order to delete

**Returns**: `Response` - HTTP response from delete operation

**HTTP Method**: DELETE  
**Endpoint**: `/store/order/{orderId}`

#### `getInventory()`

**Signature**: `@Step("Get store inventory") public Response getInventory()`

**Description**: Retrieves the current store inventory.

**Returns**: `Response` - HTTP response containing inventory information

**HTTP Method**: GET  
**Endpoint**: `/store/inventory`

### Usage Examples

#### Order Management Workflow
```java
@Test
public void testOrderManagement() {
    StoreClient storeClient = new StoreClient();
    
    // Get inventory
    Response inventoryResponse = storeClient.getInventory();
    Assert.assertEquals(inventoryResponse.getStatusCode(), 200);
    
    // Create order
    Order newOrder = TestDataBuilder.buildOrderPayload();
    Response createResponse = storeClient.createOrder(newOrder);
    Assert.assertEquals(createResponse.getStatusCode(), 200);
    
    long orderId = createResponse.jsonPath().getLong("id");
    
    // Get order
    Response getOrderResponse = storeClient.getOrderById(orderId);
    Assert.assertEquals(getOrderResponse.getStatusCode(), 200);
    
    // Delete order
    Response deleteResponse = storeClient.deleteOrder(orderId);
    Assert.assertEquals(deleteResponse.getStatusCode(), 200);
}
```

## Client Class Best Practices

### 1. Error Handling
```java
public Response createPet(Pet petPayload) {
    try {
        return given()
                .spec(BaseAPI.getRequestSpec())
                .body(petPayload)
                .when()
                .post(APIConstants.PET_ENDPOINT);
    } catch (Exception e) {
        // Log error and rethrow
        System.err.println("Error creating pet: " + e.getMessage());
        throw e;
    }
}
```

### 2. Response Validation
```java
public Response createPet(Pet petPayload) {
    Response response = given()
            .spec(BaseAPI.getRequestSpec())
            .body(petPayload)
            .when()
            .post(APIConstants.PET_ENDPOINT);
    
    // Basic validation
    if (response.getStatusCode() >= 400) {
        throw new RuntimeException("Pet creation failed: " + response.getStatusLine());
    }
    
    return response;
}
```

### 3. Parameter Validation
```java
public Response getPetById(long petId) {
    if (petId <= 0) {
        throw new IllegalArgumentException("Pet ID must be positive");
    }
    
    return given()
            .spec(BaseAPI.getRequestSpec())
            .pathParam("petId", petId)
            .when()
            .get(APIConstants.PET_ENDPOINT + "/{petId}");
}
```

### 4. Logging Enhancement
```java
@Step("Create a new pet with name: {petPayload.name}")
public Response createPet(Pet petPayload) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .body(petPayload)
            .when()
            .post(APIConstants.PET_ENDPOINT)
            .then()
            .log().ifError()  // Log only on error
            .extract()
            .response();
}
```

!!! success "Client Classes Mastery"
    Understanding these client classes will enable you to effectively interact with all API endpoints and build comprehensive test scenarios.

!!! tip "Extension Guidelines"
    When adding new client methods, follow the established patterns: use @Step annotations, proper parameter validation, and consistent error handling.
