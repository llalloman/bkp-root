# Explicación y evaluación de los catálogos SSBKPT

Fecha de revisión: 13 de noviembre de 2026.

## 1. Alcance y conclusión

Se revisó el código de las ocho entidades iniciales, sus API, servicios, repositorios, DTO y configuración local. También se contrastaron las relaciones con `D:\Mbrion\1\BDD\1. Creación BDD.sql`, la documentación existente y las guías locales de Spring, calidad y JPA.

**Conclusión: cumplimiento parcial.** Hay separación por módulos, Hibernate, validaciones y auditoría. Sin embargo, el acceso sin autenticación de desarrollo, la evolución automática del esquema, el manejo HTTP de algunos errores y varias decisiones de dominio necesitan atención. No es correcto afirmar que toda la implementación cumpla OWASP, SonarQube o la arquitectura corporativa sin una evaluación y ejecución de herramientas adicionales.

**Límite de esta revisión:** el PDF `APR-Arquitectura de Proyectos BackEnd Spring-051126-151916.pdf` está disponible, pero en este entorno no se encontró un extractor PDF funcional. Por ello no se verificaron sus páginas ni se atribuyen al documento requisitos específicos. La comparación definitiva con el PDF queda pendiente. El documento `Análisis WM/03_arquitectura.md` es un borrador de referencia, no una aprobación corporativa.

## 2. Qué se implementó

| Modelo | Tabla mapeada | Ruta API |
|---|---|---|
| País | `ssbkptpais` | `/api/v1/countries` |
| Empresa | `ssbkptempresa` | `/api/v1/enterprises` |
| Región | `ssbkptregion` | `/api/v1/regions` |
| Ciudad | `ssbkptciudad` | `/api/v1/cities` |
| Formato | `ssbkptformato` | `/api/v1/formats` |
| Usuario | `ssbkptusuario` | `/api/v1/users` |
| Rol | `ssbkptrol` | `/api/v1/roles` |
| Establecimiento | `ssbkptestablecimiento` | `/api/v1/establishments` |

Con el perfil local `CONSOLA`, la ruta completa tiene el contexto `/bkpServices`: por ejemplo, `POST /bkpServices/api/v1/countries`. Los nombres de tabla tienen el prefijo `ssbkpt`; la configuración de Hibernate fija **`public` como esquema PostgreSQL**, no un esquema llamado `ssbkpt`. Esto debe conciliarse con la instrucción original de mantener el nombre del esquema `ssbkpt`, antes de cambiarlo o mover datos.

La implementación cubre las ocho tablas elegidas del SQL original, no todos los dominios descritos en el borrador de Booking Planner. El SQL original usa nombres `sspect...`; aquí se cambiaron los nombres de tabla a `ssbkpt...`, manteniendo también nombres de columnas heredados como `sspecrpkcou`.

## 3. Dónde está cada parte

| Módulo | Contenido y responsabilidad |
|---|---|
| `bkp-root-services` | Controladores HTTP, acceso, errores y configuración de Swagger y del esquema local. |
| `bkp-root-vo` | DTO de entrada y salida: contratos de creación, modificación y respuesta. |
| `bkp-root-client` | Entidades JPA e interfaces de servicios y repositorios. |
| `bkp-root-core` | Implementaciones de servicios y repositorios que usan `EntityManager`. |

La organización respeta los módulos existentes del proyecto base. Que respete cada regla de la norma del PDF requiere la comprobación pendiente indicada en el alcance.

## 4. Recorrido del código: crear un país

1. Swagger o un cliente envía `POST /bkpServices/api/v1/countries` con `name`, `code` y `phoneCode`.
2. `CountryController.create` recibe el JSON como `CountryCreateRequest`. `@Valid` solicita ejecutar las validaciones del DTO, por ejemplo `@NotBlank`.
3. `CatalogAccess.context` determina compañía, usuario e IP para el servicio. En el modo local sin autenticación se usan compañía `1` y usuario `local-dev` por defecto.
4. El controlador invoca la interfaz `ICountryService`. `CountryService` implementa el contrato y construye `CountryEntity` con los datos recibidos.
5. `CatalogService.create` establece estado activo, usuario, fechas e IP de auditoría y llama al repositorio dentro de una transacción.
6. `CountryRepository` hereda operaciones de `CatalogRepository`. Este usa `EntityManager.merge` y `flush` para persistir y detectar errores durante la operación. Hibernate traduce la entidad en instrucciones para PostgreSQL.
7. El servicio transforma la entidad a `CountryResponse`, que el controlador devuelve. El endpoint declara `201 Created`; debe verificarse el estado HTTP efectivo en un caso exitoso autenticado y en el modo local.

