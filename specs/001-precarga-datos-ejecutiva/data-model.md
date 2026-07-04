# Data Model: Precarga Automática de Datos de Ejecutiva

**Feature**: 001-precarga-datos-ejecutiva
**Date**: 2026-07-04

---

## Entidades de Dominio

### EjecutivaComercial

Representa a la vendedora asignada a uno o varios clientes.

| Campo        | Tipo    | Validaciones                        | Descripción                                  |
|--------------|---------|-------------------------------------|----------------------------------------------|
| id           | Long    | not null, generated                 | Identificador único de la ejecutiva          |
| nombre       | String  | not null, not blank, max 150 chars  | Nombre completo de la ejecutiva comercial    |
| departamento | String  | not null, not blank, max 100 chars  | Departamento al que pertenece                |
| oficina      | String  | not null, not blank, max 100 chars  | Oficina física donde opera                   |

**Reglas de negocio**:
- Una EjecutivaComercial puede estar asignada a múltiples Clientes.
- El nombre, departamento y oficina son los campos que se precargan en la Estimación.

---

### Cliente

Representa al cliente comercial al que se le elabora una estimación.

| Campo              | Tipo                | Validaciones              | Descripción                                    |
|--------------------|---------------------|---------------------------|------------------------------------------------|
| id                 | Long                | not null, generated       | Identificador único del cliente                |
| nombre             | String              | not null, not blank       | Nombre o razón social del cliente              |
| ejecutivaAsignada  | EjecutivaComercial  | nullable (ManyToOne)      | Ejecutiva comercial asignada; puede ser null   |

**Reglas de negocio**:
- Un Cliente tiene como máximo una EjecutivaComercial activa asignada.
- Si `ejecutivaAsignada` es null, los campos de ejecutiva en la Estimación quedan vacíos y editables.

---

### Estimacion

Documento de estimación que se crea para un cliente. Captura los datos de ejecutiva en el momento de la creación.

| Campo               | Tipo      | Validaciones               | Descripción                                              |
|---------------------|-----------|----------------------------|----------------------------------------------------------|
| id                  | Long      | not null, generated        | Identificador único de la estimación                     |
| clienteId           | Long      | not null                   | Referencia al cliente para el que se elabora             |
| ejecutivaComercial  | String    | nullable, max 150 chars    | Nombre de la ejecutiva en el momento de creación         |
| departamento        | String    | nullable, max 100 chars    | Departamento de la ejecutiva en el momento de creación   |
| oficina             | String    | nullable, max 100 chars    | Oficina de la ejecutiva en el momento de creación        |
| ejecutivaPrecargada | boolean   | not null, default false    | true si los datos de ejecutiva fueron precargados        |
| fechaCreacion       | LocalDate | not null                   | Fecha de creación de la estimación                       |

**Reglas de negocio**:
- Los campos `ejecutivaComercial`, `departamento` y `oficina` se copian desde la EjecutivaComercial del Cliente en el momento de creación (snapshot). No son una FK dinámica.
- Si `ejecutivaPrecargada = true`, el negocio considera esos campos como no editables manualmente.
- La Estimación no mantiene FK directa a EjecutivaComercial; almacena los valores como snapshot para preservar historial si la ejecutiva cambia luego.

---

## Diagrama de Relaciones

```
EjecutivaComercial  ──< (0..N)  Cliente  ──< (0..N)  Estimacion
     id                            id                     id
     nombre                        nombre                 clienteId
     departamento                  ejecutivaAsignada      ejecutivaComercial (snapshot)
     oficina                                              departamento (snapshot)
                                                          oficina (snapshot)
                                                          ejecutivaPrecargada
                                                          fechaCreacion
```

---

## Transiciones de Estado para la Precarga

```
[Cliente seleccionado]
       │
       ▼
¿ejecutivaAsignada != null?
       │
   SÍ ├──► Precargar nombre, departamento, oficina en Estimacion
   │        ejecutivaPrecargada = true
   │        Campos deshabilitados en UI y validados en backend
   │
   NO └──► Campos vacíos en Estimacion
            ejecutivaPrecargada = false
            Campos habilitados para ingreso manual
```

---

## Schema JPA (referencia)

```sql
CREATE TABLE ejecutiva_comercial (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(150) NOT NULL,
    departamento VARCHAR(100) NOT NULL,
    oficina      VARCHAR(100) NOT NULL
);

CREATE TABLE cliente (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(255) NOT NULL,
    ejecutiva_id        BIGINT REFERENCES ejecutiva_comercial(id)
);

CREATE TABLE estimacion (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id           BIGINT NOT NULL,
    ejecutiva_comercial  VARCHAR(150),
    departamento         VARCHAR(100),
    oficina              VARCHAR(100),
    ejecutiva_precargada BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion       DATE NOT NULL
);
```
