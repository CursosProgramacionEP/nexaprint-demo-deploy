
# Manual de Instalación y Configuración — NexaPrint

## 1. Introducción

Este documento describe los requisitos y los pasos necesarios para instalar, configurar y ejecutar NexaPrint en un entorno local de desarrollo.

El sistema está compuesto por un backend desarrollado con Java y Spring Boot, un frontend web y una base de datos PostgreSQL.

## 2. Requisitos previos

Antes de comenzar, es necesario instalar las siguientes herramientas:

| Herramienta | Versión o requisito | Enlace oficial |
|---|---|---|
| Java JDK | 21 | [Descargar Java](https://www.oracle.com/java/technologies/downloads/) |
| Node.js | Versión compatible con el proyecto | [Descargar Node.js](https://nodejs.org/) |
| npm | Incluido con Node.js | [Documentación de npm](https://www.npmjs.com/) |
| PostgreSQL | Versión compatible con el proyecto | [Descargar PostgreSQL](https://www.postgresql.org/) |
| Git | Versión estable | [Descargar Git](https://git-scm.com/) |

Se recomienda utilizar IntelliJ IDEA para el backend y Visual Studio Code para el frontend.

### 2.1. Verificar las instalaciones

Abre una terminal y ejecuta los siguientes comandos:

```bash
java -version
node -v
npm -v
git --version
```

Comprueba que Java corresponda a la versión requerida y que los demás comandos se ejecuten correctamente.

También verifica que el servidor PostgreSQL esté iniciado y disponible.

## 3. Descargar el proyecto

### 3.1. Clonar el repositorio

Ejecuta el siguiente comando desde una terminal:

```bash
git clone https://github.com/CursosProgramacionEP/nexaprint-demo-deploy.git
```

### 3.2. Ingresar a la carpeta del proyecto

```bash
cd nexaprint-demo-deploy
```

## 4. Configurar la base de datos

NexaPrint utiliza PostgreSQL para almacenar la información del sistema.

### 4.1. Crear la base de datos

Abre pgAdmin o una consola de PostgreSQL y ejecuta:

```sql
CREATE DATABASE nexaprint_db;
```

Si la base de datos ya existe, no es necesario crearla nuevamente.

### 4.2. Configurar las credenciales

Localiza el archivo de configuración del backend, normalmente ubicado en:

`backend/src/main/resources/application.properties`

Configura los datos de conexión según tu instalación de PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/nexaprint_db
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_CONTRASEÑA
```

Reemplaza `TU_USUARIO` y `TU_CONTRASEÑA` por las credenciales correspondientes a tu entorno.

**Importante:** no publiques contraseñas reales en GitHub. Si el proyecto utiliza variables de entorno o perfiles de configuración, conserva el mecanismo establecido por el repositorio.

## 5. Configurar y ejecutar el backend

### 5.1. Ingresar a la carpeta del backend

Desde la raíz del proyecto, ejecuta:

```bash
cd backend
```

### 5.2. Revisar la configuración

Verifica que el archivo de configuración contenga los parámetros necesarios para la conexión a PostgreSQL y el puerto del servidor.

Si corresponde a la configuración existente, comprueba los siguientes valores:

```properties
server.port=8081
spring.jpa.hibernate.ddl-auto=update
```

No elimines otras propiedades relacionadas con JPA, autenticación, JWT o seguridad.

### 5.3. Ejecutar el backend

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux o macOS:**

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Si el proyecto no incluye Maven Wrapper, instala Maven y ejecuta:

```bash
mvn spring-boot:run
```

Espera hasta que Spring Boot indique que la aplicación se ha iniciado correctamente.

Con la configuración indicada, el backend estará disponible en:

http://localhost:8081

Mantén esta terminal abierta mientras utilizas el sistema.

## 6. Configurar y ejecutar el frontend

### 6.1. Abrir una segunda terminal

Desde la raíz del repositorio, ingresa a la carpeta del frontend:

```bash
cd frontend
```

Si abriste una terminal nueva, primero ingresa a la carpeta raíz del proyecto.

### 6.2. Instalar las dependencias

Ejecuta:

```bash
npm install
```

Este comando instala las dependencias declaradas en `package.json`.

Si el proyecto incluye un `package-lock.json` actualizado, también puedes utilizar:

```bash
npm ci
```

### 6.3. Configurar la URL del backend

Crea un archivo `.env` en la raíz del frontend, al mismo nivel que `package.json`, si todavía no existe.

Agrega la siguiente variable:

```env
VITE_API_URL=http://localhost:8081/api
```

Esta configuración supone que el frontend utiliza el prefijo `/api`. Verifica que coincida con las rutas reales del backend.

**Importante:** no incluyas contraseñas, tokens ni otros secretos en variables `VITE_*`, ya que sus valores pueden quedar expuestos al navegador.

### 6.4. Ejecutar el frontend

Ejecuta:

```bash
npm run dev
```

Vite mostrará la dirección local donde se encuentra disponible la aplicación. Con la configuración habitual, será:

http://localhost:5173

Si aparece otro puerto en la terminal, utiliza la dirección indicada por Vite.

## 7. Verificar el funcionamiento

Antes de utilizar NexaPrint, comprueba los siguientes puntos:

- [ ] PostgreSQL está iniciado.
- [ ] La base de datos `nexaprint_db` existe.
- [ ] Las credenciales de conexión son correctas.
- [ ] El backend inicia sin errores.
- [ ] Las dependencias del frontend se instalan correctamente.
- [ ] La variable `VITE_API_URL` apunta a la dirección correcta.
- [ ] El frontend puede comunicarse con el backend.

Para acceder al sistema, abre la siguiente dirección en tu navegador:

http://localhost:5173

El backend y el frontend deben permanecer ejecutándose en sus respectivas terminales.

## 8. Solución de problemas frecuentes

### 8.1. Error de conexión con PostgreSQL

**Posibles causas:**

- El servidor PostgreSQL está detenido.
- El nombre de la base de datos es incorrecto.
- Las credenciales no son válidas.
- El puerto configurado no coincide con el servidor.

**Solución:** verifica el estado de PostgreSQL y revisa las propiedades de conexión del backend.

### 8.2. Error de Java o versión incompatible

**Posible causa:** el proyecto requiere una versión de Java distinta de la instalada o utilizada por Maven.

**Solución:** ejecuta `java -version` y comprueba la configuración de Java utilizada por tu IDE y Maven.

### 8.3. El comando Maven no funciona

**Posibles causas:**

- No se encuentra Maven Wrapper.
- El comando o la ruta son incorrectos.
- Faltan permisos de ejecución en Linux o macOS.

**Solución:** verifica que los archivos `mvnw` y `mvnw.cmd` existan en el backend y utiliza el comando correspondiente al sistema operativo.

### 8.4. El frontend no puede conectarse al backend

**Posibles causas:**

- `VITE_API_URL` contiene una dirección incorrecta.
- El backend no está iniciado.
- Las rutas de la API no coinciden.
- Existe un problema de configuración CORS.

**Solución:** revisa la variable de entorno, la consola del navegador y los registros del backend. Después de modificar `.env`, reinicia Vite.

### 8.5. El puerto ya está ocupado

Si el puerto 8081 o 5173 está siendo utilizado por otro proceso, identifica la aplicación que lo ocupa y ajusta la configuración correspondiente cuando sea necesario.

### 8.6. Error al iniciar sesión o utilizar funciones protegidas

Comprueba que el backend tenga configuradas correctamente las propiedades de seguridad y autenticación.

Si el proyecto utiliza JWT, verifica que sus parámetros estén configurados según el entorno de ejecución.

## 9. Seguridad y buenas prácticas

- No subas contraseñas, tokens JWT ni claves privadas al repositorio.
- Mantén los archivos `.env` locales fuera del control de versiones cuando contengan información sensible.
- Utiliza archivos de ejemplo sin secretos para documentar las variables necesarias.
- No modifiques las configuraciones de seguridad sin comprender sus efectos.
- Evita utilizar datos reales o sensibles en entornos de prueba.
- Revisa los archivos ignorados por Git antes de publicar cambios.

## 10. Documentación complementaria

Para ampliar la información sobre NexaPrint, consulta los documentos disponibles en la carpeta `docs/`, cuando estén presentes:

- Diagramas BPMN.
- Diseño lógico y físico de la base de datos.
- Matriz de cobertura de requerimientos.
- Análisis de pantallas y reportes.
- Manual de usuario.
- Documentación técnica.
- Pruebas e integración continua.

La disponibilidad y ubicación de cada documento dependen de los archivos incluidos en el repositorio.

---
