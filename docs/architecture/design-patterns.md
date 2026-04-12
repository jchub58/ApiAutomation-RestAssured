# Design Patterns

This document explains the design patterns used in the RestAssured API Automation Framework and how they contribute to maintainability and scalability.

## Overview

The framework implements several well-established design patterns to ensure clean, maintainable, and extensible code. Each pattern serves a specific purpose in the overall architecture.

## 1. Builder Pattern

### Usage in Request Specification

**Location**: `BaseAPI.getRequestSpec()`

The framework uses the Builder pattern extensively through RestAssured's `RequestSpecBuilder` and `ResponseSpecBuilder`:

```java
public static RequestSpecification getRequestSpec() {
    return new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getProperty("baseUrl"))
            .setContentType(ContentType.JSON)
            .addFilter(new AllureRestAssured())
            .addFilter(new RequestLoggingFilter())
            .addFilter(new ResponseLoggingFilter())
            .build();
}
```

### Benefits
- **Fluent Interface**: Chain method calls for readability
- **Immutable Objects**: Each build step creates a new specification
- **Flexible Configuration**: Easy to add or remove configuration options

### Custom Builder Example

```java
public class PetRequestBuilder {
    private Pet pet;
    private Map<String, Object> headers = new HashMap<>();
    private Map<String, Object> queryParams = new HashMap<>();

    public PetRequestBuilder withPet(Pet pet) {
        this.pet = pet;
        return this;
    }

    public PetRequestBuilder withHeader(String key, String value) {
        this.headers.put(key, value);
        return this;
    }

    public PetRequestBuilder withQueryParam(String key, String value) {
        this.queryParams.put(key, value);
        return this;
    }

    public RequestSpecification build() {
        RequestSpecification spec = given()
                .spec(BaseAPI.getRequestSpec())
                .body(pet);

        for (Map.Entry<String, Object> header : headers.entrySet()) {
            spec = spec.header(header.getKey(), header.getValue());
        }

        for (Map.Entry<String, Object> param : queryParams.entrySet()) {
            spec = spec.queryParam(param.getKey(), param.getValue());
        }

        return spec;
    }
}
```

## 2. Factory Pattern

### Usage in Test Data Creation

**Location**: `TestDataBuilder` and `RandomDataGenerator`

The framework uses the Factory pattern to create test data objects:

```java
public class TestDataBuilder {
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
    
    public static User buildUserPayload() {
        // Similar factory method for User objects
    }
}
```

### Benefits
- **Centralized Creation**: One place to create test objects
- **Consistent Data**: Ensures all test data follows the same structure
- **Easy Maintenance**: Changes to data structure only require updates in one place

### Abstract Factory Example

```java
public interface TestDataFactory {
    Pet createPet();
    User createUser();
    Order createOrder();
}

public class ValidDataFactory implements TestDataFactory {
    @Override
    public Pet createPet() {
        return TestDataBuilder.buildPetPayload();
    }
    
    @Override
    public User createUser() {
        return TestDataBuilder.buildUserPayload();
    }
    
    @Override
    public Order createOrder() {
        return TestDataBuilder.buildOrderPayload();
    }
}

public class InvalidDataFactory implements TestDataFactory {
    @Override
    public Pet createPet() {
        Pet pet = new Pet();
        pet.setId(-1);  // Invalid ID
        pet.setName("");  // Empty name
        return pet;
    }
    
    // Other invalid data implementations
}
```

## 3. Template Method Pattern

### Usage in Base Test Class

**Location**: `BaseTest`

The Template Method pattern is used in the base test class to define the skeleton of test execution:

```java
public abstract class BaseTest {
    
    @BeforeSuite
    public final void setupSuite() {
        // Template method defining setup sequence
        configureRestAssured();
        initializeTestData();
        setupLogging();
    }
    
    private void configureRestAssured() {
        RestAssured.requestSpecification = BaseAPI.getRequestSpec();
        RestAssured.responseSpecification = BaseAPI.getResponseSpec();
    }
    
    protected void initializeTestData() {
        // Default implementation - can be overridden
    }
    
    protected void setupLogging() {
        // Default implementation - can be overridden
    }
    
    // Abstract methods to be implemented by subclasses
    protected abstract void setupTestSpecific();
}
```

### Benefits
- **Consistent Structure**: All tests follow the same setup pattern
- **Code Reuse**: Common setup logic is shared
- **Extensibility**: Subclasses can customize specific steps

