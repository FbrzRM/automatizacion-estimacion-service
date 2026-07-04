# Quickstart: Validación de Precarga Automática de Datos de Ejecutiva

**Feature**: 001-precarga-datos-ejecutiva
**Date**: 2026-07-04

---

## Prerrequisitos

- Java 25 instalado
- Gradle Wrapper disponible (`./gradlew`)
- La aplicación Spring Boot inicia correctamente con H2 en memoria
- Datos de prueba sembrados (ver sección Datos de Prueba)

---

## Levantar la Aplicación

```bash
./gradlew bootRun
```

La aplicación levanta en `http://localhost:8080`. La consola H2 está disponible en `http://localhost:8080/h2-console`.

---

## Datos de Prueba

Al iniciar la aplicación, el esquema H2 se crea automáticamente. Insertar los siguientes datos de prueba a través de la consola H2 o mediante `data.sql`:

```sql
-- Ejecutiva con datos completos
INSERT INTO ejecutiva_comercial (id, nombre, departamento, oficina)
VALUES (1, 'María García López', 'Ventas Norte', 'Oficina Central Monterrey');

-- Cliente CON ejecutiva asignada
INSERT INTO cliente (id, nombre, ejecutiva_id)
VALUES (10, 'Empresa ABC S.A.', 1);

-- Cliente SIN ejecutiva asignada
INSERT INTO cliente (id, nombre, ejecutiva_id)
VALUES (20, 'Empresa XYZ S.A.', NULL);
```

---

## Escenario 1: Cliente con ejecutiva → precarga exitosa

**Objetivo**: Verificar que al crear una estimación para el cliente 10, los campos de ejecutiva se precargan.

```bash
# Paso 1: Consultar ejecutiva del cliente (lo que hace el frontend al seleccionar cliente)
curl -s http://localhost:8080/api/v1/clientes/10/ejecutiva | jq .
```

**Respuesta esperada** (HTTP 200):
```json
{
  "nombre": "María García López",
  "departamento": "Ventas Norte",
  "oficina": "Oficina Central Monterrey"
}
```

```bash
# Paso 2: Crear estimación para el cliente con ejecutiva
curl -s -X POST http://localhost:8080/api/v1/estimaciones \
  -H "Content-Type: application/json" \
  -d '{"clienteId": 10}' | jq .
```

**Respuesta esperada** (HTTP 201):
```json
{
  "id": 1,
  "clienteId": 10,
  "ejecutivaComercial": "María García López",
  "departamento": "Ventas Norte",
  "oficina": "Oficina Central Monterrey",
  "ejecutivaPrecargada": true,
  "fechaCreacion": "2026-07-04"
}
```

**Verificación**: `ejecutivaPrecargada: true` y los tres campos de ejecutiva tienen valores.

---

## Escenario 2: Cliente sin ejecutiva → campos vacíos y editables

```bash
# Consultar ejecutiva del cliente sin ejecutiva asignada
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/v1/clientes/20/ejecutiva
```

**Respuesta esperada**: HTTP 204 (sin cuerpo)

```bash
# Crear estimación para cliente sin ejecutiva
curl -s -X POST http://localhost:8080/api/v1/estimaciones \
  -H "Content-Type: application/json" \
  -d '{"clienteId": 20}' | jq .
```

**Respuesta esperada** (HTTP 201):
```json
{
  "id": 2,
  "clienteId": 20,
  "ejecutivaComercial": null,
  "departamento": null,
  "oficina": null,
  "ejecutivaPrecargada": false,
  "fechaCreacion": "2026-07-04"
}
```

**Verificación**: `ejecutivaPrecargada: false` y campos de ejecutiva son null.

---

## Escenario 3: Cliente inexistente → error 404

```bash
curl -s -o /dev/null -w "%{http_code}" \
  http://localhost:8080/api/v1/clientes/9999/ejecutiva
```

**Respuesta esperada**: HTTP 404

```bash
curl -s -X POST http://localhost:8080/api/v1/estimaciones \
  -H "Content-Type: application/json" \
  -d '{"clienteId": 9999}' | jq .
```

**Respuesta esperada**: HTTP 404 con cuerpo `ErrorDto`.

---

## Ejecutar Todas las Pruebas

```bash
# Pruebas unitarias + integración + funcionales
./gradlew test

# Reporte de cobertura JaCoCo (abre en target/reports/jacoco/test/html/index.html)
./gradlew jacocoTestReport jacocoTestCoverageVerification
```

**Criterio de éxito de las pruebas**:
- Todas las pruebas verde
- Cobertura global ≥ 80%
- Cobertura por clase > 80%
- Build NO falla por umbrales JaCoCo

---

## Referencia de Contratos

Ver contrato completo en: [`contracts/openapi.yml`](contracts/openapi.yml)
Ver modelo de datos en: [`data-model.md`](data-model.md)
