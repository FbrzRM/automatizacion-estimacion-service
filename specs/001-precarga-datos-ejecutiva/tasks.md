---
description: "Task list for US-01 · Precarga Automática de Datos de Ejecutiva"
---

# Tasks: Precarga Automática de Datos de Ejecutiva

**Input**: Design documents from `specs/001-precarga-datos-ejecutiva/`

**Prerequisites**: plan.md ✅ | spec.md ✅ | data-model.md ✅ | contracts/openapi.yml ✅ | research.md ✅

**Architecture**: Clean Architecture (domain → application → adapter) | Java 25 + Spring Boot 4.1.0
**Testing**: BDD MANDATORY (constitution Principle II) — Cucumber 7 + JUnit 5 + Mockito
**API**: OpenAPI Generator generates server stubs; controllers implement generated interfaces
**Coverage**: JaCoCo ≥ 80% global, > 80% per class — build fails if not met

## Format: `[ID] [P?] [Story?] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1)
- File paths are relative to repository root

---

## Phase 1: Setup (Project Configuration)

**Purpose**: Configure Gradle plugins, dependencies, and package skeleton before any code is written.

- [X] T001 Update `build.gradle` to add openapi-generator-gradle-plugin 7.10.0, JaCoCo plugin, Cucumber 7 dependencies (cucumber-java, cucumber-spring, cucumber-junit-platform-engine), and ArchUnit dependency
- [X] T002 [P] Configure openapi-generator task in `build.gradle`: input `src/main/resources/openapi/openapi.yml`, generator `spring`, output `build/generated/openapi`, package `org.ups.automatizacionestimacion.openapi.generated`, interfaceOnly=true
- [X] T003 [P] Configure JaCoCo in `build.gradle`: jacocoTestReport task + jacocoTestCoverageVerification with thresholds (BRANCH ≥ 0.80 global, LINE ≥ 0.80 global) and exclusions for generated code (`**/openapi/generated/**`) and Application class
- [X] T004 [P] Copy `specs/001-precarga-datos-ejecutiva/contracts/openapi.yml` to `src/main/resources/openapi/openapi.yml`
- [X] T005 [P] Create empty package directories for Clean Architecture layers: `src/main/java/org/ups/automatizacionestimacion/domain/model/`, `domain/port/in/`, `domain/port/out/`, `application/usecase/`, `adapter/in/web/mapper/`, `adapter/out/persistence/entity/`, `adapter/out/persistence/`
- [X] T006 [P] Update `src/main/resources/application.yaml`: add H2 datasource config, `spring.jpa.hibernate.ddl-auto: create-drop`, H2 console enabled, show-sql for dev
- [X] T007 [P] Create `src/main/resources/data.sql` with seed data: one EjecutivaComercial (id=1), one Cliente con ejecutiva (id=10), one Cliente sin ejecutiva (id=20)
- [X] T008 [P] Create `src/test/resources/application-test.yaml` with H2 test datasource and `ddl-auto: create-drop`
- [X] T009 [P] Create `src/test/resources/features/` directory structure for Cucumber feature files

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Domain model, ports, JPA entities, and test infrastructure MUST be complete before User Story implementation begins.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [X] T010 [P] Create `src/main/java/org/ups/automatizacionestimacion/domain/model/EjecutivaComercial.java` — pure domain object (no framework imports): fields `nombre`, `departamento`, `oficina` (all String, non-null)
- [X] T011 [P] Create `src/main/java/org/ups/automatizacionestimacion/domain/model/Cliente.java` — pure domain object: fields `id` (Long), `nombre` (String), `ejecutivaAsignada` (EjecutivaComercial, nullable)
- [X] T012 [P] Create `src/main/java/org/ups/automatizacionestimacion/domain/model/Estimacion.java` — pure domain object: fields `id`, `clienteId`, `ejecutivaComercial`, `departamento`, `oficina` (all nullable String), `ejecutivaPrecargada` (boolean), `fechaCreacion` (LocalDate); include factory method `crearParaCliente(Cliente)` that applies precarga logic
- [X] T013 [P] Create `src/main/java/org/ups/automatizacionestimacion/domain/port/in/ObtenerEjecutivaPorClienteUseCase.java` — interface: `Optional<EjecutivaComercial> obtener(Long clienteId)`
- [X] T014 [P] Create `src/main/java/org/ups/automatizacionestimacion/domain/port/in/CrearEstimacionUseCase.java` — interface: `Estimacion crear(Long clienteId)`
- [X] T015 [P] Create `src/main/java/org/ups/automatizacionestimacion/domain/port/out/ClienteRepositoryPort.java` — interface: `Optional<Cliente> findById(Long id)`
- [X] T016 [P] Create `src/main/java/org/ups/automatizacionestimacion/domain/port/out/EstimacionRepositoryPort.java` — interface: `Estimacion save(Estimacion estimacion)`, `Optional<Estimacion> findById(Long id)`
- [X] T017 [P] Create `src/main/java/org/ups/automatizacionestimacion/adapter/out/persistence/entity/EjecutivaComercialJpaEntity.java` — `@Entity @Table(name="ejecutiva_comercial")` with Lombok `@Data @NoArgsConstructor`
- [X] T018 [P] Create `src/main/java/org/ups/automatizacionestimacion/adapter/out/persistence/entity/ClienteJpaEntity.java` — `@Entity @Table(name="cliente")` with `@ManyToOne` to EjecutivaComercialJpaEntity (nullable, EAGER fetch)
- [X] T019 [P] Create `src/main/java/org/ups/automatizacionestimacion/adapter/out/persistence/entity/EstimacionJpaEntity.java` — `@Entity @Table(name="estimacion")` with all fields from data-model.md
- [X] T020 [P] Create `src/main/java/org/ups/automatizacionestimacion/adapter/out/persistence/ClienteJpaRepository.java` — Spring Data JPA `JpaRepository<ClienteJpaEntity, Long>`
- [X] T021 [P] Create `src/main/java/org/ups/automatizacionestimacion/adapter/out/persistence/EstimacionJpaRepository.java` — Spring Data JPA `JpaRepository<EstimacionJpaEntity, Long>`
- [X] T022 [P] Create `src/test/java/org/ups/automatizacionestimacion/functional/CucumberSpringConfig.java` — `@CucumberContextConfiguration @SpringBootTest(webEnvironment=RANDOM_PORT)` config class
- [X] T023 [P] Create `src/test/java/org/ups/automatizacionestimacion/functional/CucumberRunner.java` — `@Suite @SelectClasspathResource("features")` JUnit 5 Cucumber runner

