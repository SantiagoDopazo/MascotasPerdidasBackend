# MascotasPerdidas

Es una aplicación web que tiene como objetivo facilitar la búsqueda de perros y gatos perdidos, conectando a personas que buscan a sus mascotas con aquellas que encontraron o avistaron animales.

La plataforma funcionará como una red social donde los usuarios podrán publicar mascotas perdidas o encontradas, consultar publicaciones de otras personas y colaborar para reunir a los animales con sus dueños.

## Entorno del backend

Java 17, Spring Boot 3.5.16, Maven, PostgreSQL 17, Spring Data JPA,
Bean Validation y Actuator.

### Correo de confirmación en Render

La imagen Docker carga el perfil `render`, que configura Gmail y el enlace al
frontend público. En **Environment** del backend, guardá la contraseña de
aplicación de Gmail en `SPRING_MAIL_PASSWORD`. Es la única variable de correo
necesaria. El remitente y el enlace están en
[`application-render.properties`](src/main/resources/application-render.properties).

### 1. Instalar las dependencias

Se necesita **JDK 17**, **PostgreSQL 17**, **Git** y **GNU Make**.
No hace falta instalar Maven: el repositorio incluye Maven Wrapper. La primera
ejecución requiere Internet para descargar Maven y las dependencias Java.

#### Windows

