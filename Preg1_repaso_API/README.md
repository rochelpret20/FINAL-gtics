# EX2 2026-1 · Pregunta 1 · GameShop

Implementación del solucionario con Java 17, Maven, Spring Web, Spring JDBC y MySQL. La API trabaja con la tabla `juegos` y los catálogos de géneros, plataformas, editoras y distribuidoras.

## 1. Prepara MySQL en Windows

1. Verifica que el servidor MySQL esté iniciado. Abre MySQL Workbench y conéctate con una cuenta administradora.
2. Abre `sql/01_gameshop4_demo.sql` en Workbench con **File → Open SQL Script**. Ejecuta el script completo con el botón del rayo. Crea una base de práctica llamada `gameshop4_demo`, las cinco tablas y dos juegos de ejemplo.
3. Ejecuta `SELECT idjuego, nombre FROM gameshop4_demo.juegos;`. Deben aparecer **Ciudad Nube** con ID 1 y **Valle Antiguo** con ID 2. El script también prepara el usuario local que usa Spring para esta base de práctica.

Si ya tienes `gameshop4` con los datos del curso, puedes conectarte con las variables de la sección siguiente. En los ejemplos de Postman utiliza IDs que existan en esa base.

## 2. Ejecuta el proyecto desde PowerShell

1. Extrae el ZIP y abre PowerShell en `EX2_2026-1_Pregunta_1`, la carpeta que contiene `pom.xml`.
2. Verifica que Maven esté usando el JDK 17.

   ```powershell
   java -version
   mvn -version
   ```

3. Compila el código, ejecuta las pruebas y arranca la API.

   ```powershell
   mvn package
   java -jar .\target\gameshop-ex2-p1-1.0.0.jar
   ```

   Deja PowerShell abierto mientras pruebas la API. La URL base es `http://127.0.0.1:8080/api/orders`.

Para usar tu propia base `gameshop4` en MySQL local, configura la conexión en PowerShell **antes de arrancar el JAR**. El usuario necesita permisos de lectura, inserción y actualización en esa base.

```powershell
$env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/gameshop4?sslMode=DISABLED&allowPublicKeyRetrieval=true'
$env:DB_USER = 'tu_usuario'
$env:DB_PASSWORD = 'tu_contraseña'
java -jar .\target\gameshop-ex2-p1-1.0.0.jar
```

Si el puerto HTTP 8080 está ocupado, establece `$env:PORT = '8081'` antes de arrancar y actualiza las URLs en Postman. El puerto de MySQL se configura en `DB_URL`.

## 3. Prueba en Postman

Abre una petición nueva. Elige el método al lado de la URL y pulsa **Send**. Para `POST` y `PUT`, selecciona **Body → raw → JSON** para enviar el cuerpo como `application/json`.

| Método y URL | Qué debes comprobar |
| --- | --- |
| `GET http://127.0.0.1:8080/api/orders` | `200 OK` con el arreglo `data`. Cada juego incluye los nombres de los catálogos. |
| `GET http://127.0.0.1:8080/api/orders/game?id=1` | `200 OK` con un solo juego dentro de `data`. El `id` se puede escribir también en la pestaña **Params**. |
| `POST http://127.0.0.1:8080/api/orders` | `201 Created` con el ID generado en `data.new_id`. |
| `PUT http://127.0.0.1:8080/api/orders/3` | `200 OK` con `data.updated_id`. Sustituye `3` por el ID real que recibiste en el POST. |

Para crear un juego, pega este JSON en el POST. Los IDs de catálogo 1 y 2 existen en la base de práctica.

```json
{
  "nombre": "Órbita Azul",
  "descripcion": "Juego de exploración espacial",
  "precio": 69.90,
  "image": "orbita.png",
  "idgenero": 1,
  "idplataforma": 1,
  "ideditora": 1,
  "iddistribuidora": 1
}
```

Para actualizarlo, envía el JSON completo en el PUT y cambia `precio` a `79.90` e `ideditora` a `2`. Luego haz el GET de detalle con el ID real y verifica que el precio se actualizó y que `editora` contiene `Estudio Sur`. Los dos GET excluyen el ID del juego y los IDs de catálogo. Los registros históricos con una relación vacía conservan el campo correspondiente con valor `null`.

Para probar errores, envía `GET /api/orders/game` sin el parámetro `id` o repite el POST tras retirar `precio` del JSON. En ambos casos debes obtener `400 Bad Request` con el siguiente cuerpo.

```json
{
  "result": "error",
  "msg": "parámetros incorrectos"
}
```

## 4. Sigue el flujo en el código

| Archivo | Qué revisar |
| --- | --- |
| `src/main/java/gtics/Demo.java` | Punto de entrada de Spring Boot. |
| `src/main/java/gtics/Orders.java` | Rutas REST, validación, respuestas HTTP y estructura del JSON. El modelo de entrada lleva IDs de catálogo y la vista de salida lleva nombres. |
| `src/main/java/gtics/Games.java` | Consultas JDBC parametrizadas, `LEFT JOIN` para los catálogos, inserción con ID generado y actualización por ID. |
| `src/main/resources/application.properties` | Conexión local a MySQL y variables de entorno. |
| `src/test/java/gtics/OrdersTest.java` | Pruebas de listado, detalle, creación, actualización y entradas inválidas. `mvn test` las ejecuta con una base H2 en memoria. |

Se usa `GET /api/orders/game?id=1` para distinguir el detalle del listado y poder devolver `400` cuando se omite su ID. El código de éxito elegido para la creación es `201`.
