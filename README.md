# API Automation Framework

A Java test framework for REST APIs, built on REST Assured, JUnit 5, Apache POI, Allure, and Maven.
It is designed as a reusable template: the login flow is the worked example, and every other API is added the same way.

![API Tests](https://github.com/OmarSaad-97/API-Automation-Framework/actions/workflows/api-tests.yml/badge.svg?branch=main)

## Flow

```mermaid
flowchart LR
    subgraph CFG ["Configuration"]
        P["config.properties<br/>config-demo.properties"] --> CR["ConfigReader"]
        ENV["Environment variables<br/>CUSTOMER_PASSWORD, ADMIN_PASSWORD"] --> CR
        CR --> ROLE["Role enum"]
    end

    subgraph LIVE ["Live path: LoginTests (runs now)"]
        LT["LoginTests<br/>JUnit @Test"] --> US["UserService<br/>guest client"]
        US --> AC["ApiClient"]
        LT --> SA["SchemaAssertions"]
        LT --> TM["TokenManager"]
        ROLE --> TM
        AC --> API(("ToolShop API<br/>POST /users/login"))
        TM -->|"login once per role"| API
    end

    subgraph DD ["Data-driven path (template, not used by LoginTests)"]
        WB[("API-Tests.xlsx<br/>Test Cases sheet")] --> ETC["ApiExcelTestCases<br/>Automation = Yes"]
        ETC --> PT["Parameterized test<br/>(your future tests)"]
        PT --> SVC["Service class<br/>extends ApiClient"]
        SVC --> AC
        PT --> REC["ApiTestResultRecorder"]
    end

    subgraph REP ["Reporting and logs"]
        LT --> ATB["ApiTestBase<br/>@ExtendWith TestLogging<br/>@AfterAll"]
        PT --> ATB
        ATB --> LOG["TestLogging and LoggingFilter<br/>secrets masked"]
        LOG --> LOGF[("target/logs")]
        LT -.-> ALR[("target/allure-results")]
        ALR --> ALLURE["allure:serve<br/>or GitHub Pages"]
        REC -->|"after each class"| EW["ApiExcelResultWriter<br/>writes only if results exist"]
        EW --> RES[("target/test-results")]
    end

    API -.->|"request and response"| LOG
```

## Flow

The framework has two paths. The **live path** is `LoginTests`, which runs against the ToolShop demo API. The **data-driven path** is the template for future tests, which read their cases from Excel.

### Live path: `LoginTests`

1. `ConfigReader` loads `config.properties` and `config-demo.properties` for the selected environment (`-Denv=demo`). Passwords come from the `CUSTOMER_PASSWORD` and `ADMIN_PASSWORD` environment variables, never from a file.
2. `Role.CUSTOMER` reads the account email and password through `ConfigReader`.
3. `LoginTests` calls `UserService`, a guest client, to send `POST /users/login` with a `LoginRequest` body.
4. `UserService` extends `ApiClient`, which builds the request with the base URL and JSON headers, then sends it.
5. `LoginTests` checks the response against `login-response.schema.json` through `SchemaAssertions`, then checks the status code and token fields.
6. `TokenManager` logs in once per role, caches the token, and returns the cached value on later calls until it is close to expiry. `LoginTests` uses it to confirm caching works.

### Data-driven path (template, not used by `LoginTests`)

1. `ApiExcelTestCases` reads the rows in `API-Tests.xlsx` where `Automation = Yes`, and resolves placeholders such as `{password}` and `<today-18y>`.
2. A parameterized test receives one row and calls a service method.
3. The service extends `ApiClient`, which builds the request, attaches the bearer token from `TokenManager` when the role is authenticated, and sends it.
4. `ApiTestResultRecorder` stores the actual status and body for each row.
5. When the test class finishes, `ApiTestBase` calls `ApiExcelResultWriter`, which copies the workbook to `target/test-results` and writes the results to that copy. If nothing was recorded, the writer does nothing.

### Logging and reporting (both paths)

- `ApiTestBase` registers `TestLogging`, which logs a START, SUCCESS, or FAILED line for every test.
- `LoggingFilter` logs each request and response. The `Authorization` header and any `password`, `access_token`, or `token` values are masked. Logs go to `target/logs`.
- Allure writes its results to `target/allure-results`. Run `./mvnw allure:serve` to open the report, or let the CI job publish it to GitHub Pages.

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

Select an environment with `-Denv=<name>`. Supported values are `demo`, `dev`, `staging`, and `qa`. If you omit it, `dev` is used.

Each key is resolved from the first source that has a non-blank value:

| File | Contents |
|---|---|
| `config.properties` | Settings shared by all environments (timeouts, test data paths, reporting) |
| `config-demo.properties` | ToolShop public practice API base URL and demo account emails |
| `config-dev.properties` | Dev base URL and account emails |
| `config-staging.properties` | Staging base URL and account emails |
| `config-qa.properties` | QA base URL and account emails |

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
| `./mvnw clean test -Denv=demo` | Run all tests against the ToolShop demo API |
| `./mvnw clean test -Denv=dev` | Run all tests against dev |
| `./mvnw clean test -Denv=staging` | Run all tests against staging |
| `./mvnw clean test -Denv=qa` | Run all tests against QA |
| `./mvnw test -Denv=demo -Dtest=LoginTests` | Run the login tests only |
| `./mvnw test -Denv=demo -Dgroups=login` | Run every test tagged `login` |
| `./mvnw allure:serve` | Generate the Allure report and open it in a browser |
| `./mvnw spotless:check` | Check formatting |
| `./mvnw spotless:apply` | Fix formatting |
| `./mvnw javadoc:javadoc javadoc:test-javadoc` | Build API docs (also serves as the Javadoc lint step) |

On Windows PowerShell, use .\mvnw.cmd in place of ./mvnw.

Generated documentation:

- Main code: `target/site/apidocs/index.html`
- Test code: `target/site/testapidocs/index.html`

## Login tests

`src/test/java/com/yourcompany/api/tests/LoginTests.java` runs against the public ToolShop practice API (`https://api.practicesoftwaretesting.com`). It is the worked example for the framework and the only test class that runs by default.

| Test | What it checks |
|---|---|
| `validCredentialsReturnToken` | A valid customer login returns 200, a token that matches `login-response.schema.json`, and a bearer token type |
| `wrongPasswordIsRejected` | A wrong password returns 401 |
| `emptyCredentialsAreRejected` | Empty credentials return a 4xx client error |
| `tokenManagerReusesCachedToken` | `TokenManager` logs in once and returns the cached token on the next call |

The demo account and its password are public values published on the ToolShop site. Set the password as an environment variable, not in a file:

```powershell
$env:CUSTOMER_PASSWORD = "welcome01"
$env:ADMIN_PASSWORD = "welcome01"
.\mvnw.cmd -B clean test -Denv=demo
```

Expected result: `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`.

To view the report in your browser after a run:

```powershell
.\mvnw.cmd -B allure:serve
```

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

The CI pipeline runs two groups of steps. The static checks (formatting, compilation, and Javadoc) run on every push and pull request. The API steps (reachability check, tests, and report) run only when the repository variable `RUN_API_TESTS` is set to `true`. The `demo` environment is the default in the manual run form, and it must have `CUSTOMER_PASSWORD` and `ADMIN_PASSWORD` set as secrets.

The Allure report is published to GitHub Pages from `main` when the tests run. Enable it under **Settings → Pages** with **Source** set to **GitHub Actions**.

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
