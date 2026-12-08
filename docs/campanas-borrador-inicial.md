# Borradores personales de campañas: etapa inicial

Esta etapa es provisional y solo está disponible en el perfil `CONSOLA` con
`bkp.catalog.local-keycloak-enabled=true`. Las operaciones de campaña y contactos
requieren JWT válido. Para consultar un borrador, el usuario debe ser su creador
o un participante activo, además de tener `CAMPAIGN_READ` para la empresa y, si
existe, la filial de la campaña. Para modificarlo debe ser el creador y tener la
capacidad correspondiente en ese mismo alcance.

Antes de usar la API, un administrador debe crear un rol de la empresa,
asignarlo al usuario interno vinculado con el `sub` y conceder al rol las
capacidades necesarias, como se describe en `asignacion-roles-inicial.md`.
`CAMPAIGN_CREATE` permite crear; `CAMPAIGN_READ` consultar y listar;
`CAMPAIGN_UPDATE` editar campaña, contactos y participantes; y
`CAMPAIGN_DEACTIVATE` dar de baja el borrador. Las acciones sobre contactos y
participantes requieren que el solicitante sea el creador para modificarlos; su
lectura también está disponible para participantes activos autorizados.

Las rutas son `GET` y `POST /api/v1/campaigns`, `GET` y `PUT
/api/v1/campaigns/{id}`, y `DELETE /api/v1/campaigns/{id}?version=N`. El
contexto local habitual es `/bkpServices`. La lista es paginada, con máximo de
100 elementos y sin orden personalizado. La eliminación es lógica.
El listado acepta `search` (hasta 200 caracteres) para buscar por nombre, sin
distinguir mayúsculas. La búsqueda y el conteo se limitan a los borradores
activos visibles para el usuario autenticado antes de aplicar la paginación.

Los contactos personales del borrador se administran con `GET` y `POST` en
`/api/v1/campaigns/{campaignId}/contacts`, y `GET`, `PUT` y `DELETE` en
`/api/v1/campaigns/{campaignId}/contacts/{contactId}`. Para `DELETE` se envía
`?version=N`. Cada contacto tiene su propia revisión, independiente de la
revisión de campaña. La lista está paginada con las mismas restricciones.
Los cambios de contactos y la baja de campaña se coordinan mediante bloqueo de
la campaña: no se permite desactivarla mientras tenga contactos activos.

Ejemplo para crear un contacto: `{"name":"Contacto de prueba", "email":"contacto@example.com", "phone":"+59322223333", "quotationRecipient":true}`.
En `PUT` se incluyen los mismos datos y el campo `version` del contacto. Email
y teléfono son opcionales, salvo que un contacto marcado como
`quotationRecipient` debe tener correo. Si el indicador se omite o es nulo se
guarda como `false`, también en `PUT`; enviar el valor actual para conservarlo.
Los contactos anteriores con el indicador nulo se devuelven como `false`.
Pueden marcarse varios contactos; todavía no se ha definido la selección final ni
se ha implementado generación o envío de cotizaciones. Marcar un contacto no
envía correo ni reserva inventario.

Los participantes se administran con `GET` y `POST` en
`/api/v1/campaigns/{campaignId}/participants`, y `GET`, `PUT` y `DELETE` en
`/api/v1/campaigns/{campaignId}/participants/{id}`. Además de la capacidad y el
requisito de ser creador, solo se puede seleccionar a un usuario interno activo
con `CAMPAIGN_READ` para la empresa y la filial del borrador. La creación recibe por
ejemplo `{"userId":"00000000-0000-0000-0000-000000000001", "participantRole":"Ejecutivo"}`;
el UUID debe identificar un usuario activo existente. El rol es una descripción
opcional de la participación; no concede permisos de acceso ni es un rol interno
de seguridad. La actualización recibe `version` y `participantRole`; la baja
recibe `?version=N`. La revisión es independiente de la campaña. No se admite
duplicar el mismo usuario activo en una campaña. La campaña no se puede dar de
baja con participantes activos y un usuario no puede darse de baja mientras
tenga participaciones activas. La creación y las bajas se coordinan mediante
bloqueos de campaña y usuario. La lista es paginada como la de contactos.
Cada respuesta de participante incluye el UUID, `username` y `name` actuales del
usuario interno; no son una fotografía histórica del nombre.

