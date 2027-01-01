# Contributing

Thank you for considering a contribution to this framework. This guide explains how to set up the project, add new tests and services, and prepare a pull request.

## Ground rules

- **Never commit credentials.** Passwords and tokens belong in environment variables. Do not put them in any `.properties` file, test class, or workflow file.
- **Keep tests independent.** Each test must set up its own data and must not depend on another test running first.
- **Keep API calls in services.** Tests call service methods and assert on the response. They do not build requests directly.
- **Keep configuration in `ConfigReader`.** Do not hard-code URLs, accounts, or file paths in Java code.

## Setup

1. Install JDK 27 and Git.
2. Clone the repository and run the checks:

   ```bash
   git clone https://github.com/OmarSaad-97/API-Automation-Framework.git
   cd API-Automation-Framework
   ./mvnw -B spotless:check test-compile javadoc:javadoc javadoc:test-javadoc
   ./mvnw -B clean test -Denv=demo
   ```

   On Windows, use `mvnw.cmd` instead of `./mvnw`.

3. Set the passwords for the environment you test against. For the public ToolShop demo (`-Denv=demo`), the value is `welcome01` for both accounts:

   ```bash
   export CUSTOMER_PASSWORD=welcome01
   export ADMIN_PASSWORD=welcome01
   ```

   On Windows PowerShell:

   ```powershell
   $env:CUSTOMER_PASSWORD = "welcome01"
   $env:ADMIN_PASSWORD = "welcome01"
   ```

   For `dev`, `staging`, or `qa`, use the passwords for those accounts. Never put a password in a properties file, a test class, or a commit.

Run these in the same terminal window where you run the tests. Environment variables last only for that window.

## Adding a new service

1. Create the request and response models under `models/request/` and `models/response/`, only when the payload has a fixed shape.
2. Create a service class under `services/` that extends `ApiClient`, with one method per endpoint. Each method returns a raw `Response`.
3. Add a `package-info.java` entry only when you create a new package.
4. Add Javadoc to the class and to every public method. Describe what the endpoint does and what the method returns.

## Adding a new test

1. Create a test class under `tests/` that extends `ApiTestBase`, so results are written to the results workbook.
2. Name the class after the feature it tests, for example `ProductServiceTests`. The file name must match the class name.
3. For data-driven tests, add rows to `src/test/resources/testdata/Data.xlsx` with `Automation = Yes` and a parameter group in the `PREFIX_TYPE` format, for example `REG_POSITIVE` or `LOG_NEGATIVE`.
4. Cover the edge cases in the test plan. At minimum, include:
   - a valid request (happy path)
   - a missing or empty field
   - a boundary value
   - an invalid or missing token, for protected endpoints
5. Validate response contracts with `SchemaAssertions` when the response shape matters.

## Adding configuration

- Shared settings go in `config.properties`.
- Environment-specific settings (URLs, account emails) go in `config-<env>.properties`.
- Secrets are read as environment variables. Document any new variable in `.env.example`.
- If you add an environment, also add its name to `KNOWN_ENVIRONMENTS` in `ConfigReader`, update the workflow choices, and create the matching GitHub environment.

## Code style

- Run `./mvnw spotless:apply` before you commit. The build fails on formatting problems, so this saves a round trip.
- Use JUnit 5 assertions, such as `assertEquals` and `assertTrue`.
- Write Javadoc for every public class and method. Build it with `./mvnw javadoc:javadoc` to check it.

## Commit messages

Use short, imperative messages in the present tense:

```text
Add login negative test cases
Fix token refresh when expires_in is missing
Update README with QA environment
```

## Pull request checklist

Before you open a pull request, confirm that:

- [ ] `./mvnw spotless:check` passes
- [ ] `./mvnw javadoc:javadoc javadoc:test-javadoc` passes without errors
- [ ] `./mvnw clean test -Denv=dev` passes, or you explain which failures are expected
- [ ] No passwords, tokens, or personal data are in the changes
- [ ] New configuration keys are documented in `.env.example` or the README
- [ ] The README is updated if you added a service, test type, or environment
- [ ] The description explains what changed and why

## Reporting issues

Open an issue with:

- the command you ran, and the environment (`-Denv=...`)
- the full error message, with any secrets removed
- the relevant log file from `target/logs/`

## License

By contributing, you agree that your contributions are licensed under the MIT License in `LICENSE`.