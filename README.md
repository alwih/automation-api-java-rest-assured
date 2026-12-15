# automation-api-java-rest-assured

[![Tests](https://github.com/alwih/automation-api-java-rest-assured/actions/workflows/tests.yml/badge.svg)](https://github.com/alwih/automation-api-java-rest-assured/actions/workflows/tests.yml)

API test automation project for the public [JSONPlaceholder](https://jsonplaceholder.typicode.com) API.

The project grows in small phases. Each phase adds one capability and updates this file.
The current phase is **Phase 16: nightly CI and report page**. GitHub Actions also runs every scenario each night, writes the scenario counts to the job summary, and publishes the single-page report of `main` on [GitHub Pages](https://alwih.github.io/automation-api-java-rest-assured/). Phase 15 added code quality checks: Spotless checks the Java format in `mvn verify`, Maven Enforcer checks the Java and Maven versions, and Dependabot opens update pull requests. Phase 14 made the scenarios run in parallel (4 threads), with the test database scenarios one at a time. Phase 13 added contract checks. Every item of a list answer is checked against the schema of one item, and `@contract` scenarios check that each kind of answer (read, list, add, change, remove, unknown number) comes in JSON and within a response time limit set per environment in `serenity.conf`. Phase 12 added comments and todos to the test database: it also holds the 500 comments and 200 todos of JSONPlaceholder, and scenarios compare a comment and a todo from the API with the database row. Phase 11 added albums and photos: scenarios read the albums of each user and the photos of each album, the first, middle and last album and photo, and unknown numbers. Phase 10 added todos: the todos of each user, filtered by status (done or not done), and marking a todo as done. Phase 9 renamed the scenario titles to name the outcome and added one shared step that checks the number of a post, user, comment or todo. Phase 8 added continuous integration: GitHub Actions runs every scenario on each push to `main` and on each pull request, and keeps the Serenity report as a download. Phase 7 added data-driven and negative scenarios. Scenario Outlines run the same steps with several rows of data, Datafaker builds random post payloads, and `@negative` scenarios cover numbers out of range and empty results. A local SQLite database, built with Hibernate and Lombok entities, holds a snapshot of the JSONPlaceholder users and posts. Scenarios compare API answers with database rows, and save created, changed and deleted posts in the database. Step definitions call API classes, responses map to Lombok models, and JSON schemas check the shape of responses. Serenity BDD builds an HTML report with the request and response of every API call.

## Tech stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 17 | Language |
| Maven | 3.8+ | Build and dependency management |
| Rest Assured | 7.0.0 | HTTP client and response checks |
| Cucumber | 8.1.0 | BDD scenarios in Gherkin |
| Cucumber PicoContainer | 8.1.0 | Shares scenario state between step classes |
| JUnit Platform Suite | 6.1.3 | Test runner for the Cucumber engine |
| Maven Failsafe | 3.6.1 | Runs the suite on `mvn verify` |
| GitHub Actions | - | Runs the suite on push and pull request, keeps the Serenity report |
| Serenity BDD | 5.4.3 | Test report, request and response logging (`SerenityRest`), environment settings |
| JSON Schema Validator | 7.0.0 | Checks the shape of a response against a JSON schema |
| Lombok | 1.18.48 | Models and entities without boilerplate code |
| Hibernate ORM | 7.4.18.Final | Maps the database tables to Java entities |
| Hibernate community dialects | 7.4.18.Final | SQLite dialect for Hibernate |
| SQLite JDBC | 3.54.1.0 | File database for test data, no server needed |
| Datafaker | 2.5.4 | Random post titles and texts for write scenarios |
| AssertJ | 3.27.7 | Assertions |
| Spotless (Palantir Java Format) | 3.12.0 | Java code format, checked in `mvn verify` |
| Maven Enforcer | 3.7.0 | Stops the build on Java older than 17 or Maven older than 3.8 |
| Dependabot | - | Weekly update pull requests for Maven and GitHub Actions |

The library versions follow the Serenity BDD 5.4.x BOM.

## Prerequisites

- JDK 17
- Maven 3.8 or later
- Internet access to `jsonplaceholder.typicode.com`
- Node.js 18 or later, only for the `local` environment (json-server)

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
mvn verify -Dcucumber.filter.name="^The system returns all 10 users$"
```

Failsafe counts the scenarios that a filter leaves out as "Skipped".

### Code format

`mvn verify` checks the Java format with Spotless (Palantir Java Format, no unused imports) and fails on a badly formatted file. Format the code before a commit:

```bash
mvn spotless:apply
```

Maven Enforcer stops the build at the start when Java is older than 17 or Maven is older than 3.8.

### Parallel run

The scenarios run on 4 threads at the same time (`junit-platform.properties`, fixed strategy). A full run takes about 14 s of scenario time instead of about 42 s one after another.
The scenarios tagged `@db` share one SQLite file. They hold the exclusive resource `test-database`, so only one `@db` scenario runs at a time; the other scenarios go on next to it.
Each scenario thread has its own Datafaker instance. The Hibernate session factory is built, reset and closed in `synchronized` methods.

Run one scenario after another, for example to read the console output in order:

```bash
mvn verify -Dcucumber.execution.parallel.enabled=false
```

> `-Dcucumber.features=<path>` is not used in this project. It bypasses the suite: Failsafe then reports `Tests run: 0` and a failed scenario still ends with BUILD SUCCESS.

### Environments

The base URL comes from `src/test/resources/serenity.conf`. Without a setting, the scenarios call the public API (`default`).
Select another environment by name with `-Denvironment=<name>`.

The `local` environment is a [json-server](https://github.com/typicode/json-server) 0.17.4 on `127.0.0.1`, port 3000, with a copy of the 100 posts (`src/test/local-server/db.json`). Unlike the public API, it keeps every new post, change and delete, so a scenario can read back what it wrote.
json-server writes each change to its file, so it gets a copy. The copy goes to the temp folder: `mvn clean` deletes `target/`, and json-server stops on the next write when its file is gone.

```bash
cp src/test/local-server/db.json "${TMPDIR:-/tmp}/db.json"
```

```bash
npx --yes json-server@0.17.4 "${TMPDIR:-/tmp}/db.json" --host 127.0.0.1 --port 3000
```

In a second terminal, run the scenarios tagged `@local`:

```bash
mvn verify -Denvironment=local -Dcucumber.filter.tags="@local"
```

Version 0.17.x is pinned: json-server 1.x gives text numbers (`"101"`) to new items.
`--host 127.0.0.1` is needed: without it, Node can listen only on the IPv6 address `::1` for `localhost` (as on the GitHub Ubuntu runner), and Java then cannot connect.
A default run leaves the `@local` scenarios out (`cucumber.filter.tags=not @local` in `junit-platform.properties`). A `-Dcucumber.filter.tags` on the command line replaces that filter; when it selects `@local` scenarios in another environment (for example `@posts`), a hook skips them with the message `@local scenarios run only with -Denvironment=local`.
The other scenarios check the behavior of the public API (new post always number 101, writes not kept) and are not meant for `local`.

The same file sets the response time limit for the `@contract` scenarios: `api.max.response.ms` (3000 ms) in the `all` block applies to every environment. An environment block can set its own value.

### Test database

The scenarios tagged `@db` use a SQLite file database: `target/jsonplaceholder.db`.
On the first database step of a run, Hibernate creates the tables from the entities and loads `src/test/resources/db/seed.sql`, a snapshot of the 10 users, 100 posts, 500 comments and 200 todos of JSONPlaceholder.
Before every `@db` scenario, a hook deletes all rows and loads the snapshot again, so each scenario starts from the same data.

JSONPlaceholder does not keep writes. The test database plays the part of the system that keeps the data:

| Scenario | API call | Database action | Check |
|----------|----------|-----------------|-------|
| A user, post, comment or todo matches the test database | `GET` | - | the row equals the API answer, field by field |
| One more post after a new post is saved | `POST /posts` | insert the answer | 101 posts, post 101 has the title that was sent |
| New title after a changed post is saved | `PUT /posts/1` | update the row with the answer | still 100 posts, post 1 has the new title |
| One post less after a deleted post is removed | `DELETE /posts/1` | delete the row only when the API confirms (200, empty body) | 99 posts, post 1 is gone |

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

The write scenario `The system returns the random title and text that the client sent` (step `the client creates a random post for user number <n>`) gets its data from Datafaker (`data/PostData`). The values change on every run, so the scenario compares the answer with the title and text that the client sent. The request body of each run is in the Serenity report.

### Continuous integration

The workflow `.github/workflows/tests.yml` (name `Tests`) runs on every push to `main`, on every pull request, every night at 01:00 UTC on `main`, and on demand.
It sets up JDK 17 (Temurin) with the Maven cache, runs `mvn -B -ntp verify` and uploads `target/site/serenity/` as the artifact `serenity-report` (kept 14 days), also when a scenario fails. A failed scenario fails the job.
The job summary of each run shows the number of scenarios: total, passed, failed, errors and skipped (from `target/failsafe-reports/failsafe-summary.xml`).

A push to `main` and the nightly run also publish the single-page report (`serenity-summary.html`) on GitHub Pages: https://alwih.github.io/automation-api-java-rest-assured/. The page shows the last run of `main`, also when a scenario failed. Pull requests publish nothing. The second job `publish-report` deploys the page; only that job has the `pages: write` and `id-token: write` permissions. The repository setting **Settings > Pages > Source** must be **GitHub Actions**.

The second job `local-server` sets up Node.js 22, starts json-server with a copy of `src/test/local-server/db.json` in the background, waits until it answers, and runs `mvn -B -ntp verify -Denvironment=local -Dcucumber.filter.tags="@local"`. Its report is the artifact `serenity-report-local`. A failed `@local` scenario fails this job.

Run a subset on demand: **Actions > Tests > Run workflow**, then enter a tag expression in the `tags` input, for example `@smoke` or `@posts and not @db`. An empty input runs every scenario. The input applies to the job `verify` only; `local-server` always runs the `@local` scenarios.
The scenarios call the public JSONPlaceholder API and need no secret.

Dependabot (`.github/dependabot.yml`) opens weekly update pull requests for Maven and GitHub Actions. Serenity, Rest Assured, Cucumber and JUnit Platform come as one group, because the Serenity BDD BOM sets their versions together (Serenity 5.4.3 needs Rest Assured 7.0.0 and Cucumber 8.1.0). Major updates of the Maven plugins are left out because the build supports Maven 3.8.

### Report

| File | Content |
|------|---------|
| `target/site/serenity/index.html` | Full report: results by feature and tag, steps, request and response of every API call |
| `target/site/serenity/serenity-summary.html` | Single-page summary (the last run of `main` is on [GitHub Pages](https://alwih.github.io/automation-api-java-rest-assured/)) |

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
| `@posts`, `@users`, `@comments`, `@todos`, `@albums`, `@photos` | Resource under test |
| `@db` | Scenario uses the test database |
| `@contract` | Scenario checks the data format or the response time of an answer |
| `@local` | Scenario needs the local json-server (`-Denvironment=local`); left out of a default run |
| `@negative` | Scenario expects a refusal ("does not exist") or an empty result |

Run only the negative cases:

```bash
mvn verify -Dcucumber.filter.tags="@negative"
```

## Project structure

```
.
├── pom.xml
├── .github/workflows/tests.yml          # GitHub Actions: run scenarios (also nightly), job summary, report artifact, GitHub Pages, local json-server job
├── .github/dependabot.yml               # Weekly Maven and Actions update pull requests
└── src/test
    ├── local-server/db.json                 # posts for the local json-server
    ├── java/com/automation/api
    │   ├── runners/CucumberTestSuite.java   # JUnit Platform suite
    │   ├── context/ScenarioContext.java     # state shared between step classes
    │   ├── client/                          # one class per API resource
    │   │   ├── ApiSpec.java                 # base URL, JSON settings, response time limit and environment name
    │   │   ├── PostsApi.java
    │   │   ├── UsersApi.java
    │   │   ├── CommentsApi.java
    │   │   ├── TodosApi.java
    │   │   ├── AlbumsApi.java
    │   │   └── PhotosApi.java
    │   ├── data/PostData.java               # Datafaker payloads
    │   ├── model/                           # Lombok models: Post, User, Comment, Todo, Album, Photo
    │   ├── db/
    │   │   ├── HibernateUtil.java           # session factory, creates and fills the database
    │   │   ├── entity/                      # UserEntity, PostEntity, CommentEntity, TodoEntity
    │   │   └── repository/                  # UserRepository, PostRepository, CommentRepository, TodoRepository
    │   └── steps/                           # step definitions
    │       ├── CommonSteps.java             # result, number, title, list size, schema, data format and time checks
    │       ├── PostSteps.java
    │       ├── UserSteps.java
    │       ├── CommentSteps.java
    │       ├── TodoSteps.java
    │       ├── AlbumSteps.java
    │       ├── PhotoSteps.java
    │       └── DatabaseSteps.java
    └── resources
        ├── junit-platform.properties        # Cucumber glue, plugins, object factory, naming, parallel run
        ├── serenity.conf                    # report settings, environments, database URL, time limit
        ├── schemas/                         # JSON schemas: post, user, comment, todo, album, photo
        ├── db/seed.sql                      # snapshot of users, posts, comments and todos
        └── features
            ├── posts/                       # get, create, update and delete posts; keep_post (@local)
            ├── users/get_users.feature
            ├── comments/get_comments.feature
            ├── todos/                       # get_todos, update_todo
            ├── albums/get_albums.feature
            ├── photos/get_photos.feature
            ├── database/                    # check_database, compare_database
            └── contract/check_answers.feature   # data format and response time
```

## Covered scenarios

A row of an outline is one scenario in the report: 109 scenarios in a default run, 13 with `@smoke`, and 3 `@local` scenarios for the local json-server. The list scenarios (all posts, all users, and the items of a user, post or album) also check every item of the list against its schema.

| Feature | Scenario | Rows | Endpoint |
|---------|----------|------|----------|
| Get posts | The system returns all 100 posts | - | `GET /posts` |
| Get posts | The system returns a post by its number with its author (`@smoke` on post 1) | posts 1, 50, 100 | `GET /posts/{n}` |
| Get posts | Each user has 10 posts | users 1, 5, 10 | `GET /posts?userId={n}` |
| Get posts | The system returns no posts for a user that does not exist (`@negative`) | user 11 | `GET /posts?userId=11` |
| Get posts | The system says a post with an unknown number does not exist (`@negative`) | 0, 101, -1 | `GET /posts/{n}` |
| Create a post | The system accepts a new post and gives it number 101 (`@smoke`) | - | `POST /posts` |
| Create a post | The system returns the random title and text that the client sent | users 1, 10 | `POST /posts` |
| Update a post | The system returns the post with all details replaced | - | `PUT /posts/1` |
| Update a post | The system returns the post with only the title changed | 3 titles | `PATCH /posts/1` |
| Update a post | The system says a post that does not exist cannot be replaced (`@negative`) | post 101 | `PUT /posts/101` |
| Delete a post | The system accepts the delete of a post and returns no post details | - | `DELETE /posts/1` |
| Get comments | Each post has 5 comments (`@smoke` on post 1) | posts 1, 50, 100 | `GET /posts/{n}/comments` |
| Get comments | A comment found by its number belongs to its post | comments 1, 250, 500 | `GET /comments/{n}` |
| Get comments | The system returns no comments for a post that does not exist (`@negative`) | post 101 | `GET /posts/101/comments` |
| Get comments | The system says a comment with an unknown number does not exist (`@negative`) | 0, 501, -1 | `GET /comments/{n}` |
| Get users | The system returns all 10 users | - | `GET /users` |
| Get users | The system returns a user by number with login name and email address (`@smoke` on user 1) | users 1, 5, 10 | `GET /users/{n}` |
| Get users | The system says a user with an unknown number does not exist (`@negative`) | 0, 11, -1 | `GET /users/{n}` |
| Get todos | The system returns a todo by its number with its user and title (`@smoke` on todo 1) | todos 1, 100, 200 | `GET /todos/{n}` |
| Get todos | Each user has 20 todos | users 1, 5, 10 | `GET /users/{n}/todos` |
| Get todos | The system returns only the todos of a user with the asked status | users 1, 10 x done, not done | `GET /todos?userId={n}&completed={b}` |
| Get todos | The system returns no todos for a user that does not exist (`@negative`) | user 11 | `GET /users/11/todos` |
| Get todos | The system says a todo with an unknown number does not exist (`@negative`) | 0, 201, -1 | `GET /todos/{n}` |
| Update a todo | The system returns the todo with the new status and its other details unchanged (`@smoke` on todo 1) | todo 1 done, todo 4 not done | `PATCH /todos/{n}` |
| Get albums | The system returns an album by its number with its user and title (`@smoke` on album 1) | albums 1, 50, 100 | `GET /albums/{n}` |
| Get albums | Each user has 10 albums | users 1, 5, 10 | `GET /users/{n}/albums` |
| Get albums | The system returns no albums for a user that does not exist (`@negative`) | user 11 | `GET /users/11/albums` |
| Get albums | The system says an album with an unknown number does not exist (`@negative`) | 0, 101, -1 | `GET /albums/{n}` |
| Get photos | The system returns a photo by its number with its album and title (`@smoke` on photo 1) | photos 1, 2500, 5000 | `GET /photos/{n}` |
| Get photos | Each album has 50 photos | albums 1, 50, 100 | `GET /albums/{n}/photos` |
| Get photos | The system returns no photos for an album that does not exist (`@negative`) | album 101 | `GET /albums/101/photos` |
| Get photos | The system says a photo with an unknown number does not exist (`@negative`) | 0, 5001, -1 | `GET /photos/{n}` |
| Check the test database | The test database starts with 10 users, 100 posts, 500 comments and 200 todos (`@smoke`) | - | - |
| Check the test database | The test database holds the login name and email address of a user | users 1, 5, 10 | - |
| Check the test database | The test database has no user number 11 (`@negative`) | user 11 | - |
| Check the test database | The test database holds the author of a post | posts 1, 50, 100 | - |
| Compare the system with the test database | A user from the system matches the test database (`@smoke` on user 1) | users 1, 5, 10 | `GET /users/{n}` |
| Compare the system with the test database | A post from the system matches the test database | posts 1, 50, 100 | `GET /posts/{n}` |
| Compare the system with the test database | A comment from the system matches the test database (`@smoke` on comment 1) | comments 1, 250, 500 | `GET /comments/{n}` |
| Compare the system with the test database | A todo from the system matches the test database | todos 1, 100, 200 not done, todo 4 done | `GET /todos/{n}` |
| Compare the system with the test database | The test database holds one more post after a new post is saved | - | `POST /posts` |
| Compare the system with the test database | The test database holds the new title after a changed post is saved | - | `PUT /posts/1` |
| Compare the system with the test database | The test database holds one post less after a deleted post is removed | - | `DELETE /posts/1` |
| Data format and speed of the system answers | The system answers in the agreed data format (`@smoke` on post 1, `@negative` on the unknown rows) | post 1, all users, add, change, remove, post 101, posts of user 11 | `GET`, `POST`, `PATCH`, `DELETE` on posts and users |
| Data format and speed of the system answers | The system answers within the time limit (`@smoke` on post 1) | post 1, all posts, add, change, remove | `GET /posts/1`, `GET /posts`, `POST /posts`, `PATCH /posts/1`, `DELETE /posts/1` |

| Keep a post on the local copy (`@local`) | The local copy keeps a new post with the title and text that the client sent | user 1 | `POST /posts`, `GET /posts/{new}` |
| Keep a post on the local copy (`@local`) | The local copy keeps the changed title of a new post | user 2 | `POST /posts`, `PATCH /posts/{new}`, `GET /posts/{new}` |
| Keep a post on the local copy (`@local`) | The local copy says a deleted post does not exist (`@negative`) | user 3 | `POST /posts`, `DELETE /posts/{new}`, `GET /posts/{new}` |

JSONPlaceholder does not save writes: it answers as if the write worked. The write scenarios on the public API check the answer itself, not a later read. The `@local` scenarios read back what they wrote, on the local json-server.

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
| `coverage-map` | Phase 11 | Endpoint x method coverage from the API calls in the Serenity report, compared with the JSONPlaceholder routes |
| `contract-check` | Phase 13 | Data format, response time limit per environment and list schema checks; how to prove a check fails |
| `local-server` | Phase 17 | Start, reset and stop the local json-server; run the `@local` scenarios with `-Denvironment=local` |

Project agents in `.claude/agents/`:

| Agent | Use |
|-------|-----|
| `api-explorer` | Read-only: probes one endpoint with curl and gives the partition table (counts, first and last number, unknown number, empty results, quirks) before scenarios are written (Phase 10) |
| `flaky-hunter` | Runs the suite several times and lists the scenarios that do not give the same result every time, with the evidence of each failed run (Phase 14) |
| `qa-automation-engineer` | Designs test cases, writes Cucumber scenarios and Rest Assured step definitions, runs the scenarios |
| `test-failure-triage` | Read-only: reads the Serenity report, the test database and the live API, and says whether a failure comes from the API, the test data or the test code (Phase 6) |
| `feature-reviewer` | Read-only review of `.feature` files: plain language for non-technical readers, titles that name the outcome, Gherkin structure, Outline and Examples checks, test design, step-definition fit |

Project hooks in `.claude/settings.json`:

| Hook | Added in | Use |
|------|----------|-----|
| `feature-lint` | Phase 9 | After each edit of a `.feature` file: flags status codes, HTTP words, URLs and JSON in steps, and reminds to run `feature-reviewer` |
| `format-java` | Phase 15 | After each edit of a `.java` file: formats it with `spotless:apply` |

MCP server (local scope, not in the repository):

| Server | Added in | Use |
|--------|----------|-----|
| `sqlite` | Phase 12 | Read-only access to `target/jsonplaceholder.db` through [`mcp-alchemy`](https://github.com/runekaagaard/mcp-alchemy). SQLite opens the file with `mode=ro`, so every write is refused. Used by `db-entity` and `test-failure-triage` |

```bash
claude mcp add -s local sqlite -e DB_URL='sqlite:///file:<absolute path>/target/jsonplaceholder.db?mode=ro&uri=true' -e DB_ENGINE_OPTIONS='{"pool_recycle": 0}' -- uvx mcp-alchemy==2026.10.15.202659
```

The file exists after the first `@db` run. `pool_recycle` 0 opens a new connection for each query, so the server reads the new file after `mvn clean`.

`caveman` and `ponytail` are small local versions of community skills. The official plugins can be installed in Claude Code with:

```bash
/plugin marketplace add JuliusBrussee/caveman
```

```bash
/plugin marketplace add DietrichGebert/ponytail
```
