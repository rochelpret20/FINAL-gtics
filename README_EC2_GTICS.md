# Despliegue en AWS EC2 desde Windows · GTICS TEL137

Esta guía usa el ZIP `GTICS_EX2_Simulacros_Variantes_2_2026-2.zip`. Elige **Préstamos de equipos** o **Mesa de ayuda**. Ambos se ejecutarán en una EC2 con Ubuntu 24.04 LTS, Java 17 y MySQL 8.4. La primera prueba se hace desde Windows mediante un túnel SSH. Si necesitas compartir la aplicación, la sección 8 añade un dominio con HTTPS.

| Proyecto | Carpeta | Servicios en EC2 | Entrada web |
|---|---|---|---|
| Préstamos | `01_Teoria_Prestamos` | Spring Boot `8083` + MySQL | `/prestamos` |
| Mesa de ayuda | `02_Labs_Mesa_Ayuda` | Portal `8084` + API Basic `8085` + MySQL | `/panel` |

Los servicios Java y MySQL escuchan en `127.0.0.1`. En Mesa de ayuda, el navegador habla con el portal y este llama a la API interna. Los puertos `8083`, `8084`, `8085`, `3306` y `33380` quedan fuera de las reglas de entrada de EC2.

**PowerShell (Windows)** indica los bloques que ejecutas en tu PC. **Ubuntu (EC2)** indica los que pegas en la misma ventana después de conectarte por SSH. Mientras veas `PS C:\...>`, estás en Windows. Cuando veas `ubuntu@...:~$`, estás dentro de EC2. Java, Maven, Docker y MySQL se instalan en la instancia.

## 1. Crea la instancia desde la consola de AWS

1. Abre **EC2 → Instances → Launch instances**. Elige una región en la que tengas permisos y llama a la instancia `gtics-ex2`.
2. Selecciona **Ubuntu Server 24.04 LTS**, arquitectura **64-bit (x86)**. Como punto de partida para compilar y correr cualquiera de los dos casos en la misma VM, usa una instancia con **4 GiB** de RAM, por ejemplo `t3.medium`. Ajusta el tamaño al presupuesto y a la memoria observada.
3. Crea un **Key pair** de tipo RSA y formato `.pem`, o selecciona uno que ya tengas. Guarda la clave en tu PC con Windows.
4. En **Network settings**, elige una subred pública con ruta a un Internet Gateway y activa **Auto-assign public IP**. Si usas una VPC personalizada, verifica también la salida de la instancia a Internet para descargar paquetes.
5. Crea un **Security group** con una regla de entrada **SSH · TCP 22 · My IP**. Para la prueba con túnel, esta es la única regla de entrada necesaria. Conserva la salida necesaria para DNS y la descarga de paquetes.
6. Configura un volumen raíz **EBS gp3** de unos **25 GiB** como punto de partida. El volumen de Docker quedará en ese disco. Revisa la opción **Delete on termination** para saber qué pasará con los datos al terminar la instancia.
7. Pulsa **Launch instance**. Cuando esté en `Running` y pasen las comprobaciones de estado, copia la **Public IPv4 address** de **Details**.