## 4. Singleton Pattern

### Usage in Configuration Management

**Location**: `ConfigReader`

The framework uses the Singleton pattern for configuration management:

```java
public class ConfigReader {
    private static Properties properties;
    private static ConfigReader instance;

    private ConfigReader() {
        // Private constructor
    }

    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
            loadProperties();
        }
        return instance;
    }

    private static void loadProperties() {
        try {
            properties = new Properties();
            FileInputStream file = new FileInputStream("src/main/resources/config.properties");
            properties.load(file);
        } catch (IOException e) {
            throw new RuntimeException("Could not load config.properties file");
        }
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }
}
```

### Benefits
- **Single Instance**: Ensures only one configuration instance exists
- **Global Access**: Provides a single point of access to configuration
- **Lazy Loading**: Configuration is loaded only when needed

## 5. Facade Pattern

### Usage in Client Classes

**Location**: `PetClient`, `UserClient`, `StoreClient`

The client classes act as facades, simplifying the complexity of API interactions:

```java
public class PetClient {
    // Facade that hides the complexity of RestAssured operations
    
    public Response createPet(Pet petPayload) {
        // Simplified interface hiding complex request building
        return given()
                .spec(BaseAPI.getRequestSpec())
                .body(petPayload)
                .when()
                .post(APIConstants.PET_ENDPOINT);
    }
    
    public Response getPetById(long petId) {
        // Simple method hiding path parameter handling
        return given()
                .spec(BaseAPI.getRequestSpec())
                .pathParam("petId", petId)
                .when()
                .get(APIConstants.PET_ENDPOINT + "/{petId}");
    }
}
```

### Benefits
- **Simplified Interface**: Provides easy-to-use methods
- **Hides Complexity**: Abstracts away RestAssured details
- **Consistent API**: Uniform interface across different clients

## 6. Strategy Pattern

### Usage in Data Generation

**Location**: `RandomDataGenerator`

The Strategy pattern can be used for different data generation strategies:

```java
public interface DataGenerationStrategy {
    String generatePetName();
    String generateStatus();
    long generateId();
}

public class RealisticDataStrategy implements DataGenerationStrategy {
    @Override
    public String generatePetName() {
        String[] names = {"Buddy", "Max", "Charlie", "Rocky", "Bella"};
        return names[new Random().nextInt(names.length)];
    }
    
    @Override
    public String generateStatus() {
        String[] statuses = {"available", "pending", "sold"};
        return statuses[new Random().nextInt(statuses.length)];
    }
    
    @Override
    public long generateId() {
        return new Random().nextLong() % 1000000;
    }
}

public class EdgeCaseDataStrategy implements DataGenerationStrategy {
    @Override
    public String generatePetName() {
        // Generate edge case names (empty, very long, special chars)
        return "";
    }
    
    // Other edge case implementations
}

public class RandomDataGenerator {
    private DataGenerationStrategy strategy;
    
    public RandomDataGenerator(DataGenerationStrategy strategy) {
        this.strategy = strategy;
    }
    
    public String generatePetName() {
        return strategy.generatePetName();
    }
}
```

## 7. Observer Pattern

### Usage in Test Reporting

**Location**: Allure Integration

The framework uses the Observer pattern through Allure's annotation system:

```java
@Step("Create a new pet")
public Response createPet(Pet petPayload) {
    // Allure observes and reports this step
    return given()
            .spec(BaseAPI.getRequestSpec())
            .body(petPayload)
            .when()
            .post(APIConstants.PET_ENDPOINT);
}
```

### Custom Observer Example

```java
public interface TestExecutionObserver {
    void onTestStart(String testName);
    void onTestSuccess(String testName);
    void onTestFailure(String testName, Exception error);
    void onTestFinish(String testName);
}

public class LoggingObserver implements TestExecutionObserver {
    @Override
    public void onTestStart(String testName) {
        System.out.println("Starting test: " + testName);
    }
    
    @Override
    public void onTestSuccess(String testName) {
        System.out.println("Test passed: " + testName);
    }
    
    @Override
    public void onTestFailure(String testName, Exception error) {
        System.err.println("Test failed: " + testName + " - " + error.getMessage());
    }
    
    @Override
    public void onTestFinish(String testName) {
        System.out.println("Test finished: " + testName);
    }
}
```

