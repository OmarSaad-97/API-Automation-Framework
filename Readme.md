# API Automation Framework

A scalable and maintainable API test automation framework built using Java, REST Assured, JUnit Jupiter, and Maven.

This framework provides a structured approach to REST API testing, focusing on reusability, maintainability, data-driven testing, centralized configuration, logging, and test reporting.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| REST Assured 7.0.0 | API request handling and response validation |
| JUnit Jupiter 6.1.3 | Test execution and assertions |
| Maven | Dependency management and build automation |
| Log4j2 2.26.1 | Logging and execution tracking |
| Allure 3.2.0 | Test reporting |
| Apache POI 6.0.0 | Excel test data handling |
| JSON Schema Validator | API response contract validation |
| Jackson | JSON serialization and deserialization |

## Project Structure

```text
API-Automation-Framework/
├── .idea/                         # IntelliJ IDEA project settings
├── .mvn/                          # Maven Wrapper support files
├── src/
│   ├── main/                      # Main source root (contents not shown in the supplied project view)
│   └── test/
│       ├── java/
│       │   └── com/api/
│       │       ├── base/
│       │       │   └── BaseService.java
│       │       ├── models/         # API request and/or response model classes
│       │       ├── services/       # API service classes
│       │       ├── tests/          # API test classes
│       │       └── utilities/
│       │           ├── config/
│       │           │   └── ConfigReader.java
│       │           ├── enums/      # Framework enumerations
│       │           ├── filters/
│       │           │   └── LoggingFilter.java
│       │           ├── helpers/
│       │           │   └── HelperMethods.java
│       │           ├── logging/
│       │           │   └── TestLogging.java
│       │           └── testdata/
│       │               ├── ExcelData.java
│       │               └── ExcelUtilities.java
│       └── resources/
│           ├── schemas/            # Location for JSON schema files
│           ├── testdata/
│           │   └── Data.xlsx      # Excel test data workbook
│           ├── allure.properties  # Allure configuration
│           ├── config.properties  # Framework configuration
│           └── log4j2.xml         # Log4j2 logging configuration
├── target/                        # Maven build output and generated test artifacts
├── .gitignore                     # Files and folders excluded from Git
├── pom.xml                        # Maven project configuration and dependencies
└── Readme.md                      # Project documentation
```

## Prerequisites

Before running the framework, ensure the following tools are installed:

- JDK 21 or newer
- Apache Maven 3.8+
- Git
- IntelliJ IDEA or another Java IDE (recommended)

Verify your installations:

```bash
java -version
mvn -version
git --version
```

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/OmarSaad-97/API-Automation-Framework.git

cd API-Automation-Framework
```

### 2. Import the Project

Open the project in IntelliJ IDEA and allow Maven to download and configure the required dependencies.

Alternatively, run:

```bash
mvn clean install
```

### 3. Configure the Environment

Configure the target API environment using the appropriate properties file under:

```text
src/test/resources/config/
```

Update the base URI and other environment-specific settings.

Never commit real passwords, authentication tokens, or other sensitive credentials.

### 4. Run the Tests

Execute the complete test suite:

```bash
mvn clean test
```

## Configuration Management

The framework supports environment-specific configuration to make test execution flexible across different environments.

Configuration files are organized under:

```text
src/test/resources/config/
```

| Configuration | Description | Example |
|---|---|---|
| `base.uri` | Base URL of the API | `https://api.qa.example.com` |
| `base.path` | API version or path prefix | `/v1` |
| `auth.username` | Authentication username | `qa_user` |
| `auth.password` | Authentication password | Environment variable |
| `timeout.ms` | Request timeout | `5000` |
| `test.data.name` | Excel test data filename | `Data.xlsx` |
| `sheet.name` | Excel worksheet name | `Sheet1` |
| `status.column` | Result column index | `3` |
| `starting.row` | First data row | `1` |
| `ending.row` | Last data row | `3` |

*Configuration keys should match the properties implemented in the project.*

## Running Tests

| Command | Description |
|---|---|
| `mvn clean test` | Clean and execute all tests |
| `mvn test` | Execute all tests |
| `mvn test -Denv=qa` | Execute tests against QA |
| `mvn test -Dtest=LoginTest` | Execute a specific test class |

Environment-specific execution requires the corresponding Maven property to be implemented in the configuration manager.

## Framework Architecture

The framework follows a layered architecture to separate responsibilities and improve maintainability.

### 1. Base Layer

Contains shared API functionality, including reusable request specifications, common headers, base URI configuration, and request filters.

### 2. Configuration Layer

Responsible for loading environment-specific properties and managing framework configuration.

### 3. Models Layer

Contains request and response models used for serialization and deserialization.

**Request Models:**
- LoginRequest
- SignupRequest
- UpdateProfileRequest

**Response Models:**
- LoginResponse
- UserProfileResponse

### 4. Services Layer

Contains reusable API methods organized by API resource.

Examples:
- AuthService
- UserService

This layer handles endpoint definitions, request construction, and API communication.

### 5. Tests Layer

Contains test classes organized by feature or API resource.

Tests validate:
- HTTP response status codes
- Response body values
- Response headers
- JSON schema contracts
- API behavior and expected results

### 6. Utilities Layer

Contains reusable framework utilities, including:

- Logging filters
- Test execution logging
- JSON data readers
- Test data management

## Adding a New API Test

Follow these steps when extending the framework:

1. Create the required request and response models under `models/`.
2. Add the API endpoint method to its corresponding service class.
3. Create a test class under `tests/`.
4. Use the service layer to execute API requests.
5. Add test data under `resources/testdata/` when required.
6. Add JSON schemas under `resources/schemas/` when performing contract validation.
7. Execute the tests and review the generated results.

## Framework Conventions

To maintain consistency and code quality:

- Follow Java naming conventions.
- Use one service class per API resource.
- Keep API request logic inside service classes.
- Avoid duplicating common request configurations.
- Keep test cases independent of execution order.
- Separate test data from test implementation.
- Use centralized configuration instead of hardcoded environment values.
- Never commit credentials or sensitive information.

## Reports and Logging

### Allure Reporting

The framework integrates Allure for test reporting.

Test execution results are configured to be stored under:

```text
target/allure-results/
```

Generate an Allure report using Maven:

```bash
mvn allure:report
```

The generated report is configured under:

```text
target/allure-reports/
```

### Logging

Log4j2 is used for framework logging and execution tracking.

The logging configuration is maintained in:

```text
src/test/resources/log4j2.xml
```

Logs can help investigate API failures, request execution, and unexpected responses.

## Troubleshooting

| Issue | Possible Solution |
|---|---|
| Maven dependency errors | Reload Maven and verify internet connectivity |
| Java version errors | Ensure JDK 21 is configured |
| Configuration file not found | Verify the environment properties file location |
| Connection refused | Verify the API base URI and server availability |
| 401 or 403 responses | Verify authentication credentials and permissions |
| JSON serialization errors | Verify request and response model field names |
| Allure report not generated | Verify test execution results and Allure configuration |

## Future Enhancements

Potential improvements to extend the framework include:

- Data-driven testing with Excel and CSV files
- Advanced JSON schema validation
- Parallel test execution
- Multiple environment support
- Authentication token management
- API chaining and dynamic test data
- GitHub Actions CI/CD integration
- Automated test report publishing

## Author

**Omar Saad**

API Automation | Software Testing | Quality Assurance

GitHub: https://github.com/OmarSaad-97

---

*Built with Java, REST Assured, JUnit, and Maven.*