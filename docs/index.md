# RestAssured API Automation Framework

Welcome to the comprehensive documentation for the Petstore API Automation Framework. This framework is built using **RestAssured**, **TestNG**, and **Java** to provide a robust and scalable solution for API testing.

## 🚀 Quick Start

```bash
# Clone the repository
git clone <repository-url>

# Run tests
mvn clean test

# Generate Allure reports
mvn allure:serve
```

## 📋 What You'll Learn

This documentation will help you understand:

- **Framework Architecture** - How the framework is structured and organized
- **Core Components** - Base classes, clients, models, and utilities
- **Writing Tests** - How to create and execute API tests
- **Best Practices** - Guidelines for writing maintainable test code
- **Examples** - Real-world test scenarios and implementations

## 🏗️ Framework Overview

The framework follows a layered architecture approach:

```mermaid
graph TB
    A[Test Classes] --> B[Client Classes]
    B --> C[Base API]
    C --> D[RestAssured]
    
    A --> E[Model Classes]
    A --> F[Utility Classes]
    
    G[Config Files] --> F
    H[Test Data] --> A
    
    style A fill:#e1f5fe
    style B fill:#f3e5f5
    style C fill:#e8f5e8
    style D fill:#fff3e0
```

## 🔧 Key Features

- **Modular Design** - Separated concerns with clear responsibilities
- **Reusable Components** - Base classes and utilities for common operations
- **Comprehensive Reporting** - Allure integration with detailed test reports
- **Configuration Management** - External configuration for easy environment switching
- **Test Data Management** - Built-in utilities for generating test data
- **Logging & Debugging** - Request/response logging and Allure integration

## 📚 Navigation

Use the sidebar to navigate through different sections:

- **Getting Started** - Setup and basic configuration
- **Framework Architecture** - Understanding the structure
- **API Reference** - Detailed class and method documentation
- **Testing Guide** - How to write effective tests
- **Best Practices** - Guidelines and recommendations
- **Examples** - Practical implementations

## 🎯 Target Audience

This documentation is designed for:

- **QA Engineers** learning API automation with RestAssured
- **Developers** implementing API testing in their projects
- **Test Architects** designing test frameworks
- **Anyone** wanting to understand modern API testing practices

!!! tip "Getting Started"
    New to API testing? Start with the [Getting Started](getting-started/overview.md) section to understand the basics.

!!! info "Prerequisites"
    - Basic knowledge of Java programming
- Understanding of REST APIs and HTTP methods
- Familiarity with testing concepts (helpful but not required)
