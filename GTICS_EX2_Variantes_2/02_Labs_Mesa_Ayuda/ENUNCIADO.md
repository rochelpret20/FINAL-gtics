# Simulacro 2 · Mesa de ayuda del campus

**10 puntos · 3 horas.** Una sede registra fallas de red. El solicitante puede crear y consultar incidencias. El técnico puede, además, pasar una incidencia de **ABIERTA → EN_ATENCION → RESUELTA**. El sistema conserva cada evento y se divide en API y aplicación cliente.

## Teoría · 5 puntos · 45 min

1. **Contratos en dos saltos (1).** Dibuja navegador → portal → API → MySQL. Identifica qué saltos usan sesión y Basic, qué cabeceras viajan y cómo interpreta el portal los 401, 403 y 409.
2. **Estado y concurrencia (1).** Explica por qué el cambio usa PATCH, qué representa `version` y por qué dos técnicos que leen la misma versión no deben sobrescribirse. Dibuja la transacción de estado e historial.
3. **AJAX (1).** Esboza el alta JSON y el click sobre un botón de estado generado dinámicamente. Explica `contentType`, `dataType`, `.done()`, `.fail()` y el encabezado CSRF.
4. **Autenticación y capas (1).** Separa autenticación, roles y autor del reporte. Compara Basic con Bearer/JWT. Explica qué cambiaría si el portal usara un formulario MVC con `@ModelAttribute` para registrar.
5. **Verificación y despliegue (1).** Indica qué mostrar en una demo de 2 minutos, qué servicio necesita MySQL y dónde van secretos y copias. Escribe un caso positivo y dos negativos. Explica cómo revisarías código sugerido por Copilot con una prueba.

## Práctica · 5 puntos · 120 min

| Min | Puntos | Tarea |
|---:|---:|---|
| 25 | 1 | MySQL con incidencia y evento relacionados. Estado inicial ABIERTA y versión 0. |
| 40 | 1,5 | API Basic con GET de lista/detalle/historial, POST y PATCH. Rechaza saltos de estado y versiones antiguas. Guarda cambio y evento juntos. |
| 25 | 1 | Portal con sesión y roles. Su cliente RestClient consume la API con la cuenta técnica adecuada. |
| 25 | 1,25 | jQuery AJAX para registro, filtro, cambio de estado e historial, sin recarga. |
| 5 | 0,25 | Documenta ejemplo 201 y una respuesta 409 con método, ruta y cuerpo. |

| API en 8085 | Resultado |
|---|---|
| GET /api/incidencias?estado=ABIERTA | 200 con lista. El filtro es opcional. |
| GET /api/incidencias/RED1 | 200 con incidencia o 404. |
| POST /api/incidencias | `{codigo,titulo,descripcion,reportadoPor}`. 201 + Location, 400 si no cumple o 409 si se repite el código. |
| PATCH /api/incidencias/RED1/estado | `{"estado":"EN_ATENCION","version":0}`. 200 para el técnico. 403 para la cuenta de registro, 409 para salto o versión antigua. |
| GET /api/incidencias/RED1/historial | 200 con eventos ordenados o 404. |

La API verifica Basic. El portal usa sesión y exige CSRF para las escrituras AJAX. Sus rutas equivalentes empiezan por `/panel/incidencias`. El portal toma el autor del reporte de la sesión. La API registra en cada evento la cuenta técnica que ejecutó la operación.

**15 min finales.** Crea con solicitante, intenta PATCH con ese rol, cambia con técnico, repite una versión y comprueba filtro e historial.
