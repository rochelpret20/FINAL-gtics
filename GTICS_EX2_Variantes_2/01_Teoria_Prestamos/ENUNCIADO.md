# Simulacro 1 · Préstamos de equipos

**10 puntos · 3 horas.** El almacén de la facultad presta medidores, radios y consolas. Un usuario de consulta ve el inventario y los préstamos. El personal de almacén registra, rectifica al responsable y confirma devoluciones.

## Teoría · 5 puntos · 45 min

1. **Contrato REST (1).** Representa un préstamo en una petición JSON y su respuesta HTTP. Justifica el DTO de salida, el uso de 201/400/404/409, y por qué la devolución se modela como una operación aparte.
2. **Thymeleaf y Spring MVC (1).** Traza el flujo desde GET del formulario hasta POST. Explica data binding, las validaciones, cómo se conservan los valores y cómo se evita reenviar por refrescar.
3. **Seguridad (1).** Predice el resultado para lectura anónima de página y API, escritura de consulta con CSRF válido y escritura de almacén sin token. Explica qué hace la sesión.
4. **JavaScript y AJAX (1).** Diseña el filtro por estado y el botón de devolución. Describe cómo se rearman filas, se enlazan clics y se maneja un 409 sin alterar stock ni vista.
5. **Arquitectura, costos y entrega (1).** Dibuja navegador, proxy HTTPS, Spring Boot, MySQL y copias. Supón dos dev de USD 400 cada uno, QA USD 200, nube USD 36/mes y un mes de desarrollo. Liderazgo 20% de salarios; reserva 20% y ganancia 10% sobre la base. Calcula inversión inicial y si USD 60/mes cubren nube más 2 h de soporte a USD 15/h. Menciona una evidencia para la defensa.

## Práctica · 5 puntos · 120 min

| Min | Puntos | Tarea |
|---:|---:|---|
| 25 | 1,25 | Relación Equipo–Préstamo en JPA y MySQL. Alta descuenta stock, devolución lo aumenta una sola vez. Rechaza stock insuficiente, duplicados y devoluciones repetidas. |
| 35 | 1,25 | Contrato REST con DTO, lista, detalle, POST, PUT de los datos del responsable y POST de devolución. |
| 20 | 1 | Spring Security con login, logout, roles CONSULTA/ALMACEN y CSRF. La autorización se aplica en el backend. |
| 25 | 1 | Formulario Thymeleaf con validación y repoblado de equipo en errores. En éxito, redirección al listado con mensaje flash. |
| 15 | 0,5 | Filtro por estado y devolución con jQuery AJAX, actualizando listado e inventario. |

| Método y ruta | Entrada y resultado |
|---|---|
| GET /api/equipos | 200 y stock disponible de cada equipo. |
| GET /api/prestamos?estado=ACTIVO | 200 y arreglo; filtro opcional ACTIVO o DEVUELTO. |
| GET /api/prestamos/PR01 | 200 con detalle o 404. |
| POST /api/prestamos | `codigo`, `responsable`, `correo`, `equipoCodigo`, `cantidad`. 201 + Location; 400 para datos inválidos; 409 para duplicado o stock insuficiente. |
| PUT /api/prestamos/PR01 | `responsable` y `correo` completos. El equipo, cantidad y código se mantienen. 200, 400 o 404; 409 si ya está devuelto. |
| POST /api/prestamos/PR01/devolucion | Sin cuerpo. 200 y stock repuesto. Repetir devuelve 409 y no repone stock otra vez. |

Los éxitos tienen `{result:"success",data:...}`. Lee el nombre de equipo en lugar de su FK. No devuelvas el correo en las lecturas. Usa códigos públicos de 4 a 12 letras mayúsculas o dígitos. Valida cantidad entera entre 1 y 10, correo y campos requeridos. La escritura REST usa la sesión del portal y el token de `GET /api/csrf`.

**15 min finales.** Prueba alta y devolución. Repite ambas. Comprueba inventario, rechazo de consulta, PUT incompleto y formulario inválido.
