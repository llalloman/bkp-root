# Campañas: análisis y propuesta de implementación para backend

**Estado:** propuesta para revisión funcional y técnica. Las rutas, tablas y ejemplos aquí presentados no constituyen un contrato aprobado ni describen funcionalidades ya implementadas.  
**Fecha:** 4 de diciembre de 2026.  
**Alcance:** conectar progresivamente la pantalla Angular `/campanas` con el backend Java y PostgreSQL.

## 1. Fuentes y alcance del análisis

- Especificaciones: `D:/Mbrion/1/Recursos/CF_MEDIA_ESPECIFICACIONES_INICIO_DESARROLLO_2026-11-05.md`.
- Modelo de revisión: `D:/Mbrion/1/Recursos/Análisis WM/04_erd_tablas_atributos.md`.
- Frontend: `src/app/pages/campanas/campanas.component.ts` y `campanas.component.html`.
- Backend revisado: `D:/Mbrion/1/bkp-root`.

Las especificaciones distinguen requisitos definidos, propuestas y decisiones pendientes. El ERD es un modelo de revisión, no un esquema aprobado: sus nombres físicos, tipos, PK, FK y cardinalidades deben validarse con CF y conciliarse con la base existente. Este documento deriva una propuesta de implementación y no modifica esa jerarquía.

## 2. Objetivo y estado actual

Permitir que un usuario autenticado y autorizado cree y gestione una campaña de un único cliente CF, prepare sus líneas y condiciones, genere una versión comercial y confirme una reserva con las validaciones correspondientes.

La pantalla actual presenta seis pasos: datos generales, activos y paquetes, fechas y capacidad, precios, cotización y reserva. El listado, los clientes, responsables y activos usan datos de ejemplo. El estado del asistente es temporal; la cotización y la reserva reales están deshabilitadas. No se encontró implementación de campañas en el código Java revisado.

**Brechas de la interfaz que afectan el contrato:**

- Incluir Borrador en los filtros e indicadores de estado comercial.
- Sustituir la facturación booleana por condiciones que contemplen No facturada, Parcialmente facturada y Facturada.
- Seleccionar cliente desde el WS CF con nombre y código CF; seleccionar responsables por identidad y alcance, no por texto libre.
- Incorporar clasificación por línea y componente de paquete.
- Reemplazar tarifas, porcentajes y cálculos ilustrativos por resultados del backend.
- Permitir guardar, salir y recuperar un borrador, con control de revisión y mensajes de error.

## 3. Principios de negocio y límites

1. Una campaña pertenece a un solo cliente CF. El WS CF es la fuente del maestro de clientes y proveedores; no se crea un CRUD local alternativo. Una referencia técnica o fotografía contractual debe acordarse sin convertirla en maestro editable.
2. El cliente anunciante, intermediario y entidad facturada representan funciones distintas. Sus relaciones se definen por campaña.
3. Buscar, preseleccionar, editar o cotizar no reserva inventario. La confirmación revalida disponibilidad.
4. La clasificación es por ítem y por cada componente de paquete: endémico requiere Departamento y Clasificación auxiliar; no endémico requiere Sector. La rama inactiva no queda vigente.
5. Las versiones económicas conservan una fotografía inmutable. Una reserva directa también requiere fotografía auditable.
6. Estados comercial, operativo y condición financiera son ejes separados. Un adjunto o cambio de estado comercial no demuestra pago.
7. Backend valida identidad, permisos y alcance en cada operación y filtra resultados, conteos y exportaciones. No confía en permisos ni alcance enviados por Angular.
8. Importes con moneda explícita y aritmética decimal exacta. Cada cantidad conserva unidad y precisión. Las reglas de redondeo e impuestos requieren decisión.
9. Las acciones externas se procesan después del commit cuando corresponda; un fallo de notificación no revierte silenciosamente una reserva confirmada.

## 4. Escenario de usuario y flujo

```mermaid
flowchart LR
    A[Cliente y datos generales] --> B[Borrador persistido]
    B --> C[Ítems, componentes y rangos]
    C --> D[Consultar disponibilidad y tarifas]
    D --> E[Fotografía comercial inmutable]
    E --> F[Cotización opcional]
    E --> G[Confirmación explícita]
    G --> H[Reserva, asignaciones y plan operativo]
```

