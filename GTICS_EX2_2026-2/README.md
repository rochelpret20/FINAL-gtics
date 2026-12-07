# Dos simulacros de Gestión de Servicios de TICS · TEL137

Práctica original para el EX2 2026-2. El formato informado por el alumno es **3 horas, 5 puntos de teoría y 5 de práctica**. Las preguntas y su distribución son propuestas de preparación. Cada carpeta contiene un simulacro sobre 10 puntos, su clave razonada y una aplicación Maven resuelta.

| Carpeta | Caso | Qué practicas |
|---|---|---|
| [01_Teoria_Mural](01_Teoria_Mural/ENUNCIADO.md) | Mural de avisos del campus | Spring MVC, sesión y permisos, DTO, REST, Thymeleaf, AJAX y estimación cloud. |
| [02_Labs_Rompecabezas](02_Labs_Rompecabezas/ENUNCIADO.md) | Rompecabezas de imagen | Web Services de partida y movimientos, JavaScript, AJAX, sesiones, MySQL e historial. |

## Plan de estudio

**Simulación completa.** Elige un caso. Dedica **45 min** a teoría, **120 min** a práctica y **15 min** a verificar y documentar. El enunciado de cada caso divide esos 120 min. Intenta resolver primero y compara después con `SOLUCION.md`.

**Repaso de los dos en 3 horas.** Usa **90 min por caso**. En cada uno emplea 25 min para responder la teoría, 50 min para rehacer el flujo principal sobre el proyecto base que ya arranca y 15 min para probar y corregir. En el mural, prioriza el GET, el POST y el rechazo por rol. En el rompecabezas, prioriza iniciar, mover y guardar. Rehacer ambos proyectos desde cero requiere el tiempo completo de cada simulacro.

## Cómo arrancar

Requisitos para las dos apps · JDK 17, Maven 3.6.3+ y MySQL 8.4 o compatible. Verifica que `mvn -v` muestre Java 17. En macOS, si usas varios JDK, puedes seleccionar el de 17 con `export JAVA_HOME=$(/usr/libexec/java_home -v 17)`.

### Con tu MySQL local

1. Desde la carpeta del ZIP, ejecuta `mysql -u root -p < mysql/00-bases.sql` con un usuario autorizado para crear bases y conceder permisos. También puedes abrir ese SQL en Workbench y ejecutarlo. En el Mac, el cliente puede estar en `/usr/local/mysql/bin/mysql`.
2. En cada proyecto abre una terminal propia y ejecuta `mvn spring-boot:run`.
3. Abre **http://localhost:8081/posts** para el mural o **http://localhost:8082/** para el rompecabezas. En el mural puedes entrar como `lectora` / `lectora-local` o `moderador` / `moderador-local`.

Las aplicaciones usan por defecto `localhost:3306` y las credenciales locales del SQL. Si cambias la conexión, configura `DB_URL`, `DB_USER`, `DB_PASSWORD` y, si hace falta, `PORT`. Las tablas y los datos de práctica se inicializan al arrancar en sus propias bases. Las dos apps usan nombres de cookie distintos y pueden abrirse a la vez en localhost.

### Con Docker, si lo tienes activo

Desde la carpeta del ZIP, ejecuta `docker compose up -d mysql`. Espera a que `docker compose ps` indique que MySQL está disponible. Luego inicia cada app con su URL JDBC, manteniendo las comillas:

```bash
cd 01_Teoria_Mural
DB_URL='jdbc:mysql://127.0.0.1:33379/gtics_ex2_mural?allowPublicKeyRetrieval=true&sslMode=DISABLED' mvn spring-boot:run
```

En otra terminal, desde la raíz del ZIP:

```bash
cd 02_Labs_Rompecabezas
DB_URL='jdbc:mysql://127.0.0.1:33379/gtics_ex2_puzzle?allowPublicKeyRetrieval=true&sslMode=DISABLED' mvn spring-boot:run
```

El archivo Compose reserva el puerto 33379 en loopback. Las contraseñas incluidas, `sslMode=DISABLED` y los usuarios en memoria del mural son para el entorno local de práctica.

## Fuentes utilizadas

- Teoría TEL137 2026-2. [Model Attribute y validación](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3213035), [Spring Security](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3213036), [Costos y Documentación](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3428392), [Web Services REST](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3213057) y [AJAX](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3455443).
- Lab 8 de 2026-2. Enunciado que compartiste, [repositorio base de la red social](https://github.com/lewisrengifo/gtics-lab8-base/tree/c86fe3ddc036267d46317196bb64d2924f37d521) y copia resuelta local `LAB8_PUSH`. Sirvieron para elegir listado, inicio de sesión y restricciones por rol.
- Lab 9 de 2026-2. Enunciado conversado y copia local resuelta `Lab9_20206399_IA`. La referencia usa un puzzle deslizante, representación del tablero, lectura, inicio y movimiento mediante REST. Este caso usa 3 × 3, 4 × 4 y 5 × 5.
- Lab 10 de 2026-2. Copia local de la pecera con eventos de JavaScript y peticiones GET/POST a Spring para registrar y recuperar el historial en MySQL. El caso de puzzle traslada ese patrón a las jugadas.
- EX2 2026-1. Referencia formal para contrato REST, costos, seguridad y data binding. La predicción usa el reparto de puntaje que indicaste para este examen.

Edge falló al iniciar la captura en esta sesión. Las fuentes de laboratorio identificadas arriba se consultaron a partir del material que compartiste, el repositorio público y las copias locales. Los dos proyectos de práctica tienen código nuevo y datos de prueba propios.

## Verificación realizada

Ambos proyectos se empaquetaron con Maven y se ejecutaron con Java 17. Las pruebas usaron MySQL Community 9.7.0 en un entorno local aislado. El archivo Compose para MySQL 8.4 pasó la validación de configuración.

| Proyecto | Comprobaciones |
|---|---|
| Mural | 31 peticiones HTTP para login, roles, logout, CSRF, validación, creación, detalle, listado, actualización y conservación del dato ante un PUT inválido. También se probó el DOM de búsqueda contra la API. |
| Rompecabezas | 48 peticiones HTTP en la última ejecución, con creación 3 × 3, 4 × 4 y 5 × 5, propiedad de la sesión, historial, movimiento inválido, bloqueo por versión y doble envío concurrente. En esa ejecución el 3 × 3 se resolvió en 18 jugadas. También se probó el DOM de un tablero 5 × 5 y su recuperación tras recargar. |

El flujo de DOM se verificó con un entorno de pruebas local. La validación de las peticiones HTTP usó las aplicaciones empaquetadas y conectadas a MySQL.
