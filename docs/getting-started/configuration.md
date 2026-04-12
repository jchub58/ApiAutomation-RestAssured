# Configuration Guide

This guide covers the configuration options available in the RestAssured API Automation Framework.

## 📁 Configuration Files

### Main Configuration: `config.properties`

Located at `src/main/resources/config.properties`, this file contains the main framework settings.

```properties
# API Configuration
baseUrl=https://petstore.swagger.io/v2
timeout=10

# Future configuration options can be added here
# authentication.type=basic
# authentication.username=testuser
# authentication.password=testpass
# logging.level=info
# retry.count=3
```

### Test Configuration: `testng.xml`

Located at the project root, this file controls test execution parameters.

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Petstore API Test Suite" parallel="tests" thread-count="3">
    <parameter name="environment" value="test"/>
    
    <test name="Pet API Tests">
        <classes>
            <class name="tests.PetTests"/>
        </classes>
    </test>
    
    <test name="User API Tests">
        <classes>
            <class name="tests.UserTests"/>
        </classes>
    </test>
    
    <test name="Store API Tests">
        <classes>
            <class name="tests.StoreTests"/>
        </classes>
    </test>
</suite>
```

## ⚙️ Configuration Options

### Base URL Configuration

The `baseUrl` parameter in `config.properties` sets the default API endpoint:

```properties
# Production Environment
baseUrl=https://petstore.swagger.io/v2

# Development Environment
baseUrl=https://dev-petstore.example.com/v2

# Local Environment
baseUrl=http://localhost:8080/v2
```

### Timeout Configuration

Set request timeout in seconds:

```properties
timeout=10  # 10 seconds timeout
```

### Environment-Specific Configuration

You can create multiple configuration files for different environments:

#### `config-dev.properties`
```properties
baseUrl=https://dev-petstore.example.com/v2
timeout=15
logging.level=debug
```

#### `config-prod.properties`
```properties
baseUrl=https://petstore.swagger.io/v2
timeout=10
logging.level=warn
```

#### `config-local.properties`
```properties
baseUrl=http://localhost:8080/v2
timeout=30
logging.level=debug
```

## 🔧 Dynamic Configuration

### Using Environment Variables

You can override configuration using environment variables:

```bash
# Set environment variable
export API_BASE_URL=https://custom-environment.com/v2

# Run tests
mvn test
```

### Using Maven Profiles

Add profiles to `pom.xml` for environment-specific configurations:

```xml
<profiles>
    <profile>
        <id>dev</id>
        <properties>
            <env.config>dev</env.config>
        </properties>
    </profile>
    <profile>
        <id>prod</id>
        <properties>
            <env.config>prod</env.config>
        </properties>
    </profile>
</profiles>
```

Run with specific profile:
```bash
mvn test -Pdev
```

## 📊 Logging Configuration

### RestAssured Logging

The framework includes comprehensive logging through `BaseAPI`:

```java
public class BaseAPI {
    public static RequestSpecification getRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.getProperty("baseUrl"))
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())     // Allure reporting
                .addFilter(new RequestLoggingFilter())  // Console logging
                .addFilter(new ResponseLoggingFilter()) // Console logging
                .build();
    }
}
```

### Log Levels

Configure logging levels in `config.properties`:

```properties
# Logging Configuration
logging.level=info
logging.request=true
logging.response=true
logging.allure=true
```

## 🔐 Authentication Configuration

### Basic Authentication

Add to `config.properties`:
```properties
authentication.type=basic
authentication.username=testuser
authentication.password=testpass
```

Update `BaseAPI.getRequestSpec()`:
```java
if ("basic".equals(ConfigReader.getProperty("authentication.type"))) {
    String username = ConfigReader.getProperty("authentication.username");
    String password = ConfigReader.getProperty("authentication.password");
    specBuilder.setAuth(RestAssured.basic(username, password));
}
```

### Bearer Token Authentication

```properties
authentication.type=bearer
authentication.token=your-jwt-token-here
```

### API Key Authentication

```properties
authentication.type=apikey
authentication.key.name=X-API-Key
authentication.key.value=your-api-key-here
```

## 🎯 TestNG Configuration

### Parallel Execution

Configure parallel test execution in `testng.xml`:

```xml
<suite name="Petstore API Test Suite" 
       parallel="tests" 
       thread-count="5"
       data-provider-thread-count="3">
```

### Test Parameters

Pass parameters to tests:

```xml
<parameter name="browser" value="chrome"/>
<parameter name="environment" value="test"/>
<parameter name="timeout" value="30"/>
```

Access in test classes:
```java
@Parameters({"environment", "timeout"})
@BeforeClass
public void setup(String environment, int timeout) {
    // Use parameters
}
```

### Test Groups

Organize tests using groups:

```xml
<groups>
    <run>
        <include name="smoke"/>
        <include name="regression"/>
        <exclude name="broken"/>
    </run>
</groups>
```

## 📱 Allure Configuration

### Allure Properties

Create `allure.properties` in `src/test/resources/`:

```properties
allure.results.directory=target/allure-results
allure.link.issue.pattern=https://github.com/your-repo/issues/{}
allure.link.tms.pattern=https://your-tms.com/testcases/{}
```

### Allure Annotations

The framework uses Allure annotations for rich reporting:

```java
@Epic("Petstore Management")
@Feature("Pet API Tests")
@Story("Create a new Pet")
@Severity(SeverityLevel.BLOCKER)
@Description("Test to verify that a new pet can be successfully created via API")
@Test
public void testCreatePet() {
    // Test implementation
}
```

## 🔄 Configuration Management Best Practices

### 1. Use Environment Variables for Sensitive Data

```properties
# Don't commit sensitive data
# Use environment variables instead
api.key=${API_KEY}
db.password=${DB_PASSWORD}
```

### 2. Version Control Configuration

Create `.gitignore` entries:
```
# Environment-specific configs
config-prod.properties
config-local.properties

# Sensitive data
credentials.properties
```

### 3. Configuration Validation

Add validation in `ConfigReader`:

```java
public static String getProperty(String key) {
    String value = properties.getProperty(key);
    if (value == null) {
        throw new RuntimeException("Configuration key '" + key + "' not found");
    }
    return value;
}
```

### 4. Default Values

Provide default values for optional configurations:

```java
public static String getProperty(String key, String defaultValue) {
    return properties.getProperty(key, defaultValue);
}
```

## 🛠️ Advanced Configuration

### Custom Request Headers

Add custom headers in `BaseAPI`:

```java
public static RequestSpecification getRequestSpec() {
    return new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getProperty("baseUrl"))
            .setContentType(ContentType.JSON)
            .addHeader("User-Agent", "API-Automation-Framework/1.0")
            .addHeader("Accept", "application/json")
            .addFilter(new AllureRestAssured())
            .build();
}
```

### Proxy Configuration

Configure proxy for corporate environments:

```properties
proxy.host=proxy.company.com
proxy.port=8080
proxy.username=user
proxy.password=pass
```

### SSL Configuration

Handle SSL certificates:

```java
public static RequestSpecification getRequestSpec() {
    return new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getProperty("baseUrl"))
            .setRelaxedHTTPSValidation()  // For testing only
            .build();
}
```

!!! success "Configuration Complete!"
    Your framework is now configured. Proceed to [Framework Architecture](../architecture/project-structure.md) to understand the structure.

!!! warning "Security Note"
    Never commit sensitive configuration data (passwords, API keys) to version control. Use environment variables or secure configuration management.