### 4.1 Datos generales

El usuario selecciona el cliente CF, registra nombre, objetivo y contacto, selecciona responsable e ingresa planificación referencial. El backend guarda un borrador y devuelve ID, código, estado y revisión. El usuario puede volver posteriormente.

Campos a definir por etapa: `nombre`, `objetivo`, referencia cliente CF, contacto/correo, ejecutivo, fechas generales, referencia interna, presupuesto, marca y producto. La pantalla actual exige algunos campos para avanzar; esa validación no establece por sí misma la regla definitiva para guardar borradores, cotizar o confirmar.

### 4.2 Ítems, componentes y rangos

El usuario selecciona activos o paquetes desde el servicio compartido de inventario. Cada línea tiene identidad propia, recurso o paquete, cantidad, unidad, clasificación, contexto aplicable y uno o más rangos. Para paquetes, conservar la relación padre y componentes, la clasificación y el consumo real de cada componente. La selección no retiene capacidad.

### 4.3 Disponibilidad y condiciones

Consultar disponibilidad por línea y componente, especificando el corte y detalles suficientes para explicar conflictos o alternativas. Es una fotografía, no una garantía. Para capacidad se consideran publicada, asignaciones confirmadas y bloqueos aplicables en periodos y unidades compatibles; activos exclusivos y modelos híbridos requieren sus propias validaciones.

El motor de tarifas devuelve referencia, reglas aplicadas, sugerida, final, unidad, cantidad, moneda y explicación. Para Normal, la justificación se exige cuando el descuento respecto de sugerida supera estrictamente el máximo configurado; el 10 % del prototipo es ilustrativo. Corporativo y Bonificación tienen valor contractual cero. Un paquete se cobra una vez; la suma distribuida de sus componentes coincide con su total. La precedencia, impuestos, sugerida cero y redondeo siguen pendientes.

### 4.4 Cotización y confirmación

Cotizar genera una versión inmutable con datos contractuales, rangos, clasificación, cantidades, precios, vigencia y condiciones. El envío requiere confirmación de versión y destinatario, conserva actor y resultado y admite reintentos sin duplicar envíos. Cotizar y enviar no confirman la reserva.

Confirmar debe validar identidad, permiso, alcance, revisión, idempotencia, versión y vigencia; agregar demanda compartida entre líneas y paquetes; revalidar inventario bajo un mecanismo de concurrencia acordado; y persistir reserva, asignaciones, estado Confirmado, condición inicial No facturada, plan operativo y evento en una transacción. Los efectos externos se realizan después del commit. No confirmar parcialmente de forma silenciosa. Un subconjunto requiere una decisión humana y versión coherente.

Un cambio de reserva confirmada crea una nueva versión y aplica el delta solo si la nueva disponibilidad lo permite. Una cancelación registra solicitante, motivo, fecha efectiva, alcance e impacto; libera solo capacidad aplicable y conserva el histórico. No implica automáticamente anular facturas, deuda o pagos.

## 5. Tablas y relaciones propuestas

Los nombres son los del ERD para facilitar la revisión; no se proponen como nombres físicos definitivos.

| Grupo | Tablas candidatas | Propósito |
|---|---|---|
| Cabecera | `SSBKPTCAMPANIA`, referencia `SSBKPTCLIENTECF`, `SSBKPTUSUARIO` | Campaña, cliente CF y ejecutivo. |
| Personas | `SSBKPTCONTACTOCAMPANIA`, `SSBKPTPARTICIPANTECAMPANIA`, `SSBKPTTERCEROCAMPANIA` | Contactos, participantes internos y terceros. |
| Borrador | `SSBKPTITEMCAMPANIA`, `SSBKPTRANGOITEM`, `SSBKPTHISTORIALCLASIFICACION` | Líneas editables, rangos e historial de clasificación. |
| Clasificación | `SSBKPTDEPARTAMENTO`, `SSBKPTCLASIFICACIONAUX`, `SSBKPTSECTOR` | Catálogos por validar con CF. |
| Fotografía | `SSBKPTVERSIONCAMPANIA`, `SSBKPTLINEAVERSION` | Versión económica y líneas inmutables. |
| Cotización | `SSBKPTCOTIZACION`, `SSBKPTENVIOCOTIZACION` | Cotización asociada a una versión e historial de envío. |
| Reserva | `SSBKPTRESERVA`, `SSBKPTASIGNACION`, `SSBKPTOCUPACIONACTIVO` | Reserva confirmada, consumo y ocupación cuando corresponda. |
| Cambios | `SSBKPTCAMBIORESERVA`, `SSBKPTANULACION`, `SSBKPTLINEAANULACION` | Versiones de cambio y liberaciones trazables. |
| Transversal | Auditoría, idempotencia, outbox, documentos, referencias financieras y plan operativo | Evidencia, integración y continuidad del expediente. |

