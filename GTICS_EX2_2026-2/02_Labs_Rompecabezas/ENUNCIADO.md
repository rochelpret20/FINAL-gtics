# Simulacro 2 · Rompecabezas de la costa

**10 puntos · Teoría 5 · Práctica 5 · 180 min.** Construye un puzzle de una sola imagen donde el jugador elige 3 × 3, 4 × 4 o 5 × 5. Una casilla queda vacía. Al tocar una ficha ortogonalmente contigua, se intercambian posiciones. El backend decide si el movimiento vale y persiste la partida y el historial en MySQL.

## Teoría · 5 puntos · 45 min

1. **HTTP y DTO, 1 punto.** Define la petición para una partida 4 × 4 y su respuesta. Distingue `Content-Type`, `Accept`, parámetros de ruta y cuerpo. Explica por qué la creación y el registro de una jugada usan POST.
2. **Reglas y representación, 1 punto.** En este tablero 3 × 3, `[1,2,3,4,0,6,7,5,8]`, indica qué índices pueden moverse, qué queda después de mover el índice 7 y cómo detectar la victoria. Los índices parten de 0.
3. **Sesión, roles y concurrencia, 1 punto.** Explica cómo impedir que otra sesión vea una partida. Distingue controlar al dueño de la partida de exigir un rol, y compara el 404 de acceso ajeno con el 409 de versión antigua.
4. **AJAX y DOM, 1 punto.** Explica cómo crear las fichas y capturar clics de nodos generados. Diferencia el número que se ve en la ficha del índice de la casilla que el cliente debe enviar.
5. **Persistencia, 1 punto.** Justifica guardar la jugada y el tablero en una transacción. Explica cómo mezclar para garantizar que exista solución y qué formato usarías para serializar un tablero de 5 × 5.

## Práctica · 5 puntos · 120 min

| Tiempo | Puntos | Trabajo |
|---|---:|---|
| 20 min | 1 | Crea las tablas `partida` y `jugada`. Guarda tamaño, tablero, versión, cantidad de movimientos, estado y dueño en la partida. Usa una FK y un número de jugada consecutivo. |
| 45 min | 2 | Implementa los cuatro endpoints. Valida tamaño, adyacencia y versión antes de actualizar. Rechaza consultas ajenas y detecta victoria. |
| 35 min | 1,5 | Crea la vista que selecciona tamaño, dibuja la imagen por fichas y consume el API con AJAX, sin recargar. Muestra el contador, la meta y los errores. |
| 20 min | 0,5 | Guarda y presenta el historial, conserva la partida al recargar la pestaña y verifica un movimiento inválido. |

| Operación | Entrada | Estado esperado |
|---|---|---|
| `POST /api/partidas` | `{"lado":4}` | 201 + Location y tablero inicial. 400 para otros tamaños. |
| `GET /api/partidas/{id}` | ID en la ruta + sesión | 200 + tablero. 404 si no existe para esa sesión. |
| `POST /api/partidas/{id}/movimientos` | `{"origen":7,"version":0}` | 200 + tablero actualizado. 400 para índice fuera de rango. 409 para ficha no contigua, partida resuelta o versión obsoleta. |
| `GET /api/partidas/{id}/historial` | ID en la ruta + sesión | 200 + jugadas en orden. 404 si no existe para esa sesión. |

El servidor devuelve `0` para el espacio vacío, `tablero` como arreglo y `version` como contador que cambia al guardar. `origen` es la **posición actual** pulsada, contando desde 0. La última casilla es el espacio vacío en el estado resuelto. Al iniciar, mezcla desde ese estado con movimientos válidos.

**15 min de revisión.** Prueba 3, 4 y 5, un movimiento válido, uno diagonal, una versión repetida, una sesión distinta y el contador al recargar.
