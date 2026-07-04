# Implementation Plan: Precarga Automática de Datos de Ejecutiva

**Branch**: `001-precarga-datos-ejecutiva` | **Date**: 2026-07-04 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-precarga-datos-ejecutiva/spec.md`

## Summary

Implementar la precarga automática de los campos "Ejecutiva Comercial", "Departamento" y "Oficina"
al crear una nueva estimación cuando el cliente seleccionado tiene una ejecutiva asignada.
El sistema expone un endpoint `GET /api/v1/clientes/{clienteId}/ejecutiva` para que el frontend
consulte la ejecutiva al seleccionar un cliente, y un endpoint `POST /api/v1/estimaciones` que
aplica la precarga en el backend. El stack es Java 25 + Spring Boot 4.1.0 + JPA + H2 + Cucumber BDD
+ JaCoCo, siguiendo Clean Architecture estricta y API First con OpenAPI Generator.

## Technical Context

**Language/Version**: Java 25

**Primary Dependencies**: Spring Boot 4.1.0, Spring Data JPA, Spring MVC, Lombok, Cucumber 7.x,
Mockito, openapi-generator-gradle-plugin 7.10.0, JaCoCo

**Storage**: H2 (en memoria, desarrollo/pruebas); esquema generado por JPA (`spring.jpa.hibernate.ddl-auto`)

**Testing**: JUnit 5, Cucumber 7 (BDD/Gherkin), Mockito, Spring Boot Test (MockMvc)

**Target Platform**: JVM / servidor Linux (microservicio REST)

**Project Type**: web-service (REST API Spring Boot)

**Performance Goals**: Respuesta del endpoint de ejecutiva < 200 ms p95 bajo carga normal de desarrollo

**Constraints**: Cobertura JaCoCo > 80% por clase y ≥ 80% global; build falla si no se cumple

**Scale/Scope**: MVP de US-01; un microservicio, un contexto de dominio, pruebas completas

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio                        | Estado  | Notas                                                                      |
|----------------------------------|---------|----------------------------------------------------------------------------|
| I. Clean Architecture            | ✅ PASS | Estructura de paquetes domain/application/adapter planificada (ver abajo)  |
| II. BDD Testing (U/I/F)          | ✅ PASS | Cucumber + JUnit 5 para todos los niveles de prueba                        |
| III. SOLID / YAGNI / DRY         | ✅ PASS | Un Use Case por responsabilidad; sin abstracciones prematuras               |
| IV. API First + OpenAPI Generator | ✅ PASS | Contrato en `contracts/openapi.yml`; stubs generados antes de implementar  |
| V. JaCoCo ≥ 80%                  | ✅ PASS | Plugin JaCoCo configurado con umbrales de fallo en build.gradle            |

**Post-design re-check**: ✅ Todos los principios se mantienen en el diseño de Phase 1.

## Project Structure

### Documentation (this feature)

```text
specs/001-precarga-datos-ejecutiva/
├── plan.md              # Este archivo
├── research.md          # Decisiones de tecnología y arquitectura
├── data-model.md        # Entidades de dominio y schema
├── quickstart.md        # Guía de validación end-to-end
├── contracts/
│   └── openapi.yml      # Contrato OpenAPI 3.1
└── tasks.md             # (generado por /speckit-tasks)
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/org/ups/automatizacionestimacion/
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── Cliente.java                    # Entidad de dominio pura
│   │   │   │   ├── EjecutivaComercial.java          # Entidad de dominio pura
│   │   │   │   └── Estimacion.java                  # Entidad de dominio pura
│   │   │   └── port/
│   │   │       ├── in/
│   │   │       │   ├── ObtenerEjecutivaPorClienteUseCase.java   # Input port
│   │   │       │   └── CrearEstimacionUseCase.java              # Input port
│   │   │       └── out/
│   │   │           ├── ClienteRepositoryPort.java    # Output port (gateway)
│   │   │           └── EstimacionRepositoryPort.java # Output port (gateway)
│   │   ├── application/
│   │   │   └── usecase/
│   │   │       ├── ObtenerEjecutivaPorClienteUseCaseImpl.java
│   │   │       └── CrearEstimacionUseCaseImpl.java
│   │   ├── adapter/
│   │   │   ├── in/
│   │   │   │   └── web/
│   │   │   │       ├── ClienteController.java        # Implementa interfaz generada por OpenAPI
│   │   │   │       ├── EstimacionController.java     # Implementa interfaz generada por OpenAPI
│   │   │   │       └── mapper/
│   │   │   │           └── EstimacionWebMapper.java
│   │   │   └── out/
│   │   │       └── persistence/
│   │   │           ├── ClienteJpaRepository.java     # Spring Data JPA interface
│   │   │           ├── EstimacionJpaRepository.java  # Spring Data JPA interface
│   │   │           ├── ClienteRepositoryAdapter.java  # Implementa ClienteRepositoryPort
│   │   │           ├── EstimacionRepositoryAdapter.java # Implementa EstimacionRepositoryPort
│   │   │           └── entity/
│   │   │               ├── ClienteJpaEntity.java     # @Entity JPA
│   │   │               ├── EjecutivaComercialJpaEntity.java # @Entity JPA
│   │   │               └── EstimacionJpaEntity.java  # @Entity JPA
│   │   └── AutomatizacionEstimacionServiceApplication.java
│   └── resources/
│       ├── application.yaml
│       ├── data.sql                                  # Datos semilla H2
│       └── openapi/
│           └── openapi.yml                           # Contrato (copiado desde contracts/)
├── test/
│   ├── java/org/ups/automatizacionestimacion/
│   │   ├── unit/
│   │   │   ├── usecase/
│   │   │   │   ├── ObtenerEjecutivaPorClienteUseCaseTest.java
│   │   │   │   └── CrearEstimacionUseCaseTest.java
│   │   │   └── domain/
│   │   │       └── EstimacionTest.java               # Reglas de dominio puras
│   │   ├── integration/
│   │   │   └── adapter/
│   │   │       └── persistence/
│   │   │           ├── ClienteRepositoryAdapterIT.java
│   │   │           └── EstimacionRepositoryAdapterIT.java
│   │   └── functional/
│   │       ├── CucumberRunner.java
│   │       ├── CucumberSpringConfig.java
│   │       └── steps/
│   │           ├── ClienteSteps.java
│   │           └── EstimacionSteps.java
│   └── resources/
│       └── features/
│           ├── obtener_ejecutiva_por_cliente.feature
│           └── crear_estimacion_con_precarga.feature
```

**Structure Decision**: Single project (Option 1) con Clean Architecture explícita. Los paquetes
`domain` y `application` no importan clases de `adapter` ni de Spring Framework.

## Complexity Tracking

> No hay violaciones a la constitución en este diseño. Sección vacía intencionalmente.
