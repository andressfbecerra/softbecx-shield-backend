# SoftBecX Shield — Backend

API REST de ciberseguridad empresarial desarrollada con Java y Spring Boot, conectada a MySQL. Forma parte de la plataforma SoftBecX Shield y permite administrar usuarios, incidentes, análisis de riesgo, evidencias y recomendaciones para apoyar la detección y prevención de fraudes digitales.

**Eslogan:** Inteligencia que protege tu mundo digital.

## Tecnologías

- Java 17.
- Spring Boot 4.1.2.
- Spring WebMVC.
- Spring Data JPA.
- Hibernate.
- MySQL 8.
- Maven.
- Spring Security.
- JWT (JSON Web Token).
- Spring Security Crypto y BCrypt.
- Spring Validation.
- Lombok.

## Arquitectura

El backend está organizado mediante una arquitectura por capas:

- **Controller:** recibe las solicitudes HTTP y expone los endpoints REST.
- **Service:** implementa la lógica de negocio.
- **Repository:** gestiona el acceso y la persistencia de datos.
- **Model:** representa las entidades de la base de datos.
- **DTO:** define los objetos utilizados para recibir y responder información.
- **Config:** centraliza la configuración de seguridad, JWT y contraseñas.
- **Exception:** gestiona las excepciones y respuestas de error.

## Requisitos

- JDK 17.
- MySQL 8 en ejecución.
- Base de datos `softbecx_shield`.
- Maven Wrapper incluido en el proyecto.
- Docker y Docker Compose (para ejecución contenerizada).
- NetBeans u otro IDE compatible (opcional).

La base de datos debe contar con las tablas compatibles con las entidades del proyecto.

Hibernate utiliza `ddl-auto=validate`, por lo que verifica la correspondencia entre las entidades y las tablas existentes, sin crearlas ni modificarlas automáticamente.

## Configuración local

### 1. Verificar Java

```powershell
java -version
```

### 2. Configurar las variables de entorno

En PowerShell, configura las variables correspondientes a tu instancia local de MySQL:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/softbecx_shield"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="TU_CONTRASEÑA_LOCAL_DE_MYSQL"
```

Para crear el primer administrador, también se requieren:

```powershell
$env:ADMIN_NOMBRE="Nombre"
$env:ADMIN_APELLIDO="Apellido"
$env:ADMIN_CORREO="admin@ejemplo.com"
$env:ADMIN_PASSWORD="CONTRASEÑA_SEGURA_DE_12_CARACTERES_O_MAS"
```

La variable `JWT_SECRET` debe contener una clave Base64 que, una vez decodificada, tenga al menos 32 bytes.

La variable `PORT` es opcional y utiliza `8080` como valor predeterminado.

**Importante:** reemplaza los valores de ejemplo por los correspondientes a tu entorno. No publiques contraseñas, claves JWT ni credenciales reales en GitHub.

Las variables deben configurarse en la misma sesión de PowerShell desde la que se ejecuta Spring Boot.

### 3. Compilar el proyecto

```powershell
.\mvnw.cmd clean compile
```

### 4. Ejecutar las pruebas

```powershell
.\mvnw.cmd test
```

### 5. Iniciar el backend

```powershell
.\mvnw.cmd spring-boot:run
```

La API estará disponible en:

`http://localhost:8080`

## Autenticación y seguridad

El backend utiliza Spring Security y autenticación mediante tokens JWT.

El proceso de autenticación funciona de la siguiente manera:

1. El usuario envía su correo y contraseña al endpoint de inicio de sesión.
2. El backend verifica las credenciales.
3. Si son correctas, genera un token JWT.
4. El cliente utiliza el token en las solicitudes protegidas mediante la cabecera `Authorization: Bearer`.
5. Spring Security valida el token y controla el acceso según el rol y los permisos correspondientes.

El token tiene una duración de 15 minutos.