```mermaid
erDiagram
    SSBKPTCAMPANIA ||--o{ SSBKPTITEMCAMPANIA : contiene
    SSBKPTITEMCAMPANIA ||--o{ SSBKPTRANGOITEM : programa
    SSBKPTCAMPANIA ||--o{ SSBKPTVERSIONCAMPANIA : versiona
    SSBKPTVERSIONCAMPANIA ||--|{ SSBKPTLINEAVERSION : conserva
    SSBKPTVERSIONCAMPANIA ||--o| SSBKPTCOTIZACION : respalda
    SSBKPTVERSIONCAMPANIA ||--o{ SSBKPTRESERVA : acepta
    SSBKPTRESERVA ||--o{ SSBKPTASIGNACION : consume
    SSBKPTCAMPANIA ||--o{ SSBKPTCONTACTOCAMPANIA : incluye
    SSBKPTCAMPANIA ||--o{ SSBKPTPARTICIPANTECAMPANIA : incluye
```

El backend ya dispone de entidades de usuario, empresa, establecimiento y formato; evaluar su reutilización. No asumir que formato cubre todo el modelo de inventario. Confirmar claves y relaciones reales antes de crear FK.

### 5.1 Ajustes previos a migraciones

- **Nombre de campaña:** necesario para formulario y listado, ausente del bloque de `SSBKPTCAMPANIA` del ERD. Acordar también referencia interna, presupuesto, marca y producto.
- **Varios rangos por versión:** `SSBKPTRANGOITEM` admite varios, pero el bloque de `SSBKPTLINEAVERSION` muestra un solo par de fechas. Elegir cómo fotografiarlos sin duplicar cantidad o importe.
- **Cantidad y unidad reservadas:** `SSBKPTASIGNACION` no las muestra. Definir dónde se conservan inequívocamente, incluyendo capacidad y situaciones híbridas.
- **Clasificación auxiliar:** el ERD la presenta como JSON y FK. Determinar si es única o múltiple y modelar una FK o relación consistente.
- **Paquetes:** definir correspondencia de línea padre y componentes, reparto del precio y consumo, evitando doble cobro o consumo.
- **Condición de facturación:** aclarar fuente de verdad frente a referencias financieras y si la columna de campaña es una proyección.
- **Versión actual:** definir su significado, actualización e integridad de pertenencia a la campaña.
- **Tipos, PK, auditoría y revisión:** conciliar el ERD con el esquema existente, incluido `ssbkptusuario`; no dar por aprobada la convención ilustrativa.
- **Cliente CF:** acordar referencia/caché técnica, actualización y fotografía contractual sin CRUD local del maestro.
- **Restricciones:** revisar claves, unicidad, valores no negativos y concurrencia. No utilizar un `CHECK` ordinario para sumas entre filas. Rangos y exclusión requieren decisión y validación específica.

## 6. API propuesta para revisión

Todas las rutas son orientativas bajo `/api/v1`. Publicar OpenAPI con permisos, campos obligatorios, nulos, paginación, ejemplos, errores, efectos, revisión y reintentos. El frontend envía el access token; el backend valida permisos y alcance.

