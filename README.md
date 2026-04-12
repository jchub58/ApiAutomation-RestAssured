# Petstore API Automation Framework

## Project Overview
This repository contains a simple, professional, and scalable API Test Automation framework built in Java. It automates the target endpoints for the Swagger Petstore API (https://petstore.swagger.io/). The framework demonstrates real-world test automation principles, focusing on clean architecture, reusability, and maintainability. It covers essential capabilities required for validating APIs reliably in a CI/CD pipeline environment.

## Tech Stack
*   **Language:** Java 11
*   **Core Library:** Rest Assured
*   **Test Runner:** TestNG
*   **Build Tool:** Maven
*   **Serialization/Deserialization:** Jackson Databind
*   **Test Data Generation:** Java Faker
*   **Reporting:** Allure
*   **CI/CD:** Jenkins (Pipeline Support via `Jenkinsfile`)

## Framework Architecture
The framework relies on a modular, layered design with distinct responsibilities to ensure separation of concerns:

1.  **Base Layer (`src/main/java/base`)**:
    *   `BaseAPI`: Configures standard `RequestSpecification` and `ResponseSpecification` templates ensuring DRY (Don't Repeat Yourself) principle. It integrates directly with Allure and console Logging Filters.
    *   `BaseTest`: Provides the necessary TestNG configurations (e.g. `@BeforeSuite`, `@BeforeClass`) inherited by test classes to set common preconditions.
2.  **Models Layer (`src/main/java/models`)**:
    *   POJOs (Plain Old Java Objects) mapped to request and response payloads, ensuring we interact with Java objects rather than hardcoded JSON strings. Includes models like `Pet`, `User`, `Category`, `Tag`, and `Order`.
3.  **Client Layer (`src/main/java/client`)**:
    *   Encapsulates REST capability for standard domains (`PetClient`, `UserClient`, `StoreClient`). These classes construct and perform all the relevant HTTP requests (`GET`, `POST`, `PUT`, `DELETE`).
4.  **Utilities (`src/main/java/utils`)**:
    *   Common helpers for dynamic tasks, e.g., `ConfigReader` to fetch dynamic properties, `TestDataBuilder` to create fake object properties using `RandomDataGenerator` (with Faker).
5.  **Test Layer (`src/test/java/tests`)**:
    *   Clean TestNG test classes calling client methods and executing assertions/validations.
6.  **Configurations & Test Data**:
    *   `config.properties` for easily adjustable environmental variables (like `baseUrl`). `testdata/` storing examples/templates of static test files.

## How to Run Tests

### Prerequisites
*   JDK 11 or higher installed
*   Apache Maven installed (3.8.x+)
*   Allure Commandline installed (to serve reports)

### Running tests via Maven
To clean the project and execute all the API TestNG suites configured in `testng.xml`:
```bash
mvn clean test
```

### Running a specific Test Class
To run only a specific category of tests, for example `PetTests`:
```bash
mvn clean test -Dtest=PetTests
```

### Generating & Viewing the Allure Report
Because we have the `allure-maven` plugin configured, you can serve the test report locally simply by running:
```bash
mvn allure:serve
```
This sets up a temporary local server and automatically pops up your default browser with rich analytics and API flow insights.

## Sample Test Scenarios
Here are examples of core capabilities validated within the project:
*   **Pet Domain**: Create a pet, dynamically fetch a created pet by its ID, verify status updates, and finally, cleanly delete the data generated.
*   **User Domain**: Perform lifecycle creation of a User using randomized Faker data, fetch validations based on username, and delete the user appropriately.
*   **Store Domain**: Leverage a created `Pet` payload to trigger a store order generation utilizing `StoreClient`, complete the data checks on correct linkages (`petId` matched), and delete the order.

## Reporting Overview
Powered by *Allure*, the test automation logs are meticulously structured:
*   Includes request bindings, dynamic IDs, and console responses safely stored.
*   Uses descriptive annotations: `@Epic`, `@Feature`, `@Story`, `@Severity`, `@Step`, ensuring clear business traceability against individual API actions.

## Documentation

This framework includes comprehensive documentation built with MkDocs to help you understand and use the framework effectively.

### Setting Up Documentation

1. **Install Python** (if not already installed)
2. **Install MkDocs dependencies**:
   ```bash
   pip install -r requirements.txt
   ```

3. **Run Documentation Locally**:
   ```bash
   mkdocs serve
   ```
   This will start a local development server at `http://127.0.0.1:8000`

4. **Build Documentation**:
   ```bash
   mkdocs build
   ```
   This generates the documentation in the `site/` directory

### Documentation Structure

- **Getting Started**: Overview, installation, and configuration
- **Framework Architecture**: Project structure and core components
- **API Reference**: Detailed documentation of all classes and methods
- **Testing Guide**: How to write effective tests
- **Best Practices**: Guidelines for maintainable test code
- **Examples**: Real-world test scenarios and implementations

### Key Documentation Features

- **Searchable Content**: Full-text search across all documentation
- **Code Examples**: Copy-pasteable code snippets
- **Interactive Diagrams**: Mermaid diagrams for visual understanding
- **Dark/Light Mode**: Toggle between themes
- **Mobile Responsive**: Works on all device sizes

## Support and Contribution

For questions, issues, or contributions:
1. Check the comprehensive documentation first
2. Review existing test examples
3. Follow the established patterns and conventions
4. Ensure all new code includes proper documentation
