# Solución explicada · Préstamos

## Clave de teoría

**1. REST y DTO.** El cliente envía JSON con Content-Type `application/json`. El servidor toma el código público para ubicar el préstamo y usa `equipoCodigo` para buscar la relación JPA. En la respuesta transforma la entidad en un DTO con el nombre del equipo; el correo y la FK no salen. GET lee, POST crea, PUT reemplaza los campos editables y la devolución registra una acción con efecto en inventario. Con DELETE se perdería el registro que necesitamos para verificar devoluciones. REST usa métodos y recursos; SOAP estructura mensajes con una envoltura XML.

```http
POST /api/prestamos
Content-Type: application/json
X-CSRF-TOKEN: <token de la sesión>

{"codigo":"PR01","responsable":"Grupo de redes","correo":"redes@example.test","equipoCodigo":"MED1","cantidad":2}
```

```http
HTTP/1.1 201 Created
Location: /api/prestamos/PR01

{"result":"success","data":{"codigo":"PR01","responsable":"Grupo de redes","equipo":"Medidor óptico","cantidad":2,"estado":"ACTIVO"}}
```

400 corresponde a formato o datos inválidos; 404, a un préstamo inexistente; 409, a una escritura válida que no puede aplicarse por el estado actual, como falta de inventario o una devolución repetida.

**2. Data binding.** GET agrega `datos` y `equipos` al modelo. `th:object` apunta a `datos` y `th:field` genera nombre y valor del campo. POST enlaza con `@ModelAttribute`; `@Valid` y `BindingResult` permiten revisar errores antes de guardar. En error, vuelve a la misma vista, carga el selector y muestra `th:errors`. En éxito, guarda y usa `RedirectAttributes` + `redirect:/prestamos`. Refrescar vuelve a ejecutar el GET.

**3. Seguridad.**

| Caso | Resultado |
|---|---|
| Anónimo en /prestamos | 302 al login. |
| Anónimo en GET /api/prestamos | 401. |
| CONSULTA intenta POST con CSRF válido | 403 por rol. |
| ALMACEN intenta POST sin CSRF | 403 por protección CSRF. |

La cookie identifica la sesión autenticada. El servidor verifica roles con Spring Security. El token CSRF acompaña la escritura. Ocultar un botón no impide que alguien escriba la URL; el filtro de autorización se comprueba también en la API.

**4. AJAX.** El filtro ejecuta `$.ajax` con método GET y envía el estado como query. En `.done()` reconstruye las filas y usa `.text()` con valores de respuesta. Un manejador delegado en `#filas` detecta clics de botones generados. Para devolver envía POST con el token y refresca tabla e inventario si tuvo éxito. El 409 muestra el motivo en `.fail()`; el stock solo cambia en el servidor, dentro de la transacción.

**5. Arquitectura y costos.** El navegador entra por HTTPS a un proxy. Spring Boot puede correr en Docker; MySQL está en una red privada y las copias se guardan fuera del servidor. Sueldos: 2 × 400 + 200 = **USD 1 000**. Liderazgo: **USD 200**. Nube en desarrollo: **USD 36**. Base: **USD 1 236**. Reserva: **USD 247,20**. Ganancia: **USD 123,60**. Total: **USD 1 606,80**. Operación: 36 + 2 × 15 = **USD 66/mes**. Faltan USD 6 sobre el tope de USD 60. Evidencia de defensa: registrar el préstamo y mostrar el stock antes y después, luego repetir una devolución y comprobar 409 con stock intacto. Valores ilustrativos para este ejercicio.

## Orden para entender y reconstruir la práctica

1. **Modelo y FK.** Abre `schema.sql` y `Modelo.java`. La clave de equipo está en el préstamo. La entidad nueva tiene ID asignado, por eso se hace `persist` para insertar.
2. **Regla de inventario.** Lee `ServicioPrestamos.prestar` y `devolver`. Un bloqueo de fila en MySQL evita que dos transacciones gasten la misma unidad. Las mutaciones se confirman juntas. El cambio de responsable por PUT no toca el inventario.
3. **API.** Compara los DTO en `Datos.java` con `PrestamosApi.java`. Fíjate dónde se fija Location y dónde se convierten fallos de validación.
4. **Página y filtros.** Sigue `Seguridad.java`, `PrestamosWeb.java`, `nuevo.html` y `prestamos.js`. El formulario MVC y el API comparten el servicio y las reglas.

## Prueba el flujo

1. Ingresa en **http://localhost:8083/prestamos** con `consultora` / `consultora-local`. Abre `/prestamos/nuevo` directamente y comprueba 403.
2. Entra como `almacen` / `almacen-local`. Registra dos medidores con un código nuevo y verifica que bajó el stock. Intenta registrar más unidades que las disponibles y comprueba que el formulario conserva el selector y avisa.
3. Cambia el filtro a Activo, pulsa Devolver y luego selecciona Devuelto. Comprueba el stock repuesto. En la pestaña Red puedes ver el GET del filtro y el POST de devolución.
4. Para Postman, obtén el input `_csrf` de GET `/login` y mantén la cookie. Haz POST form-urlencoded con `username`, `password`, `_csrf`. Tras iniciar sesión, GET `/api/csrf` devuelve el nombre del encabezado y su valor para las escrituras JSON. Haz PUT con `{"responsable":"Grupo B","correo":"b@example.test"}`. Repite solo con responsable para 400, o devuelve un préstamo ya devuelto para 409.

Autocorrige con los puntos de la tabla del enunciado. Para repasar rápido, explica con una frase por qué el GET muestra el estado real aunque el POST de devolución se haya rechazado.