## 8. Decorator Pattern

### Usage in Request Enhancement

The framework can use the Decorator pattern to enhance requests:

```java
public interface RequestDecorator {
    RequestSpecification decorate(RequestSpecification spec);
}

public class AuthenticationDecorator implements RequestDecorator {
    private String token;
    
    public AuthenticationDecorator(String token) {
        this.token = token;
    }
    
    @Override
    public RequestSpecification decorate(RequestSpecification spec) {
        return spec.header("Authorization", "Bearer " + token);
    }
}

public class LoggingDecorator implements RequestDecorator {
    @Override
    public RequestSpecification decorate(RequestSpecification spec) {
        return spec.log().all();
    }
}

// Usage
RequestSpecification spec = BaseAPI.getRequestSpec();
spec = new AuthenticationDecorator(token).decorate(spec);
spec = new LoggingDecorator().decorate(spec);
```

## 9. Chain of Responsibility Pattern

### Usage in Request Processing

The framework can implement Chain of Responsibility for request processing:

```java
public abstract class RequestHandler {
    protected RequestHandler nextHandler;
    
    public void setNext(RequestHandler handler) {
        this.nextHandler = handler;
    }
    
    public abstract Response handle(RequestSpecification request);
}

public class ValidationHandler extends RequestHandler {
    @Override
    public Response handle(RequestSpecification request) {
        // Validate request
        if (nextHandler != null) {
            return nextHandler.handle(request);
        }
        return null;
    }
}

public class AuthenticationHandler extends RequestHandler {
    @Override
    public Response handle(RequestSpecification request) {
        // Add authentication
        RequestSpecification authRequest = request.header("Auth", "token");
        if (nextHandler != null) {
            return nextHandler.handle(authRequest);
        }
        return null;
    }
}
```

## 10. Data Transfer Object (DTO) Pattern

### Usage in Model Classes

**Location**: `models` package

The framework uses DTOs to represent API data:

```java
public class Pet {
    private long id;
    private Category category;
    private String name;
    private List<String> photoUrls;
    private List<Tag> tags;
    private String status;
    
    // Constructors, getters, setters
    
    // DTO methods for conversion
    public static Pet fromResponse(Response response) {
        return response.as(Pet.class);
    }
    
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("status", status);
        // Add other fields
        return map;
    }
}
```

## Benefits of Design Patterns

### 1. **Maintainability**
- Clear separation of concerns
- Easy to locate and modify specific functionality
- Reduced code duplication

### 2. **Extensibility**
- Easy to add new features without modifying existing code
- Pluggable components for different requirements
- Support for new API endpoints and data types

### 3. **Testability**
- Isolated components for unit testing
- Mock-friendly interfaces
- Clear dependencies for test setup

### 4. **Reusability**
- Common patterns can be reused across projects
- Standardized approaches to common problems
- Reduced development time for new features

## Pattern Interactions

```mermaid
graph TD
    A[Test Class] --> B[Client Class - Facade]
    B --> C[BaseAPI - Builder]
    C --> D[ConfigReader - Singleton]
    
    A --> E[TestDataBuilder - Factory]
    E --> F[RandomDataGenerator - Strategy]
    
    G[Allure - Observer] --> A
    H[Model Classes - DTO] --> A
    H --> B
    
    style A fill:#e1f5fe
    style B fill:#f3e5f5
    style C fill:#e8f5e8
    style D fill:#fff3e0
    style E fill:#ffebee
    style F fill:#fce4ec
    style G fill:#f1f8e9
    style H fill:#e0f2f1
```

## Best Practices

### 1. **Choose the Right Pattern**
- Understand the problem before applying a pattern
- Don't over-engineer simple solutions
- Consider the long-term maintenance impact

### 2. **Follow Pattern Conventions**
- Use standard naming conventions
- Implement all required methods/properties
- Document the pattern's purpose and usage

### 3. **Keep Patterns Simple**
- Avoid combining multiple patterns in one class
- Focus on single responsibility
- Maintain clear interfaces

### 4. **Document Pattern Usage**
- Explain why a pattern was chosen
- Provide usage examples
- Document any customizations

!!! success "Design Patterns Mastery"
    Understanding these design patterns will help you extend and maintain the framework effectively.

!!! tip "Pattern Selection"
    When adding new functionality, consider which pattern best fits the requirements and follow the established conventions.