Las contraseñas se almacenan mediante BCrypt y no se guardan como texto plano.

Los recursos protegidos requieren autenticación. El endpoint de inicio de sesión está disponible sin autenticación previa.

### Roles y permisos

- **ADMIN:** dispone de permisos administrativos para gestionar usuarios y realizar operaciones administrativas sobre análisis de riesgo.
- **Usuario autenticado:** puede acceder a las operaciones permitidas sobre sus propios incidentes y los recursos relacionados, de acuerdo con las restricciones implementadas.

La creación de cuentas de clientes está restringida a administradores.

## Endpoints disponibles

Todos los endpoints utilizan el prefijo `/api`, excepto que se indique lo contrario.

### Autenticación

| Método | Ruta | Descripción | Respuesta exitosa |
|---|---|---|---|
| `POST` | `/api/auth/login` | Inicia sesión y genera un JWT | `200 OK` |

### Usuarios

Ruta base: `/api/usuarios`.

Todas estas operaciones requieren rol `ADMIN`.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/usuarios` | Lista los usuarios |
| `GET` | `/api/usuarios/{id}` | Consulta un usuario |
| `POST` | `/api/usuarios` | Registra un usuario |
| `PUT` | `/api/usuarios/{id}` | Actualiza un usuario |
| `DELETE` | `/api/usuarios/{id}` | Elimina un usuario |

### Incidentes

Ruta base: `/api/incidentes`.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/incidentes` | Lista los incidentes permitidos para el usuario |
| `GET` | `/api/incidentes/{id}` | Consulta un incidente |
| `POST` | `/api/incidentes` | Registra un incidente |
| `PUT` | `/api/incidentes/{id}` | Actualiza un incidente |
| `DELETE` | `/api/incidentes/{id}` | Elimina un incidente cuando no tiene registros relacionados |

Las operaciones están sujetas a las restricciones de acceso y propiedad correspondientes.

Un incidente relacionado con análisis, evidencias o recomendaciones no puede eliminarse, para conservar la integridad del historial. En ese caso, la API responde con `409 Conflict`.

### Análisis de riesgo

Ruta base: `/api/analisis-riesgo`.

| Método | Ruta | Descripción | Permisos |
|---|---|---|---|
| `GET` | `/api/analisis-riesgo` | Lista los análisis permitidos | Usuario autenticado |
| `GET` | `/api/analisis-riesgo/{id}` | Consulta un análisis | Usuario autenticado |
| `POST` | `/api/analisis-riesgo` | Registra manualmente un análisis | ADMIN |
| `POST` | `/api/analisis-riesgo/incidente/{id}` | Ejecuta el análisis automático de un incidente | Propietario del incidente o ADMIN |
| `PUT` | `/api/analisis-riesgo/{id}` | Actualiza un análisis | ADMIN |
| `DELETE` | `/api/analisis-riesgo/{id}` | Elimina un análisis | ADMIN |

El análisis automático utiliza un motor de reglas que evalúa señales sospechosas presentes en la información del incidente.

El sistema calcula un puntaje de riesgo, determina un nivel y genera recomendaciones relacionadas con las señales detectadas.

### Evidencias

Ruta base: `/api/evidencias`.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/evidencias` | Consulta las evidencias permitidas |
| `GET` | `/api/evidencias/{id}` | Consulta una evidencia |
| `POST` | `/api/evidencias` | Registra una evidencia |
| `PUT` | `/api/evidencias/{id}` | Actualiza una evidencia |
| `DELETE` | `/api/evidencias/{id}` | Elimina una evidencia |

El acceso está sujeto a las restricciones de seguridad y propiedad implementadas en el servicio.

### Recomendaciones

Ruta base: `/api/recomendaciones`.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/recomendaciones` | Consulta las recomendaciones permitidas |
| `GET` | `/api/recomendaciones/{id}` | Consulta una recomendación |
| `POST` | `/api/recomendaciones` | Registra una recomendación |
| `PUT` | `/api/recomendaciones/{id}` | Actualiza una recomendación |
| `DELETE` | `/api/recomendaciones/{id}` | Elimina una recomendación |

