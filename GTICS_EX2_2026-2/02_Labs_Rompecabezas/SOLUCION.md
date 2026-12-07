# Solución razonada · Rompecabezas de la costa

Empieza por [ENUNCIADO.md](ENUNCIADO.md). Para ejecutar, sigue el [README general](../README.md).

## Clave de teoría · 5 puntos

### 1. HTTP y DTO · 1 punto

```http
POST /api/partidas HTTP/1.1
Content-Type: application/json
Accept: application/json

{"lado":4}
```

Devuelve **201 Created** con `Location: /api/partidas/<id>` y un cuerpo con `id`, `lado`, `tablero`, `movimientos`, `resuelta` y `version`. `Content-Type` indica el formato del cuerpo enviado y `Accept` el formato solicitado para la respuesta. El ID se extrae de la ruta al consultar. `origen` y `version` se leen del JSON al mover.

GET consulta sin cambiar el tablero. POST crea una partida o registra una jugada. La jugada se administra como un subrecurso. Una escritura con versión antigua falla aunque repita un cuerpo antes aceptado.

### 2. Reglas · 1 punto

```text
Índices     Tablero inicial    Tras mover el índice 7
0 1 2       1 2 3              1 2 3
3 4 5       4 _ 6              4 5 6
6 7 8       7 5 8              7 _ 8
```

El espacio vacío está en el índice 4. Pueden moverse 1, 3, 5 y 7. La distancia de Manhattan con el vacío debe ser 1. Para un índice `i`, calcula `fila = i / lado` con división entera y `columna = i % lado`. Después de mover 7, falta mover 8 para obtener `[1,2,3,4,5,6,7,8,0]`. Comprueba el orden y el cero al final. La regla de filas evita que dos posiciones consecutivas a distintos lados de una frontera de fila se traten como vecinas.

### 3. Sesión y concurrencia · 1 punto

Al crear se conserva el dueño en la BD usando la sesión del servidor. La consulta busca por `id` y por dueño. Otra sesión recibe 404. El DTO nunca devuelve el identificador de sesión. Un rol como EDITOR da permisos sobre ciertas operaciones, mientras que el dueño verifica qué partida concreta corresponde al cliente. El mural de la carpeta 01 implementa la comprobación por rol.

El cliente envía la versión del tablero que vio. Una versión distinta genera 409 y la interfaz vuelve a pedir el estado. Si dos escrituras llegan a la vez con la misma versión, JPA usa `@Version` para evitar que una sobreescriba la otra. El historial solo registra movimientos comprometidos en la BD.

### 4. AJAX y DOM · 1 punto

Al iniciar se envía JSON. Cuando llega el arreglo, JS crea un botón para cada ficha y usa CSS para mostrar la fracción correspondiente de la imagen. Se registra un solo listener en el tablero padre. Cuando el usuario hace clic, `closest()` encuentra el botón generado y se lee `data-indice`. El número visible identifica la pieza; el índice es la posición que ocupa en ese momento. En éxito se dibuja la respuesta del servidor y se actualiza el historial. En error se informa sin dar por válido un estado que el servidor rechazó.

### 5. MySQL y mezcla · 1 punto

Una transacción guarda el tablero y su jugada juntos. Si alguno de los dos pasos falla, el siguiente GET sigue mostrando el último estado confirmado. La FK relaciona la jugada con su partida y la restricción única evita números de jugada repetidos dentro de la misma partida.

Para mezclar, parte de `[1,2,…,lado²-1,0]` y aplica solo movimientos válidos. Invertir esas jugadas siempre lleva a la meta. Guardar números separados por comas permite distinguir una ficha como 13 de varias fichas de un dígito. En la API se devuelve un arreglo de enteros.

## Reconstruye el código en este orden

| Paso | Archivos | Qué entender primero |
|---|---|---|
| 1. Persistencia | `schema.sql`, `Partida.java`, `Jugada.java`, `Partidas.java` | Una partida tiene sesiones privadas y muchas jugadas. El tablero es texto delimitado en MySQL y un arreglo en Java y JSON. |
| 2. Reglas | `Tablero.java` | Abre `adyacentes` y prueba un índice de cada lado de una frontera de fila. Luego lee mezcla y victoria. |
| 3. REST | `PuzzleApi.java`, `ServicioPuzzle.java` | POST crea; GET recupera; POST de jugadas aplica regla y guarda. Lee primero el caso válido y luego los 400, 404 y 409. |
| 4. Cliente | `static/index.html`, `static/puzzle.js` | Del formulario sale el tamaño. Del tablero sale el índice. De la respuesta sale el siguiente estado. |
| 5. Historial | `ServicioPuzzle.historial`, `actualizarHistorial` en JS | La lista repite el patrón de lectura AJAX de eventos del Lab 10. |

Los Java están en `src/main/java/pe/gtics/puzzle`. La imagen vive en `src/main/resources/static/costa.png`, junto al cliente. Se entrega local y no requiere conexión para jugar una vez instalada la aplicación.

## Prueba guiada en navegador y terminal

1. Abre **http://localhost:8082/**. Comienza con 3 × 3, toca una ficha contigua y comprueba el contador y la jugada. Toca una no contigua. El contador se mantiene.
2. Recarga la misma pestaña. `sessionStorage` conserva el ID y la cookie conserva la sesión. MySQL conserva el estado. Si expira la sesión, debes iniciar una nueva partida. Prueba también 4 × 4 y 5 × 5.
3. En Red (DevTools) inspecciona el JSON de creación, el GET de estado y una jugada 200 o 409. Para repetir en terminal, guarda la cookie en un archivo temporal:

```bash
COOKIE_JAR=$(mktemp)
curl -i -c "$COOKIE_JAR" -b "$COOKIE_JAR" \
  -H 'Content-Type: application/json' -d '{"lado":3}' \
  http://localhost:8082/api/partidas
```

4. Sustituye **1** por el ID que recibiste. Lee el tablero. Si el 0 está en el centro, el índice 7 es legal. Si está en otro sitio, escoge un índice vecino en esa fila o columna. Sustituye `version` por la recibida. Repite la versión anterior para obtener 409:

```bash
curl -i -b "$COOKIE_JAR" http://localhost:8082/api/partidas/1
curl -i -b "$COOKIE_JAR" -H 'Content-Type: application/json' \
  -d '{"origen":7,"version":0}' \
  http://localhost:8082/api/partidas/1/movimientos
curl -i -b "$COOKIE_JAR" http://localhost:8082/api/partidas/1/historial
curl -i http://localhost:8082/api/partidas/1
```

La última petición omite intencionalmente la cookie y devuelve 404. En Postman conserva el mismo host y su almacén de cookies para la secuencia válida.

## Lista de autocorrección

Suma 1 punto por el modelo MySQL, 2 por la API y las reglas, 1,5 por la interfaz AJAX, y 0,5 por la persistencia del historial y la recuperación al recargar. Las cinco preguntas teóricas valen 1 punto cada una. Si tienes poco tiempo, comprueba primero que un POST cree una partida resoluble y que un movimiento inválido deje intacto el estado.
