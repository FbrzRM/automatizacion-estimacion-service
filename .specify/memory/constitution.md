<!--
SYNC IMPACT REPORT
==================
Version change: [TEMPLATE] → 1.0.0
Modified principles: N/A (initial ratification — all principles newly defined)
Added sections:
  - Core Principles (5 principles)
  - Quality Gates
  - Development Workflow
  - Governance
Removed sections: N/A (replaced template placeholders)
Templates requiring updates:
  - .specify/templates/plan-template.md ✅ Constitution Check gates aligned
  - .specify/templates/spec-template.md ✅ BDD acceptance scenarios already present
  - .specify/templates/tasks-template.md ✅ Test-first task ordering aligned
Follow-up TODOs: None — all fields resolved.
-->

# Automatizacion Estimacion Service Constitution

## Core Principles

### I. Clean Architecture (NON-NEGOTIABLE)

The system MUST be structured following Robert C. Martin's Clean Architecture:

- Dependencies MUST point inward: Frameworks → Interface Adapters → Use Cases → Entities.
- The **Entities** layer MUST contain pure domain objects with no framework dependencies.
- The **Use Cases** layer MUST contain application business rules; it MUST NOT depend on
  databases, HTTP, or any delivery mechanism.
- The **Interface Adapters** layer (controllers, presenters, gateways) MUST translate between
  use-case data structures and external formats.
- The **Frameworks & Drivers** layer (Spring, JPA, REST, messaging) MUST be treated as
  interchangeable details.
- Cross-layer communication MUST go through explicitly defined interfaces (ports); concrete
  implementations are injected (Dependency Inversion).
- No class in an inner layer MAY import from an outer layer.

**Rationale**: Isolating business logic from delivery mechanisms and infrastructure enables
independent testability of domain rules and makes technology changes non-disruptive.

### II. BDD Test Strategy — Unit, Integration & Functional (NON-NEGOTIABLE)

All test scenarios MUST be expressed using the Given-When-Then (BDD) format:

- **Unit tests**: MUST cover every Use Case, Entity, and Domain Service in isolation.
  Test doubles (mocks/stubs) are allowed ONLY for outer-layer dependencies.
- **Integration tests**: MUST verify the correct collaboration between layers
  (e.g., Use Case + Gateway + real database). No mocks for infrastructure under test.
- **Functional / acceptance tests**: MUST validate complete user journeys through the
  deployed API using the OpenAPI contract as the source of truth.
- Tests MUST be written BEFORE the production code (TDD/BDD cycle):
  Red → Green → Refactor. No exceptions.
- BDD tooling (e.g., Cucumber, JBehave, or native Given-When-Then structured tests)
  SHOULD be used to keep scenarios readable by non-engineers.
- Test naming MUST follow the pattern:
  `given_<context>_when_<action>_then_<expectedOutcome>`.

**Rationale**: BDD bridges business requirements and implementation verification,
reducing defects and misunderstandings across roles.

### III. Programming Best Practices — SOLID, YAGNI, DRY (NON-NEGOTIABLE)

Every class, method, and module MUST adhere to:

- **Single Responsibility (S)**: A class MUST have exactly one reason to change.
- **Open/Closed (O)**: Entities MUST be open for extension, closed for modification;
  use interfaces and polymorphism, not conditionals.
- **Liskov Substitution (L)**: Subtypes MUST be substitutable for their base types
  without altering the correctness of the program.
- **Interface Segregation (I)**: Clients MUST NOT be forced to depend on methods they
  do not use; prefer small, focused interfaces.
- **Dependency Inversion (D)**: High-level modules MUST NOT depend on low-level modules;
  both MUST depend on abstractions.
- **YAGNI**: No feature, method, or abstraction MAY be added unless it is required by a
  current, confirmed user story.
- **DRY**: Every piece of knowledge MUST have a single, authoritative representation;
  duplication requires explicit justification and MUST be flagged in code review.