EC2, EBS, la IPv4 pública y otros recursos pueden generar cargos. Revisa el costo estimado de tu región y configura una alerta en **Billing and Cost Management → Budgets** si tienes un límite de gasto. [Lanzamiento de EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/EC2_GetStarted.html) · [Tipos de instancia](https://docs.aws.amazon.com/ec2/latest/instancetypes/gp.html) · [Precios de IPv4](https://aws.amazon.com/vpc/pricing/) · [AWS Budgets](https://docs.aws.amazon.com/cost-management/latest/userguide/budgets-create.html).

## 2. Desde PowerShell, conéctate y sube el ZIP

Descarga el ZIP y la clave `.pem` en tu PC con Windows. La ruta de ejemplo para ambos es tu carpeta **Descargas**. Abre **Windows Terminal → PowerShell** y comprueba el cliente OpenSSH:

```powershell
Get-Command ssh.exe, scp.exe -ErrorAction SilentlyContinue
```

Si no aparecen ambos, abre PowerShell **como administrador** e instala el cliente. Después vuelve a abrir PowerShell normal para continuar.

```powershell
Add-WindowsCapability -Online -Name OpenSSH.Client~~~~0.0.1.0
```

[Microsoft Learn · Instalar OpenSSH para Windows](https://learn.microsoft.com/en-us/windows-server/administration/openssh/openssh_install_firstuse).

En **PowerShell (Windows)**, reemplaza la IPv4 de ejemplo por la de tu EC2. Cambia las rutas si guardaste la clave o el ZIP en otro lugar:

```powershell
$IpEc2 = 'REEMPLAZA_CON_LA_IPV4_PUBLICA'
$ClaveEc2 = Join-Path $env:USERPROFILE 'Downloads\gtics-ec2.pem'
$ZipGtics = Join-Path $env:USERPROFILE 'Downloads\GTICS_EX2_Simulacros_Variantes_2_2026-2.zip'
$DestinoEc2 = "ubuntu@$IpEc2"

if (-not (Test-Path -LiteralPath $ClaveEc2 -PathType Leaf)) {
    throw "No se encontró la clave: $ClaveEc2"
}
if (-not (Test-Path -LiteralPath $ZipGtics -PathType Leaf)) {
    throw "No se encontró el ZIP: $ZipGtics"
}
```

Si OpenSSH rechaza el archivo `.pem` por permisos demasiado abiertos, ajusta **solo el archivo de la clave**. Cuando tu cuenta sea la propietaria del archivo, estos comandos restablecen su ACL, conservan el permiso de lectura para tu usuario y quitan los permisos heredados:

```powershell
$CuentaWindows = (whoami.exe).Trim()
icacls.exe $ClaveEc2 /reset
icacls.exe $ClaveEc2 /grant:r "${CuentaWindows}:(R)"
icacls.exe $ClaveEc2 /inheritance:r
icacls.exe $ClaveEc2
```

Si aparece «Acceso denegado», verifica tu cuenta en **Propiedades → Seguridad → Opciones avanzadas → Propietario**. [AWS · Permisos de la clave privada en Windows](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/connection-prereqs-general.html) · [Microsoft Learn · icacls](https://learn.microsoft.com/en-us/windows-server/administration/windows-commands/icacls).

En **PowerShell (Windows)**, crea la carpeta remota, sube el ZIP y abre la terminal de Ubuntu:

```powershell
ssh.exe -i $ClaveEc2 -o IdentitiesOnly=yes $DestinoEc2 'mkdir -p ~/despliegue-gtics'
if ($LASTEXITCODE -ne 0) { throw 'No se pudo conectar o preparar la carpeta en EC2.' }

scp.exe -i $ClaveEc2 -o IdentitiesOnly=yes $ZipGtics "${DestinoEc2}:despliegue-gtics/"
if ($LASTEXITCODE -ne 0) { throw 'La carga del ZIP falló.' }

ssh.exe -i $ClaveEc2 -o IdentitiesOnly=yes $DestinoEc2
```

El usuario de la AMI Ubuntu es `ubuntu`. En la primera conexión, verifica la huella que muestra OpenSSH con la de la instancia antes de aceptar. Si falla el acceso, confirma la IPv4, tu IP autorizada en el Security Group y que el `.pem` corresponde a la instancia. **Desde aquí, cuando veas el prompt `ubuntu@...`, continúa con la sección 3 en esa misma ventana.** [AWS · Conexión SSH a EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/connect-linux-inst-ssh.html).

## 3. Prepara Ubuntu y selecciona el proyecto

Ejecuta lo siguiente en **Ubuntu (EC2)**. Los bloques Bash de las secciones 3 a 6 se pegan en la sesión SSH que abriste desde PowerShell.

```bash
sudo apt update
sudo apt install -y openjdk-17-jdk maven unzip ca-certificates curl python3
java -version
mvn -v
```

Ambos comandos deben indicar Java 17. En una Ubuntu limpia, instala Docker Engine y Compose desde el repositorio de Docker:

```bash
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg \
  -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc

cat <<EOF | sudo tee /etc/apt/sources.list.d/docker.sources >/dev/null
Types: deb
URIs: https://download.docker.com/linux/ubuntu
Suites: $(. /etc/os-release && printf '%s' "${UBUNTU_CODENAME:-$VERSION_CODENAME}")
Components: stable
Architectures: $(dpkg --print-architecture)
Signed-By: /etc/apt/keyrings/docker.asc
EOF

sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo systemctl enable --now docker
sudo docker compose version
```

Si ya tienes Docker y Compose funcionando en la instancia, usa esa instalación. [Instalación oficial de Docker en Ubuntu](https://docs.docker.com/engine/install/ubuntu/).

Descomprime el ZIP y elige **una** de las opciones de `CASO`:

```bash
cd ~/despliegue-gtics
unzip -n GTICS_EX2_Simulacros_Variantes_2_2026-2.zip
cd GTICS_EX2_Variantes_2
PROYECTO="$PWD"

CASO=prestamos
# CASO=incidencias  # Usa esta en lugar de la anterior para Mesa de ayuda.
```

`prestamos` selecciona un JAR y `incidencias` selecciona dos. Si cierras SSH antes de acabar, vuelve a ejecutar las asignaciones de `PROYECTO` y `CASO` con tu misma elección.

## 4. Configura claves y levanta MySQL

El código de práctica traía cuentas web fijas y las mostraba en el login. Este bloque ajusta **la copia descomprimida en EC2** para que lea claves desde el entorno y quite esa línea de la página. Ejecútalo en la raíz del proyecto. Si lo repites sobre la misma copia, reconoce el cambio ya aplicado.

```bash
cd "$PROYECTO"
python3 - "$CASO" <<'PY'
from pathlib import Path
import re
import sys

casos = {
    "prestamos": (
        Path("01_Teoria_Prestamos"), "prestamos/Seguridad.java",
        {"consultora": "GTICS_CONSULTORA_PASSWORD", "almacen": "GTICS_ALMACEN_PASSWORD"},
    ),
    "incidencias": (
        Path("02_Labs_Mesa_Ayuda/portal"), "portal/SeguridadPortal.java",
        {"solicitante": "GTICS_SOLICITANTE_PASSWORD", "tecnico": "GTICS_TECNICO_PASSWORD"},
    ),
}
if sys.argv[1] not in casos:
    raise SystemExit("Elige prestamos o incidencias")
raiz, clase, cuentas = casos[sys.argv[1]]
java = raiz / "src/main/java/pe/gtics" / clase
login = raiz / "src/main/resources/templates/login.html"

codigo = java.read_text(encoding="utf-8")
if all(variable in codigo for variable in cuentas.values()):
    print("Las cuentas web ya están parametrizadas")
else:
    anterior = "UserDetailsService usuarios(BCryptPasswordEncoder encoder)"
    assert codigo.count(anterior) == 1, java
    parametros = [f'@Value("${{{variable}}}") String clave_{user}'
                  for user, variable in cuentas.items()]
    codigo = codigo.replace(
        "import org.springframework.context.annotation.*;",
        "import org.springframework.beans.factory.annotation.Value;\n"
        "import org.springframework.context.annotation.*;",
    )
    codigo = codigo.replace(anterior, anterior[:-1] + ",\n            "
                            + ",\n            ".join(parametros) + ")")
    for user in cuentas:
        literal = f'encoder.encode("{user}-local")'
        assert codigo.count(literal) == 1, java
        codigo = codigo.replace(literal, f"encoder.encode(clave_{user})")

html = login.read_text(encoding="utf-8")
html = re.sub(r"\n[ \t]*<p>Usuarios de prueba:.*?</p>", "", html, flags=re.S)
assert "Usuarios de prueba:" not in html
java.write_text(codigo, encoding="utf-8")
login.write_text(html, encoding="utf-8")
print("Login preparado para claves de la instancia")
PY
```

Genera las claves de la BD y de la app. El código guarda archivos con permisos `0600` en `/etc/gtics` y se detiene si ya existen. Úsalo en la instalación inicial; conserva esos archivos al actualizar.

```bash
sudo install -d -m 0750 /etc/gtics /opt/gtics/mysql

sudo python3 - "$CASO" <<'PY'
import os
import secrets
import sys
from pathlib import Path

caso = sys.argv[1]
if caso not in {"prestamos", "incidencias"}:
    raise SystemExit("Elige prestamos o incidencias")

os.umask(0o077)
ruta = Path("/etc/gtics")
base = "gtics_ex2_" + caso
db_key = secrets.token_hex(24)
mysql = {
    "MYSQL_ROOT_PASSWORD": secrets.token_hex(24),
    "MYSQL_DATABASE": base,
    "MYSQL_USER": "gtics_app",
    "MYSQL_PASSWORD": db_key,
}
db = {
    "APP_HOST": "127.0.0.1",
    "DB_URL": f"jdbc:mysql://127.0.0.1:33380/{base}?allowPublicKeyRetrieval=true&sslMode=DISABLED",
    "DB_USER": mysql["MYSQL_USER"],
    "DB_PASSWORD": db_key,
}
if caso == "prestamos":
    apps = {"prestamos.env": {
        **db, "PORT": "8083",
        "GTICS_CONSULTORA_PASSWORD": secrets.token_hex(16),
        "GTICS_ALMACEN_PASSWORD": secrets.token_hex(16),
    }}
else:
    basic = {
        "API_OPERADOR_PASSWORD": secrets.token_hex(24),
        "API_TECNICO_PASSWORD": secrets.token_hex(24),
    }
    apps = {
        "mesa-api.env": {**db, **basic, "PORT": "8085"},
        "mesa-portal.env": {
            **basic, "APP_HOST": "127.0.0.1", "PORT": "8084",
            "API_BASE_URL": "http://127.0.0.1:8085",
            "GTICS_SOLICITANTE_PASSWORD": secrets.token_hex(16),
            "GTICS_TECNICO_PASSWORD": secrets.token_hex(16),
        },
    }
archivos = {"mysql.env": mysql, **apps}
if any((ruta / nombre).exists() for nombre in archivos):
    raise SystemExit("Ya existen archivos de entorno. Conserva los de la primera instalación.")
for nombre, valores in archivos.items():
    with (ruta / nombre).open("x", encoding="utf-8") as archivo:
        archivo.writelines(f"{k}={v}\n" for k, v in valores.items())
print("Claves generadas en /etc/gtics")
PY
```

Usa este Compose de despliegue. La imagen oficial crea la base elegida y el usuario de aplicación en el primer arranque del volumen. Spring después ejecuta el `schema.sql` y, cuando existe, el `data.sql` del módulo. El `compose.yaml` y el `00-bases.sql` del ZIP corresponden al entorno local de práctica.

```bash
sudo tee /opt/gtics/mysql/compose.yaml >/dev/null <<'YAML'
services:
  mysql:
    image: mysql:8.4
    restart: unless-stopped
    env_file:
      - /etc/gtics/mysql.env
    ports:
      - "127.0.0.1:33380:3306"
    volumes:
      - datos-gtics:/var/lib/mysql
    healthcheck:
      test: ["CMD-SHELL", "MYSQL_PWD=\"$$MYSQL_PASSWORD\" mysql -h 127.0.0.1 -u \"$$MYSQL_USER\" \"$$MYSQL_DATABASE\" -N -e 'SELECT 1' >/dev/null"]
      interval: 5s
      timeout: 4s
      retries: 30
      start_period: 25s

volumes:
  datos-gtics:
YAML

sudo docker compose -f /opt/gtics/mysql/compose.yaml config -q
sudo docker compose -f /opt/gtics/mysql/compose.yaml up -d --wait --wait-timeout 180
sudo docker compose -f /opt/gtics/mysql/compose.yaml ps
sudo docker compose -f /opt/gtics/mysql/compose.yaml exec -T mysql sh -c \
  'MYSQL_PWD="$MYSQL_PASSWORD" mysql -h 127.0.0.1 -u "$MYSQL_USER" "$MYSQL_DATABASE" -e "SELECT DATABASE(), VERSION();"'
```

Debes ver `gtics_ex2_prestamos` o `gtics_ex2_incidencias`. Las variables de inicialización de la imagen tienen efecto con un volumen vacío. Si ya existe un volumen, conserva la configuración asociada y guarda una copia antes de cambiar usuarios o claves. [Imagen oficial de MySQL](https://hub.docker.com/_/mysql/).

## 5. Compila y deja los servicios activos con systemd

Crea un usuario de servicio y una carpeta para los JAR. Ejecuta Maven como `ubuntu`. Copia los JAR con permisos de lectura para el usuario de servicio.

```bash
getent passwd gtics >/dev/null || \
  sudo useradd --system --user-group --home-dir /opt/gtics --shell /usr/sbin/nologin gtics
sudo install -d -m 0755 /opt/gtics/apps

cd "$PROYECTO"
case "$CASO" in
  prestamos)
    mvn -B -f 01_Teoria_Prestamos/pom.xml package &&
      sudo install -m 0644 01_Teoria_Prestamos/target/prestamos-1.0.0.jar /opt/gtics/apps/prestamos.jar
    ;;
  incidencias)
    mvn -B -f 02_Labs_Mesa_Ayuda/pom.xml package &&
      sudo install -m 0644 02_Labs_Mesa_Ayuda/api/target/mesa-api-1.0.0.jar /opt/gtics/apps/mesa-api.jar &&
      sudo install -m 0644 02_Labs_Mesa_Ayuda/portal/target/mesa-portal-1.0.0.jar /opt/gtics/apps/mesa-portal.jar
    ;;
  *) echo 'Define CASO=prestamos o CASO=incidencias' >&2 ;;
esac
ls -l /opt/gtics/apps
```

Espera `BUILD SUCCESS`. Instala una unidad que usa el JAR y el archivo `.env` correspondiente al nombre del servicio.

```bash
sudo tee /etc/systemd/system/gtics@.service >/dev/null <<'UNIT'
[Unit]
Description=Aplicación GTICS %i
Wants=network-online.target
Requires=docker.service
After=network-online.target docker.service
StartLimitIntervalSec=0

[Service]
User=gtics
Group=gtics
WorkingDirectory=/opt/gtics/apps
EnvironmentFile=/etc/gtics/%i.env
EnvironmentFile=-/etc/gtics/%i-https.env
ExecStart=/usr/bin/java -Xms64m -Xmx512m -jar /opt/gtics/apps/%i.jar
Restart=on-failure
RestartSec=5
NoNewPrivileges=yes
PrivateTmp=yes

[Install]
WantedBy=multi-user.target
UNIT

sudo systemctl daemon-reload
if [ "$CASO" = prestamos ]; then
  sudo systemctl enable --now gtics@prestamos
  sudo systemctl status gtics@prestamos --no-pager
else
  sudo systemctl enable --now gtics@mesa-api gtics@mesa-portal
  sudo systemctl status gtics@mesa-api gtics@mesa-portal --no-pager
fi
```

Los servicios seguirán activos al salir de SSH y arrancarán con la instancia. Espera a que los logs indiquen `Started Aplicacion` antes de probar. `active (running)` puede aparecer durante el arranque de Spring.

## 6. Prueba primero dentro de EC2

Usa **solo** el bloque de tu proyecto:

```bash
# Préstamos
sudo journalctl -u gtics@prestamos -n 50 --no-pager
curl -sS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8083/login
curl -sS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8083/api/equipos
```

La página de login debe devolver **200**. La API sin sesión debe devolver **401**.

```bash
# Mesa de ayuda
sudo journalctl -u gtics@mesa-api -u gtics@mesa-portal -n 60 --no-pager
curl -sS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8084/login
curl -sS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8085/api/incidencias
```

Aquí también se espera **200** para el login y **401** en la API interna sin Basic. Al iniciar sesión en el portal, su listado debe cargar, aunque esté vacío. Eso comprueba la conexión portal → API → MySQL.

## 7. Abre la app desde Windows mediante un túnel SSH

Primero, en **Ubuntu (EC2)**, consulta las claves **web** de tu proyecto y cópialas de forma privada. Evita poner su salida en capturas o entregas.

```bash
# Ejecuta solo el del proyecto elegido.
sudo grep '^GTICS_' /etc/gtics/prestamos.env
sudo grep '^GTICS_' /etc/gtics/mesa-portal.env
```

Abre **otra pestaña de PowerShell (Windows)**. Las variables de la primera pestaña no se copian a la nueva. Aquí vuelve a definir tu IP y la ruta a la clave:

```powershell
$IpEc2 = 'REEMPLAZA_CON_LA_IPV4_PUBLICA'
$ClaveEc2 = Join-Path $env:USERPROFILE 'Downloads\gtics-ec2.pem'
$DestinoEc2 = "ubuntu@$IpEc2"
```

En esta pestaña, ejecuta **solo una** de las dos líneas siguientes. Mantén la pestaña abierta. Que el comando se quede esperando sin mostrar otra línea es el comportamiento normal del túnel.

```powershell
# Préstamos
ssh.exe -i $ClaveEc2 -o IdentitiesOnly=yes -N -o ExitOnForwardFailure=yes -L '127.0.0.1:18083:127.0.0.1:8083' $DestinoEc2

# Mesa de ayuda
ssh.exe -i $ClaveEc2 -o IdentitiesOnly=yes -N -o ExitOnForwardFailure=yes -L '127.0.0.1:18084:127.0.0.1:8084' $DestinoEc2
```

Abre la URL de tu proyecto en Edge o Chrome **en Windows**:

| Proyecto | URL | Usuarios web | Prueba |
|---|---|---|---|
| Préstamos | `http://127.0.0.1:18083/prestamos` | `consultora` y `almacen` | Entra con consulta e intenta abrir `/prestamos/nuevo` para comprobar 403. Con almacén, registra y devuelve un préstamo. |
| Mesa de ayuda | `http://127.0.0.1:18084/panel` | `solicitante` y `tecnico` | Registra una incidencia con solicitante. Con técnico, pásala a En atención y comprueba el historial. |

Si el puerto local está ocupado, cambia `18083` o `18084` en el túnel y en la URL. Los puertos remotos `8083` y `8084` siguen siendo los de la aplicación. Para cerrar el túnel pulsa **Ctrl+C** en su pestaña. El servicio permanece activo en EC2.

## 8. Opcional. Publica con dominio y HTTPS

Si necesitas entregar una URL accesible al docente, usa un subdominio tuyo y Caddy como proxy inverso. Completa los pasos anteriores antes de abrir puertos públicos. Trabaja con datos ficticios y comparte las credenciales web por un canal privado.

1. Crea en tu DNS un registro **A** del subdominio hacia la IPv4 pública de EC2. Si necesitas una IP estable al detener y arrancar, puedes asociar una **Elastic IP** y apuntar DNS a ella. Revisa el cargo asociado. Una IPv4 automática puede cambiar después de Stop/Start. [Elastic IP](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/elastic-ip-addresses-eip.html).
2. En el **Security Group** añade **HTTP TCP 80** y **HTTPS TCP 443** desde Internet para el proxy y la emisión de certificados. Mantén SSH limitado a tu IP. Comprueba que el DNS resuelva a la instancia y elimina un registro AAAA obsoleto si no tienes IPv6 operativo. [Grupos de seguridad EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/security-group-rules-reference.html) · [Requisitos de HTTPS en Caddy](https://caddyserver.com/docs/automatic-https).
3. En **Ubuntu (EC2)**, instala Caddy, selecciona el backend y configura el proxy. Sustituye el nombre de ejemplo por tu dominio real.

```bash
sudo apt update
sudo apt install -y caddy

DOMINIO_GTICS='gtics.tu-dominio.pe'
if [ "$CASO" = prestamos ]; then
  SERVICIO_WEB=prestamos
  PUERTO_WEB=8083
else
  SERVICIO_WEB=mesa-portal
  PUERTO_WEB=8084
fi

sudo tee "/etc/gtics/$SERVICIO_WEB-https.env" >/dev/null <<'ENV'
SPRING_APPLICATION_JSON='{"server":{"forward-headers-strategy":"framework","tomcat":{"redirect-context-root":false},"servlet":{"session":{"cookie":{"secure":true}}}}}'
ENV

sudo tee /etc/caddy/Caddyfile >/dev/null <<EOF
$DOMINIO_GTICS {
    reverse_proxy 127.0.0.1:$PUERTO_WEB {
        header_up -Forwarded
        header_up -X-Forwarded-Port
        header_up -X-Forwarded-Prefix
        header_up -X-Forwarded-Ssl
    }
}
EOF

sudo caddy validate --config /etc/caddy/Caddyfile --adapter caddyfile
sudo systemctl restart "gtics@$SERVICIO_WEB"
sudo systemctl enable --now caddy
sudo systemctl reload caddy
sudo journalctl -u caddy -n 50 --no-pager
```

Caddy termina TLS y reenvía al puerto privado. Spring Boot 3.3 procesa los encabezados del proxy y marca la cookie como `Secure`. Si APT no encuentra Caddy, usa su repositorio oficial para Debian/Ubuntu y vuelve al bloque de configuración. Tras este cambio, inicia sesión usando la URL **HTTPS** del dominio. [Instalación de Caddy](https://caddyserver.com/docs/install) · [Proxy inverso](https://caddyserver.com/docs/caddyfile/directives/reverse_proxy) · [Spring Boot 3.3 detrás de un proxy](https://docs.spring.io/spring-boot/3.3/how-to/webserver.html#howto.webserver.use-behind-a-proxy).

Desde tu navegador en Windows prueba `https://gtics.tu-dominio.pe/prestamos` o `https://gtics.tu-dominio.pe/panel`. Comprueba el certificado, el inicio de sesión y una operación de escritura. En Mesa de ayuda, la API `8085` sigue privada y la página es el punto de entrada.

Para verificar la publicación desde **PowerShell (Windows)**, sustituye el dominio por el tuyo. Un `200` al consultar `/login` indica que la página respondió por HTTPS.

```powershell
Resolve-DnsName 'gtics.tu-dominio.pe' -Type A
curl.exe -sS -o NUL -w "%{http_code}\n" 'https://gtics.tu-dominio.pe/login'
```

## 9. Actualiza, diagnostica y guarda una copia

**Actualización.** Conserva `/etc/gtics`, el volumen MySQL y la elección de proyecto. Para una versión nueva, sube el ZIP, extrae el código en otra carpeta, aplica el cambio de login de la sección 4 y vuelve a ejecutar la compilación de la sección 5. Reinicia los servicios de esa aplicación para cargar los JAR nuevos. Si cambia el esquema, prepara una migración antes de actualizar: `CREATE TABLE IF NOT EXISTS` solo crea tablas faltantes.

| Síntoma | Qué revisar |
|---|---|
| SSH agota el tiempo | IPv4, estado de EC2, subred y regla TCP 22 para tu IP actual. |
| Maven no descarga dependencias | Salida a Internet y DNS, y `mvn -v` con Java 17. |
| MySQL no queda saludable | `sudo docker compose -f /opt/gtics/mysql/compose.yaml logs --tail=80 mysql`. Confirma puerto libre con `sudo ss -lntp`. Si hay un volumen anterior, revisa que las claves coincidan. |
| Java termina al iniciar | `journalctl -u gtics@prestamos` o los logs de ambos servicios de mesa. Comprueba JAR, `DB_URL`, usuario y clave en el archivo de entorno. |
| El portal de mesa abre, pero el listado devuelve 502 | Revisa que `gtics@mesa-api` escuche en `127.0.0.1:8085` y que `API_BASE_URL` y las dos claves Basic coincidan en API y portal. |
| El sitio público da 502 | Verifica primero el `/login` del servicio local, luego el puerto en Caddy y sus logs. |
| Falla el certificado o el login público | Comprueba DNS, puertos 80/443, URL HTTPS y cookies del navegador. |

**Copia de MySQL desde EC2.** Genera un archivo comprimido, compruébalo y descárgalo a otro lugar protegido antes de terminar la instancia.

```bash
umask 077
mkdir -p ~/copias-gtics
set -o pipefail
COPIA_GTICS="$HOME/copias-gtics/gtics-$(date +%F-%H%M%S).sql.gz"

sudo docker compose -f /opt/gtics/mysql/compose.yaml exec -T mysql sh -c \
  'MYSQL_PWD="$MYSQL_PASSWORD" mysqldump -h 127.0.0.1 -u "$MYSQL_USER" \
   --single-transaction --no-tablespaces --set-gtid-purged=OFF "$MYSQL_DATABASE"' \
  | gzip > "$COPIA_GTICS"
gzip -t "$COPIA_GTICS" && ls -lh "$COPIA_GTICS"
```

Para descargarla, vuelve a **PowerShell (Windows)**. Si estás en la consola Ubuntu, escribe `exit` para regresar a PowerShell. Usa las variables de la sección 2. Sustituye el nombre por el que imprimió `ls` en EC2.

```powershell
$NombreCopia = 'gtics-AAAA-MM-DD-HHMMSS.sql.gz'
$Descargas = Join-Path $env:USERPROFILE 'Downloads'
scp.exe -i $ClaveEc2 -o IdentitiesOnly=yes "${DestinoEc2}:copias-gtics/$NombreCopia" $Descargas
if ($LASTEXITCODE -ne 0) { throw 'La descarga de la copia falló.' }
Get-Item -LiteralPath (Join-Path $Descargas $NombreCopia)
```

**Cuando termines la práctica.** Usa **Stop instance** si vas a retomarla. La instancia deja de consumir cómputo mientras está detenida, pero EBS y otros recursos pueden seguir generando cargos. Si decides **Terminate**, respalda primero: el volumen raíz puede borrarse al terminar, junto con el volumen Docker que vive allí. Si reservaste una Elastic IP y ya no la necesitas, desasóciala y libérala. [Detener e iniciar EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/Stop_Start.html) · [Elastic IP y cargos](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/elastic-ip-addresses-eip.html).