Archivos de referencia: `bkp-root-services/src/main/java/ec/com/smx/bkp/controller/country/CountryController.java`, `bkp-root-vo/src/main/java/ec/com/smx/bkp/vo/country/CountryCreateRequest.java`, `bkp-root-core/src/main/java/ec/com/smx/bkp/country/service/CountryService.java` y `bkp-root-core/src/main/java/ec/com/smx/bkp/common/repository/CatalogRepository.java`.

### Conceptos

- **Controller:** recibe HTTP, valida el formato de entrada y delega la operación.
- **DTO:** define los datos expuestos por la API; no es una tabla ni la entidad Hibernate.
- **Interfaz:** define un contrato para que el controlador dependa de una abstracción.
- **Servicio:** aplica reglas, determina relaciones y administra transacciones.
- **Repositorio:** consulta y guarda entidades utilizando JPA/`EntityManager`.
- **Entidad:** representa el mapeo Java de una tabla y sus relaciones.

## 5. Relaciones y orden de creación

1. Crear **país**. Puede crearse un **usuario** independientemente.
2. Crear **empresa** y **región**, usando el ID del país.
3. Crear **ciudad**, usando el país y, opcionalmente, una región del mismo país.
4. Crear **formato** y **rol**, usando el ID de la empresa.
5. Crear **establecimiento**, usando ciudad, región, empresa y formato. El encargado es opcional y debe ser un usuario existente.

Las relaciones se representan principalmente con `@ManyToOne(fetch = LAZY)`. Los servicios buscan las referencias activas y verifican algunas coherencias: la región de una ciudad debe ser del país indicado; el formato de un establecimiento debe pertenecer a la empresa elegida y la región debe ser coherente con la ciudad.

Puntos funcionales pendientes:

- Usuario y rol no tienen una relación en estas ocho tablas. Un rol creado en la API no asigna permisos en Keycloak.
- Establecimiento almacena `regionId` y `regionName`; este último no se comprueba contra el nombre de la región y puede quedar inconsistente.
- No se valida que la empresa y la ciudad estén en el mismo país. Confirmar si el negocio requiere esa condición.
- `zoneId` de región es un número, sin entidad ni relación de zona entre las ocho implementadas.
- Hay restricciones únicas globales según el SQL; confirmar si deben limitarse por compañía.
- `enterpriseId` identifica una empresa; `company_code` es el alcance de compañía recibido del contexto. Su significado y la relación entre ambos requieren definición de negocio.
- Revisar qué ocurre al cambiar o desactivar un registro referenciado por otros activos.

## 6. Auditoría, eliminación y concurrencia

`CatalogAuditEntity` define estado, usuarios, fechas, IP y `@Version`. Las fechas se calculan en UTC con `LocalDateTime`, pero se guardan sin zona horaria. Las consultas comunes filtran registros con `status = 1` y compañía correspondiente. En región, la compañía se obtiene a través del país.

El DELETE lógico cambia `status` a cero y solicita `version`; PUT también necesita la versión. Esto ayuda a detectar modificaciones concurrentes, pero no define por sí solo la política de baja de registros relacionados.

## 7. Seguridad y configuración local

Cuando está habilitada la seguridad normal, `CatalogAccess` exige identidad autenticada; para escritura comprueba `ADMIN` o `ROLE_ADMIN`, y exige compañía y usuario proporcionados por la biblioteca corporativa. La integración real de claims y roles con Keycloak sigue sin verificarse.

Por solicitud temporal de desarrollo, `application.yaml` habilita `bkp.catalog.local-auth-disabled: true` en `CONSOLA`. `LocalCatalogSecurityConfiguration` habilita las rutas de los ocho catálogos únicamente para conexiones cuyo `getRemoteAddr()` es loopback; `CatalogAccess` genera el contexto local. Un proceso del mismo equipo puede acceder sin token. No usar esta modalidad en ambientes compartidos, ni confiar en suponer que una petición reenviada por un proxy representa al usuario local. Para volver a exigir identidad, cambiar `local-auth-disabled` a `false` y reiniciar.