El acceso está sujeto a las restricciones de seguridad y propiedad implementadas en el servicio.

## Motor de análisis de riesgo

El proyecto incorpora un motor de reglas (`MotorReglasService`) que examina el título, la descripción y el tipo de incidente para identificar señales relacionadas con posibles fraudes digitales.

Entre las señales evaluadas se encuentran:

- Phishing y enlaces sospechosos.
- Mensajes con carácter urgente.
- Solicitudes de información confidencial o credenciales.
- Remitentes desconocidos.
- Intentos de acceso no reconocidos.
- Suplantación de identidad.
- Archivos sospechosos o posibles programas maliciosos.

El motor calcula un puntaje de riesgo entre 0 y 100 y clasifica el resultado en tres niveles:

| Nivel | Puntaje |
|---|---|
| BAJO | Menor de 50 |
| MEDIO | Desde 50 hasta menos de 80 |
| ALTO | Desde 80 hasta 100 |

A partir de las señales identificadas, `GeneradorRecomendacionesService` produce recomendaciones preventivas asociadas al análisis.

## Respuestas y manejo de errores

La API utiliza códigos HTTP para comunicar los resultados de las solicitudes:

| Código | Descripción |
|---|---|
| `200 OK` | Solicitud procesada correctamente |
| `201 Created` | Registro creado |
| `204 No Content` | Operación completada sin contenido |
| `400 Bad Request` | Datos incorrectos o validación fallida |
| `401 Unauthorized` | Falta autenticación válida |
| `403 Forbidden` | Acceso no autorizado por permisos |
| `404 Not Found` | Recurso no encontrado |
| `409 Conflict` | Conflicto con los datos o restricciones de integridad |
| `500 Internal Server Error` | Error interno del servidor |

Las excepciones se gestionan mediante `GlobalExceptionHandler`, que centraliza el tratamiento de errores y genera respuestas JSON.

## Estructura principal

```text
src/
├── main/
│   ├── java/com/sofbecxshield/softbecx/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── service/
│   │   └── SoftbecxApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/sofbecxshield/softbecx/
        └── SoftbecxApplicationTests.java
```

## Pruebas

El proyecto incluye una clase de pruebas automatizadas:

`SoftbecxApplicationTests.java`

Ubicación:

`src/test/java/com/sofbecxshield/softbecx/SoftbecxApplicationTests.java`

Para ejecutar las pruebas mediante Maven:

```powershell
.\mvnw.cmd test
```

## Ejecución con Docker

El backend incluye un `Dockerfile` para construir y ejecutar la aplicación en un contenedor.

SoftBecX Shield también cuenta con una configuración Docker Compose en el directorio raíz del proyecto, que permite ejecutar conjuntamente:

- Frontend React.
- Backend Spring Boot.
- Base de datos MySQL.

Desde la carpeta raíz que contiene `docker-compose.yml` y `.env`, ejecuta:

```powershell
docker compose up --build -d
```

Para consultar el estado de los contenedores:

```powershell
docker compose ps
```

Para detener los servicios sin eliminar los datos persistentes:

```powershell
docker compose down
```

La base de datos utiliza un volumen Docker para conservar la información entre ejecuciones.

## Despliegue

La arquitectura de producción utiliza los siguientes servicios:

- **Render:** alojamiento del backend Spring Boot.
- **Railway:** alojamiento de la base de datos MySQL.
- **Vercel:** alojamiento del frontend React.

La conexión entre los servicios se configura mediante variables de entorno en las respectivas plataformas.

## Repositorio

GitHub:

https://github.com/andressfbecerra/softbecx-shield-backend

---

**SoftBecX Shield — Inteligencia que protege tu mundo digital.**