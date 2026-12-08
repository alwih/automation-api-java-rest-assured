# automation-api-java-rest-assured

API test automation project for the public [JSONPlaceholder](https://jsonplaceholder.typicode.com) API.

The project grows in small phases. Each phase adds one capability and updates this file.
The current phase is **Phase 3: Serenity BDD reports**. A JUnit Platform suite runs the Cucumber scenarios through Maven Failsafe, and Serenity BDD builds an HTML report with the request and response of every API call.

## Tech stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 17 | Language |
| Maven | 3.8+ | Build and dependency management |
| Rest Assured | 6.3.0 | HTTP client and response checks |
| Cucumber | 8.0.4 | BDD scenarios in Gherkin |
| Cucumber PicoContainer | 8.0.4 | Shares scenario state between step classes |
| JUnit Platform Suite | 6.1.3 | Test runner for the Cucumber engine |
| Maven Failsafe | 3.6.1 | Runs the suite on `mvn verify` |
| Serenity BDD | 5.4.2 | Test report, request and response logging (`SerenityRest`) |
| AssertJ | 3.27.7 | Assertions |

The library versions follow the Serenity BDD 5.4.x BOM.

## Prerequisites

- JDK 17
- Maven 3.8 or later
- Internet access to `jsonplaceholder.typicode.com`

## How to run

Run all scenarios and build the report:

```bash
mvn clean verify
```

Maven Failsafe starts the JUnit Platform suite `CucumberTestSuite` in the `integration-test` phase. The suite runs every feature under `src/test/resources/features` on the Cucumber engine.
The Serenity report is built next, also when a scenario fails. Then the build fails when a scenario failed.
`mvn test` runs no scenario: Surefire is skipped.

Run only the scenarios with a tag:

```bash
mvn verify -Dcucumber.filter.tags="@smoke"
```

Tag expressions are supported:

```bash
mvn verify -Dcucumber.filter.tags="@users and not @smoke"
```

Run one scenario by name (regular expression):

```bash
mvn verify -Dcucumber.filter.name="^Get all users$"
```

Failsafe counts the scenarios that a filter leaves out as "Skipped".

> `-Dcucumber.features=<path>` is not used in this project. It bypasses the suite: Failsafe then reports `Tests run: 0` and a failed scenario still ends with BUILD SUCCESS.

### Report

| File | Content |
|------|---------|
| `target/site/serenity/index.html` | Full report: results by feature and tag, steps, request and response of every API call |
| `target/site/serenity/serenity-summary.html` | Single-page summary |

Step definitions send requests with `SerenityRest.given()`, so each request and response is shown under its step.
Rebuild the report from the last run without running the scenarios again:

```bash
mvn serenity:aggregate serenity:reports
```

### Tags

| Tag | Meaning |
|-----|---------|
| `@smoke` | Small set of key checks, fast feedback |
| `@regression` | Every scenario of a feature |
| `@posts`, `@users` | Resource under test |

## Project structure

```
.
├── pom.xml
└── src/test
    ├── java/com/automation/api
    │   ├── runners/CucumberTestSuite.java   # JUnit Platform suite
    │   ├── context/ScenarioContext.java     # state shared between step classes
    │   └── steps/                           # step definitions
    │       ├── CommonSteps.java             # base URI hook, status and list checks
    │       ├── PostSteps.java
    │       └── UserSteps.java
    └── resources
        ├── junit-platform.properties        # Cucumber glue, plugins, object factory, naming
        ├── serenity.conf                    # Serenity report settings
        └── features
            ├── posts/get_posts.feature
            └── users/get_users.feature
```

## Covered scenarios

| Feature | Scenario | Endpoint |
|---------|----------|----------|
| Get posts | Get one post by id (`@smoke`) | `GET /posts/1` |
| Get posts | Get all posts | `GET /posts` |
| Get users | Get one user by id (`@smoke`) | `GET /users/1` |
| Get users | Get all users | `GET /users` |

## Claude Code tooling

The project uses local skills and agents for [Claude Code](https://claude.com/claude-code). The `.claude/` folder is gitignored and is not part of the repository.

Project skills in `.claude/skills/`:

| Skill | Added in | Use |
|-------|----------|-----|
| `caveman` | Phase 1 | Short, low-token replies during test-fix loops |
| `ponytail` | Phase 1 | Write only the code the current task needs |
| `ship-phase` | Phase 1 | Run the checks, commit, push and print the PR text of a phase |
| `run-tests` | Phase 2 | Run scenarios by tag or name and read the test result |
| `serenity-report` | Phase 3 | Build, open and read the Serenity report; find the request and response of a failed step |

Project agents in `.claude/agents/`:

| Agent | Use |
|-------|-----|
| `qa-automation-engineer` | Designs test cases, writes Cucumber scenarios and Rest Assured step definitions, runs the scenarios |
| `feature-reviewer` | Read-only review of `.feature` files: plain language for non-technical readers, Gherkin structure, test design, step-definition fit |

`caveman` and `ponytail` are small local versions of community skills. The official plugins can be installed in Claude Code with:

```bash
/plugin marketplace add JuliusBrussee/caveman
```

```bash
/plugin marketplace add DietrichGebert/ponytail
```

## Roadmap

| Phase | Scope | Status |
|-------|-------|--------|
| 1 | Bootstrap: Maven, Rest Assured, Cucumber CLI | Done |
| 2 | JUnit Platform test runner, tags | Done |
| 3 | Serenity BDD reports | Done |
| 4 | API client layer, Lombok models, JSON schema checks, CRUD scenarios | Planned |
| 5 | SQLite database layer with Hibernate and Lombok | Planned |
| 6 | API-to-database checks (GET, POST, PUT, DELETE) | Planned |
| 7 | Data-driven and negative scenarios | Planned |
| 8 | CI with GitHub Actions | Planned |
