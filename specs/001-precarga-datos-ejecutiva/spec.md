# Feature Specification: Precarga Automática de Datos de Ejecutiva

**Feature Branch**: `001-precarga-datos-ejecutiva`

**Created**: 2026-07-04

**Status**: Draft

**Input**: US-01 · Épica E-01 · 2 pts — Precarga automática de información de ejecutiva comercial, departamento y oficina al seleccionar un cliente en la creación de una estimación.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Precarga automática al seleccionar cliente con ejecutiva (Priority: P1)

Como Ejecutiva de ventas, al crear una nueva estimación y seleccionar un cliente que tiene una ejecutiva comercial relacionada, quiero que los campos "Ejecutiva Comercial", "Departamento" y "Oficina" se completen automáticamente y queden bloqueados para edición manual, para no tener que ingresar esos datos en cada estimación.

**Why this priority**: Es el núcleo de la historia de usuario. Sin esta precarga, el usuario debe ingresar manualmente los mismos datos en cada estimación, generando fricciones y posibles inconsistencias.

**Independent Test**: Puede validarse de forma aislada creando una estimación para un cliente con ejecutiva asignada y verificando que los tres campos aparezcan con valores correctos y deshabilitados.

**Acceptance Scenarios**:

1. **Dado** que existe un cliente con una ejecutiva comercial, departamento y oficina asignados en el sistema, **cuando** el usuario crea una nueva estimación y selecciona ese cliente, **entonces** los campos "Ejecutiva Comercial", "Departamento" y "Oficina" se completan automáticamente con los datos de la ejecutiva relacionada y quedan deshabilitados para edición manual.

2. **Dado** que existe un cliente sin ejecutiva comercial asignada, **cuando** el usuario crea una nueva estimación y selecciona ese cliente, **entonces** los campos "Ejecutiva Comercial", "Departamento" y "Oficina" permanecen vacíos y habilitados para que el usuario los complete manualmente.

3. **Dado** que los campos de ejecutiva ya fueron precargados automáticamente, **cuando** el usuario cambia la selección de cliente por uno diferente, **entonces** los campos se actualizan con los datos de la nueva ejecutiva relacionada (o se vacían y habilitan si el nuevo cliente no tiene ejecutiva asignada).

---

### Edge Cases

- ¿Qué ocurre si el servicio de datos no puede recuperar la información de la ejecutiva al seleccionar el cliente? Los campos deben permanecer vacíos y habilitados, y el usuario debe recibir un aviso informativo no bloqueante.
- ¿Qué ocurre si el cliente tiene más de una ejecutiva asignada? Se asume una sola ejecutiva activa por cliente; si el modelo de datos cambia, este comportamiento requerirá revisión.
- ¿Qué ocurre si se edita una estimación existente que ya tenía ejecutiva precargada? La precarga aplica solo a la creación; en edición, los campos mantienen los valores guardados.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE recuperar automáticamente los datos de ejecutiva comercial (nombre, departamento y oficina) cuando el usuario selecciona un cliente en el formulario de nueva estimación.
- **FR-002**: Si el cliente seleccionado tiene una ejecutiva comercial relacionada, el sistema DEBE completar los campos "Ejecutiva Comercial", "Departamento" y "Oficina" con esos datos sin requerir acción adicional del usuario.
- **FR-003**: Los campos precargados automáticamente DEBEN quedar deshabilitados para edición manual mientras el cliente seleccionado tenga ejecutiva asignada.
- **FR-004**: Si el cliente seleccionado no tiene ejecutiva comercial relacionada, los campos "Ejecutiva Comercial", "Departamento" y "Oficina" DEBEN permanecer vacíos y habilitados para ingreso manual.
- **FR-005**: Al cambiar el cliente seleccionado, el sistema DEBE restablecer y recalcular los campos de ejecutiva según los datos del nuevo cliente.
- **FR-006**: Si no es posible recuperar los datos de ejecutiva (error de comunicación o dato no disponible), el sistema DEBE dejar los campos vacíos y habilitados, e informar al usuario con un mensaje no bloqueante.
- **FR-007**: La precarga automática DEBE aplicarse únicamente en la creación de nuevas estimaciones, no en la edición de estimaciones ya existentes.

### Key Entities

- **Cliente**: Entidad del sistema que representa al cliente comercial; tiene asociada como máximo una ejecutiva comercial activa.
- **Ejecutiva Comercial**: Representa a la vendedora asignada; contiene nombre, departamento y oficina.
- **Estimación**: Documento de estimación en creación; incluye los campos ejecutiva comercial, departamento y oficina que pueden ser precargados.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: El 100% de las estimaciones creadas para clientes con ejecutiva asignada tienen los campos ejecutiva comercial, departamento y oficina precargados correctamente sin acción manual del usuario.
- **SC-002**: Los campos de ejecutiva se completan en menos de 2 segundos desde que el usuario selecciona el cliente.
- **SC-003**: Los usuarios no pueden modificar manualmente los campos precargados cuando el cliente tiene ejecutiva asignada (campos deshabilitados verificables visualmente y en validación de negocio).
- **SC-004**: Al cambiar de cliente, los campos de ejecutiva reflejan la nueva información en menos de 2 segundos.
- **SC-005**: En caso de error al recuperar datos, el usuario recibe retroalimentación visible sin bloquear el flujo de creación de la estimación.

## Assumptions

- Existe una relación preestablecida entre el cliente y su ejecutiva comercial en el sistema; esta relación es gestionada fuera del alcance de esta historia.
- Un cliente tiene como máximo una ejecutiva comercial activa asignada en un momento dado.
- Los datos de ejecutiva (nombre, departamento, oficina) están disponibles a través del dominio o servicio existente de clientes/ejecutivas.
- La precarga aplica exclusivamente al formulario de creación de nuevas estimaciones; la edición de estimaciones existentes queda fuera del alcance.
- El formulario de estimación ya cuenta con un campo de selección de cliente funcional; esta historia extiende el comportamiento de ese campo.
- La deshabilitación de campos es tanto visual (UI) como de validación de negocio (el backend no acepta valores manuales cuando la ejecutiva está asignada).
