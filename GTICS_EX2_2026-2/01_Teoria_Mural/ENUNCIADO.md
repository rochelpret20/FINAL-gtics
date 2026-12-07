# Simulacro 1 · Mural de avisos del campus

**10 puntos · Teoría 5 · Práctica 5 · 180 min.** Una facultad necesita un mural de anuncios. Las personas con rol LECTOR consultan y filtran. Las de rol EDITOR también publican y corrigen avisos. Un aviso pertenece a una categoría.

## Teoría · 5 puntos · 45 min

1. **Contrato REST, 1 punto.** Dibuja una petición para crear un aviso y su respuesta. Indica método, ruta, Content-Type y cuerpo. Explica qué DTO usarías para mostrar el nombre de la categoría sin exponer identificadores técnicos. Distingue 201, 400, 404 y 409.
2. **Data binding con Thymeleaf, 1 punto.** Explica qué sucede al abrir y enviar el formulario. Nombra `th:object`, `th:field`, `@ModelAttribute`, `@Valid` y `BindingResult`. Diferencia el flujo inválido del flujo de éxito.
3. **Spring Security, 1 punto.** Predice qué sucede cuando (a) un anónimo abre `/posts`, (b) un anónimo consulta `GET /api/posts`, (c) una lectora intenta publicar con sesión y token CSRF válido, (d) el editor publica con un token válido. Explica el rol de la cookie y del token.
4. **AJAX y clientes, 1 punto.** Explica cómo filtrar por título sin recargar. Identifica el evento, la petición, la respuesta y el cambio en el DOM. Indica qué cambiaría si el cliente fuese una aplicación Spring en vez del navegador.
5. **Arquitectura y costos, 1 punto.** Dibuja un MVP con Spring Boot, MySQL y copias fuera de la VM. Para 4 semanas usa dos desarrolladores a USD 350 cada uno, QA a USD 180 y nube a USD 32. El líder cobra 20% de los sueldos. Aplica 20% de reserva y 10% de ganancia, ambas sobre la base. Calcula la inversión y si USD 50/mes cubren la nube y 2 h de soporte a USD 12/h.

## Práctica · 5 puntos · 120 min

| Tiempo | Puntos | Trabajo |
|---|---:|---|
| 20 min | 1 | Modelo JPA/MySQL con `publicacion` y `categoria`. Código único, título obligatorio de hasta 100 caracteres, mensaje de hasta 500 y clave foránea. Código público de 4 a 12 letras mayúsculas o dígitos. |
| 40 min | 1,5 | REST de lista, detalle, POST y PUT completo. Usa DTO, estados HTTP y respuestas indicadas abajo. Toma el autor de la sesión. |
| 20 min | 1 | Autenticación y autorización con Spring Security. Ambos roles leen. El editor abre el formulario, crea y actualiza. Configura salida de sesión con POST y protege escrituras con CSRF. |
| 25 min | 1 | Pantalla de listado y formulario Thymeleaf. En error, conserva el estado y repuebla el combo. En éxito, redirige con un mensaje flash. |
| 15 min | 0,5 | Filtro AJAX que presenta los datos o el error y actualiza solo la lista. |

### Contrato evaluado

Los éxitos devuelven `{"result":"success","data":...}`. El objeto leído incluye `codigo` (público), `titulo`, `mensaje`, `autor` y `categoria` (nombre).

| Operación | Entrada | Estado esperado |
|---|---|---|
| `GET /api/posts?titulo=lab` | Filtro opcional | 200 y un arreglo, incluso si está vacío. |
| `GET /api/posts/detalle?codigo=AV01` | Código obligatorio | 200, 400 si falta o tiene formato inválido, 404 si no existe. |
| `POST /api/posts` | JSON con codigo, titulo, mensaje y categoriaId | 201 y Location. 400 si faltan datos. 409 si el código está repetido. |
| `PUT /api/posts/AV01` | JSON completo con el mismo código que la ruta | 200. 400 si falta un campo, la categoría no existe o el código difiere. 404 si no existe el aviso. |

Los errores de validación del DTO devuelven 400 y `{"result":"error","msg":"parámetros incorrectos"}`. Los errores del dominio pueden incluir un mensaje más específico. La API usa la sesión del mural. Para una llamada manual con sesión, toma el encabezado y el token de `GET /api/csrf` al iniciar sesión.

**15 min de revisión.** Confirma 401 sin sesión por GET, 403 con lectora por POST y con editor sin CSRF, 201 con editor, persistencia al recargar, lectura sin IDs y búsqueda sin recarga.