El control normal del proyecto base, la configuración completa de CORS y el contrato de Keycloak deben revisarse para cada ambiente. No se realizó una auditoría OWASP completa.

## 8. Base de datos y cambios de estructura

En `CONSOLA`, `LocalCatalogSchemaConfiguration` comprueba que la conexión sea PostgreSQL local, verifica que la base exista y configura Hibernate `update` sobre el esquema `public`. `SsbkptSchemaFilterProvider` limita las tablas incluidas. La base debe existir previamente; este código no crea la base PostgreSQL.

`update` facilita cambios aditivos durante desarrollo, pero no garantiza renombres, cambios de tipo, eliminación de columnas ni cambios completos de restricciones. Una falla de DDL puede dejar cambios parciales. Con datos existentes, analizar cada cambio, respaldar y usar migraciones versionadas con una estrategia de adopción gradual. La guía local `conventions` pide Flyway y validación de Hibernate; el mecanismo actual **no cumple esa guía**, aunque fue el comportamiento local solicitado durante el desarrollo. No aplicar cambios de esquema a ciegas.

## 9. Evaluación de estándares

| Aspecto | Estado | Evidencia y límite |
|---|---|---|
| Estructura modular | Parcial | Se mantienen módulos del proyecto base; falta cotejo página por página con el PDF. |
| Hibernate/JPA | Aplicado parcialmente | Entidades, relaciones, transacciones y `EntityManager`; validar integridad del modelo y evolución del esquema. |
| DTO y validación | Parcial | Records separados, `@Valid`, restricciones de tamaño y campos; faltan reglas de negocio y revisión de límites. |
| Clean code | Parcial | Separación de responsabilidades e inyección por constructor; existen servicios con lógica repetida y clases/métodos extensos que conviene simplificar. |
| Baja lógica y concurrencia | Implementado | `status`, filtros de activos y `@Version`; revisar bajas y cambios de registros relacionados. |
| Seguridad/OWASP | Parcial | Existe control de roles y aislamiento local, pero se habilitó el bypass en `CONSOLA`; no se efectuó auditoría completa ni validación real de Keycloak. |
| REST y errores | Parcial | Métodos REST y `ProblemDetail` para algunos casos; se observó un POST inválido con HTTP 200 y código 400 en el cuerpo. La fuente exacta de esa respuesta requiere diagnóstico adicional. |
| Evolución de base de datos | Pendiente | `update` local sin historial de migraciones; no equivale a migraciones versionadas. |
| SonarQube | No verificado | No se ejecutó un análisis de SonarQube durante esta revisión; no se puede afirmar cumplimiento de su quality gate. |
| Rendimiento | Pendiente | Hay paginación máxima de 100; relaciones `LAZY` pueden producir consultas adicionales en listas. Medir antes de concluir si existe N+1. |
| Pruebas | Pendiente de comprobación integral | No se ejecutó una suite completa para esta revisión; no se afirma cobertura ni resultado de CI. |

## 10. Prioridades recomendadas

1. Acordar esquema PostgreSQL `ssbkpt` frente al esquema `public` actual, sin mover datos hasta contar con un plan.
2. Definir `company_code`, empresa, roles de usuario, región duplicada y reglas entre países.
3. Diagnosticar y corregir los estados HTTP reales de validación y errores sin romper el contrato del proyecto base.
4. Conectar Keycloak real, verificar roles/claims y desactivar el acceso local temporal cuando corresponda.
5. Definir evolución versionada del esquema con respaldo y revisión de datos existentes.
6. Revisar el PDF corporativo con herramienta de extracción adecuada y completar una matriz con sección, requisito, evidencia y brecha.
7. Ejecutar las pruebas y el análisis SonarQube del proyecto; revisar también rendimiento y controles OWASP pertinentes.

## 11. Comprobaciones realizadas y límites

Se revisaron código y SQL. En una sesión anterior se comprobó en una instancia temporal que el grupo `V1_API` documenta los controladores; también se observó acceso local sin token y validación de un POST vacío. No se creó un registro de prueba en esa comprobación. No se verificó aquí la ejecución completa de un POST válido ni la integración de Keycloak, ni se ejecutó SonarQube o una suite de pruebas.