**Checkpoint**: Foundation ready — all ports, entities, domain models, and test infrastructure exist. User story implementation can now begin.

---

## Phase 3: User Story 1 - Precarga Automática al Seleccionar Cliente (Priority: P1) 🎯 MVP

**Goal**: Al crear una estimación para un cliente con ejecutiva asignada, los campos ejecutiva, departamento y oficina se precargan automáticamente. Para clientes sin ejecutiva, los campos quedan vacíos y habilitados.

**Independent Test**: Ejecutar `./gradlew test` — deben pasar los escenarios Cucumber de `obtener_ejecutiva_por_cliente.feature` y `crear_estimacion_con_precarga.feature`.

### Tests for User Story 1 (BDD — MANDATORY per Constitution Principle II)

> **⚠️ WRITE TESTS FIRST — confirm they FAIL before implementing production code**

- [X] T024 [P] [US1] Create `src/test/resources/features/obtener_ejecutiva_por_cliente.feature` — Gherkin scenarios: (1) cliente con ejecutiva → HTTP 200 + datos completos; (2) cliente sin ejecutiva → HTTP 204; (3) cliente inexistente → HTTP 404
- [X] T025 [P] [US1] Create `src/test/resources/features/crear_estimacion_con_precarga.feature` — Gherkin scenarios: (1) cliente con ejecutiva → estimacion creada con `ejecutivaPrecargada=true` y campos completos; (2) cliente sin ejecutiva → estimacion con `ejecutivaPrecargada=false` y campos null; (3) cliente inexistente → HTTP 404
- [X] T026 [P] [US1] Create `src/test/java/org/ups/automatizacionestimacion/unit/usecase/ObtenerEjecutivaPorClienteUseCaseTest.java` — JUnit 5 + Mockito unit tests for `ObtenerEjecutivaPorClienteUseCaseImpl`: given_clienteConEjecutiva_when_obtener_then_retornaEjecutiva; given_clienteSinEjecutiva_when_obtener_then_retornaEmpty; given_clienteNoExiste_when_obtener_then_lanzaException
- [X] T027 [P] [US1] Create `src/test/java/org/ups/automatizacionestimacion/unit/usecase/CrearEstimacionUseCaseTest.java` — JUnit 5 + Mockito unit tests for `CrearEstimacionUseCaseImpl`: given_clienteConEjecutiva_when_crear_then_estimacionPrecargada; given_clienteSinEjecutiva_when_crear_then_estimacionSinPrecargar; given_clienteNoExiste_when_crear_then_lanzaException
- [X] T028 [P] [US1] Create `src/test/java/org/ups/automatizacionestimacion/unit/domain/EstimacionTest.java` — JUnit 5 unit tests for `Estimacion.crearParaCliente()` factory method: precarga cuando hay ejecutiva; sin precarga cuando no hay ejecutiva
- [X] T029 [P] [US1] Create `src/test/java/org/ups/automatizacionestimacion/integration/ClienteRepositoryAdapterIT.java` — `@DataJpaTest` integration test: findById cliente con ejecutiva carga ejecutiva correctamente; findById cliente sin ejecutiva retorna Optional con ejecutivaAsignada=null
- [X] T030 [P] [US1] Create `src/test/java/org/ups/automatizacionestimacion/integration/EstimacionRepositoryAdapterIT.java` — `@DataJpaTest` integration test: save estimacion con precarga; findById retorna estimacion guardada
- [X] T031 [P] [US1] Create `src/test/java/org/ups/automatizacionestimacion/functional/steps/ClienteSteps.java` — Cucumber step definitions for `obtener_ejecutiva_por_cliente.feature` using `RestTemplate` or `TestRestTemplate`
- [X] T032 [P] [US1] Create `src/test/java/org/ups/automatizacionestimacion/functional/steps/EstimacionSteps.java` — Cucumber step definitions for `crear_estimacion_con_precarga.feature` using `TestRestTemplate`

