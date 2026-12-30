# Petstore API Automation — BDD Framework

## Project Overview
A professional, BDD-style REST API automation framework built with **Java + Rest Assured + Cucumber**. It automates core endpoints of the [Swagger Petstore API](https://petstore.swagger.io/) using human-readable **Gherkin feature files**, a clean layered architecture, and rich Allure reporting.

Designed for real-world use and GitHub portfolio presentation.

---

## Tech Stack

| Tool | Purpose |
|------|---------|
| Java 11 | Core language |
| Rest Assured 5.x | HTTP client & response validation |
| Cucumber 7 (cucumber-java, cucumber-testng) | BDD test runner + Gherkin |
| TestNG 7 | Underlying test runner (via `cucumber-testng`) |
| Jackson | POJO ↔ JSON serialization |
| Java Faker | Dynamic test data generation |
| Allure (`allure-cucumber7-jvm`) | Rich HTML reporting |
| Maven | Build & dependency management |
| Jenkins | CI/CD (via `Jenkinsfile`) |

---

## Framework Architecture

```
src
├── main/java
│   ├── base/
│   │   └── BaseAPI.java          ← RequestSpec / ResponseSpec builder (Allure + logging filters)
│   ├── client/
│   │   ├── PetClient.java        ← Pet API methods (createPet, getPetById, …)
│   │   ├── UserClient.java       ← User API methods
│   │   └── StoreClient.java      ← Store/Order API methods
│   ├── models/
│   │   ├── Pet.java, Category.java, Tag.java
│   │   ├── User.java
│   │   └── Order.java
│   └── utils/
│       ├── ConfigReader.java     ← Reads config.properties
│       ├── TestDataBuilder.java  ← Composes POJO payloads
│       ├── RandomDataGenerator.java ← JavaFaker wrappers
│       └── APIConstants.java     ← Endpoint path constants
│
└── test
    ├── java
    │   ├── hooks/
    │   │   └── Hooks.java        ← @Before/@After — initialises RestAssured specs per scenario
    │   ├── runner/
    │   │   └── TestRunner.java   ← @CucumberOptions — wires features → steps → Allure
    │   └── steps/
    │       ├── ScenarioContext.java  ← Shared state (Response) injected via PicoContainer
    │       ├── CommonSteps.java      ← Shared step: "the response status code should be {int}"
    │       ├── PetSteps.java         ← Pet Gherkin step definitions
    │       ├── UserSteps.java        ← User Gherkin step definitions
    │       └── StoreSteps.java       ← Store Gherkin step definitions
    └── resources
        ├── features/
        │   ├── pet.feature       ← Pet CRUD scenarios
        │   ├── user.feature      ← User lifecycle scenarios
        │   └── store.feature     ← Order management scenarios
        └── allure.properties     ← Allure results directory config
```

### Layer Responsibilities

| Layer | Responsibility |
|-------|---------------|
| **BaseAPI** | Builds the shared `RequestSpecification` (base URI, headers, Allure + console log filters) |
| **Client** | One class per domain — wraps every API call into a named method returning `Response` |
| **Models** | POJOs for request payloads — serialized by Jackson; no hardcoded JSON strings |
| **Utils** | Config reading, random data generation, POJO construction |
| **Feature Files** | Human-readable Gherkin scenarios — the source of truth for what is tested |
| **Step Definitions** | Glue code that maps Gherkin steps to Client calls and assertions |
| **Hooks** | Cross-cutting setup/teardown per scenario (RestAssured initialisation) |
| **ScenarioContext** | Lightweight PicoContainer-injected object for sharing `Response` across step classes |

---

## How to Run Tests

### Prerequisites
- JDK 11+
- Maven 3.8+
- Allure CLI (`npm install -g allure-commandline` or via [scoop](https://scoop.sh))

### Run all tests
```bash
mvn clean test
```

### Run a specific feature by tag
```bash
mvn clean test -Dcucumber.filter.tags="@pet"
mvn clean test -Dcucumber.filter.tags="@user"
mvn clean test -Dcucumber.filter.tags="@store"
```

### Generate and view Allure report
```bash
mvn allure:serve
```

---

## Sample Test Scenarios (Gherkin)

```gherkin
@pet
Feature: Pet Management API

  Scenario: Create a new pet successfully
    Given I have a valid pet payload
    When I send a POST request to create the pet
    Then the response status code should be 200
    And the response should contain the correct pet id
    And the response should contain the correct pet name

  Scenario: Delete a pet by ID
    Given a pet already exists in the system
    When I send a DELETE request for the pet
    Then the response status code should be 200
    And a GET request for the deleted pet should return 404
```

---

## Configuration

`src/main/resources/config.properties`:
```properties
baseUrl=https://petstore.swagger.io/v2
timeout=10
```
Change `baseUrl` to switch environments without touching test code.

---

## Reporting

Allure integrates natively with Cucumber 7 via `AllureCucumber7Jvm`. The report maps to:
- **Feature** → Allure Suite
- **Scenario** → Allure Test Case
- **Step** → Allure Step (with attached request/response logs)
