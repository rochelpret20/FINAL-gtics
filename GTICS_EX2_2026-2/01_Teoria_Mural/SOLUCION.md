# Solución razonada · Mural de avisos

Empieza por [ENUNCIADO.md](ENUNCIADO.md). Para ejecutar, sigue el [README general](../README.md).

## Clave de teoría · 5 puntos

### 1. Contrato REST · 1 punto

```http
POST /api/posts HTTP/1.1
Content-Type: application/json
Accept: application/json
X-CSRF-TOKEN: <token de la sesión>

{"codigo":"AV17","titulo":"Reserva de equipos","mensaje":"Atención de 8 a 12","categoriaId":1}
```

El cliente incluye también la cookie de la sesión. El DTO de entrada contiene `categoriaId` para buscar la categoría; el DTO de salida contiene el nombre. El ID técnico de la publicación y la FK de categoría se quedan en la BD. Ejemplo de respuesta:

```http
HTTP/1.1 201 Created
Location: /api/posts/detalle?codigo=AV17
Content-Type: application/json

{"result":"success","data":{"codigo":"AV17","titulo":"Reserva de equipos","mensaje":"Atención de 8 a 12","autor":"moderador","categoria":"Laboratorios"}}
```

201 confirma creación. 400 indica que la petición no se pudo validar, como un PUT incompleto. 404 indica código bien formado pero ausente. 409 indica que el código ya está usado. `GET` obtiene el recurso. En el `PUT` de esta guía se reemplazan todos los campos editables, conservando código y autor. En el examen real sigue el contrato indicado, en especial el cuerpo y el estado exacto de los fallos.

### 2. Data binding · 1 punto

1. GET prepara `datos` y lista de categorías. La vista apunta al atributo con `th:object` y cada campo con `th:field`.
2. El navegador envía parámetros del formulario. `@ModelAttribute("datos")` enlaza los parámetros al DTO. `@Valid` aplica las restricciones. `BindingResult` va inmediatamente después del DTO y reúne errores de conversión y de validación.
3. Si hay errores, vuelve a la misma vista con el DTO y vuelve a cargar las opciones. `th:errors` pinta el mensaje del campo.
4. Si guarda correctamente, agrega mensaje flash y devuelve `redirect:/posts`. El GET siguiente vuelve a listar. Ese patrón evita reenviar el formulario al refrescar.

Para el cuerpo JSON de la API se usa `@RequestBody` con `@Valid`. El cliente envía JSON, en vez de la codificación de formulario HTML.

### 3. Sesión, permisos y CSRF · 1 punto

| Petición | Resultado |
|---|---|
| Anónimo GET /posts | 302 al login. |
| Anónimo GET /api/posts | 401 del punto de entrada de la API. |
| Lectora POST con sesión y CSRF válido | 403. La identidad está autenticada y el rol carece de permiso. |
| Editor POST API con sesión, CSRF y JSON válidos | 201. Si usa formulario en vez de la API, obtiene 302 al mural. |

La cookie identifica la sesión donde Spring guarda el contexto autenticado. El token CSRF verifica escrituras de la sesión. Omitirlo da 403 aunque el usuario tenga el rol. El orden de los matchers importa. Define primero las rutas de edición. Ocultar el botón en Thymeleaf mejora la vista; el filtro del servidor aplica la regla aunque alguien escriba la URL. El logout envía POST con CSRF e invalida la sesión.

**Variantes de teoría.** Con Basic la API verifica el encabezado Authorization en cada solicitud; con Bearer comprueba un token válido y luego las autoridades. En este mural se practica login con formulario y cookie, el patrón más cercano al Lab 8 que compartiste.

### 4. AJAX y consumo · 1 punto

`submit` → `preventDefault()` → `fetch(GET /api/posts?titulo=...)` → comprueba `response.ok` → `response.json()` → vuelve a construir los elementos de la lista con `textContent`. La URL se construye usando `URL.searchParams` para codificar caracteres como espacios o tildes.

