# Base Classes API Reference

This document provides detailed API reference for the base classes in the RestAssured framework.

## BaseAPI

**Package**: `base`  
**Location**: `src/main/java/base/BaseAPI.java`  
**Purpose**: Provides centralized configuration for RestAssured specifications

### Overview

`BaseAPI` is a utility class that creates and manages RequestSpecification and ResponseSpecification objects used throughout the framework. It ensures consistent configuration across all API calls.

### Methods

#### `getRequestSpec()`

**Signature**: `public static RequestSpecification getRequestSpec()`

**Description**: Creates and returns a RequestSpecification with common configuration applied.

**Returns**: `RequestSpecification` - Configured request specification

**Configuration Applied**:
- Base URI from `config.properties`
- Content-Type: JSON
- AllureRestAssured filter for reporting
- RequestLoggingFilter for console logging
- ResponseLoggingFilter for console logging

**Example Usage**:
```java
// In client classes
Response response = given()
        .spec(BaseAPI.getRequestSpec())
        .body(petPayload)
        .when()
        .post("/pet");
```

**Implementation Details**:
```java
public static RequestSpecification getRequestSpec() {
    return new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getProperty("baseUrl"))
            .setContentType(ContentType.JSON)
            .addFilter(new AllureRestAssured())     // Log to Allure report
            .addFilter(new RequestLoggingFilter())  // Log to console
            .addFilter(new ResponseLoggingFilter()) // Log to console
            .build();
}
```

#### `getResponseSpec()`

**Signature**: `public static ResponseSpecification getResponseSpec()`

**Description**: Creates and returns a ResponseSpecification with common response validation rules.

**Returns**: `ResponseSpecification` - Configured response specification

**Configuration Applied**:
- Expected Content-Type: JSON

**Example Usage**:
```java
// Can be used for additional response validation
Response response = given()
        .spec(BaseAPI.getRequestSpec())
        .when()
        .get("/pet/12345")
        .then()
        .spec(BaseAPI.getResponseSpec())
        .extract()
        .response();
```

**Implementation Details**:
```java
public static ResponseSpecification getResponseSpec() {
    return new ResponseSpecBuilder()
            .expectContentType(ContentType.JSON)
            .build();
}
```

### Dependencies

- `io.restassured.builder.RequestSpecBuilder`
- `io.restassured.builder.ResponseSpecBuilder`
- `io.restassured.filter.log.RequestLoggingFilter`
- `io.restassured.filter.log.ResponseLoggingFilter`
- `io.restassured.http.ContentType`
- `io.restassured.specification.RequestSpecification`
- `io.restassured.specification.ResponseSpecification`
- `io.qameta.allure.restassured.AllureRestAssured`
- `utils.ConfigReader`

### Usage Patterns

#### Standard API Call
```java
public Response createPet(Pet pet) {
    return given()
            .spec(BaseAPI.getRequestSpec())  // Apply base configuration
            .body(pet)                       // Add request body
            .when()
            .post("/pet");                   // Make API call
}
```

#### With Additional Headers
```java
public Response createPetWithAuth(Pet pet, String token) {
    return given()
            .spec(BaseAPI.getRequestSpec())  // Apply base configuration
            .header("Authorization", "Bearer " + token)  // Add auth
            .body(pet)                       // Add request body
            .when()
            .post("/pet");                   // Make API call
}
```

#### With Path Parameters
```java
public Response getPetById(long petId) {
    return given()
            .spec(BaseAPI.getRequestSpec())  // Apply base configuration
            .pathParam("petId", petId)       // Add path parameter
            .when()
            .get("/pet/{petId}");             // Make API call
}
```

### Best Practices

1. **Always Use `getRequestSpec()`**: Ensure consistent configuration across all API calls
2. **Don't Duplicate Configuration**: Avoid setting base URI, content type, etc. in individual calls
3. **Extend When Needed**: Add additional headers or parameters after getting the base spec
4. **Use `getResponseSpec()`**: For additional response validation when needed

### Customization Examples

#### Adding Custom Headers
```java
public static RequestSpecification getRequestSpecWithCustomHeaders() {
    return new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getProperty("baseUrl"))
            .setContentType(ContentType.JSON)
            .addHeader("User-Agent", "API-Automation-Framework/1.0")
            .addHeader("Accept-Language", "en-US")
            .addFilter(new AllureRestAssured())
            .addFilter(new RequestLoggingFilter())
            .addFilter(new ResponseLoggingFilter())
            .build();
}
```

#### With Authentication
```java
public static RequestSpecification getRequestSpecWithAuth() {
    String username = ConfigReader.getProperty("api.username");
    String password = ConfigReader.getProperty("api.password");
    
    return new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getProperty("baseUrl"))
            .setContentType(ContentType.JSON)
            .setAuth(RestAssured.basic(username, password))
            .addFilter(new AllureRestAssured())
            .addFilter(new RequestLoggingFilter())
            .addFilter(new ResponseLoggingFilter())
            .build();
}
```

#### With Proxy Configuration
```java
public static RequestSpecification getRequestSpecWithProxy() {
    return new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getProperty("baseUrl"))
            .setContentType(ContentType.JSON)
            .setProxy("proxy.company.com", 8080)
            .addFilter(new AllureRestAssured())
            .addFilter(new RequestLoggingFilter())
            .addFilter(new ResponseLoggingFilter())
            .build();
}
```

