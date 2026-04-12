# Framework Overview

This RestAssured API Automation Framework is designed to provide a comprehensive solution for testing REST APIs with a focus on maintainability, scalability, and ease of use.

## 🎯 Purpose

The framework is built specifically for testing the **Swagger Petstore API** but is designed to be easily adaptable for any REST API. It demonstrates industry best practices for API automation testing.

## 🏗️ Architecture Principles

### 1. **Separation of Concerns**
- **Test Classes** - Focus on test logic and assertions
- **Client Classes** - Handle API communication
- **Model Classes** - Represent API data structures
- **Utility Classes** - Provide common functionality

### 2. **Reusability**
- Base classes for common setup and configuration
- Utility methods for frequent operations
- Configurable components for different environments

### 3. **Maintainability**
- Clear naming conventions
- Comprehensive documentation
- Modular structure for easy updates

## 📦 Technology Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| **Java** | 11 | Programming language |
| **RestAssured** | 5.3.2 | API testing library |
| **TestNG** | 7.8.0 | Test framework |
| **Allure** | 2.24.0 | Test reporting |
| **Jackson** | 2.16.1 | JSON serialization |
| **JavaFaker** | 1.0.2 | Test data generation |
| **Maven** | 3.x | Build and dependency management |

## 🔄 Test Execution Flow

```mermaid
sequenceDiagram
    participant T as Test Class
    participant B as BaseTest
    participant C as Client Class
    participant A as BaseAPI
    participant R as RestAssured
    participant API as Target API

    T->>B: @BeforeSuite setup
    B->>A: Configure specifications
    A->>R: Set request/response specs
    
    T->>C: Call API method
    C->>A: Get request specification
    C->>R: Execute HTTP request
    R->>API: Send request
    API->>R: Return response
    R->>C: Return response
    C->>T: Return response
    T->>T: Assert and validate
```

## 📁 Project Structure

```
src/
├── main/
│   ├── java/
│   │   ├── base/           # Base classes for setup
│   │   ├── client/         # API client classes
│   │   ├── models/         # Data model classes
│   │   └── utils/          # Utility classes
│   └── resources/
│       └── config.properties
└── test/
    └── java/
        └── tests/          # Test classes
```

## 🎭 Key Components

### Base Classes
- **`BaseTest`** - Sets up RestAssured specifications
- **`BaseAPI`** - Provides common request/response specifications

### Client Classes
- **`PetClient`** - Handles Pet API operations
- **`UserClient`** - Handles User API operations  
- **`StoreClient`** - Handles Store API operations

### Model Classes
- **`Pet`** - Represents pet data structure
- **`User`** - Represents user data structure
- **`Order`** - Represents order data structure
- **`Category`**, **`Tag`** - Supporting models

### Utility Classes
- **`ConfigReader`** - Reads configuration properties
- **`TestDataBuilder`** - Creates test data
- **`RandomDataGenerator`** - Generates random test data
- **`APIConstants`** - Stores API endpoints and constants

## 🚀 Benefits

### For Testers
- **Easy to Learn** - Clear structure and comprehensive documentation
- **Fast Setup** - Minimal configuration required
- **Rich Reporting** - Detailed Allure reports with logs and screenshots

### For Developers
- **Extensible** - Easy to add new APIs and test cases
- **Maintainable** - Clean code structure and separation of concerns
- **Reusable** - Components can be used across different projects

### For Teams
- **Collaborative** - Standardized approach to API testing
- **Scalable** - Can handle large test suites
- **CI/CD Ready** - Integrates with Jenkins and other CI tools

## 🎯 Use Cases

This framework is ideal for:

- **API Regression Testing** - Ensure existing functionality works
- **API Integration Testing** - Test API interactions
- **Contract Testing** - Verify API contracts
- **Performance Testing** - Basic API performance validation
- **Smoke Testing** - Quick health checks

!!! success "Ready to Start?"
    Now that you understand the framework overview, let's move to [Installation](installation.md) to get everything set up.
