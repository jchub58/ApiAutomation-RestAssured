# Core Components

This document provides detailed information about the core components of the RestAssured API Automation Framework.

## 🏗️ Base Components

### BaseAPI

**Location**: `src/main/java/base/BaseAPI.java`

**Purpose**: Central configuration for RestAssured specifications, providing consistent request and response handling across all API calls.

#### Key Methods

```java
public static RequestSpecification getRequestSpec() {
    return new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getProperty("baseUrl"))
            .setContentType(ContentType.JSON)
            .addFilter(new AllureRestAssured())     // Allure reporting
            .addFilter(new RequestLoggingFilter())  // Console logging
            .addFilter(new ResponseLoggingFilter()) // Console logging
            .build();
}

public static ResponseSpecification getResponseSpec() {
    return new ResponseSpecBuilder()
            .expectContentType(ContentType.JSON)
            .build();
}
```

#### Features
- **Consistent Configuration**: All API calls use the same base configuration
- **Logging Integration**: Automatic logging to console and Allure reports
- **Content Type Management**: Standardized JSON content type
- **Base URL Management**: Centralized base URL configuration

#### Usage Example
```java
// In client classes
Response response = given()
        .spec(BaseAPI.getRequestSpec())  // Use common specification
        .body(petPayload)
        .when()
        .post("/pet");
```

### BaseTest

**Location**: `src/main/java/base/BaseTest.java`

**Purpose**: Base class for all test classes, providing common setup and configuration for test execution.

#### Key Methods

```java
@BeforeSuite
public void setupSuite() {
    // Initialize specifications before tests run
    RestAssured.requestSpecification = BaseAPI.getRequestSpec();
    RestAssured.responseSpecification = BaseAPI.getResponseSpec();
}
```

#### Features
- **Global Setup**: Configures RestAssured for all tests
- **Specification Initialization**: Sets up request/response specifications
- **Test Suite Management**: Runs before all test classes

#### Usage Example
```java
public class PetTests extends BaseTest {
    // All test methods inherit BaseTest setup
    @Test
    public void testCreatePet() {
        // RestAssured is already configured
        Response response = given()
                .body(petPayload)
                .when()
                .post("/pet");
    }
}
```

## 🤝 Client Components

### PetClient

**Location**: `src/main/java/client/PetClient.java`

**Purpose**: Handles all Pet API operations, providing a clean interface for pet-related API calls.

#### Key Methods

```java
@Step("Create a new pet")
public Response createPet(Pet petPayload) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .body(petPayload)
            .when()
            .post(APIConstants.PET_ENDPOINT);
}

@Step("Get pet by id: {petId}")
public Response getPetById(long petId) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .pathParam("petId", petId)
            .when()
            .get(APIConstants.PET_ENDPOINT + "/{petId}");
}

@Step("Update an existing pet")
public Response updatePet(Pet petPayload) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .body(petPayload)
            .when()
            .put(APIConstants.PET_ENDPOINT);
}

@Step("Delete pet by id: {petId}")
public Response deletePet(long petId) {
    return given()
            .spec(BaseAPI.getRequestSpec())
            .pathParam("petId", petId)
            .when()
            .delete(APIConstants.PET_ENDPOINT + "/{petId}");
}
```

#### Features
- **CRUD Operations**: Complete Create, Read, Update, Delete operations
- **Allure Integration**: Automatic step reporting
- **Path Parameters**: Dynamic parameter handling
- **Consistent Error Handling**: Standardized response handling

#### Usage Example
```java
PetClient petClient = new PetClient();

// Create a pet
Response createResponse = petClient.createPet(petPayload);

// Get a pet
Response getResponse = petClient.getPetById(petId);

// Update a pet
Response updateResponse = petClient.updatePet(updatedPet);

// Delete a pet
Response deleteResponse = petClient.deletePet(petId);
```

### UserClient

**Location**: `src/main/java/client/UserClient.java`

**Purpose**: Manages User API operations for user authentication, registration, and management.

#### Key Operations
- User registration and login
- User profile management
- User logout and deletion

### StoreClient

**Location**: `src/main/java/client/StoreClient.java`

**Purpose**: Handles Store API operations for inventory and order management.

#### Key Operations
- Order creation and management
- Inventory management
- Store statistics

## 📊 Model Components

### Pet

**Location**: `src/main/java/models/Pet.java`

**Purpose**: Represents the Pet data structure for API requests and responses.

#### Class Structure

```java
public class Pet {
    private long id;
    private Category category;
    private String name;
    private List<String> photoUrls;
    private List<Tag> tags;
    private String status;
    
    // Constructors
    public Pet() {}
    
    public Pet(long id, Category category, String name, 
               List<String> photoUrls, List<Tag> tags, String status) {
        // Constructor implementation
    }
    
    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    // ... other getters and setters
}
```

#### Features
- **POJO Design**: Plain Old Java Object for JSON mapping
- **Jackson Integration**: Automatic JSON serialization/deserialization
- **Type Safety**: Strong typing for all fields
- **Validation Ready**: Structure supports validation annotations

#### Usage Example
```java
// Create a new pet
Pet pet = new Pet();
pet.setId(12345L);
pet.setName("Buddy");
pet.setStatus("available");

// Set category
Category category = new Category();
category.setId(1L);
category.setName("Dogs");
pet.setCategory(category);

// Set photo URLs
List<String> photoUrls = Arrays.asList("url1", "url2");
pet.setPhotoUrls(photoUrls);
```

### Other Models

#### Category
- Represents pet categories
- Contains id and name fields

