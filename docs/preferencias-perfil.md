# Preferencias propias

GET y PUT /api/v1/me/preferences requieren una sesión validada por el backend y
los claims de usuario y compañía disponibles mediante SecurityKeycloakUtil.
No utilizan el modo local de bypass del catálogo. El usuario y la compañía se
obtienen exclusivamente del contexto de seguridad del servidor.

GET devuelve tres booleanos y version null cuando no existe configuración.
PUT recibe los tres booleanos y la version leída. La primera creación usa null,
las actualizaciones requieren la versión actual; las colisiones devuelven 409.
La persistencia registra preferencias: no envía notificaciones ni resúmenes.

Revisar y desplegar docs/bkp-user-preferences.sql mediante el procedimiento
aprobado de cada ambiente. No se ejecuta automáticamente. Confirmar que el realm
y la biblioteca corporativa validan y proporcionan los claims requeridos antes
de habilitar la función; si faltan, el servidor responde 403.