| Operación | Ruta propuesta | Resultado / regla |
|---|---|---|
| Buscar clientes | `GET /cf-clients` | Adaptador WS CF; nombre y código. |
| Responsables elegibles | Por definir | Usuarios autorizados dentro del alcance. |
| Listar campañas | `GET /campaigns` | Paginación, filtros, orden estable y campos de tabla. |
| Indicadores | Por definir | Conteos autorizados y semántica de filtros documentada. |
| Crear borrador | `POST /campaigns` | Devuelve ID, código, estado, revisión y datos. |
| Consultar | `GET /campaigns/{id}` | Expediente autorizado y revisión. |
| Editar borrador | `PUT /campaigns/{id}` | Comprueba revisión y devuelve datos actualizados. |
| Administrar líneas | `/campaigns/{id}/items` | Altas, cambios y retiro permitidos del borrador. |
| Disponibilidad | `POST /inventory/availability` | Resultado por línea, sin retención. |
| Tarifas | `POST /pricing/evaluate` | Referencia, reglas, sugerida, final, moneda y unidad. |
| Cotizar | `POST /campaigns/{id}/quotations` | Crea fotografía inmutable y cotización. |
| Enviar | `POST /quotations/{id}/send` | Registra destinatario y estado del envío; idempotencia. |
| Confirmar | `POST /campaigns/{id}/confirm` | Reserva completa o conflicto por línea; idempotencia. |
| Cambiar/cancelar | `/reservations/{id}/changes`, `/reservations/{id}/cancellations` | Versiones, motivo, impacto y control de concurrencia. |
| Expediente | `/campaigns/{id}/documents`, `/campaigns/{id}/financial-references` | Acceso y mutaciones autorizadas por operación. |

Ejemplo **ilustrativo y no definitivo** de confirmación:

```json
{
  "economicVersionId": "version-ejemplo",
  "expectedCampaignRevision": 7,
  "confirmationMode": "ALL_REQUESTED_LINES"
}
```

La clave de idempotencia se propone como cabecera. Misma clave y mismo contenido devuelven el resultado original; misma clave y contenido diferente producen conflicto. El backend no acepta precios o permisos del navegador como verdad contractual.

Los errores deben diferenciar, con códigos estables, validación, autenticación, autorización, revisión desactualizada, capacidad, dependencia externa y fallo temporal. Estructura propuesta: `code`, `message`, `fieldErrors`, `conflicts` y `correlationId`, sin revelar recursos fuera del alcance.

## 7. Listado y ficha

El listado necesita código y nombre de campaña, nombre y código CF, estado comercial, periodo, importe con moneda, responsable e información de facturación cuando aplique. Los estados comerciales documentados son Borrador, Cotización, Confirmado, En ejecución, Finalizado y Cancelado; sus transiciones deben formalizarse. Facturación y operación permanecen separadas.

La paginación, filtros, indicadores y orden se calculan sobre el conjunto autorizado. Definir si los indicadores aplican los filtros activos. Para filtros por activos, los criterios deben coincidir en el mismo ítem o componente: OR dentro de un selector y AND entre selectores. La campaña aparece una vez y el total corresponde al expediente completo. Exportar todo el conjunto filtrado autorizado; formato y consistencia de corte requieren acuerdo.

La ficha debe mostrar datos reales, documentos y su historial, referencias financieras, composición comercial y actividad según disponibilidad y permisos. No inferir pago por una factura adjunta.

## 8. Trabajo de frontend después de acordar contratos

- Reemplazar constantes ilustrativas por servicios y modelos tipados.
- Cargar y persistir el borrador por ID y revisión; conservar cambios ante conflicto y ofrecer recarga controlada.
- Conectar clientes CF, usuarios elegibles y búsqueda compartida de inventario.
- Incorporar clasificación y cantidades por línea/componente; reflejar unidades y rangos reales.
- Presentar resultados de disponibilidad y tarifa calculados por backend.
- Deshabilitar acciones aún no disponibles y mostrar carga, vacío, error, conflicto, permiso y éxito.
- Solicitar confirmación del destinatario al enviar y del conjunto de líneas al reservar.
- Mantener separados los estados comercial, operativo y financiero.

## 9. Secuencia de implementación recomendada

