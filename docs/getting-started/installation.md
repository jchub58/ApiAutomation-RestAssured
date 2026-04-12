# Installation Guide

This guide will help you set up the RestAssured API Automation Framework on your local machine.

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

### Required Software
- **Java JDK 11** or higher
- **Apache Maven 3.6** or higher
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code)

### Optional but Recommended
- **Git** for version control
- **Docker** for containerized testing

## 🔧 Installation Steps

### 1. Clone the Repository

```bash
git clone <repository-url>
cd API-Automation-Restassured
```

### 2. Verify Java Installation

```bash
java -version
javac -version
```

You should see output similar to:
```
java version "11.0.x" 202x-xx-xx
Java(TM) SE Runtime Environment (build 11.0.x+xx)
Java HotSpot(TM) 64-Bit Server VM (build 11.0.x+xx, mixed mode)
```

### 3. Verify Maven Installation

```bash
mvn -version
```

Expected output:
```
Apache Maven 3.8.x
Maven home: /path/to/maven
Java version: 11.0.x, vendor: Oracle Corporation
```

### 4. Install Dependencies

Maven will automatically download all required dependencies when you build the project:

```bash
mvn clean install
```

This will:
- Download all dependencies defined in `pom.xml`
- Compile the source code
- Run the tests
- Package the application

### 5. Verify Installation

Run the test suite to ensure everything is working correctly:

```bash
mvn test
```

You should see test execution output with:
```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
...
[INFO] Results:
[INFO] Tests run: X, Failures: 0, Errors: 0, Skipped: 0
[INFO] -------------------------------------------------------
```

## 🛠️ IDE Setup

### IntelliJ IDEA

1. **Import Project**
   - File → Open → Select the project directory
   - Choose "Import as Maven Project"

2. **Configure SDK**
   - File → Project Structure → Project Settings → Project
   - Set Project SDK to Java 11 or higher

3. **Verify Dependencies**
   - Open `pom.xml` to ensure all dependencies are resolved
   - Check the Maven tool window for successful downloads

### Eclipse

1. **Import as Maven Project**
   - File → Import → Maven → Existing Maven Projects
   - Browse to the project directory and select it

2. **Configure Java Build Path**
   - Right-click project → Properties → Java Build Path
   - Ensure JRE System Library is Java 11 or higher

### VS Code

1. **Install Extensions**
   - Extension Pack for Java
   - Maven for Java

2. **Open Project**
   - File → Open Folder → Select project directory
   - VS Code will detect the Maven project automatically

## 🔍 Configuration Files

### config.properties

The main configuration file is located at:
```
src/main/resources/config.properties
```

Current configuration:
```properties
baseUrl=https://petstore.swagger.io/v2
timeout=10
```

### testng.xml

Test configuration file:
```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Petstore API Test Suite">
    <test name="API Tests">
        <classes>
            <class name="tests.PetTests"/>
            <class name="tests.UserTests"/>
            <class name="tests.StoreTests"/>
        </classes>
    </test>
</suite>
```

## 🚀 Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=PetTests
```

### Run Specific Test Method
```bash
mvn test -Dtest=PetTests#testCreatePet
```

### Run with TestNG XML
```bash
mvn test -DsuiteXmlFile=testng.xml
```

## 📊 Generate Reports

### Allure Reports
```bash
# Generate and serve Allure reports
mvn allure:serve

# Or generate static reports
mvn allure:report
```

### Maven Surefire Reports
```bash
mvn surefire-report:report
```

## 🐳 Docker Setup (Optional)

If you prefer using Docker for testing:

### Build Docker Image
```bash
docker build -t api-automation-framework .
```

### Run Tests in Docker
```bash
docker run --rm api-automation-framework
```

## 🔧 Troubleshooting

### Common Issues

#### Maven Dependency Issues
```bash
# Clean and reinstall
mvn clean install -U
```

#### Java Version Mismatch
- Ensure JAVA_HOME points to JDK 11+
- Update IDE settings to use correct JDK

#### Test Failures
- Check if the API endpoint is accessible
- Verify network connectivity
- Review test logs in `target/surefire-reports/`

#### Allure Report Issues
```bash
# Clean Allure data
mvn clean

# Regenerate reports
mvn test allure:report
```

### Log Files

Check these locations for debugging:
- `target/surefire-reports/` - Test execution logs
- `allure-results/` - Allure test data
- Console output for real-time logs

## ✅ Verification Checklist

After installation, verify:

- [ ] Java 11+ is installed and configured
- [ ] Maven 3.6+ is working
- [ ] All dependencies are downloaded
- [ ] Tests run successfully
- [ ] Allure reports generate correctly
- [ ] IDE recognizes the project structure

!!! success "Installation Complete!"
    If all verification steps pass, your framework is ready for use. Proceed to [Configuration](configuration.md) to customize the setup.

!!! tip "Need Help?"
    If you encounter any issues during installation, check the [Troubleshooting](#troubleshooting) section or refer to the [Best Practices](../best-practices/) guide.
