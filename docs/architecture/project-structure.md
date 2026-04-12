# Project Structure

This document provides a detailed overview of the RestAssured API Automation Framework's project structure and organization.

## 📁 Directory Structure

```
API-Automation-Restassured/
├── .git/                          # Git version control
├── .idea/                         # IntelliJ IDEA settings
├── src/                           # Source code directory
│   ├── main/                      # Main application code
│   │   ├── java/                  # Java source files
│   │   │   ├── base/              # Base classes
│   │   │   │   ├── BaseAPI.java
│   │   │   │   └── BaseTest.java
│   │   │   ├── client/            # API client classes
│   │   │   │   ├── PetClient.java
│   │   │   │   ├── UserClient.java
│   │   │   │   └── StoreClient.java
│   │   │   ├── models/            # Data model classes
│   │   │   │   ├── Category.java
│   │   │   │   ├── Order.java
│   │   │   │   ├── Pet.java
│   │   │   │   ├── Tag.java
│   │   │   │   └── User.java
│   │   │   └── utils/             # Utility classes
│   │   │       ├── APIConstants.java
│   │   │       ├── ConfigReader.java
│   │   │       ├── RandomDataGenerator.java
│   │   │       └── TestDataBuilder.java
│   │   └── resources/             # Configuration files
│   │       └── config.properties
│   └── test/                      # Test code directory
│       └── java/
│           └── tests/             # Test classes
│               ├── PetTests.java
│               ├── StoreTests.java
│               └── UserTests.java
├── target/                        # Maven build output
│   ├── classes/                   # Compiled classes
│   ├── test-classes/              # Compiled test classes
│   ├── surefire-reports/          # Test execution reports
│   └── allure-results/            # Allure test data
├── testdata/                      # Test data files
│   ├── sample_pet.json
│   └── sample_user.json
├── docs/                          # Documentation (MkDocs)
│   ├── getting-started/
│   ├── architecture/
│   ├── api/
│   ├── testing/
│   ├── best-practices/
│   └── examples/
├── .gitignore                     # Git ignore file
├── README.md                      # Project README
├── Jenkinsfile                    # Jenkins CI/CD pipeline
├── pom.xml                        # Maven configuration
├── testng.xml                     # TestNG configuration
└── mkdocs.yml                     # MkDocs configuration
```

## 🏗️ Component Breakdown

### `/src/main/java` - Application Code

#### `base/` Package
Contains foundational classes that provide common functionality across the framework.

- **`BaseAPI.java`** - Central configuration for RestAssured specifications
- **`BaseTest.java`** - Test setup and configuration management

#### `client/` Package
Contains API client classes that encapsulate HTTP requests to different endpoints.

- **`PetClient.java`** - Pet API operations (CRUD)
- **`UserClient.java`** - User API operations
- **`StoreClient.java`** - Store API operations

#### `models/` Package
Contains POJO (Plain Old Java Object) classes that represent API data structures.

- **`Pet.java`** - Pet data model
- **`User.java`** - User data model
- **`Order.java`** - Order data model
- **`Category.java`** - Category data model
- **`Tag.java`** - Tag data model

#### `utils/` Package
Contains utility classes that provide common functionality.

- **`ConfigReader.java`** - Configuration file reader
- **`APIConstants.java`** - API endpoints and constants
- **`TestDataBuilder.java`** - Test data creation utilities
- **`RandomDataGenerator.java`** - Random data generation

### `/src/main/resources` - Configuration

#### `config.properties`
Main configuration file containing:
- API base URL
- Timeout settings
- Other framework configuration

### `/src/test/java` - Test Code

#### `tests/` Package
Contains test classes that execute API tests using TestNG.

- **`PetTests.java`** - Pet API test scenarios
- **`UserTests.java`** - User API test scenarios
- **`StoreTests.java`** - Store API test scenarios

### `/target` - Build Output

Maven-generated directory containing:
- Compiled Java classes
- Test execution reports
- Allure test data
- Build artifacts

### `/testdata` - Test Data

Contains sample JSON files and test data used in tests.

- **`sample_pet.json`** - Sample pet data
- **`sample_user.json`** - Sample user data

## 🔄 Data Flow Architecture