---

## BaseTest

**Package**: `base`  
**Location**: `src/main/java/base/BaseTest.java`  
**Purpose**: Base class for all test classes providing global setup and configuration

### Overview

`BaseTest` is an abstract base class that all test classes should extend. It provides global setup for RestAssured specifications and ensures consistent test environment configuration.

### Methods

#### `setupSuite()`

**Signature**: `@BeforeSuite public void setupSuite()`

**Description**: Sets up RestAssured specifications before any tests run.

**Annotations**: `@BeforeSuite` - Runs once before all tests in the suite

**Configuration Applied**:
- Sets global `RestAssured.requestSpecification`
- Sets global `RestAssured.responseSpecification`

**Implementation Details**:
```java
@BeforeSuite
public void setupSuite() {
    // Initialize specifications before tests run
    RestAssured.requestSpecification = BaseAPI.getRequestSpec();
    RestAssured.responseSpecification = BaseAPI.getResponseSpec();
}
```

### Dependencies

- `io.restassured.RestAssured`
- `org.testng.annotations.BeforeSuite`
- `utils.ConfigReader`

### Usage Patterns

#### Extending BaseTest
```java
public class PetTests extends BaseTest {
    
    private PetClient petClient;
    
    @BeforeClass
    public void setup() {
        petClient = new PetClient();
        // RestAssured is already configured by BaseTest
    }
    
    @Test
    public void testCreatePet() {
        // Can directly use RestAssured without setup
        Response response = given()
                .body(petPayload)
                .when()
                .post("/pet");
    }
}
```

#### With TestNG Parameters
```java
public class PetTests extends BaseTest {
    
    @Parameters({"environment"})
    @BeforeClass
    public void setup(String environment) {
        // Use environment parameter
        System.out.println("Running tests in: " + environment);
    }
}
```

### Lifecycle

```mermaid
graph TD
    A[BaseTest.setupSuite] --> B[PetTests.setup]
    B --> C[testCreatePet]
    C --> D[testGetPetById]
    D --> E[testUpdatePet]
    E --> F[testDeletePet]
    
    style A fill:#e1f5fe
    style B fill:#f3e5f5
    style C fill:#e8f5e8
    style D fill:#e8f5e8
    style E fill:#e8f5e8
    style F fill:#e8f5e8
```

### Best Practices

1. **Always Extend BaseTest**: Ensure consistent setup across all test classes
2. **Don't Override setupSuite()**: Avoid changing global setup unless absolutely necessary
3. **Use @BeforeClass for Test-Specific Setup**: Keep test-specific setup separate
4. **Leverage Global Configuration**: Take advantage of pre-configured RestAssured

### Advanced Usage

#### Custom BaseTest with Additional Setup
```java
public abstract class BaseTest {
    
    @BeforeSuite
    public void setupSuite() {
        // Standard setup
        RestAssured.requestSpecification = BaseAPI.getRequestSpec();
        RestAssured.responseSpecification = BaseAPI.getResponseSpec();
        
        // Additional setup
        setupLogging();
        setupReporting();
    }
    
    private void setupLogging() {
        // Custom logging setup
    }
    
    private void setupReporting() {
        // Custom reporting setup
    }
}
```

#### BaseTest with Test Data Setup
```java
public abstract class BaseTest {
    
    protected static TestData testData;
    
    @BeforeSuite
    public void setupSuite() {
        RestAssured.requestSpecification = BaseAPI.getRequestSpec();
        RestAssured.responseSpecification = BaseAPI.getResponseSpec();
        
        // Initialize test data
        testData = new TestData();
    }
}
```

### Integration with TestNG

#### Suite Configuration
```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="API Test Suite">
    <test name="Pet Tests">
        <classes>
            <class name="tests.PetTests"/>  <!-- Extends BaseTest -->
        </classes>
    </test>
</suite>
```

#### Parallel Execution
```xml
<suite name="API Test Suite" parallel="tests" thread-count="3">
    <!-- BaseTest.setupSuite runs once per suite -->
    <!-- Each test class runs in parallel -->
</suite>
```

### Troubleshooting

#### Common Issues

1. **RestAssured Not Configured**
   - Ensure test class extends BaseTest
   - Check that @BeforeSuite is properly configured

2. **Configuration Not Applied**
   - Verify ConfigReader is working correctly
   - Check config.properties file exists and is readable

3. **Parallel Execution Issues**
   - Ensure thread-safe configuration
   - Avoid shared mutable state in BaseTest

#### Debugging Tips

1. **Add Logging to setupSuite()**
```java
@BeforeSuite
public void setupSuite() {
    System.out.println("Setting up RestAssured specifications...");
    RestAssured.requestSpecification = BaseAPI.getRequestSpec();
    RestAssured.responseSpecification = BaseAPI.getResponseSpec();
    System.out.println("RestAssured setup complete");
}
```

2. **Verify Configuration**
```java
@BeforeSuite
public void setupSuite() {
    String baseUrl = ConfigReader.getProperty("baseUrl");
    System.out.println("Base URL: " + baseUrl);
    // Rest of setup
}
```

!!! success "Base Classes Mastery"
    Understanding these base classes is essential for effective framework usage. They provide the foundation for consistent and maintainable API tests.

!!! tip "Extension Guidelines"
    When extending base classes, maintain the existing patterns and ensure backward compatibility with existing tests.
