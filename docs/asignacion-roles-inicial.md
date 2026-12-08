# Asignación inicial de roles internos

En el perfil local `CONSOLA`, con Keycloak habilitado, un administrador puede
asignar roles existentes a usuarios activos. La empresa procede del rol
existente y se muestra en la respuesta. Cada concesión tiene alcance de empresa
o de una filial concreta. Las capacidades se definen por rol. El uso de
Keycloak `ADMIN` para administrar no debe confundirse con el rol interno.

Rutas bajo `/bkpServices/api/v1`:

- `GET /users/{userId}/role-assignments`: lista paginada, hasta 100 por página.
- `POST /users/{userId}/role-assignments`: empresa `{"roleId":"UUID-del-rol","scope":"ENTERPRISE"}`;
  filial `{"roleId":"UUID-del-rol","scope":"SUBSIDIARY","subsidiaryId":"UUID-de-filial"}`.
- `DELETE /users/{userId}/role-assignments/{id}?version=N`: baja lógica.

Las solicitudes requieren access token y rol administrador. No se permite
duplicar una asignación activa de usuario, rol y alcance mediante esta API. La
filial debe estar activa y pertenecer a la empresa del rol. La creación bloquea
las referencias al usuario, rol y filial mientras valida y persiste. Usuario y
rol con asignaciones activas no pueden desactivarse, y el rol tampoco puede
modificarse hasta retirar las asignaciones, para evitar cambios de ámbito
silenciosos. La respuesta incluye auditoría y revisión.

Hibernate local puede crear `ssbkptusuariorol` según la configuración de
`CONSOLA`. No se han validado la estructura ni los índices contra PostgreSQL.
Las asignaciones anteriores con `scope_type` nulo quedan denegadas; un
administrador debe revisarlas, retirarlas y crear nuevas concesiones explícitas.
No se asigna un alcance automáticamente.

## Capacidades por rol

El administrador puede registrar capacidades propuestas mediante:

- `GET /roles/{roleId}/capabilities`: lista paginada de capacidades activas.
- `POST /roles/{roleId}/capabilities`: por ejemplo, `{"capability":"CAMPAIGN_READ"}`.
- `DELETE /roles/{roleId}/capabilities/{id}?version=N`: baja lógica.

Los identificadores admitidos inicialmente son `CAMPAIGN_READ`,
`CAMPAIGN_CREATE`, `CAMPAIGN_UPDATE` y `CAMPAIGN_DEACTIVATE`. Ningún rol los
recibe automáticamente. El rol debe estar activo; no se admite repetir una
capacidad activa en el mismo rol mediante esta API. El rol no puede modificarse
ni darse de baja mientras tenga capacidades activas.

La tabla `ssbkptrolcapacidad` almacena auditoría, UUID, versión y relación con
el rol. La API local de borradores consulta estas capacidades por empresa y
permite la lectura al creador o a un participante activo con permiso en el
alcance; las modificaciones siguen limitadas al creador. La gestión de participantes requiere
capacidad interna y el candidato debe tener `CAMPAIGN_READ`. Falta definir
la matriz completa de negocio y verificar el control de acceso en PostgreSQL.

## Evaluación interna inicial

Se incorporó un servicio interno para comprobar una capacidad sobre una empresa.
Busca un usuario activo por el `sub` validado, una asignación activa a un rol
activo, la capacidad activa en ese mismo rol y la empresa activa de ese mismo
rol. Por ejemplo, una capacidad en la empresa A y otra asignación en la empresa
B no conceden automáticamente la primera capacidad en B. No existe una
excepción automática para el rol `ADMIN` de Keycloak.

El servicio devuelve `false` si faltan datos o el alcance no está autorizado.
Una concesión de empresa incluye filiales activas de esa empresa; una concesión
de filial solo cubre esa filial y no concede acceso a toda la empresa. Los llamadores
deben obtener el `sub` de un token ya validado; este método no autentica.
La API local de campañas, contactos y participantes consume esta decisión; el
listado aplica el filtro de lectura por empresa antes de paginar. Las campañas
pueden leerse por el creador o participantes activos autorizados y modificarse
por el creador autorizado. Cuando el borrador tiene filial,
admiten una concesión de empresa o de esa filial; sin filial, requieren una
concesión `ENTERPRISE`. Falta definir la matriz definitiva y probar consultas,
revocaciones y concurrencia contra
PostgreSQL antes de habilitar el acceso organizacional productivo.

### Coordinación de revocaciones y escrituras

Las escrituras de campaña, contacto y participante adquieren un bloqueo
consultivo compartido de PostgreSQL antes de comprobar la capacidad. Las altas
y bajas de asignaciones usuario-rol y de capacidades adquieren el mismo bloqueo
de forma exclusiva antes de modificar los permisos. Los bloqueos se liberan al
terminar la transacción. Si la escritura obtiene primero el bloqueo, puede
terminar antes de que se complete la revocación; si la revocación termina
primero, la escritura posterior vuelve a consultar el permiso ya revocado.

Esta coordinación exige transacciones PostgreSQL con aislamiento `READ
COMMITTED` y afecta únicamente las operaciones que utilizan el servicio de
bloqueo. Los cambios hechos directamente en SQL, por otro proceso o por rutas
que no lo usen quedan fuera de la garantía. Las escrituras pueden ejecutarse en
paralelo; un cambio de permisos espera a las escrituras en curso y bloquea las
nuevas mientras se ejecuta. El mecanismo y su rendimiento todavía requieren
validación con solicitudes concurrentes reales antes de producción.