```mermaid
graph LR
    A[Test Classes] --> B[Client Classes]
    B --> C[BaseAPI]
    C --> D[RestAssured]
    D --> E[Target API]
    
    F[ConfigReader] --> C
    G[Model Classes] --> A
    H[Utility Classes] --> A
    
    I[Test Data] --> A
    J[Constants] --> B
    
    style A fill:#e1f5fe
    style B fill:#f3e5f5
    style C fill:#e8f5e8
    style D fill:#fff3e0
    style E fill:#ffebee
```

## 📋 Package Responsibilities

### `base` Package
**Purpose**: Provide common setup and configuration for all tests.

**Key Classes**:
- `BaseAPI` - Configures RestAssured specifications
- `BaseTest` - Sets up test environment

**Responsibilities**:
- Request/response specification setup
- Authentication configuration
- Logging configuration
- Test suite initialization

### `client` Package
**Purpose**: Encapsulate API communication logic.

**Key Classes**:
- `PetClient` - Pet API operations
- `UserClient` - User API operations
- `StoreClient` - Store API operations

**Responsibilities**:
- HTTP request construction
- Response handling
- Error management
- API endpoint management

### `models` Package
**Purpose**: Represent API data structures as Java objects.

**Key Classes**:
- `Pet` - Pet data model
- `User` - User data model
- `Order` - Order data model

**Responsibilities**:
- Data serialization/deserialization
- Data validation
- Type safety
- JSON mapping

### `utils` Package
**Purpose**: Provide common utilities and helper functions.

**Key Classes**:
- `ConfigReader` - Configuration management
- `TestDataBuilder` - Test data creation
- `RandomDataGenerator` - Random data generation
- `APIConstants` - Constants management

**Responsibilities**:
- Configuration reading
- Test data generation
- Common utilities
- Constants management

### `tests` Package
**Purpose**: Execute test scenarios and validate API behavior.

**Key Classes**:
- `PetTests` - Pet API tests
- `UserTests` - User API tests
- `StoreTests` - Store API tests

**Responsibilities**:
- Test execution
- Assertions and validations
- Test data setup
- Reporting

## 🎯 Design Principles Applied

### 1. **Single Responsibility Principle**
Each class has a single, well-defined responsibility:
- `PetClient` only handles Pet API operations
- `ConfigReader` only handles configuration
- `Pet` only represents pet data

### 2. **Open/Closed Principle**
Classes are open for extension but closed for modification:
- New API clients can be added without changing existing code
- New test scenarios can be added without modifying framework core

### 3. **Dependency Inversion Principle**
High-level modules don't depend on low-level modules:
- Test classes depend on client interfaces, not implementations
- Client classes use base API specifications

### 4. **Separation of Concerns**
Different aspects are separated into different packages:
- Test logic is separate from API communication
- Data models are separate from business logic
- Configuration is separate from execution

## 📦 Maven Structure Benefits

### Standard Directory Layout
Follows Maven's standard directory structure for:
- Easy understanding by Java developers
- Compatibility with IDEs and build tools
- Standard deployment processes

### Dependency Management
`pom.xml` manages all dependencies centrally:
- Version control for all libraries
- Dependency resolution
- Build lifecycle management

### Build Lifecycle
Maven handles the complete build lifecycle:
- Compilation
- Testing
- Packaging
- Reporting

## 🔍 Navigation Guide

### For New Developers
1. Start with `README.md` for overview
2. Review `config.properties` for configuration
3. Examine `BaseTest.java` for setup
4. Look at `PetTests.java` for test examples
5. Explore `PetClient.java` for API usage

### For Test Engineers
1. Study `tests/` package for test patterns
2. Review `utils/TestDataBuilder.java` for data creation
3. Check `models/` package for data structures
4. Examine `client/` package for API interactions

### For Architects
1. Review `base/` package for framework foundation
2. Analyze package dependencies
3. Study design patterns used
4. Evaluate extensibility options

!!! success "Structure Understanding"
    Understanding this structure will help you navigate the codebase effectively and make informed decisions when extending or modifying the framework.

!!! tip "Best Practice"
    When adding new functionality, follow the established package structure and naming conventions to maintain consistency.
