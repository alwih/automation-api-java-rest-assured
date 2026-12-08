# automation-api-java-rest-assured

API test automation project for the public [JSONPlaceholder](https://jsonplaceholder.typicode.com) API.

The project grows in small phases. Each phase adds one capability and updates this file.
The current phase is **Phase 1: Bootstrap**: Rest Assured and Cucumber, run through the Cucumber CLI. There is no JUnit runner and no report yet.

## Tech stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 17 | Language |
| Maven | 3.8+ | Build and dependency management |
| Rest Assured | 6.3.0 | HTTP client and response checks |
| Cucumber | 8.0.4 | BDD scenarios in Gherkin |
| AssertJ | 3.27.7 | Assertions |

The library versions match the Serenity BDD 5.4.x line, so the reporting phase adds Serenity without version conflicts.

## Prerequisites

- JDK 17
- Maven 3.8 or later
- Internet access to `jsonplaceholder.typicode.com`

## How to run

Run all scenarios:

```bash
mvn clean test
```

Maven compiles the test code and then starts the Cucumber CLI (`io.cucumber.core.cli.Main`) in a separate JVM through `exec-maven-plugin`.
The build fails when a scenario fails.

Run only the scenarios with a tag:

```bash
CUCUMBER_FILTER_TAGS="@smoke" mvn test
```

## Project structure

```
.
├── pom.xml
├── CLAUDE.md                       # guidance for Claude Code
├── .claude/skills/                 # project skills for Claude Code
└── src/test
    ├── java/com/automation/api
    │   └── steps/PostSteps.java    # step definitions
    └── resources/features
        └── posts/get_posts.feature # scenarios
```

## Covered scenarios

| Feature | Scenario | Endpoint |
|---------|----------|----------|
| Get posts | Get one post by id | `GET /posts/1` |
| Get posts | Get all posts | `GET /posts` |

## Claude Code tooling

The repository includes project-level skills for [Claude Code](https://claude.com/claude-code) in `.claude/skills/`:

| Skill | Added in | Use |
|-------|----------|-----|
| `caveman` | Phase 1 | Short, low-token replies during test-fix loops |
| `ponytail` | Phase 1 | Write only the code the current task needs |
| `ship-phase` | Phase 1 | Run the checks, commit, push and print the PR text of a phase |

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
| 2 | JUnit Platform test runner, tags | Planned |
| 3 | Serenity BDD reports | Planned |
| 4 | API client layer, Lombok models, JSON schema checks, CRUD scenarios | Planned |
| 5 | SQLite database layer with Hibernate and Lombok | Planned |
| 6 | API-to-database checks (GET, POST, PUT, DELETE) | Planned |
| 7 | Data-driven and negative scenarios | Planned |
| 8 | CI with GitHub Actions | Planned |
