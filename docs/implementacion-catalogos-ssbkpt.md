# Implementación inicial de catálogos SSBKPT

## Alcance

Se implementaron las ocho entidades del SQL de referencia, con tablas `ssbkptpais`,
`ssbkptempresa`, `ssbkptregion`, `ssbkptciudad`, `ssbkptformato`,
`ssbkptusuario`, `ssbkptrol` y `ssbkptestablecimiento`. En PostgreSQL los
identificadores no entrecomillados se almacenan en minúsculas. Las columnas se basan
en el SQL original; las columnas camelCase están explícitamente entrecomilladas.
Esta implementación no cubre los otros dominios del borrador de Booking Planner.

## Distribución por módulo

- `bkp-root-client`: entidades JPA, base común de auditoría, interfaces de
  repositorio, contratos de servicio y contexto de compañía.
- `bkp-root-core`: repositorios basados en `EntityManager`, servicios con
  transacciones y conversión explícita de entidades a respuestas.
- `bkp-root-vo`: objetos separados de creación, actualización y respuesta.
- `bkp-root-services`: controladores, comprobación de acceso y tarea separada
  para crear las tablas en PostgreSQL local.

El repositorio de región obtiene el código de compañía a través del país, porque
el SQL no incluye `company_code` en región. Los registros inactivos no aparecen
en las consultas nuevas. Las listas admiten páginas de hasta 100 registros,
ordenadas por ID; por ahora rechazan ordenamientos personalizados.

## API

Las rutas están bajo `/api/v1/` con los recursos `countries`, `enterprises`,
`regions`, `cities`, `formats`, `users`, `roles` y `establishments`. Cada uno
expone GET de lista, GET por ID, POST, PUT y DELETE. El DELETE es una baja lógica:
cambia `status` de 1 a 0, exige el parámetro `version` y no borra físicamente.
PUT requiere en su cuerpo la `version` obtenida al leer el registro. Se utiliza
`@Version` para detectar actualizaciones concurrentes.

Las nuevas rutas requieren autenticación y claims corporativos de usuario y
compañía. Para escribir se exige la autoridad `ADMIN` o `ROLE_ADMIN`; la lectura
de usuarios y roles también requiere esa autoridad. El nombre es configurable
con `bkp.catalog.administrator-role` y su valor predeterminado es `ADMIN`. Se
debe confirmar en el entorno real que la biblioteca corporativa convierte el rol
de Keycloak en una de esas autoridades y proporciona los claims requeridos.

La auditoría usa el usuario autenticado y `request.getRemoteAddr()`; la fecha se
guarda en UTC como `timestamp(3)` sin zona horaria. Si existe un proxy inverso,
se deberá acordar una configuración confiable para la IP de origen antes de
utilizar cabeceras reenviadas. Hibernate inicializa el valor de `@Version`; el
valor inicial no debe suponerse igual al valor por defecto declarado en el SQL.

Las validaciones limitan los textos a 1024 caracteres y las imágenes a 1 MiB
(Base64 hasta 1.400.000 caracteres); estos límites son técnicos y requieren
validación funcional. Las respuestas de formato y empresa pueden incluir sus
datos de logo: revisar el contrato y el volumen antes de usar listados grandes.

## Migración de País a UUID

La respuesta de País incluye `audit` con estado, usuario y fecha de creación y
usuario y fecha de última modificación. Los datos proceden de la entidad y se
asignan desde el contexto confiable, no desde el cuerpo del cliente. `AuditInfo`
es un contrato de lectura reutilizable; `CorporateAudit` centraliza la asignación
explícita para País. Su uso no cubre automáticamente escrituras masivas, SQL ni
los demás catálogos. El identificador de compañía y las IP no se exponen en esta
respuesta. El formato JSON de `Instant` depende de la configuración de Jackson.

Esta fase no implementa todavía `SSBKPTAUDITORIA` ni sus eventos históricos.
Antes de ejecutar la migración se debe validar contra una copia del esquema real:
el script no se ha probado y la reasignación de FK, la generación de la clave
entera heredada, el mapeo corporativo de usuarios y la interpretación UTC de
las fechas existentes necesitan comprobación. Los UUID existentes se generan
con `gen_random_uuid()`; los nuevos se generan como UUIDv7 en la aplicación.

País adopta `AbstractBaseAuditableLockingIp<UserView, UUID>` y genera UUID
versión 7. La API de País y los campos `countryId` de ciudad, región y empresa
usan UUID. Los IDs propios de esos otros catálogos siguen siendo enteros en esta
etapa. Es un cambio incompatible del contrato: los clientes deben enviar UUID
para consultar País y para crear o actualizar sus referencias.

Antes de desplegar, ejecutar bajo el procedimiento de base de datos aprobado
`docs/migrations/V20261130__country_uuid.sql` en PostgreSQL con
`gen_random_uuid()`. El script valida referencias huérfanas, asigna UUID a los
país existentes, migra las relaciones UUID de ciudad, región y empresa, cambia
la PK de País y migra su estado/fechas al formato de la clase base corporativa.
No se ejecuta automáticamente por la aplicación.

La columna entera heredada de País se conserva como clave única generada; los
tres catálogos que todavía usan esa relación escriben temporalmente tanto la FK
UUID como la FK entera. Esto permite migrarlos en etapas. No eliminar esas
columnas ni constraints hasta completar la migración de las entidades
dependientes. Coordinar el despliegue del código y la migración como una ventana
de cambio: una versión antigua de la aplicación puede insertar filas que no
tengan las nuevas FK UUID.

