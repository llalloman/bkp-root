# Catálogo inicial de filiales

El catálogo representa la relación propuesta Empresa → Filial. Está disponible
solo en `CONSOLA` con Keycloak habilitado y exige el rol administrador para cada
operación, incluidas las consultas. No implementa todavía concesiones de alcance
ni autoriza acceso a recursos por filial.

Rutas bajo `/bkpServices/api/v1`:

- `GET /subsidiaries?enterpriseId={uuid}&page=0&size=25` lista filiales activas
  de la empresa indicada, con hasta 100 resultados por página.
- `GET /subsidiaries/{id}` consulta una filial activa.
- `POST /subsidiaries` crea una filial de una empresa activa.
- `PUT /subsidiaries/{id}` modifica código y nombre, comprobando `version`.
- `DELETE /subsidiaries/{id}?version=N` realiza la baja lógica.

Ejemplo de creación, sustituyendo el identificador por una empresa existente:

```json
{"enterpriseId":"00000000-0000-0000-0000-000000000001", "code":"FIL-01", "name":"Filial de prueba"}
```

La empresa queda fija al crear la filial. La baja de una empresa se bloquea
cuando tiene filiales activas. La creación bloquea la empresa durante la
comprobación y escritura. Los códigos no tienen aún una regla de unicidad
aprobada. Las concesiones y los borradores de campaña pueden referenciar una
filial; estos últimos aún no modelan campañas en varias filiales.

## Relación con Formato

Al crear un formato, `POST /api/v1/formats` requiere ahora `subsidiaryId` además
de `enterpriseId`. Ambas referencias deben estar activas y la filial debe
pertenecer a la empresa indicada. La respuesta del formato incorpora
`subsidiaryId`. La filial queda fija después de crear el formato; su `PUT` no
la modifica y no permite cambiar la empresa a una distinta de la filial.

Los formatos anteriores a este cambio pueden tener filial nula; el código no
asigna una filial automáticamente. Antes de exigir la relación a nivel de base
de datos, se necesita regularizar esos registros y decidir cómo afectará a sus
establecimientos. La baja de una filial con formatos activos se rechaza. El
alta de formato bloquea empresa y filial antes de comprobar su estado y
relación. Esta asociación no implementa permisos por filial.

Hibernate local incluye `ssbkptsucursal` en el filtro de esquema. Su creación,
FK, índice y comportamiento de concurrencia todavía deben verificarse en
PostgreSQL. No se ha implementado aún el modelo de alcance por filial.
