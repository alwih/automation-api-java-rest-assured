# automation-api-java-rest-assured

[![Tests](https://github.com/alwih/automation-api-java-rest-assured/actions/workflows/tests.yml/badge.svg)](https://github.com/alwih/automation-api-java-rest-assured/actions/workflows/tests.yml)

API test automation project for the public [JSONPlaceholder](https://jsonplaceholder.typicode.com) API.

The project grows in small phases. Each phase adds one capability and updates this file.
The current phase is **Phase 8: continuous integration**. GitHub Actions runs every scenario on each push to `main` and on each pull request, and keeps the Serenity report as a download. Phase 7 added data-driven and negative scenarios. Scenario Outlines run the same steps with several rows of data, Datafaker builds random post payloads, and `@negative` scenarios cover numbers out of range and empty results. A local SQLite database, built with Hibernate and Lombok entities, holds a snapshot of the JSONPlaceholder users and posts. Scenarios compare API answers with database rows, and save created, changed and deleted posts in the database. Step definitions call API classes, responses map to Lombok models, and JSON schemas check the shape of responses. Serenity BDD builds an HTML report with the request and response of every API call.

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
| GitHub Actions | - | Runs the suite on push and pull request, keeps the Serenity report |
| Serenity BDD | 5.4.2 | Test report, request and response logging (`SerenityRest`), environment settings |
| JSON Schema Validator | 6.3.0 | Checks the shape of a response against a JSON schema |
| Lombok | 1.18.48 | Models and entities without boilerplate code |
| Hibernate ORM | 7.4.18.Final | Maps the database tables to Java entities |
| Hibernate community dialects | 7.4.18.Final | SQLite dialect for Hibernate |
| SQLite JDBC | 3.54.1.0 | File database for test data, no server needed |
| Datafaker | 2.5.4 | Random post titles and texts for write scenarios |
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

### Environments

The base URL comes from `src/test/resources/serenity.conf`. Without a setting, the scenarios call the public API (`default`).
Select another environment by name, for example a local [json-server](https://github.com/typicode/json-server) on port 3000:

```bash
mvn verify -Denvironment=local
```

### Test database

The scenarios tagged `@db` use a SQLite file database: `target/jsonplaceholder.db`.
On the first database step of a run, Hibernate creates the tables from the entities and loads `src/test/resources/db/seed.sql`, a snapshot of the 10 users and 100 posts of JSONPlaceholder.
Before every `@db` scenario, a hook deletes all rows and loads the snapshot again, so each scenario starts from the same data.

JSONPlaceholder does not keep writes. The test database plays the part of the system that keeps the data:

| Scenario | API call | Database action | Check |
|----------|----------|-----------------|-------|
| A user / a post matches the test database | `GET` | - | the row equals the API answer, field by field |
| Save a new post | `POST /posts` | insert the answer | 101 posts, post 101 has the title that was sent |
| Save a changed post | `PUT /posts/1` | update the row with the answer | still 100 posts, post 1 has the new title |
| Remove a deleted post | `DELETE /posts/1` | delete the row only when the API confirms (200, empty body) | 99 posts, post 1 is gone |

The checks of the write scenarios use the data the scenario sent, not the answer that was saved, so a wrong API answer fails the scenario.

Each database step adds the row it read or saved to the Serenity report as a `Test database row` evidence block.

```bash
mvn verify -Dcucumber.filter.tags="@db"
```

### Data-driven scenarios

A `Scenario Outline` runs the same steps once for each row of its `Examples` table. Each row is one scenario in the report.
A row stands for one partition of the data: the first number, a number in the middle of the range, the last number, and a number that does not exist. The key row of an outline sits in its own `Examples` block tagged `@smoke`.

| Partition | Rows used |
|-----------|-----------|
| Middle and last record | post 50 and 100, user 5 and 10, comment 500 |
| Unknown number | post 0, 101 and -1, user 0, 11 and -1, comment 0, 501 and -1 |
| Valid query, empty result | posts of user 11, comments of post 101 |

A result that differs (success or "does not exist") is a separate outline, so each outline proves one behavior.

The write scenario `Create a post with a random title and text` (step `the client creates a random post for user number <n>`) gets its data from Datafaker (`data/PostData`). The values change on every run, so the scenario compares the answer with the title and text that the client sent. The request body of each run is in the Serenity report.

### Continuous integration

The workflow `.github/workflows/tests.yml` (name `Tests`) runs on every push to `main`, on every pull request and on demand.
It sets up JDK 17 (Temurin) with the Maven cache, runs `mvn -B -ntp verify` and uploads `target/site/serenity/` as the artifact `serenity-report` (kept 14 days), also when a scenario fails. A failed scenario fails the job.

Run a subset on demand: **Actions > Tests > Run workflow**, then enter a tag expression in the `tags` input, for example `@smoke` or `@posts and not @db`. An empty input runs every scenario.
The scenarios call the public JSONPlaceholder API and need no secret.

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
| `@posts`, `@users`, `@comments` | Resource under test |
| `@db` | Scenario uses the test database |
| `@negative` | Scenario expects a refusal ("does not exist") or an empty result |

Run only the negative cases:

```bash
mvn verify -Dcucumber.filter.tags="@negative"
```

## Project structure

```
.
├── pom.xml
├── .github/workflows/tests.yml          # GitHub Actions: run scenarios, upload report
└── src/test
    ├── java/com/automation/api
    │   ├── runners/CucumberTestSuite.java   # JUnit Platform suite
    │   ├── context/ScenarioContext.java     # state shared between step classes
    │   ├── client/                          # one class per API resource
    │   │   ├── ApiSpec.java                 # base URL and JSON settings for every request
    │   │   ├── PostsApi.java
    │   │   ├── UsersApi.java
    │   │   └── CommentsApi.java
    │   ├── data/PostData.java               # Datafaker payloads
    │   ├── model/                           # Lombok models: Post, User, Comment
    │   ├── db/
    │   │   ├── HibernateUtil.java           # session factory, creates and fills the database
    │   │   ├── entity/                      # UserEntity, PostEntity
    │   │   └── repository/                  # UserRepository, PostRepository
    │   └── steps/                           # step definitions
    │       ├── CommonSteps.java             # result, list size and schema checks
    │       ├── PostSteps.java
    │       ├── UserSteps.java
    │       ├── CommentSteps.java
    │       └── DatabaseSteps.java
    └── resources
        ├── junit-platform.properties        # Cucumber glue, plugins, object factory, naming
        ├── serenity.conf                    # report settings, environments, database URL
        ├── schemas/                         # JSON schemas: post.json, user.json, comment.json
        ├── db/seed.sql                      # snapshot of users and posts
        └── features
            ├── posts/                       # get, create, update and delete posts
            ├── users/get_users.feature
            ├── comments/get_comments.feature
            └── database/                    # check_database, compare_database
```

## Covered scenarios

A row of an outline is one scenario in the report: 50 scenarios in total, 6 with `@smoke`.

| Feature | Scenario | Rows | Endpoint |
|---------|----------|------|----------|
| Get posts | Get one post by number (`@smoke`) | - | `GET /posts/1` |
| Get posts | Get all posts | - | `GET /posts` |
| Get posts | Get a post by number with its author | posts 50, 100 | `GET /posts/{n}` |
| Get posts | Each user has 10 posts | users 1, 5, 10 | `GET /posts?userId={n}` |
| Get posts | The system returns no posts for a user that does not exist (`@negative`) | user 11 | `GET /posts?userId=11` |
| Get posts | The system says a post with an unknown number does not exist (`@negative`) | 0, 101, -1 | `GET /posts/{n}` |
| Create a post | Create a post (`@smoke`) | - | `POST /posts` |
| Create a post | Create a post with a random title and text | users 1, 10 | `POST /posts` |
| Update a post | Replace all details of a post | - | `PUT /posts/1` |
| Update a post | Change only the title of a post | 3 titles | `PATCH /posts/1` |
| Update a post | The system says a post that does not exist cannot be replaced (`@negative`) | post 101 | `PUT /posts/101` |
| Delete a post | Delete a post | - | `DELETE /posts/1` |
| Get comments | Each post has 5 comments (`@smoke` on post 1) | posts 1, 50, 100 | `GET /posts/{n}/comments` |
| Get comments | Get one comment by number | comments 1, 500 | `GET /comments/{n}` |
| Get comments | The system returns no comments for a post that does not exist (`@negative`) | post 101 | `GET /posts/101/comments` |
| Get comments | The system says a comment with an unknown number does not exist (`@negative`) | 0, 501, -1 | `GET /comments/{n}` |
| Get users | Get all users | - | `GET /users` |
| Get users | Get a user by number (`@smoke` on user 1) | users 1, 5, 10 | `GET /users/{n}` |
| Get users | The system says a user with an unknown number does not exist (`@negative`) | 0, 11, -1 | `GET /users/{n}` |
| Check the test database | Count the users and posts in the test database (`@smoke`) | - | - |
| Check the test database | Read a user from the test database | users 1, 10 | - |
| Check the test database | The test database has no user number 11 (`@negative`) | user 11 | - |
| Check the test database | Read one post from the test database | - | - |
| Compare the system with the test database | A user from the system matches the test database (`@smoke` on user 1) | users 1, 5, 10 | `GET /users/{n}` |
| Compare the system with the test database | A post from the system matches the test database | posts 1, 50, 100 | `GET /posts/{n}` |
| Compare the system with the test database | Save a new post in the test database | - | `POST /posts` |
| Compare the system with the test database | Save a changed post in the test database | - | `PUT /posts/1` |
| Compare the system with the test database | Remove a deleted post from the test database | - | `DELETE /posts/1` |

JSONPlaceholder does not save writes: it answers as if the write worked. The write scenarios check the answer itself, not a later read.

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
| `add-endpoint` | Phase 4 | Add coverage for one endpoint: API class, model, schema, feature, steps |
| `db-entity` | Phase 5 | Add a table to the test database: entity, repository, seed rows; check the database file |
| `test-data` | Phase 7 | Scenario Outline and Examples rules, partitions, negative cases, Datafaker payloads |
| `ci-workflow` | Phase 8 | GitHub Actions file, run with a tag filter, read a run and a failed run, find the report artifact |

Project agents in `.claude/agents/`:

| Agent | Use |
|-------|-----|
| `qa-automation-engineer` | Designs test cases, writes Cucumber scenarios and Rest Assured step definitions, runs the scenarios |
| `test-failure-triage` | Read-only: reads the Serenity report, the test database and the live API, and says whether a failure comes from the API, the test data or the test code (Phase 6) |
| `feature-reviewer` | Read-only review of `.feature` files: plain language for non-technical readers, Gherkin structure, Outline and Examples checks, test design, step-definition fit |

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
| 4 | API client layer, Lombok models, JSON schema checks, CRUD scenarios | Done |
| 5 | SQLite database layer with Hibernate and Lombok | Done |
| 6 | API-to-database checks (GET, POST, PUT, DELETE) | Done |
| 7 | Data-driven and negative scenarios | Done |
| 8 | CI with GitHub Actions | Done |