| Fase | Entrega | Dependencias |
|---|---|---|
| 0. Diseño | Diccionario, campos por etapa, estados, permisos, revisión y OpenAPI inicial. | Conciliación con CF y esquema actual. |
| 1. Borrador | Crear, listar, recuperar y editar datos generales reales. | Usuario/alcance y contrato de cliente CF. |
| 2. Líneas | Ítems, componentes, clasificación, unidades y rangos persistentes. | Inventario y catálogos. |
| 3. Disponibilidad y tarifa | Consulta sin retención y cálculo explicado. | Reglas de capacidad y tarifas acordadas. |
| 4. Cotización | Fotografía inmutable, documento y envío controlado. | Modelo de versión, condiciones y canal de envío. |
| 5. Reserva | Confirmación transaccional, idempotencia y plan operativo. | Decisión sobre rangos, concurrencia e inventario real. |
| 6. Expediente | Documentos, referencias financieras, cambios y cancelaciones. | Políticas, almacenamiento y permisos correspondientes. |

Primer recorrido verificable: crear un borrador, salir, recuperarlo por ID, editarlo usando su revisión y verlo en el listado autorizado. El avance puede entregarse sin activar cotización ni reserva hasta disponer de sus dependencias.

## 10. Criterios de aceptación propuestos

1. Un borrador guardado se recupera tras recarga o nueva sesión; otra persona sin alcance no puede consultarlo ni modificarlo.
2. Dos ediciones con la misma revisión no sobrescriben silenciosamente los cambios: la posterior recibe conflicto.
3. El cliente se consulta en WS CF; ante indisponibilidad no se crea un sustituto local.
4. Ítems y componentes conservan clasificación, unidades y rangos; las combinaciones incompatibles se rechazan.
5. Crear borrador, buscar, consultar disponibilidad y cotizar no alteran la capacidad comprometida.
6. La versión conserva sus datos históricos aunque se edite el borrador o cambien catálogos.
7. Dos confirmaciones concurrentes para la última capacidad no pueden consumirla dos veces; probar con PostgreSQL real.
8. Un conflicto de confirmación identifica las líneas afectadas y no produce reserva parcial silenciosa.
9. Repetir una confirmación con la misma clave y contenido no duplica la reserva; con otro contenido produce conflicto.
10. El total de un paquete se cobra una vez y la suma distribuida coincide exactamente con él.
11. La ausencia de permiso o alcance afecta también a indicadores, filtros y exportaciones.
12. Adjuntar factura o finalizar una campaña no registra pago ni cambia automáticamente la condición financiera.
13. La solicitud previa CORS y las llamadas autenticadas funcionan desde el origen de Angular configurado.

## 11. Decisiones pendientes para CF y el equipo técnico

- Campos obligatorios al guardar, cotizar y confirmar; generación de códigos y asignación del ejecutivo.
- Contrato, disponibilidad y datos del WS CF, contactos e intermediarios.
- Catálogos y relación Departamento/Clasificación auxiliar; sectores válidos.
- Inclusión de extremos de fecha, zona de negocio y política de solapamientos.
- Precisión, tarifas, precedencia, impuestos, redondeo y tratamiento de precio sugerido cero.
- Cantidades y unidades por medio; modelo híbrido y componentes de paquete.
- Permisos efectivos y combinación con alcance por operación.
- Estrategia de concurrencia PostgreSQL y tratamiento de solicitudes parciales.
- Políticas económicas y autorizaciones de cancelación y cambio.
- Almacenamiento de documentos, formatos, tamaños, antivirus y retención.
- Semántica de indicadores y formato/corte de exportación.
- Convención física definitiva, migraciones y conciliación del inventario de tablas del ERD.

## 12. Solicitud concreta al equipo backend

1. Revisar esta propuesta junto con las fuentes y registrar discrepancias y decisiones pendientes.
2. Entregar el diseño de tablas y OpenAPI de la **fase 1** con ejemplos de creación, consulta, edición y errores de revisión.
3. Identificar el contrato y entorno de prueba del WS CF y el mecanismo de usuarios autorizados por alcance.
4. Proponer el diseño de ítems, rangos y versiones resolviendo los vacíos de la sección 5.1 antes de comprometer las migraciones posteriores.
5. Acordar con frontend la semántica de estados, filtros, indicadores y errores antes de sustituir los datos de demostración.
