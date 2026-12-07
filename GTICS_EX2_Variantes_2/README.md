# GTICS TEL137 · Dos nuevos simulacros para el EX2 2026-2

Estos son ejercicios originales de preparación. Cada simulacro está sobre **10 puntos**, con **5 de teoría y 5 de práctica**, según el formato que indicó el alumno.

| Carpeta | Caso | Qué resuelve |
|---|---|---|
| [01_Teoria_Prestamos](01_Teoria_Prestamos/ENUNCIADO.md) | Préstamos de equipos de laboratorio | Una aplicación Spring Boot con JPA, inventario en MySQL, REST con DTO, sesión y roles, formulario Thymeleaf, jQuery y devolución que repone stock. |
| [02_Labs_Mesa_Ayuda](02_Labs_Mesa_Ayuda/ENUNCIADO.md) | Mesa de ayuda del campus | Dos aplicaciones Spring Boot. Un portal con sesión y jQuery consume con RestClient una API Basic que guarda incidencias y su historial en MySQL. |

Abre el **ENUNCIADO.md** de cada carpeta primero. **SOLUCION.md** contiene la clave teórica, orden para reconstruir el código y pasos de prueba. En un simulacro completo usa **45 min de teoría + 120 min de implementación + 15 min de comprobación**. Si quieres practicar ambos en las mismas 3 horas, usa **90 min por caso** sobre los proyectos ya arrancados: 25 min para teoría, 50 min para reconstruir las rutas y reglas principales, 15 min para comparar y probar.

## Arranque con MySQL local

1. Confirma JDK 17 y Maven con `mvn -v`. En macOS puedes seleccionar Java 17 con `export JAVA_HOME=$(/usr/libexec/java_home -v 17)`.
2. Ejecuta [mysql/00-bases.sql](mysql/00-bases.sql) con un usuario que pueda crear bases y conceder permisos. Por ejemplo, desde la raíz, `mysql -u root -p < mysql/00-bases.sql`, o abre el archivo en Workbench. Cada backend crea sus propias tablas al iniciar.
3. Ejecuta cada comando en una terminal, partiendo de la raíz del ZIP.

| Directorio | Comando | URL y cuentas de práctica |
|---|---|---|
| `01_Teoria_Prestamos` | `mvn spring-boot:run` | **http://localhost:8083/prestamos**. `consultora` / `consultora-local`, `almacen` / `almacen-local`. |
| `02_Labs_Mesa_Ayuda/api` | `mvn spring-boot:run` | **http://127.0.0.1:8085/api/incidencias**. Basic `operador-api` / `operador-api-local`, `tecnico-api` / `tecnico-api-local`. |
| `02_Labs_Mesa_Ayuda/portal` | `mvn spring-boot:run` | **http://localhost:8084/panel**. `solicitante` / `solicitante-local`, `tecnico` / `tecnico-local`. Inicia primero la API. |

Los backends esperan MySQL en `127.0.0.1:3306` y las credenciales de práctica del SQL. Puedes ajustar `DB_URL`, `DB_USER` y `DB_PASSWORD`. Para la mesa de ayuda, el portal apunta a `http://127.0.0.1:8085`; usa `API_BASE_URL` si cambias el puerto. Los backends y el portal escuchan en loopback por defecto. Las cuentas incluidas son de demostración local.

### Docker como alternativa para MySQL

Ejecuta `docker compose up -d mysql` desde la raíz y espera el estado disponible en `docker compose ps`. En la terminal de **préstamos**, usa:

```bash
DB_URL='jdbc:mysql://127.0.0.1:33380/gtics_ex2_prestamos?allowPublicKeyRetrieval=true&sslMode=DISABLED' mvn spring-boot:run
```

En la terminal de **mesa de ayuda/api**, usa:

```bash
DB_URL='jdbc:mysql://127.0.0.1:33380/gtics_ex2_incidencias?allowPublicKeyRetrieval=true&sslMode=DISABLED' mvn spring-boot:run
```

El portal se levanta con el mismo comando del escenario local. Puedes empaquetar los dos módulos de mesa desde `02_Labs_Mesa_Ayuda` con `mvn package`.

## Temas y material de origen

- Modelo, relaciones, repositorios, CRUD, códigos HTTP, validación, DTO, POST/PUT y errores. [Paideia · Web Services REST](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3213057).
- Data binding, formularios de servidor, redirección y mensajes flash. [Paideia · Model Attribute y Validación](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3213035).
- Autenticación y roles, sesión y CSRF, HTTP Basic, consumo servidor a servidor y contraste conceptual con Bearer/JWT. [Paideia · Spring Security](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3213036), [Seguridad REST](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3213058), [Spring · RestClient](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html).
- Navegador, DOM, eventos delegados y AJAX con jQuery. [Paideia · Ajax](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3455443), [jQuery · $.ajax](https://api.jquery.com/jQuery.ajax/).
- Arquitectura en nube, MySQL, Docker, costos, documentación, defensa y revisión del código sugerido por Copilot. [Paideia · Costos y Documentación](https://paideiacursos.pucp.edu.pe/mod/folder/view.php?id=3428392).
- Para la mesa de ayuda se trasladan tres patrones: del [Lab 8](https://github.com/lewisrengifo/gtics-lab8-base), listado, login y roles; del Lab 9 resuelto, Web Services para leer y aplicar transiciones de estado; del Lab 10, registrar eventos desde el navegador y recuperar su historial. El escenario y el código son nuevos.

## Verificación realizada

Los tres módulos se empaquetaron con Java 17. Las dos soluciones se ejecutaron contra una instancia local aislada de MySQL Community 9.7.0. El archivo Compose para MySQL 8.4 pasó `docker compose config`.

- **Préstamos.** 32 peticiones HTTP verificaron sesión, CSRF, permisos, stock, DTO, PUT, formulario, filtro y devolución. Se probó además el filtro y la devolución con jQuery y el DOM conectado al servidor.
- **Mesa de ayuda.** 27 peticiones HTTP verificaron Basic, roles, registro, filtro, PATCH, versión e historial, incluyendo el consumo del servidor desde el portal. Se probó además el alta y las transiciones de estado con jQuery y el DOM.
- **Concurrencia.** Se probaron dos solicitudes simultáneas con stock para una, dos devoluciones del mismo préstamo y dos transiciones que partían de la misma versión. En cada par se aceptó una sola escritura y se comprobó inventario o historial.