### Implementation for User Story 1

> **Implement ONLY after T024-T032 are written and fail (Red phase)**

- [X] T033 [US1] Run `./gradlew openApiGenerate` and verify generated interfaces (`ClientesApi`, `EstimacionesApi`) and DTOs appear in `build/generated/openapi/`; add generated sources to compile classpath in `build.gradle`
- [X] T034 [US1] Create `src/main/java/org/ups/automatizacionestimacion/adapter/out/persistence/ClienteRepositoryAdapter.java` — `@Repository` implementing `ClienteRepositoryPort`; uses `ClienteJpaRepository`; maps JPA entity → domain model including ejecutiva (depends on T015, T020)
- [X] T035 [US1] Create `src/main/java/org/ups/automatizacionestimacion/adapter/out/persistence/EstimacionRepositoryAdapter.java` — `@Repository` implementing `EstimacionRepositoryPort`; uses `EstimacionJpaRepository`; maps domain → JPA entity and back (depends on T016, T021)
- [X] T036 [US1] Implement `src/main/java/org/ups/automatizacionestimacion/application/usecase/ObtenerEjecutivaPorClienteUseCaseImpl.java` — `@Service` implementing `ObtenerEjecutivaPorClienteUseCase`; delegates to `ClienteRepositoryPort`; throws `ClienteNotFoundException` if not found (depends on T013, T015)
- [X] T037 [US1] Implement `src/main/java/org/ups/automatizacionestimacion/application/usecase/CrearEstimacionUseCaseImpl.java` — `@Service` implementing `CrearEstimacionUseCase`; fetches Cliente via port, calls `Estimacion.crearParaCliente(cliente)`, saves via port (depends on T014, T015, T016, T012)
- [X] T038 [US1] Create `src/main/java/org/ups/automatizacionestimacion/adapter/in/web/mapper/EstimacionWebMapper.java` — maps domain `Estimacion` → generated `EstimacionDto`; maps domain `EjecutivaComercial` → generated `EjecutivaComercialDto`
- [X] T039 [US1] Implement `src/main/java/org/ups/automatizacionestimacion/adapter/in/web/ClienteController.java` — `@RestController` implementing generated `ClientesApi`; delegates to `ObtenerEjecutivaPorClienteUseCase`; returns 200 with DTO or 204 if Optional.empty(); catches `ClienteNotFoundException` → 404 (depends on T036, T038)
- [X] T040 [US1] Implement `src/main/java/org/ups/automatizacionestimacion/adapter/in/web/EstimacionController.java` — `@RestController` implementing generated `EstimacionesApi`; delegates to `CrearEstimacionUseCase`; maps result to DTO; catches `ClienteNotFoundException` → 404 (depends on T037, T038)
- [X] T041 [US1] Create `src/main/java/org/ups/automatizacionestimacion/domain/exception/ClienteNotFoundException.java` — unchecked exception; used by use cases when cliente no existe
- [X] T042 [US1] Create `src/main/java/org/ups/automatizacionestimacion/adapter/in/web/GlobalExceptionHandler.java` — `@RestControllerAdvice`; handles `ClienteNotFoundException` → HTTP 404 + `ErrorDto`; handles generic Exception → HTTP 500 + `ErrorDto`
- [X] T043 [US1] Run `./gradlew test` and verify all BDD scenarios (T024-T032) pass — Red→Green confirmed

