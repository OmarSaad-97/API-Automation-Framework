# API Automation Framework

A Java test framework for REST APIs, built on REST Assured, JUnit 5, Apache POI, Allure, and Maven.
It is designed as a reusable template: the login flow is the worked example, and every other API is added the same way.

![API Tests](https://github.com/OmarSaad-97/API-Automation-Framework/actions/workflows/api-tests.yml/badge.svg?branch=main)

## Flow

```mermaid
flowchart LR
    A[(Excel master workbook<br/>API-Tests.xlsx)] --> B[ApiExcelTestCases]
    B --> C[Parameterized test<br/>UserRegistrationTests]
    C --> D[UserService]
    D --> E[ApiClient]
    E --> F[TokenManager]
    F -->|POST /users/login| G((API under test))
    E --> G
    C --> H[ApiTestResultRecorder]
    H --> I[ApiTestBase @AfterAll]
    I --> J[ApiExcelResultWriter]
    J --> K[(Results workbook<br/>target/test-results)]
```

1. `ApiExcelTestCases` reads rows marked `Automation = Yes` from the master workbook and resolves placeholders such as `{password}` and `<today-18y>`.
2. A parameterized test receives one row and calls a service method.
3. The service extends `ApiClient`, which builds the request and attaches a bearer token.
4. `TokenManager` logs in once per role, caches the token, and refreshes it before it expires.
5. `ApiTestResultRecorder` stores the actual status and body for each row.
6. When a test class finishes, `ApiTestBase` writes the results to a copy of the workbook through `ApiExcelResultWriter`.

## Tech stack

| Technology | Purpose |
|---|---|
| Java 27 | Language |
| REST Assured 7.0.0 | HTTP requests and response validation |
| JUnit Jupiter 6.1.3 | Test execution and assertions |
| Maven | Build and dependencies |
| Log4j2 2.26.1 | Logging |
| Allure 3.2.0 | Reporting |
| Apache POI 6.0.0 | Excel test data and results |
| JSON Schema Validator | Response contract checks |
| Jackson | JSON serialization |
| Spotless | Formatting gate |
| Maven Javadoc | API documentation site |

## Project structure

```text
API-Automation-Framework/
├── .github/
│   └── dependabot.yml
│   └── workflows/                    # CI pipeline
│       └── api-tests.yml 
├── src/
│   └── test/
│       ├── java/yourcompany/api/
│       │   ├── base/                 # ApiClient, TokenManager, ApiTestBase
│       │   ├── models/
│       │   │   ├── request/          # Request bodies (LoginRequest)
│       │   │   └── response/         # Response bodies (LoginResponse)
│       │   ├── services/             # One class per API resource (UserService)
│       │   ├── tests/                # Test classes (UserRegistrationTests)
│       │   └── utilities/
│       │       ├── config/           # ConfigReader (environment-aware)
│       │       ├── enums/            # Role
│       │       ├── filters/          # LoggingFilter
│       │       ├── testdata/         # Excel reading, placeholders, results
│       │       └── validation/       # JSON Schema helper
│       └── resources/                      
│           ├── config.properties         # Settings shared by all environments
│           ├── config-dev.properties     # dev overrides
│           ├── config-staging.properties # staging overrides
│           ├── schemas/                  # JSON Schema files
│           ├── testdata/API-Tests.xlsx   # Master test workbook
│           └── log4j2.xml
├── pom.xml
├── CONTRIBUTING.md
├── LICENSE
├── .gitattributes
└── README.md
```

## Prerequisites

- JDK 27 (Maven is not required, because the project includes the Maven Wrapper)
- Maven 3.9+
- Git
- An IDE such as IntelliJ IDEA (optional)

## Getting started

```bash
git clone https://github.com/OmarSaad-97/API-Automation-Framework.git
cd API-Automation-Framework
mvn clean test -Denv=dev
```

## Configuration and environments

Select an environment with `-Denv=<name>`. Supported values are `dev`, `staging`, and `qa`. If you omit it, `dev` is used.

Each key is resolved from the first source that has a non-blank value:

| Priority | Source | Example |
|---|---|---|
| 1 | Java system property | `-Dapi.base.url=https://api.example.test` |
| 2 | Environment variable (dots become underscores, upper case) | `API_BASE_URL=https://api.example.test` |
| 3 | `config-<env>.properties` | `api.base.url=...` |
| 4 | `config.properties` | shared settings |

Files:

| File | Contents |
|---|---|
| `config.properties` | Settings shared by all environments (timeouts, test data paths, reporting) |
| `config-dev.properties` | Dev base URL and account emails |
| `config-staging.properties` | Staging base URL and account emails |
| `config-qa.properties` | QA base URL and account emails |

Rules:

- **Never put passwords or tokens in a properties file.** Set them as environment variables, for example `CUSTOMER_PASSWORD` and `ADMIN_PASSWORD`. Add `.env` and `*-local.properties` to `.gitignore`.
- A missing key fails fast with a message that names the file and the environment variable to set.
## Running tests

| Command | Description |
|---|---|
| `mvn clean test` | Run all tests against dev (default) |
| `mvn clean test -Denv=staging` | Run all tests against staging |
| `mvn clean test -Denv=qa` | Run all tests against QA |
| `mvn test -Denv=dev -Dtest=UserRegistrationTests` | Run one test class |
| `mvn allure:report` | Build the Allure report from `target/allure-results` |
| `mvn spotless:check` | Check formatting |
| `mvn spotless:apply` | Fix formatting |
| `mvn javadoc:javadoc javadoc:test-javadoc` | Build API docs (also serves as the Javadoc lint step) |

Generated documentation:

- Main code: `target/site/apidocs/index.html`
- Test code: `target/site/testapidocs/index.html`

## Architecture layers

1. **Base:** `ApiClient` (HTTP helpers, role-based auth), `TokenManager` (token cache and refresh), `ApiTestBase` (writes results after each class).
2. **Models:** plain classes that map to JSON. Serialization uses Jackson or Gson through REST Assured.
3. **Services:** one class per API resource. Each method maps to one endpoint and returns a raw `Response`.
4. **Tests:** JUnit 5 classes. They use services, check status and body, and validate JSON Schema contracts.
5. **Utilities:** configuration, test data, validation, logging, and enums.

## How to add a new service in 3 steps

**Step 1: Add the models** (only when the request or response has a fixed shape).

Create `models/request/CreateProductRequest.java` and `models/response/ProductResponse.java`. Give each field the same name as the JSON key, with a getter, and, for requests, a constructor.

**Step 2: Create the service class.** Extend `ApiClient`, and add one method per endpoint.

```java
package com.yourcompany.api.services;

import base.com.yourcompany.api.ApiClient;
import enums.utilities.com.yourcompany.api.Role;
import io.restassured.response.Response;

public class ProductService extends ApiClient {

    public ProductService(Role role) {
        super(role);
    }

    public Response getProduct(long id) {
        return get("/products/" + id);
    }
}
```

**Step 3: Create the test class.** Extend `ApiTestBase` so results are written automatically.

```java
package com.yourcompany.api.tests;

import base.com.yourcompany.api.ApiTestBase;
import com.example.services.ProductService;
import enums.utilities.com.yourcompany.api.Role;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductServiceTests extends ApiTestBase {

    @Test
    void getExistingProductReturns200() {
        Response response = new ProductService(Role.GUEST).getProduct(1);
        assertEquals(200, response.statusCode());
    }
}
```

Run `mvn test -Denv=dev -Dtest=ProductServiceTests` to check the new test.

## Test data

- The master workbook is `src/test/resources/testdata/API-Tests.xlsx`.
- Only rows with `Automation = Yes` are loaded.
- Columns are found by header name, so their order doesn't matter.
- Parameter groups use the `PREFIX_TYPE` format, for example `REG_POSITIVE` or `LOG_NEGATIVE`.

Placeholders you can use in request bodies:

| Placeholder | Result |
|---|---|
| `{timestamp}` | Current time in milliseconds |
| `{password}` | A new password that meets common policy rules |
| `<today>`, `<today-18y+1d>` | Today's date, with optional offsets in years, months, or days |
| `<len:N>` | A string of N letters `a` |

Results are written to `target/test-results/` and never to the master workbook.

## JSON Schema validation

Schemas live in `src/test/resources/schemas/`. The helper `SchemaAssertions` checks a response against a schema:

```java
SchemaAssertions.assertLoginResponse(response);                       // uses login-response.schema.json
SchemaAssertions.assertMatches(response, "schemas/product.schema.json"); // any schema on the classpath
```

A mismatch throws `AssertionError` with the failing path.

## Quality gates

Run these locally before pushing:

```bash
mvn spotless:check javadoc:javadoc javadoc:test-javadoc
```

The CI pipeline runs the same command. Spotless runs in the `validate` phase, so `mvn test` also fails on formatting problems.

## Continuous integration

The workflow in `.github/workflows/api-tests.yml`:

1. Uses the GitHub environment named by the `workflow_dispatch` input, or `qa` by default. Variables and secrets are read from that environment.
2. Checks that the API is reachable, and optionally resets test data.
3. Runs the static checks, then the tests with `-Denv=<environment>`.
4. Generates the Allure report and uploads results, report, logs, and the results workbook.
5. On `main`, publishes the Allure report to GitHub Pages.

Create these in **Settings → Environments** for `dev`,`qa` and `staging`:

| Type | Name | Example |
|---|---|---|
| Variable | `API_BASE_URL` | `https://staging-api.example.com` |
| Variable | `CUSTOMER_EMAIL` | `qa.customer@example.com` |
| Secret | `CUSTOMER_PASSWORD` | (set in GitHub, never in code) |
| Variable (optional) | `RESET_TEST_DATA_URL` | Endpoint that resets data before a run |

## Reports and logging

- **Allure results:** `target/allure-results/`
- **Allure HTML report:** `target/allure-reports/` (after `mvn allure:report`)
- **Logs:** `target/logs/` (configured in `log4j2.xml`)

## Troubleshooting

| Issue | Fix |
|---|---|
| `Missing configuration key` | Set the key in the environment file, or as the environment variable shown in the message |
| `Unknown environment` | Use `-Denv` with one of `dev`, `staging`, or `qa` |
| `Login failed ... status 401` | Check `CUSTOMER_EMAIL` and `CUSTOMER_PASSWORD` for the selected environment |
| `Cannot write results ... open in Excel` | Close the results workbook before running |
| Spotless check fails | Run `mvn spotless:apply` |
| Connection refused | Check `API_BASE_URL` and that the server is up |

## Author

**Omar Saad**, API Automation | Software Testing | Quality Assurance
GitHub: https://github.com/OmarSaad-97