- Instalar un [JDK 17](https://adoptium.net/temurin/releases/?version=17), agregarlo
  al PATH y configurar `JAVA_HOME` con la carpeta del JDK.
- Instalar [PostgreSQL 17](https://www.postgresql.org/download/windows/), guardar
  la contraseña elegida para `postgres` y mantener iniciado el servicio.
- Instalar [Git](https://git-scm.com/downloads). Se puede trabajar desde Git Bash
  o PowerShell en la terminal de VS Code.
- Instalar GNU Make y agregarlo al PATH para ejecutar los comandos del proyecto.

#### macOS

Con [Homebrew](https://brew.sh/) instalado:

```sh
brew install openjdk@17 postgresql@17 git
sudo ln -sfn "$(brew --prefix openjdk@17)/libexec/openjdk.jdk" /Library/Java/JavaVirtualMachines/openjdk-17.jdk
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$(brew --prefix postgresql@17)/bin:$PATH"
brew services start postgresql@17
```

Agregar las líneas `export` a `~/.zshrc` para conservarlas al abrir otra terminal.
Si no está disponible `make`, instalar las herramientas de desarrollo con
`xcode-select --install`.

Referencias: [JDK 17 en Homebrew](https://formulae.brew.sh/formula/openjdk@17) y
[PostgreSQL 17 en Homebrew](https://formulae.brew.sh/formula/postgresql@17).

#### Ubuntu

```sh
sudo apt update
sudo apt install openjdk-17-jdk git make unzip
```

Para disponer de PostgreSQL 17, configurar el repositorio oficial:

```sh
sudo apt install postgresql-common
sudo /usr/share/postgresql-common/pgdg/apt.postgresql.org.sh
sudo apt update
sudo apt install postgresql-17 postgresql-client-17
sudo systemctl enable --now postgresql
```

Referencia: [instalación oficial para Ubuntu](https://www.postgresql.org/download/linux/ubuntu/).

En cualquier sistema, verificar:

```sh
java -version
javac -version
make --version
```

Los comandos de Java deben indicar Java 17 y `make` debe mostrar su versión.
VS Code e IntelliJ son opcionales; pgAdmin y DBeaver
permiten administrar la base.

### 2. Descargar el proyecto

```sh
git clone https://github.com/SantiagoDopazo/MascotasPerdidasBackend.git
cd MascotasPerdidasBackend
```

Todos los comandos siguientes se ejecutan desde esta carpeta.

### 3. Crear la base local

En pgAdmin, conectarse a `localhost:5432` como `postgres`, seleccionar la base
`postgres` y abrir **Tools → Query Tool**. Elegir una contraseña local para el
usuario de la aplicación. Ejecutar cada sentencia por separado con Auto-commit
activado, reemplazando `TU_PASSWORD_LOCAL`:

```sql
CREATE ROLE mascotas_app LOGIN PASSWORD 'TU_PASSWORD_LOCAL';
CREATE DATABASE mascotas_perdidas OWNER mascotas_app;
```

La creación de la base debe ejecutarse fuera de una transacción.

Como alternativa, crear la base desde la terminal con el script incluido.
En **Windows**, con `psql` disponible en el PATH:

```sh
psql -h localhost -p 5432 -U postgres -d postgres -v ON_ERROR_STOP=1 -f database/setup.sql
```

En **Ubuntu**, usar la autenticación local del usuario del sistema `postgres`:

```sh
sudo -u postgres psql -d postgres -v ON_ERROR_STOP=1 -f - < database/setup.sql
```

En **macOS con Homebrew**, el administrador inicial suele ser el usuario de macOS:

```sh
psql -d postgres -v ON_ERROR_STOP=1 -f database/setup.sql
```

Si PostgreSQL se instaló con otro método, usar su usuario administrador.
El script pide la nueva contraseña de `mascotas_app` dos veces; no se muestra
mientras se escribe. Está pensado para una instalación nueva; no repetirlo si el
usuario y la base ya existen. En Windows, si `psql` no está en el PATH, usar pgAdmin
o el ejecutable de `C:\Program Files\PostgreSQL\17\bin`.

Si ya existe una base y un usuario propios, usar esos datos y omitir la creación.
También se puede conectar con `postgres` en el entorno local, configurando ese
usuario y su contraseña en el paso siguiente.

### 4. Configurar las credenciales

```sh
make setup
```

Crea `config/application-local.properties` sin sobrescribir un archivo existente.

Editar `config/application-local.properties` con la URL, usuario y contraseña reales:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mascotas_perdidas
spring.datasource.username=mascotas_app
spring.datasource.password=TU_PASSWORD_LOCAL
```

La contraseña debe coincidir con la elegida al crear el usuario en el paso anterior.
Este archivo está ignorado por Git. Spring carga automáticamente la configuración
de `config/` al iniciar desde la raíz con el perfil `local`.

Como alternativa al archivo local, se pueden usar las variables `DB_URL`,
`DB_USERNAME`, `DB_PASSWORD` y `SERVER_PORT`. Si el archivo local define las
propiedades de la conexión, esas propiedades reemplazan los valores del archivo
base; para usar las variables, quitar del archivo local las propiedades de conexión.
Spring Boot no carga archivos `.env` automáticamente.

#### Bases existentes con dos historiales de reportes

La secuencia del proyecto crea `reports` en V1 y agrega `resolved_at` y
`resolved_by` en V10. Una base nueva y una base que ya registró esa secuencia
pueden arrancar normalmente. Para identificar el historial de una instalación:

```sql
SELECT version, script, checksum, success
FROM flyway_schema_history
WHERE version IN ('1', '10')
ORDER BY installed_rank;
```

La V1 original tiene checksum `1458887449` y V10 tiene `1142210753`.
El commit `4481c2b` también circuló con ambas columnas incluidas en V1
(checksum `1811254318`). **Sólo para esa variante**, antes de desplegar:

1. Respaldar la base y comprobar que `reports.resolved_at` es `timestamptz`
   y `reports.resolved_by` es `bigint`, ambos anulables, con la referencia de
   `resolved_by` a `users(id) ON DELETE SET NULL`.
2. Desde la raíz de esta versión del repo, configurar la CLI de Flyway con
   `FLYWAY_URL` (JDBC), `FLYWAY_USER` y `FLYWAY_PASSWORD` para la misma base
   y esquema que usa el backend. Ejecutar
   `flyway -locations=filesystem:src/main/resources/db/migration validate`.
   Continuar únicamente si la única discrepancia de una migración aplicada es
   el checksum conocido de V1 y las pendientes corresponden a archivos de esta versión.
3. Con las instancias del backend detenidas, ejecutar:

   ```sh
   flyway -locations=filesystem:src/main/resources/db/migration repair
   flyway -locations=filesystem:src/main/resources/db/migration -outOfOrder=true migrate
   flyway -locations=filesystem:src/main/resources/db/migration validate
   ```

El primer comando alinea el historial. El segundo permite registrar la V10
pendiente incluso si ya se aplicaron versiones posteriores. V10 conserva las
columnas y sus datos si ya existen. El arranque habitual mantiene la validación
de Flyway y su orden normal.

### 5. Verificar y ejecutar el servidor

Desde la raíz del proyecto (Windows, macOS o Linux):

```sh
make test
make start
```

`make test` ejecuta `SELECT 1` contra PostgreSQL real para verificar la conexión.
Requiere la base creada y las credenciales configuradas. `make start` inicia el
backend con el perfil `local`. Make usa el Maven Wrapper incluido en el repositorio.

Con la aplicación en ejecución, abrir `http://localhost:8080/health`.
Este endpoint responde HTTP 200 con `{"status":"UP"}` cuando el backend está
encendido; no consulta la base de datos.

Para comprobar también la conexión a PostgreSQL, abrir
`http://localhost:8080/actuator/health`, o consultar desde PowerShell:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health | ConvertTo-Json -Depth 5
```

Debe devolver `status: UP` y, con el perfil local, `components.db.status: UP`.
En Git Bash, macOS o Linux se puede consultar con
`curl http://localhost:8080/actuator/health`.
El backend usa el puerto 8080 y PostgreSQL el 5432 por defecto.
Si falla la autenticación, revisar usuario y contraseña; si se rechaza la conexión,
revisar que PostgreSQL esté iniciado y que la URL tenga el puerto correcto.

### Probar la aplicación con varias cuentas

Ejecutar `make seed` para cargar cinco cuentas confirmadas con la clave local `pets1234`.
Juli tiene cuatro avisos y las demás cuentas tienen tres cada una.
De los 16 avisos con 38 fotos, 14 son públicos.
Al repetir el comando se reponen los avisos de la demo y su actividad. Cada aviso se identifica
por sus fotos originales. Si las reemplazás todas, la próxima carga conserva tu versión y crea
otro aviso con las fotos de la demo. Si un correo ya pertenece a una cuenta con otros datos
de acceso, la operación se cancela sin modificarla.

**`make seed-reset` borra todas las cuentas, registros pendientes, avisos y actividad de la app**
antes de cargar la demo. Conserva el catálogo territorial. Hacer un respaldo antes de usarlo.
Ambos comandos requieren `mascotas_perdidas` en `localhost:5432`.

| Cuenta | Qué probar |
| --- | --- |
| `santiago.dopazo@pets.com` | Administrador. En **Administración → Reportes** hay dos pendientes sobre **Olavo** y uno sobre **Coco**. También puede administrar zonas. |
| `melina@pets.com` | **Nagini** tiene contacto público, comentarios, un avistamiento y un chat con Juli. **Freya** ya volvió a casa y conserva su conversación. |
| `juli@pets.com` | Tiene un mensaje sin leer de Melina. Puede responder, consultar **Gata gris en Almagro** y ver las tres fotos de **Rocco**, perdido cerca de Parque Centenario en Caballito. |
| `aylen@pets.com` | Tiene la bandeja vacía. Puede editar o cerrar **Lara**, cuyo contacto requiere iniciar sesión, y ver **Aria** retirada por moderación. |
| `gaston@pets.com` | Publicó **Perrita en Caballito** y **Chimuelo**, perdido hace más de un mes. Puede consultar el chat de **Freya**. |

Para probar **Ver similares**, iniciar el backend con `make start`. En otra terminal, desde
`pet-identification` con su entorno virtual activo y los modelos instalados, ejecutar
`python -m uvicorn Controller.api:app --app-dir src`. Esperar a que se procesen las fotos.
Buscar **Nagini** y **Gata gris en Almagro**, o **Fiona** y **Perrita en Caballito**.
Cada par usa fotos distintas de la misma mascota en avisos de pérdida y hallazgo de dos personas.
**Ringo** permite probar el caso en que el modelo local no detecta una mascota.
Las situaciones, los datos de contacto y las ubicaciones son de demostración.

### Comandos habituales

| Comando | Acción |
| --- | --- |
| `make setup` | Copiar la plantilla de configuración si aún no existe |
| `make start` | Iniciar el backend en el puerto 8080 |
| `make test` | Ejecutar los tests contra PostgreSQL local |
| `make seed` | Reponer los escenarios de prueba en `mascotas_perdidas` de localhost:5432 |
| `make seed-reset` | Reemplazar todas las cuentas y la actividad local por la demo conservando el catálogo territorial |
| `make build` | Ejecutar tests y generar `target/mascotas-perdidas-backend-0.0.1-SNAPSHOT.jar` |
| `make help` | Mostrar los comandos disponibles |

La terminal queda ocupada mientras el backend está iniciado. Detenerlo con
`Ctrl + C`. En Windows, si pregunta si se desea terminar el trabajo por lotes,
responder `S`.

Si el puerto 8080 está ocupado, detener la otra aplicación o agregar
`server.port=8081` a `config/application-local.properties` y consultar el nuevo puerto.
Si aparece `make: command not found`, instalar GNU Make y revisar el PATH.
Si aparece `java: command not found`, revisar la instalación del JDK y el PATH.
Las tablas del dominio se agregarán cuando se implementen las funcionalidades.

### Criterios de diseño

La clase principal está en el paquete `mascotasperdidas`. A medida que se
implementen funcionalidades, separar dominio, casos de uso, persistencia y API.
JPA permite incorporar repositorios e inyección de dependencias; los patrones del
dominio se elegirán según las reglas de negocio del TP.

Hibernate valida el esquema (`ddl-auto=validate`). Por ahora no se crean tablas
del dominio automáticamente; la gestión del esquema se definirá al implementar
las primeras entidades.

## Funcionalidades principales

- COMPELTAR

## Equipo

*
*
*
*
* Santiago Agustin Dopazo

**Materia:** Diseño de Sistemas
**Año:** 2026
