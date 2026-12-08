# Estado de implementación de campañas

## Alcance disponible

La API inicial está habilitada en el perfil `CONSOLA` cuando
`bkp.catalog.local-keycloak-enabled=true`. Gestiona borradores con empresa,
filial opcional, nombre, objetivo, periodo, marca y producto. También permite
administrar contactos y participantes. El borrado es lógico y utiliza la
versión del registro; una campaña con contactos o participantes activos no
puede darse de baja.

La lectura exige `CAMPAIGN_READ` en la empresa y filial correspondientes y que
el usuario sea el creador o un participante activo. Las escrituras y el selector
de participantes requieren al creador y la capacidad correspondiente. El
selector comprueba que cada candidato activo tenga `CAMPAIGN_READ` en el alcance
de la campaña. La selección no concede por sí sola una capacidad.

La descripción de rutas y contratos del borrador está en
`campanas-borrador-inicial.md`. Las capacidades y asignaciones están descritas
en `asignacion-roles-inicial.md`.

## Etapas pendientes y dependencias

| Etapa | Dependencia o definición necesaria | Estado |
|---|---|---|
| Selección de cliente CF | Contrato, autenticación y entorno del WS CF; forma de conservar su referencia | No implementada. No se debe crear un maestro editable alternativo. |
| Ítems, paquetes y periodos | Modelo y servicios aprobados de inventario y clasificación; relaciones y unidades | No implementada. La selección no debe reservar inventario. |
| Disponibilidad y tarifas | Reglas de capacidad, unidades y motor de precios; criterios de impuestos y redondeo | No implementadas. |
| Cotización y reserva | Versionado comercial, validación de disponibilidad, concurrencia e idempotencia | No implementadas. |
| Integración y seguridad | PostgreSQL, Keycloak y frontend con datos y permisos reales | Pendiente verificar consultas, paginación, ámbitos, revocaciones y concurrencia. |

`analisis-backend-campanas.md` contiene una propuesta previa; sus afirmaciones
de estado describen el momento de ese análisis y no sustituyen este inventario.
Los nombres y relaciones del ERD deben conciliarse con las decisiones aprobadas
antes de implementar cada etapa.
