# CLAUDE.md

Guidance for Claude Code in this repository.

## Project
API test automation for the public JSONPlaceholder API (https://jsonplaceholder.typicode.com).
Java 17, Maven, Rest Assured, Cucumber BDD, JUnit Platform (Surefire), AssertJ.
Serenity BDD reports and a Hibernate/Lombok/SQLite DB layer are added in later phases (see README "Roadmap").

## Commands
- Run all scenarios: `mvn clean test`
- Run by tag: `mvn test -Dcucumber.filter.tags="@smoke"`
- Run one scenario: `mvn test -Dcucumber.filter.name="^<scenario name>$"`
- Never use `-Dcucumber.features`: it bypasses the suite and a failed scenario still gives BUILD SUCCESS.
- Compile only: `mvn -q test-compile`

## Layout
- Feature files: `src/test/resources/features/<resource>/<action>_<resource>.feature`
- Step definitions: `src/test/java/com/automation/api/steps/<Resource>Steps.java`; shared checks in `CommonSteps`
- Runner: `src/test/java/com/automation/api/runners/CucumberTestSuite.java` (settings in `junit-platform.properties`)
- Shared scenario state: `context/ScenarioContext`, injected by Cucumber PicoContainer through the step constructor

## Conventions
- Gherkin: one behavior per scenario, declarative steps ("the client requests ..."), no URLs or JSON in steps.
- Steps: one Rest Assured call per `@When`, stored in `ScenarioContext`; assertions in `@Then` with AssertJ.
- Tags: every feature has `@regression` and a resource tag (`@posts`, `@users`); key scenarios have `@smoke`.
- Keep changes small. Add a library only when the current phase needs it.
- Library versions follow the Serenity BDD 5.4.x BOM (Rest Assured 6.3.0, Cucumber 8.0.4, JUnit 6.1.3).
- Maven is 3.8.x locally: do not use plugins that need Maven 3.9+.

## Git workflow
- One branch per phase: `feature/phase-<n>-<slug>`, created from an up-to-date `main`.
- Run the scenarios before every commit. Commit only when they pass.
- Conventional commits: `feat|fix|refactor|test|docs|chore|ci: <imperative summary>`.
- Never add `Co-Authored-By` or "Generated with Claude" lines to commits or PR text.
- The maintainer opens PRs manually. Hand over the PR title and description in `bash` code blocks (skill: `ship-phase`).
- README is written in an impersonal voice (no "I", "me", "my").

## Claude Code tooling
Project skills in `.claude/skills/`:
- `caveman`: short, low-token replies.
- `ponytail`: write only the code the task needs.
- `ship-phase`: check, commit, push and print the PR text for a phase.
- `run-tests`: run scenarios by tag or name and read the result.

Project agents in `.claude/agents/`:
- `qa-automation-engineer`: designs test cases, writes scenarios and step definitions, runs them.
- `feature-reviewer`: read-only review of `.feature` files for plain language, Gherkin structure, test design and step-definition fit. Run it after every `.feature` change.

Official versions of caveman and ponytail can be installed as plugins:
`/plugin marketplace add JuliusBrussee/caveman` and `/plugin marketplace add DietrichGebert/ponytail`.
