# Creación del proyecto

Para crear el proyecto debemos realizar la siguiente configuración
![nuevo proyecto](./img/nuevo-proyecto.png)

Luego agregamos las dependencias de nuestro proyecto

![dependencias proyecto](./img/dependencias.png)

Una vez creado el proyecto ejecutamos el siguiente comando en la terminal
`specify init --here --force --integration claude --offline`, seguido seleccionamos la opción de `sh` como script.

Esto nos creara los siguientes comandos:

- `.claude/skills/speckit-agent-context-update`
- `.claude/skills/speckit-analyze`
- `.claude/skills/speckit-checklist`
- `.claude/skills/speckit-clarify`
- `.claude/skills/speckit-constitution`
- `.claude/skills/speckit-converge`
- `.claude/skills/speckit-implement`
- `.claude/skills/speckit-plan`
- `.claude/skills/speckit-specify`
- `.claude/skills/speckit-tasks`
- `.claude/skills/speckit-taskstoissues`

Junto con los nuevos archivos

- `init-options.json`
- `integration.json`

# Speckit - flujo de trabajo

Los siguientes 5 pasos son los más importantes
1. `constitution`: Define las reglas iniciales de como esta estructurado el proyecto, que arquitectura usa, que patrón de diseño usa, como generar cobertura, que tipos de pruebas se deben realizar, etc. (el como se debe crear el proyecto)
2. `specify`: Inicia el proceso de creación de una especificación.
3. `plan`: Su propósito es convertir los requisitos funcionales en un plan técnico de implementación.
4. `task`: Convierte el plan técnico en una lista detallada de tareas de desarrollo.
5. `implement`: Etapa final del flujo de SpecKit. Su función es usar la lista de tareas para generar o modificar el código del proyecto.

## Claude

## Claude

Para seguir este proyecto lo recomedable es utilizar la siguiente configuración para claude:
/model: `Sonnet 4.6`
/effort: `medium`

### 1ero paso

Ejecutar el `constitution`:

```
/speckit-constitution Genera un constution con las siguientes reglas: 1. La arqutiectura a utilizar es la arquitectura limpia planteada por Robert Martin, 2. Generar pruebas unitarias, integracion y funcionales utilizando el
concepto BDD, 3. Utilizar buenas practicas de programacion que son: SOLID, Yagni, Dry. , 4. Utilizar el concepto de API First para generar las apis, siempre debe estar un contrato openapi y utilizar openapi-generator para la
generacion de las mismas., 5. Validar las siguientes metricas: coverage por clase > 80% y coverage global >= 80% y utilizar jacoco para generar los reportes de pruebas
```


Con esto al ejecutar se sobre-escribe el archivo en `.specify/memory/constitution.md`.

### 2do paso

Ejecutar el `specify`, para esto debemos hacer uso de nuestra historia de usuario, la cual se encuentra en nuestro proyecto previo de `agile-delivery-team`.
Para esto se recomienda que la historia de usuario este bien escrita, es decir debe cumplir el formato `INVEST`

```
/speckit-specify ### US-01 · Precarga automática de datos de ejecutiva   ·   épica E-01   ·   2 pts
**Como** Ejecutiva de ventas, **quiero** que el sistema precargue automáticamente mi información de ejecutiva comercial, departamento y oficina al seleccionar el cliente, **para** no tener que llenar esos campos manualmente en cada estimación.

Criterios de aceptación (Gherkin):
- Dado que selecciono un cliente que tiene una ejecutiva comercial relacionada, cuando creo una nueva estimación, entonces los campos ejecutiva comercial, departamento y oficina se cargan automáticamente y quedan deshabilitados para edición manual.
```

Esto crea:

- `./specs/001-precarga-datos-ejecutiva/checklist/requirenents.md`, sirve para comprobar que la especificación esté completa antes de comenzar el desarrollo. 
- `./specs/001-precarga-datos-ejecutiva/spec.md`, describe qué se va a construir, sin entrar todavía en la implementación.

## 3er paso

Ejecutar el `plan`,

```
/speckit-plan
```
Esto crea:

- `plan.md` → plan técnico completo.
- `research.md` → decisiones e investigación tecnológica.
- `data-model.md` → entidades y relaciones.
- `contracts/` → contratos de API (OpenAPI, GraphQL, etc., si aplican).
- `quickstart.md` → guía para comenzar la implementación.

### 4to paso

Ejecutar `task`

```
/speckit-task
```

### 5to paso

Ejeuctar `/speckit-implemen`

### Reporte JACOCO

![reporte cocomo](./img/reporte.png)

# Quality Agent

Para esto necesitamos primero clonar el repositorio de [quality-agent](https://github.com/bvegaM/quality-agent).

## Semgrep

Para esto tambien nesecitamos de [semgreo](https://semgrep.dev), y crear un token.

![generar token en semgrep](./img/token-semgrep.png)

## Ejecutar verify - bloqueo

Ahora desde el repositorio creado ejecutamos el comando `/quality:verify` seguido de la ruta del proyecto citasalud-service `C:\Users\fbrz\IdeaProjects\automatizacion-estimacion-service`.

![ejecutando quality verify](./img/quality-verify.png)

Esto genera el archivo de `quality-output/verification.json`

Mientras tanto el `quality verify` indica lo siguiente

![quality-verify](./img/quality-verify.png)
![resultado verify](./img/quality-verify-resultado.png)


Y cuando ejecutamos el comando `/quality:generate-report` seguido de la ruta de nuestro proyecto `C:\Users\fbrz\IdeaProjects\automatizacion-estimacion-service` se genera el
reporte, ver archivo renombrado `quality-output/reporte.html`.

En este caso me indica aprobado el repote.

![quality:generate-report](./img/report.png)




