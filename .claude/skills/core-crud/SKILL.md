---
name: core-crud
description: Genera un CRUD completo (Entity, Repository, Service, Vo, Controller v1/v2, y sus tests unitarios) para un nuevo dominio del proyecto fwk-base-root, replicando exactamente los estándares del paquete `person` (fwk-base-client, fwk-base-core, fwk-base-vo, fwk-base-services). Úsala siempre que el usuario pida crear/generar/scaffoldear un nuevo CRUD, una nueva entidad, un nuevo módulo o dominio de negocio en este framework (ej. "crea el crud de vehiculos", "genera la entidad Factura siguiendo el estandar", "necesito el CRUD para la tabla X"), incluso si no menciona la palabra "core-crud" explícitamente. Pide primero el nombre de dominio y luego el script SQL de creación de la tabla. Los tests unitarios (entity, repository, service, controller v1/v2) se generan siempre, tomando como referencia los tests reales de `person`.
---

# core-crud

Genera el andamiaje (scaffolding) completo de un CRUD nuevo en `fwk-base-root`, copiando fielmente los
patrones ya establecidos por el paquete `person` (la plantilla de referencia del proyecto: Entity JPA,
Repository con QueryDSL, Service transaccional, Vo con validaciones, Controllers v1/v2 con
`BaseResponseVo`, **y sus tests unitarios**). Todo el trabajo pesado (parsear el SQL, mapear tipos,
generar los 13 archivos Java y registrar el paquete en Spring) lo hace `scripts/generate_crud.py` — un
script determinista sin dependencias externas, para que la generación sea instantánea y no dependa de
que el modelo reescriba código repetitivo cada vez.

## Flujo (sigue este orden, no te lo saltes)

### Paso 1 — Nombre de dominio

Pregúntale al usuario el nombre de dominio de negocio para el nuevo CRUD (si no lo dio ya en su
mensaje). Debe ser una palabra en inglés, singular, tipo "vehicle", "invoice", "purchaseOrder"
(camelCase si es compuesto). Ese nombre define:
- El paquete Java: `ec.com.smx.base.<dominio-en-minusculas>` (ej. `purchaseorder`)
- El prefijo de clases: `PascalCase` (ej. `PurchaseOrder` -> `PurchaseOrderEntity`, `PurchaseOrderVo`, ...)
- La ruta REST plural: `/api/v1/<plural>` (se deriva automáticamente con una regla simple de
  pluralización en inglés; si el resultado no es el que el usuario quiere, se puede pasar
  `--plural <palabra>` al script)

### Paso 2 — Script SQL de la tabla

Pide el script `CREATE TABLE` de la tabla que respalda el nuevo dominio (puede pegarlo en el chat o
darte la ruta a un `.sql`). De ahí se extraen las columnas para mapear los campos de la entidad. El
script identifica automáticamente:
- La **primary key** (por `PRIMARY KEY` inline o por `CONSTRAINT ... PRIMARY KEY (col)`) — es
  obligatoria; si el SQL no la trae, el script se detiene y pide corregirlo.
- Las **columnas de auditoría** (`COMPANY_CODE`, `STATUS`, `CREATED_BY`, `CREATED_DATE`,
  `LAST_MODIFIED_BY`, `LAST_MODIFIED_DATE`, `USER_ID`, `CREATED_FROM_IP`, etc.) — se excluyen de la
  entidad porque ya las provee la clase base `AbstractBaseAuditableLockingIp`, igual que en `person`.
- Una **columna UNIQUE** (si existe) — se usa como campo de negocio único, replicando el patrón de
  `documentNumber` en `person`: genera un método `exist(...)` en repository/service y el controller
  hace el chequeo de duplicados antes de guardar. Si no hay ninguna columna UNIQUE en el script, el
  CRUD se genera sin ese chequeo (guarda directo), que es lo correcto dado el input.

No inventes columnas ni relaciones que no estén en el script SQL: si la tabla tiene FKs a otras
tablas, el script las mapea como una columna simple (no como relación JPA) — avisa al usuario que
las relaciones deben añadirse a mano si las necesita, en vez de adivinar cómo modelarlas.

### Paso 3 — Ejecutar el generador

```bash
python3 .claude/skills/core-crud/scripts/generate_crud.py \
  --domain <dominio> \
  --sql-file <ruta-al-script.sql>   # o --sql "CREATE TABLE ... ;" inline \
  --repo-root .                      # raíz de fwk-base-root
```

Esto crea, en una sola pasada, los 13 archivos que componen el CRUD (equivalentes uno a uno a los de
`person`, incluidos sus tests):

| Módulo | Archivo generado |
|---|---|
| fwk-base-client | `<paquete>/entity/<Dominio>Entity.java` |
| fwk-base-client | `<paquete>/repository/I<Dominio>Repository.java` |
| fwk-base-client | `<paquete>/service/I<Dominio>Service.java` |
| fwk-base-core | `<paquete>/repository/<Dominio>Repository.java` |
| fwk-base-core | `<paquete>/service/<Dominio>Service.java` |
| fwk-base-vo | `vo/<paquete>/<Dominio>Vo.java` |
| fwk-base-services | `controller/<paquete>/<Dominio>Controller.java` (API v1: CRUD básico) |
| fwk-base-services | `controller/<paquete>/v2/<Dominio>ControllerV2.java` (API v2: búsqueda paginada) |
| fwk-base-client (test) | `<paquete>/entity/<Dominio>EntityTest.java` |
| fwk-base-core (test) | `<paquete>/repository/<Dominio>RepositoryTest.java` (`@DataJpaTest`, igual que `PersonRepositoryTest`) |
| fwk-base-core (test) | `<paquete>/service/<Dominio>ServiceTest.java` (Mockito, igual que `PersonServiceTest`) |
| fwk-base-services (test) | `controller/<paquete>/<Dominio>ControllerTest.java` (MockMvc + login Keycloak simulado) |
| fwk-base-services (test) | `controller/<paquete>/v2/<Dominio>ControllerV2Test.java` (MockMvc + login Keycloak simulado) |