**Rationale**: These principles keep the codebase maintainable, readable, and resistant
to entropy as the system evolves.

### IV. API First with OpenAPI & openapi-generator (NON-NEGOTIABLE)

APIs MUST be designed before any implementation begins:

- An **OpenAPI 3.x contract** (`openapi.yml`) MUST exist and be committed to the repository
  before any controller or client code is written.
- The contract is the single source of truth; the implementation MUST match it exactly.
- Server-side stubs and client SDKs MUST be generated using **openapi-generator**;
  hand-written boilerplate that duplicates contract definitions is forbidden.
- The contract MUST be reviewed and approved (pull request) before the feature branch
  implementation begins.
- Breaking changes to the contract MUST follow semantic versioning and MUST be
  communicated via a migration guide before deployment.
- Contract tests (functional tests hitting the running service) MUST validate every
  path, parameter, and response defined in the contract.

**Rationale**: API First decouples frontend/consumer teams from backend development,
prevents contract drift, and makes integration testing reliable and automatable.

### V. Code Coverage with JaCoCo (NON-NEGOTIABLE)

Coverage gates MUST be enforced on every CI build:

- **Per-class coverage**: Each class MUST achieve > 80 % line + branch coverage.
- **Global coverage**: Overall project coverage MUST be >= 80 % line + branch.
- Coverage is measured and enforced by **JaCoCo**; its Maven/Gradle plugin MUST be
  configured to fail the build when thresholds are not met.
- JaCoCo HTML and XML reports MUST be generated and archived as CI artifacts on every build.
- Coverage exclusions (e.g., generated code, framework glue) MUST be explicitly listed
  in the JaCoCo configuration and reviewed during code review; blanket exclusions are forbidden.
- Coverage MUST NOT be gamed by trivial tests; reviewers MUST verify that tests assert
  meaningful behavior, not just line execution.

**Rationale**: Measurable coverage thresholds prevent regression in test discipline and
provide an objective quality gate that is independent of reviewer judgment.

## Quality Gates

The following gates MUST pass before any pull request is merged:

- [ ] Clean Architecture layer boundaries verified (no illegal imports detected by ArchUnit or equivalent).
- [ ] All BDD scenarios pass (unit, integration, functional).
- [ ] OpenAPI contract present, committed, and contract tests green.
- [ ] JaCoCo per-class coverage > 80 % and global coverage >= 80 %.
- [ ] SOLID / DRY / YAGNI violations flagged in code review resolved or documented.
- [ ] No new code added without a corresponding failing test written first.

## Development Workflow

1. **Contract First**: Write or update `openapi.yml`; get it reviewed and merged.
2. **Generate**: Run `openapi-generator` to produce server stubs and client SDKs.
3. **Specify**: Write BDD scenarios (Given-When-Then) for the feature.
4. **Test Red**: Implement tests referencing the scenarios — confirm they fail.
5. **Implement**: Write production code in the correct Clean Architecture layer.
6. **Test Green**: All tests pass; refactor without breaking tests.
7. **Coverage Gate**: JaCoCo report confirms thresholds met; fix gaps before PR.
8. **Review**: Code review validates architecture boundaries, SOLID/DRY/YAGNI, and
   test quality — not just line coverage.

## Governance

- This constitution supersedes all team conventions, READMEs, and verbal agreements.
- Amendments require: (1) a written proposal, (2) team review, (3) updated version line,
  and (4) propagation to all dependent templates and agent context files.
- Version policy follows semantic versioning:
  - **MAJOR**: Removal or redefinition of a principle (backward-incompatible governance change).
  - **MINOR**: New principle or materially expanded guidance added.
  - **PATCH**: Clarifications, wording fixes, non-semantic refinements.
- Compliance is reviewed at every sprint retrospective; persistent violations MUST be
  addressed in the next sprint.
- Use `.specify/memory/` for runtime development guidance and feature-level context files.

**Version**: 1.0.0 | **Ratified**: 2026-07-04 | **Last Amended**: 2026-07-04
