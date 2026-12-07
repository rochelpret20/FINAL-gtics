# Solución explicada · Mesa de ayuda

## Clave de teoría

**1. Dos saltos.** Navegador → portal por HTTP con cookie local y token CSRF para las escrituras. Portal → API por HTTP Basic mediante RestClient. API → MySQL por JDBC. El portal consume JSON, conserva los 400/404/409 del dominio y convierte en 502 un fallo de conexión o de autenticación de la cuenta técnica. La falta de sesión en el portal da 401 en la API del navegador; un solicitante que intenta cambiar el estado recibe 403.

**2. Máquina de estados.** PATCH afecta solo el estado. La versión del cliente sirve para decidir si el dato en pantalla sigue vigente. En la transacción, `SELECT ... FOR UPDATE` serializa cambios sobre una misma incidencia. Se compara la versión observada, se valida la transición, se incrementa la versión y se inserta el evento. Si falla, todo se revierte. Dos cambios que parten de versión 0 dejan un solo evento si una petición ya pasó a versión 1.

**3. AJAX.** `contentType: "application/json"` describe el cuerpo que envías; `dataType: "json"` indica cómo interpretar la respuesta. `JSON.stringify` produce el cuerpo. `.done()` actualiza el listado y el historial; `.fail()` muestra el mensaje. Se adjunta el encabezado CSRF de la vista. La delegación `$('#lista').on('click', '.avanzar', ...)` se aplica también a los botones añadidos tras un GET.

**4. Capas de seguridad.** La sesión identifica a la persona y su rol determina si puede usar PATCH. El nombre del solicitante se agrega desde `Authentication` del portal, en vez de aceptar un autor que escriba el navegador. Basic verifica credenciales de la cuenta técnica en la API. Bearer envía un token; si se implementa con JWT se valida firma, expiración y autoridades. En esta solución se implementa Basic y el JWT se compara conceptualmente. Usa HTTPS fuera del entorno de práctica. Para un formulario MVC usarías `th:object`, `th:field`, `@ModelAttribute`, `BindingResult` y redirección de éxito en lugar de un alta AJAX.

**5. Verificación y despliegue.** Demo corta: registra con solicitante, muestra el 403 si intenta editar, cambia de estado con técnico y enseña las dos filas de historial. La API conecta con MySQL. Las credenciales técnicas van como variables de entorno del servidor y del portal, y las copias se ubican fuera de la máquina de la BD. Prueba positiva: ABIERTA → EN_ATENCION en versión 0. Negativas: saltar a RESUELTA y reutilizar la versión 0 después de un cambio. Si Copilot propone el cambio de estado, verifica esos negativos y que el historial siga coincidiendo con los cambios aceptados antes de incorporarlo.

## Entiende la solución por capas

| Archivo | Qué demuestra |
|---|---|
| `api/.../schema.sql` y `Servicio.java` | Persistencia de incidencias y eventos. UPDATE e INSERT en una transacción MySQL. |
| `api/.../IncidenciasApi.java` y `SeguridadApi.java` | POST 201, lecturas, PATCH y roles Basic, con sesión deshabilitada en la API interna. |
| `portal/.../SeguridadPortal.java` y `Panel.java` | Sesión con credenciales distintas a las cuentas de la API y autorización por rol. |
| `portal/.../PuenteApi.java` y `ClienteApi.java` | El cliente Java construye Authorization Basic y consume el servidor. El navegador habla con su propio origen. |
| `portal/.../panel.html` y `mesa.js` | DOM, eventos delegados, AJAX, filtro, registro e historial. |

“...” corresponde a `src/main/java/pe/gtics/incidencias` o `src/main/java/pe/gtics/portal` en Java, y `src/main/resources` en SQL, HTML y JS. El servicio interno local exige Basic y declara STATELESS; el portal conserva CSRF. La API de demostración está pensada para el cliente Java, sin publicar una interfaz de navegador ni habilitar CORS.

## Prueba guiada

1. Arranca API y portal como indica el [README](../README.md). Entra como `solicitante` / `solicitante-local` en **http://localhost:8084/panel**. Registra `RED1` o un código libre, abre el historial y verifica el autor del reporte.
2. Cierra sesión e ingresa como `tecnico` / `tecnico-local`. Avanza dos veces, comprueba los estados y filtra por Resuelta. Haz la misma prueba en dos pestañas para observar el 409 si una intenta operar sobre una versión antigua.
3. Usa Postman Basic o cURL para comprobar la API directamente. Cambia el código si ya existe.

```bash
curl -i -u operador-api:operador-api-local -H 'Content-Type: application/json' \
  -d '{"codigo":"RED2","titulo":"Falla Wi-Fi","descripcion":"No conecta en aula","reportadoPor":"demo"}' \
  http://localhost:8085/api/incidencias

curl -i -u tecnico-api:tecnico-api-local -X PATCH -H 'Content-Type: application/json' \
  -d '{"estado":"EN_ATENCION","version":0}' \
  http://localhost:8085/api/incidencias/RED2/estado

curl -i -u tecnico-api:tecnico-api-local http://localhost:8085/api/incidencias/RED2/historial
```

La creación devuelve 201 y `Location: /api/incidencias/RED2`. Repetir el mismo PATCH, enviando de nuevo versión 0, devuelve **409** con `{"result":"error","msg":"La incidencia cambió. Actualiza la lista."}`. Conserva la evidencia de una ejecución propia. Cada fila extra de historial debe corresponder a un cambio confirmado.