**Checkpoint**: User Story 1 is fully functional and independently testable. All BDD scenarios green.

---

## Phase 4: Polish & Cross-Cutting Concerns

**Purpose**: Coverage gates, architecture validation, and final quality checks.

- [X] T044 [P] Run `./gradlew jacocoTestReport` and open `build/reports/jacoco/test/html/index.html`; identify classes below 80% threshold and add missing test cases
- [X] T045 [P] Run `./gradlew jacocoTestCoverageVerification`; fix any build failures due to coverage thresholds; document any justified exclusions added to JaCoCo config in `build.gradle`
- [X] T046 [P] Add ArchUnit test `src/test/java/org/ups/automatizacionestimacion/architecture/CleanArchitectureTest.java` — verify no class in `domain.*` imports from `adapter.*` or Spring annotations; verify no class in `application.*` imports from `adapter.*`
- [X] T047 Run quickstart validation: start `./gradlew bootRun`, execute curl commands from `specs/001-precarga-datos-ejecutiva/quickstart.md`, verify all 3 scenarios match expected responses
- [X] T048 [P] Update `src/main/resources/application.yaml` for final dev config; verify H2 console accessible at `/h2-console`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately (T001-T009 mostly parallel)
- **Foundational (Phase 2)**: Depends on T001 (build.gradle) completing — BLOCKS all user stories
- **User Story 1 (Phase 3)**:
  - Tests (T024-T032): Can write all in parallel after Foundational completes
  - Implementation (T033-T043): Depends on Foundational + tests written and failing
  - Internal impl order: T033 → T034/T035 (parallel) → T036/T037 (parallel) → T038 → T039/T040 (parallel) → T041/T042 (parallel) → T043
- **Polish (Phase 4)**: Depends on all Phase 3 tasks completing

### Within User Story 1

- Tests MUST be written (T024-T032) and confirmed failing before T033+
- T041 (exception) before T039/T040 (controllers that throw it)
- T038 (mapper) before T039/T040 (controllers that use it)
- T043 (run tests) last — confirms Green

### Parallel Opportunities

- All T001 Setup tasks marked [P] can run in parallel after T001
- All Foundational tasks T010-T023 marked [P] can run in parallel
- All BDD test tasks T024-T032 marked [P] can run in parallel
- T034 and T035 can run in parallel (different adapters)
- T036 and T037 can run in parallel (different use cases)
- T039 and T040 can run in parallel (different controllers)
- T041, T042 can run in parallel

---

## Parallel Example: User Story 1 Tests

```bash
# Write all BDD and unit tests in parallel (all different files):
Task T024: src/test/resources/features/obtener_ejecutiva_por_cliente.feature
Task T025: src/test/resources/features/crear_estimacion_con_precarga.feature
Task T026: src/test/java/.../unit/usecase/ObtenerEjecutivaPorClienteUseCaseTest.java
Task T027: src/test/java/.../unit/usecase/CrearEstimacionUseCaseTest.java
Task T028: src/test/java/.../unit/domain/EstimacionTest.java
Task T029: src/test/java/.../integration/ClienteRepositoryAdapterIT.java
Task T030: src/test/java/.../integration/EstimacionRepositoryAdapterIT.java
Task T031: src/test/java/.../functional/steps/ClienteSteps.java
Task T032: src/test/java/.../functional/steps/EstimacionSteps.java
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (T001-T009)
2. Complete Phase 2: Foundational (T010-T023) — CRITICAL
3. Write BDD tests Phase 3 (T024-T032) — confirm they FAIL
4. Implement Phase 3 (T033-T043) — confirm tests PASS
5. **STOP and VALIDATE**: Run `./gradlew test jacocoTestCoverageVerification`
6. Complete Phase 4: Polish (T044-T048)
7. Demo quickstart.md scenarios

---

## Notes

- [P] tasks = different files, no dependencies — safe to implement in parallel
- [US1] label maps every task to User Story 1 for traceability
- BDD tests MUST fail before production code is written (constitution Principle II)
- Domain classes (`domain/model/`, `domain/port/`) MUST NOT import Spring, JPA, or Lombok
- openapi-generator output is EXCLUDED from JaCoCo coverage
- JaCoCo build failure = constitution violation → MUST fix before PR