Los tests siempre se generan — no es opcional ni depende de que el usuario los pida. Usan
`net.datafaker.Faker` para los valores de cada campo de negocio (mapeando el tipo Java del campo a una
llamada de Faker razonable: `String`→`faker.lorem().word()` o `faker.internet().emailAddress()` si el
nombre de columna contiene "EMAIL", `Long`/`Integer`/`BigDecimal`→generadores numéricos de Faker,
`Instant`/`LocalDate`→`.now()`), y si hay un campo único (`UNIQUE` detectado en el SQL) agregan también
el `testExist()` correspondiente en repository/service/controller. No se generan los tests de
integración (`src/integration-test`) — esos dependen demasiado de la lógica de negocio real de cada
dominio como para automatizarlos de forma confiable; usa los de `person` como referencia si el usuario
los pide explícitamente.

Además parchea automáticamente `fwk-base-core/.../config/BaseConfiguration.java`, agregando el nuevo
paquete `.entity` a `@EntityScan` y el `.repository` a `@EnableJpaRepositories` (sin esto Spring Data
JPA no detecta la entidad nueva — los `@Service`/`@Repository`/`@Controller` sí los recoge solo el
`@ComponentScan("ec.com.smx.base")` ya existente).

Si algún archivo ya existe, el script lo salta (no lo pisa) salvo que se pase `--force`. Usa
`--dry-run` primero si quieres ver qué se generaría sin escribir nada todavía.

Todas las clases y métodos generados llevan javadoc (siguiendo el estilo real de `person`: javadoc de
clase con `@author`/`@version`, javadoc por método con `@param`/`@return`, y `{@inheritDoc}` en las
implementaciones que ya documenta su interfaz). El `@author` se toma de `git config user.name` del
repo (o cae a `core-crud` si no hay uno configurado) y la fecha es la del día de generación — no se
inventa un autor ficticio.

### Paso 4 — Revisar la salida

El script imprime un resumen: tabla, PK, campo único detectado, tabla de columnas mapeadas a campos
Java con su tipo, columnas de auditoría excluidas y **advertencias** (tipos SQL no reconocidos que
cayeron a `String` por defecto, líneas del DDL que no se pudieron parsear, PK que no era VARCHAR y se
forzó a `String`/UUID porque así lo exige `AbstractBaseAuditableLockingIp` en todo el framework).
Repasa esas advertencias con el usuario antes de dar el CRUD por terminado — son las partes donde el
parser tuvo que adivinar.

Después de generar:
1. Compila el módulo afectado (o el proyecto completo) para confirmar que todo encaja con las clases
   base externas (`ec.com.kruger:fwk-utilitario-*`), que no están en este repo (son dependencias
   Gradle) y no pueden verificarse por lectura de código, solo compilando.
2. Revisa las validaciones que el script infirió en el Vo (`@NotBlankConstraint` en columnas
   `NOT NULL` tipo String, `@Email` si el nombre de columna contiene "EMAIL", `@Size(max=...)` según
   el largo declarado en el SQL) — son heurísticas razonables, no reglas de negocio reales; ajústalas
   si el usuario tiene requisitos distintos.
3. Corre los 5 tests generados (`./gradlew test`) para confirmar que compilan y pasan contra las
   clases base reales del framework — los valores de Faker son genéricos, así que si el dominio tiene
   reglas de negocio propias (ej. un validador custom tipo `@Cedula`), esos tests pueden necesitar
   ajuste manual de los valores de entrada.

## Por qué está hecho así (y qué NO hace)

- Todo el mapeo SQL→Java vive en `scripts/generate_crud.py`, no en instrucciones para que el modelo
  "redacte" el código: así la generación es determinista, rápida (no hay razonamiento de por medio
  para la parte mecánica) y reproducible. Tu trabajo como agente es la parte que el script no puede
  hacer sola: conversar los dos inputs con el usuario, interpretar sus advertencias y decidir con
  criterio los casos ambiguos (relaciones, reglas de negocio, tests).
- El script asume PK de tipo `String` con `@UuidGenerator(style = Style.VERSION_7)` siempre, porque
  así es como lo hace `person` y el resto del framework vía
  `AbstractBaseAuditableLockingIp<UserView, String>` — no lo cambies dominio por dominio salvo que el
  usuario confirme explícitamente que necesita otra estrategia de PK.
- No genera relaciones `@ManyToOne`/`@OneToMany` ni DTOs anidados: el paquete `person` tampoco las
  tiene, así que no hay un patrón de referencia que replicar con confianza. Si el nuevo dominio las
  necesita, adviértelo y ofrécete a añadirlas a mano una vez generado el esqueleto base.