El borrado de País sigue siendo lógico: `DELETE /api/v1/countries/{uuid}` cambia
el estado a inactivo y responde `204`; no elimina la fila ni sus claves.

## Actualización automática al iniciar con CONSOLA

Al iniciar la aplicación con el perfil `CONSOLA`, `LocalCatalogSchemaConfiguration`
comprueba que la URL corresponda a una base PostgreSQL local no reservada y que
la conexión se pueda abrir. Utiliza la conexión `spring.datasource` configurada
para la aplicación; no necesita las variables `SSBKPT_SCHEMA_DB_*`.

Hibernate aplica `update` únicamente a las ocho tablas SSBKPT del esquema
`public`. El filtro excluye entidades de ejemplo y vistas corporativas de esa
actualización. Si falla la conexión o una sentencia DDL, el arranque falla. La
base PostgreSQL debe existir previamente: Hibernate no crea la base de datos.
Al incorporar una entidad nueva se debe añadir su nombre físico a la lista de
`SsbkptSchemaFilterProvider` para que participe en la actualización automática.

La actualización automática está limitada al perfil `CONSOLA` y a conexiones
locales. Para desactivarla, definir la propiedad
`bkp.catalog.schema-auto-update=false`. Las URL con parámetros no están
admitidas en este modo; para otras configuraciones se debe revisar expresamente
el mecanismo de administración del esquema.

Hibernate `update` crea tablas y añade algunas columnas o claves ausentes, pero
no es una herramienta de migraciones completa: no debe asumirse que detecta
renombres, elimina columnas obsoletas o aplica cambios de tipo y restricciones.
La actualización de restricciones únicas existentes está desactivada; hay que
revisar esos cambios y los datos existentes antes de aplicarlos manualmente.
Las sentencias DDL pueden fallar ante datos incompatibles y dejar cambios
parciales. Para bases con datos o ambientes compartidos se requiere una
estrategia de cambios versionados y respaldos.

## Herramienta aislada opcional

La tarea opcional `:bkp-root-services:createSsbkptSchema` carga una unidad JPA independiente
con solo las ocho entidades. No se ejecuta durante `bootRun`, no modifica el
perfil `CONSOLA` y usa la acción de creación de Hibernate, sin `drop` ni
`drop-and-create`. Solo acepta una URL PostgreSQL local, con una base no reservada,
sin parámetros, y exige que el esquema `public` no tenga tablas visibles para el
usuario de base de datos. Al finalizar comprueba los nombres de las ocho tablas.
La base local y el usuario PostgreSQL deben existir previamente y el usuario debe
tener permisos de creación y visibilidad sobre el esquema.

En PowerShell, usando una base **local y vacía**, configurar los valores propios:

```powershell
$env:JAVA_HOME = 'D:\Mbrion\1\jdk-25'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:SSBKPT_SCHEMA_DB_URL = 'jdbc:postgresql://localhost:5432/nombre_base_vacia'
$env:SSBKPT_SCHEMA_DB_USERNAME = 'usuario_base'
$clave = Read-Host 'Contraseña PostgreSQL' -AsSecureString
$env:SSBKPT_SCHEMA_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $clave).Password
.\gradlew.bat :bkp-root-services:createSsbkptSchema
```

Esta tarea no se ejecutó durante la implementación. Si falla a mitad de la
creación, PostgreSQL puede conservar tablas parcialmente creadas; inspeccionar la
base y resolverlo manualmente antes de intentar de nuevo. La tarea no borra datos.
Para arrancar la aplicación, configurar después la conexión del perfil elegido
para que apunte a la base correspondiente. La aplicación base también tiene
entidades y vistas de ejemplo: comprobar sus dependencias antes de usar ese
perfil contra una base sin esos objetos.

## Diferencias y decisiones pendientes

- El DDL original incluye acciones físicas `ON DELETE`; la API implementa baja
  lógica y no configura cascadas físicas equivalentes. Confirmar el comportamiento
  para eliminaciones externas a la aplicación.
- Las columnas `cityId` y `formatId` del SQL tienen default 0; se requiere una
  referencia válida explícita en la API y no se conserva ese default.
- Se comprueba que la región pertenezca al país de la ciudad y que el formato
  pertenezca a la empresa del establecimiento. Revisar otras reglas de negocio,
  incluyendo cambios en padres ya referenciados y baja de registros relacionados.
- Las unicidades se mantienen según el SQL de referencia; revisar si deben ser
  globales o limitadas por compañía.
- El SQL no define la asignación usuario-rol ni la sincronización con Keycloak;
  no se ha inventado una relación ni un mecanismo de asignación.
- El esquema se genera y actualiza desde metadatos Hibernate. No existe todavía
  un mecanismo de evolución versionada del esquema; establecerlo antes de
  promover cambios a bases con datos.
- Las rutas conservan `/api/v1` del proyecto base. Acordar el contrato definitivo,
  los formatos de error, paginación y la compatibilidad con el frontend corporativo.
- No se ha comprobado la creación del esquema, la conexión real a PostgreSQL,
  la integración real con Keycloak ni la ejecución de SonarQube.