#### Tag
- Represents pet tags
- Contains id and name fields

#### User
- Represents user data
- Contains user profile information

#### Order
- Represents order data
- Contains order details and status

## 🛠️ Utility Components

### ConfigReader

**Location**: `src/main/java/utils/ConfigReader.java`

**Purpose**: Reads and manages configuration properties from external files.

#### Key Methods

```java
public static String getProperty(String key) {
    return properties.getProperty(key);
}

// Static initialization block
static {
    try {
        properties = new Properties();
        FileInputStream file = new FileInputStream("src/main/resources/config.properties");
        properties.load(file);
    } catch (IOException e) {
        e.printStackTrace();
        throw new RuntimeException("Could not load config.properties file");
    }
}
```

#### Features
- **Static Loading**: Configuration loaded once at startup
- **Error Handling**: Graceful handling of missing files
- **Centralized Access**: Single point for configuration access
- **Type Safety**: Returns strings, with conversion in calling code

#### Usage Example
```java
String baseUrl = ConfigReader.getProperty("baseUrl");
String timeout = ConfigReader.getProperty("timeout");

// Convert to appropriate types
int timeoutInt = Integer.parseInt(timeout);
```

### APIConstants

**Location**: `src/main/java/utils/APIConstants.java`

**Purpose**: Stores API endpoints and other constants in a centralized location.

#### Example Constants

```java
public class APIConstants {
    // Endpoints
    public static final String PET_ENDPOINT = "/pet";
    public static final String USER_ENDPOINT = "/user";
    public static final String STORE_ENDPOINT = "/store";
    
    // Status values
    public static final String STATUS_AVAILABLE = "available";
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_SOLD = "sold";
}
```

#### Features
- **Centralized Management**: All endpoints in one place
- **Consistency**: Prevents hardcoded strings throughout code
- **Easy Maintenance**: Update endpoints in one location
- **Type Safety**: Compile-time checking of constants

### TestDataBuilder

**Location**: `src/main/java/utils/TestDataBuilder.java`

**Purpose**: Creates test data objects for use in tests, providing realistic and consistent data.

#### Key Methods

```java
public static Pet buildPetPayload() {
    Pet pet = new Pet();
    pet.setId(RandomDataGenerator.generateRandomId());
    pet.setName(RandomDataGenerator.generateRandomPetName());
    pet.setStatus(RandomDataGenerator.generateRandomStatus());
    
    // Set category
    Category category = new Category();
    category.setId(RandomDataGenerator.generateRandomId());
    category.setName("Dogs");
    pet.setCategory(category);
    
    // Set photo URLs
    pet.setPhotoUrls(Arrays.asList("photo1.jpg", "photo2.jpg"));
    
    return pet;
}
```

#### Features
- **Realistic Data**: Generates meaningful test data
- **Randomization**: Creates unique data for each test run
- **Consistency**: Maintains data structure integrity
- **Extensibility**: Easy to add new data builders

### RandomDataGenerator

**Location**: `src/main/java/utils/RandomDataGenerator.java`

**Purpose**: Generates random data for testing purposes, ensuring test data uniqueness.

#### Key Methods

```java
public static long generateRandomId() {
    return new Random().nextLong() % 1000000;
}

public static String generateRandomPetName() {
    String[] names = {"Buddy", "Max", "Charlie", "Rocky", "Bella"};
    return names[new Random().nextInt(names.length)];
}

public static String generateRandomStatus() {
    String[] statuses = {"available", "pending", "sold"};
    return statuses[new Random().nextInt(statuses.length)];
}
```

#### Features
- **Variety**: Multiple data generation methods
- **Realism**: Generates realistic test data
- **Uniqueness**: Randomized data prevents conflicts
- **Customization**: Easy to modify data sets

## 🔄 Component Interactions

### Request Flow

```mermaid
sequenceDiagram
    participant T as Test Class
    participant C as Client Class
    participant B as BaseAPI
    participant R as RestAssured
    participant API as Target API

    T->>C: client.createPet(pet)
    C->>B: BaseAPI.getRequestSpec()
    B->>R: RequestSpecification
    C->>R: given().spec().body().when().post()
    R->>API: HTTP POST /pet
    API->>R: HTTP Response
    R->>C: Response object
    C->>T: Response object
```

### Data Flow

```mermaid
graph LR
    A[TestDataBuilder] --> B[Model Objects]
    B --> C[Client Classes]
    C --> D[BaseAPI]
    D --> E[RestAssured]
    
    F[ConfigReader] --> D
    G[APIConstants] --> C
    
    style A fill:#e1f5fe
    style B fill:#f3e5f5
    style C fill:#e8f5e8
    style D fill:#fff3e0
    style E fill:#ffebee
```

## 🎯 Best Practices

### Using Base Components
1. **Always extend BaseTest** for test classes
2. **Use BaseAPI.getRequestSpec()** for consistent requests
3. **Follow naming conventions** for new components

### Client Development
1. **Create separate clients** for each API domain
2. **Use @Step annotations** for Allure reporting
3. **Handle errors gracefully** in client methods

### Model Design
1. **Keep models simple** POJOs
2. **Use proper data types** for all fields
3. **Add validation annotations** when needed

### Utility Usage
1. **Centralize constants** in APIConstants
2. **Use TestDataBuilder** for consistent test data
3. **Handle configuration** through ConfigReader

!!! success "Component Understanding"
    Understanding these core components will help you effectively use and extend the framework for your API testing needs.

!!! tip "Extension Guide"
    When adding new functionality, follow the established patterns in these core components to maintain consistency and reliability.
