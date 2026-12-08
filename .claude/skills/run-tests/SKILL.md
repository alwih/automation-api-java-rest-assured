---
name: run-tests
description: Run the Cucumber scenarios of this project and read the result - all scenarios, by tag, by feature or by scenario name. Use when the user asks to run, rerun or check tests, or before a commit.
---

# Run tests

The JUnit Platform suite `runners/CucumberTestSuite` runs every feature under `src/test/resources/features`.
Maven Surefire starts the suite on `mvn test`.

## Commands

| Goal | Command |
|------|---------|
| All scenarios | `mvn clean test` |
| Smoke scenarios | `mvn test -Dcucumber.filter.tags="@smoke"` |
| One feature (resource tag) | `mvn test -Dcucumber.filter.tags="@users"` |
| Tag expression | `mvn test -Dcucumber.filter.tags="@regression and not @smoke"` |
| One scenario by name (regex) | `mvn test -Dcucumber.filter.name="^Get all users$"` |

## Do not use
- `-Dcucumber.features=<path>`: it bypasses the suite. Surefire then reports `Tests run: 0` and **BUILD SUCCESS even when a scenario fails**, and without `-Dsurefire.includeJUnit5Engines=cucumber` every scenario runs twice. Filter by tag or name instead.

## Read the result
1. Cucumber summary in the console: `<n> scenarios (<n> passed)`.
2. Surefire line: `Tests run: X, Failures: F, Errors: E, Skipped: S`.
   Scenarios that a tag or name filter leaves out are counted as **Skipped**. Those skips are expected.
3. Maven exit code: 0 = all selected scenarios passed. 1 = at least one failed.
4. Details: `target/surefire-reports/TEST-com.automation.api.runners.CucumberTestSuite.xml`.

## When a scenario fails
- Show the failing step, the `feature:line`, and the expected and actual values from the AssertJ message.
- Call the endpoint directly to see whether the API or the test changed: `curl -s https://jsonplaceholder.typicode.com/<path>`.
- `undefined step` means a step text has no matching step definition in `com.automation.api.steps`.