Un cliente Java puede enviar la misma solicitud con `RestClient` o `RestTemplate` y mapear el envoltorio `result/data` a DTO. Para este contrato de sesión debe conservar la cookie y pedir el token CSRF si escribe. Si el proveedor exige Basic o Bearer, configura el encabezado del esquema que indica su documentación.

### 5. Arquitectura y costos · 1 punto

```text
Navegador -- HTTPS --> Proxy / VM -- HTTP interno --> Spring Boot
                                                       |
                                                       +--> MySQL (red privada)
                                                       +--> copias externas de MySQL
```

Los sueldos suman 2 × 350 + 180 = **USD 880**. El liderazgo cobra el 20%, **USD 176**. La nube durante 4 semanas cuesta USD 32. La base es **USD 1 088**. La reserva de 20% son USD 217,60 y el recargo de ganancia de 10% son USD 108,80. La inversión propuesta es **USD 1 414,40**. La operación cuesta 32 + (2 × 12) = **USD 56/mes**. El presupuesto de USD 50 deja un déficit de USD 6. Las tarifas son supuestos del ejercicio.

## Reconstruye el código en este orden

| Paso | Archivos | Qué entender primero |
|---|---|---|
| 1. Modelo | `schema.sql`, `Categoria.java`, `Publicacion.java`, `Publicaciones.java` | Una categoría puede tener muchos avisos. El POST guarda la relación y el código UNIQUE protege el dato incluso si llegan dos POST simultáneos. |
| 2. DTO y REST | `DatosPost.java`, `PostVista.java`, `ServicioPosts.java`, `PostsApi.java` | Prueba lista y detalle. Separa entrada y salida. El servicio usa transacciones y convierte a DTO antes de salir de ellas. |
| 3. Permisos | `Seguridad.java` | Ambos roles leen. Solo editor escribe. El punto de entrada redirige HTML y devuelve 401 en rutas API. |
| 4. MVC | `MuralWeb.java`, `templates/formulario.html` | Compara el POST inválido con la redirección de éxito. |
| 5. AJAX | `templates/mural.html`, `static/mural.js` | La página carga la lista inicial con Thymeleaf y hace las búsquedas con HTTP GET. |

Los archivos SQL y HTML están en `src/main/resources`; los Java en `src/main/java/pe/gtics/mural`.

## Prueba guiada en el navegador y Postman

1. Abre **http://localhost:8081/posts**. Inicia sesión como `lectora` / `lectora-local`. Busca «horario» y luego una palabra imposible. Abre manualmente `/posts/nuevo` y comprueba 403.
2. Cierra sesión. Ingresa como `moderador` / `moderador-local`. Publica `AV17` con categoría 1, o elige otro código si ya existe. Revisa mensaje flash y listado.
3. En Red (DevTools), activa la conservación del registro, filtra por `posts`, escribe otro título y pulsa Buscar. Verifica el GET y la respuesta JSON. La URL de la página permanece en `/posts`.
4. Para API en Postman usa **siempre el mismo host y puerto**. Haz GET a `/login`, toma el valor del input oculto `_csrf` y conserva la cookie. Haz POST a `/login` con Body → x-www-form-urlencoded y campos `username`, `password`, `_csrf`. Vuelve a cargar `GET /api/csrf` tras autenticarte. Copia su propiedad `header` y valor `token` en la escritura JSON.
5. Crea un aviso por API, repite el código para 409, haz PUT completo, repítelo con un campo omitido y vuelve a consultar para comprobar que se mantuvo la actualización válida. Prueba la lectura de detalle sin código y con un código inexistente.

## Lista de autocorrección

Suma 1 punto si existen las dos tablas y su relación, 1,5 si el contrato REST y los estados coinciden, 1 si los roles y el cierre de sesión funcionan, 1 si ambos flujos del formulario funcionan y 0,5 si el filtro AJAX actualiza el DOM y muestra el error. Evalúa los 5 puntos teóricos con la clave anterior. Para evidencias propias, captura la solicitud y su respuesta en Red o en Postman, usando datos ficticios.