Para el selector, `GET /api/v1/campaigns/{campaignId}/eligible-participants`
devuelve candidatos con `id`, `username` y `name` en una respuesta paginada
(hasta 100 por página, sin orden personalizado). La persona que consulta debe
ser creadora y tener `CAMPAIGN_UPDATE`; la consulta filtra usuarios activos con
identidad vinculada y `CAMPAIGN_READ` en el mismo alcance antes de paginar. Un
parámetro opcional `search` de hasta 100 caracteres busca por nombre o usuario,
sin distinguir mayúsculas; `%`, `_` y `!` se interpretan como texto literal.
Una búsqueda que exceda el límite se rechaza con HTTP 400.
La búsqueda y el conteo se aplican después del filtro de elegibilidad. Un
usuario ya asignado puede aparecer en la lista, pero no se puede volver a
asignar mientras su participación esté activa. Al guardar se vuelve a comprobar
el permiso del candidato. La relación de participante no otorga acceso por sí
misma; permite consultar la campaña solo junto con `CAMPAIGN_READ` en el alcance
correspondiente. Si se retira el permiso, se pierde el acceso aunque la
participación no se elimine automáticamente.

Ejemplo de creación:

```json
{
  "name": "Campaña de prueba",
  "objective": "Preparar un borrador",
  "periodStart": "2027-01-01",
  "periodEnd": "2027-01-31",
  "brand": "Marca de prueba",
  "product": "Producto de prueba",
  "enterpriseId": "00000000-0000-0000-0000-000000000001",
  "subsidiaryId": "00000000-0000-0000-0000-000000000002"
}
```

El nombre y el UUID de una empresa activa autorizada son obligatorios; los demás
campos son opcionales. La filial, si se indica, debe estar activa y pertenecer
a la empresa. Sin filial se exige concesión de empresa; con filial se acepta
concesión de empresa o de esa filial. Sustituir los UUID por registros reales.
Empresa y filial se establecen al crear y no se modifican con `PUT`. La respuesta
incluye `subsidiaryId`. La actualización
envía los mismos campos y `version` con el valor recibido. Una versión obsoleta
produce conflicto. Las fechas son referenciales y todavía no reservan capacidad.
`brand` y `product` permiten hasta 200 caracteres cada uno. `PUT` reemplaza todos
los datos editables: si se omite uno de estos campos opcionales se guarda como
nulo; el frontend debe reenviarlos cuando quiera conservarlos.

`commercialStatus` devuelve `DRAFT` porque este módulo solo admite borradores;
no hay aún transiciones comerciales. No se ha implementado conexión con clientes
CF, código comercial, ítems, inventario, tarifas, cotizaciones ni reservas.
Los borradores creados antes de asociar empresa quedan sin acceso por la nueva
política y requieren un procedimiento de regularización validado; no se les
asigna una empresa automáticamente. No utilizar para datos productivos ni como
aceptación del flujo comercial completo.

La filial del borrador es un ámbito provisional y único; no se modelan campañas
con activos en varias filiales ni su visibilidad parcial. Una filial con campañas
activas no se puede dar de baja. La semántica definitiva requiere validación de
negocio antes de atender escenarios con varias filiales.

En PostgreSQL local, Hibernate puede crear `ssbkptcampania` al iniciar según la
configuración `CONSOLA`. La base de datos debe existir previamente. Comprobar
la tabla y sus índices antes de usarla; `update` no garantiza todas las
transformaciones de esquemas existentes.
