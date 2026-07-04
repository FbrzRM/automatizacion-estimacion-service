# Research: Precarga Automática de Datos de Ejecutiva

**Feature**: 001-precarga-datos-ejecutiva
**Date**: 2026-07-04

---

## Decision 1: Arquitectura de Capas (Clean Architecture)

**Decision**: Aplicar Clean Architecture de Robert C. Martin con cuatro capas explícitas: `domain`, `application`, `adapter`, `infrastructure`.

**Rationale**: La constitución del proyecto lo exige como principio no negociable. Aísla la lógica de negocio (precarga de ejecutiva) de Spring, JPA y HTTP, permitiendo probar el Use Case sin levantar el contexto de Spring.

**Alternatives considered**:
- Arquitectura en capas tradicional (Controller → Service → Repository): descartada porque crea dependencias directas hacia frameworks y dificulta las pruebas unitarias puras.
- Arquitectura hexagonal pura sin subpaquetes de Clean Architecture: compatible, pero la nomenclatura de Clean Architecture (domain/application/adapter) es más explícita para el equipo.

---

## Decision 2: Framework de Testing BDD

**Decision**: Cucumber 7.x + JUnit 5 para escenarios funcionales e integración; JUnit 5 puro con Mockito para pruebas unitarias de Use Cases.

**Rationale**: Cucumber permite escribir escenarios Given-When-Then en Gherkin, legibles para no-ingenieros. Spring Boot Test con MockMvc cubre el nivel funcional sin despliegue externo. Mockito aísla dependencias en pruebas unitarias.

**Alternatives considered**:
- JBehave: más verboso y con menor adopción en ecosistema Spring; descartado.
- Solo JUnit 5 con métodos `given_when_then_*`: más ligero pero pierde la capa de documentación Gherkin.

**Dependencies to add**:
```
testImplementation 'io.cucumber:cucumber-java:7.20.1'
testImplementation 'io.cucumber:cucumber-spring:7.20.1'
testImplementation 'io.cucumber:cucumber-junit-platform-engine:7.20.1'
testImplementation 'org.mockito:mockito-core'  // already transitively available via spring-boot-starter-test
```

---

## Decision 3: API First con OpenAPI Generator

**Decision**: Contrato OpenAPI 3.1 en `src/main/resources/openapi/openapi.yml`. Generación de interfaces de servidor (server stubs) con `openapi-generator-gradle-plugin` durante la fase `generateSources`.

**Rationale**: Constitución principio IV exige contrato antes de la implementación. Los stubs generados evitan boilerplate y garantizan que la implementación no se desvíe del contrato. Solo se generan interfaces + DTOs; los controladores implementan la interfaz generada.

**Alternatives considered**:
- Springdoc OpenAPI (contrato derivado del código): violación del principio API First; el contrato llega tarde y no puede revisarse antes de implementar.
- Swagger Codegen: menos activo que openapi-generator; descartado.

**Plugin to add**:
```
id 'org.openapi.generator' version '7.10.0'
```

---

## Decision 4: Cobertura con JaCoCo

**Decision**: Plugin JaCoCo en Gradle con umbrales: cobertura por clase > 80%, cobertura global ≥ 80% (line + branch). El build falla si no se cumplen los umbrales.

**Rationale**: Constitución principio V exige JaCoCo con estos umbrales exactos y que el reporte HTML/XML se genere como artefacto CI.

**Exclusions justificadas**:
- Clases generadas por openapi-generator (paquete `*.openapi.generated.*`)
- Clase principal de aplicación Spring Boot (`*Application.java`)
- Clases de configuración `@Configuration` puras sin lógica de negocio

**Plugin to add**:
```
id 'jacoco'
```

---

## Decision 5: Persistencia y Base de Datos

**Decision**: H2 en memoria para desarrollo y pruebas (ya configurado). Para la relación Cliente-Ejecutiva se usa JPA con `@ManyToOne` / `@OneToOne` según el modelo de datos.

**Rationale**: El proyecto ya usa H2; añadir una BD real requeriría infraestructura adicional fuera del alcance de esta US. El esquema puede migrarse luego.

**Alternatives considered**:
- PostgreSQL desde el inicio: mayor fidelidad productiva pero requiere Docker en dev; fuera de alcance.
- Flyway para migraciones: recomendado para una siguiente iteración pero no requerido por la US actual.

---

## Decision 6: Estructura de Paquetes Clean Architecture

**Decision**:
```
org.ups.automatizacionestimacion
├── domain
│   ├── model          ← Entities (no framework deps)
│   └── port
│       ├── in         ← Use Case interfaces (input ports)
│       └── out        ← Gateway interfaces (output ports)
├── application
│   └── usecase        ← Use Case implementations
├── adapter
│   ├── in.web         ← Controllers + DTOs REST
│   └── out.persistence ← JPA Repositories + Mappers
└── AutomatizacionEstimacionServiceApplication.java
```

**Rationale**: Sigue explícitamente la regla de dependencia de Clean Architecture. Los paquetes `domain` y `application` no importan nada de `adapter` ni de Spring.

**Alternatives considered**:
- Package by feature: mezcla capas por feature; dificulta el análisis de dependencias con ArchUnit.
- Package by layer tradicional (controller/service/repository): crea dependencias directas entre capas externas e internas.
