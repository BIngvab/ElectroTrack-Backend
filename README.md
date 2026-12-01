# ElectroTrack Backend

Backend del proyecto académico ElectroTrack, desarrollado con Java 21, Spring Boot y PostgreSQL.

## Arquitectura

El backend está compuesto por tres microservicios REST independientes:

| Servicio | Puerto | Base de datos |
|---|---|---|
| asistencias-service | 8081 | electrotrack_asistencias |
| trabajos-service | 8082 | electrotrack_trabajos |
| usuarios-service | 8083 | electrotrack_usuarios |

Cada microservicio cuenta con su propia base de datos lógica en PostgreSQL.

La infraestructura local se encuentra contenerizada mediante Docker y Docker Compose, permitiendo ejecutar los tres microservicios y PostgreSQL de forma conjunta.

## Tecnologías

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- PostgreSQL
- Maven
- Docker
- Docker Compose
- JUnit 5
- Mockito
- JaCoCo
- Postman

## Microservicio de asistencias

Permite registrar, consultar, modificar y eliminar asistencias.

### Endpoints

| Método | Ruta |
|---|---|
| GET | /api/asistencias |
| GET | /api/asistencias/{id} |
| POST | /api/asistencias |
| PUT | /api/asistencias/{id} |
| DELETE | /api/asistencias/{id} |

Los registros incluyen datos como identificador, UUID, RUT, tipo de asistencia, fecha, hora y coordenadas geográficas.

## Microservicio de trabajos

Permite gestionar trabajos electromecánicos y consultar asignaciones.

### Endpoints

| Método | Ruta |
|---|---|
| GET | /api/trabajos |
| GET | /api/trabajos/trabajador/{trabajador} |
| POST | /api/trabajos |
| PUT | /api/trabajos/{id} |
| PATCH | /api/trabajos/{id}/estado |
| DELETE | /api/trabajos/{id} |

## Microservicio de usuarios

Permite gestionar el registro, autenticación, aprobación y rechazo de usuarios mediante Spring Security.

### Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/usuarios/registro | Público |
| POST | /api/usuarios/login | Público |
| GET | /api/usuarios/pendientes | Administrador |
| PUT | /api/usuarios/{id}/aprobar | Administrador |
| PUT | /api/usuarios/{id}/rechazar | Administrador |

### Roles

- ADMINISTRADOR: permite consultar solicitudes pendientes, aprobar y rechazar usuarios.
- TRABAJADOR: corresponde al usuario registrado en la aplicación.

### Estados de usuario

- PENDIENTE: cuenta registrada que requiere aprobación.
- ACTIVO: cuenta habilitada para iniciar sesión.
- RECHAZADO: cuenta cuya solicitud fue rechazada.

Las contraseñas se almacenan mediante BCrypt y no se incluyen en las respuestas JSON de la API.

Los endpoints administrativos se encuentran protegidos mediante HTTP Basic y control de acceso por roles.

## Configuración con Docker

### Requisitos

- Docker Desktop o Docker Engine.
- Docker Compose.
- Git.

### Variables de entorno

Crear un archivo `.env` en la raíz del proyecto con el siguiente contenido:

```env
DB_PASSWORD=TU_CONTRASENA_SEGURA
```

Reemplazar el valor por una contraseña propia.

El archivo `.env` no debe publicarse en GitHub.

### Ejecución

Desde la raíz del repositorio:

```powershell
docker compose up -d --build
```

Para verificar el estado de los contenedores:

```powershell
docker compose ps
```

Para consultar los registros de ejecución:

```powershell
docker compose logs --tail=100
```

### Servicios disponibles

| Servicio | Dirección local |
|---|---|
| Asistencias | http://localhost:8081 |
| Trabajos | http://localhost:8082 |
| Usuarios | http://localhost:8083 |

Las bases de datos se inicializan mediante el archivo:

`docker/postgres/init-databases.sql`

PostgreSQL utiliza un volumen persistente para conservar la información entre reinicios de los contenedores.

### Detener los servicios

```powershell
docker compose down
```

Este comando detiene y elimina los contenedores sin eliminar el volumen persistente de PostgreSQL.

## Ejecución sin Docker

Se requiere Java 21, PostgreSQL y las tres bases de datos correspondientes.

La contraseña de PostgreSQL se proporciona mediante la variable de entorno `DB_PASSWORD`.

En PowerShell:

```powershell
$env:DB_PASSWORD = Read-Host "Contraseña de PostgreSQL"
```

Desde la carpeta de cada microservicio:

```powershell
.\mvnw.cmd spring-boot:run
```

Ejecutar cada microservicio en una terminal independiente.

## Pruebas automatizadas

Se desarrollaron pruebas automatizadas para verificar la lógica de negocio, los controladores y la configuración de seguridad, utilizando JUnit 5 y Mockito.

Para ejecutar las pruebas y generar el reporte de JaCoCo, utilizar el siguiente comando desde la carpeta de cada microservicio:

```powershell
.\mvnw.cmd clean verify
```

### Resultados

| Microservicio | Cobertura de instrucciones |
|---|---:|
| asistencias-service | 96 % |
| trabajos-service | 94 % |
| usuarios-service | 96 % |

El microservicio de usuarios cuenta con 27 pruebas ejecutadas sin fallos ni errores y un 100 % de cobertura de ramas.

### Reportes JaCoCo

- `asistencias-service/target/site/jacoco/index.html`
- `trabajos-service/target/site/jacoco/index.html`
- `usuarios-service/target/site/jacoco/index.html`

## Pruebas funcionales

Se realizaron pruebas mediante Postman para verificar el funcionamiento del microservicio de usuarios y sus restricciones de acceso.

| Prueba | Resultado HTTP |
|---|---|
| Registro de usuario | 201 Created |
| Consulta de usuarios pendientes | 200 OK |
| Aprobación de usuario | 200 OK |
| Rechazo de usuario | 200 OK |
| Inicio de sesión de usuario activo | 200 OK |
| Inicio de sesión de usuario rechazado | 403 Forbidden |
| Acceso administrativo sin autenticación | 401 Unauthorized |
| Acceso administrativo con rol trabajador | 403 Forbidden |

También se verificó la ejecución de los cuatro contenedores, la creación de las tres bases de datos y sus respectivas tablas.

## Evidencias

Las evidencias de cobertura, ejecución de Docker y pruebas funcionales se encuentran en la carpeta `evidencias`.

### Cobertura de código

- [Cobertura de asistencias (96 %)](evidencias/cobertura-asistencias-96.png)
- [Cobertura de trabajos (94 %)](evidencias/cobertura-trabajos-94.png)
- [Cobertura de usuarios (96 %)](evidencias/cobertura-usuarios-96.png)

### Pruebas de seguridad

Se verificó el control de acceso del microservicio de usuarios mediante Postman, comprobando las restricciones de autenticación y autorización según el rol del usuario.

- Acceso sin autenticación: 401 Unauthorized.
- Acceso con rol trabajador: 403 Forbidden.
- Acceso con rol administrador: 200 OK.
- Registro de usuario: 201 Created.
- Aprobación de usuario: 200 OK.
- Inicio de sesión posterior a la aprobación: 200 OK.
- Exclusión de contraseñas en las respuestas JSON.

### Persistencia de datos

Se verificó el almacenamiento de usuarios en PostgreSQL dentro del contenedor Docker.

Las pruebas permitieron comprobar la persistencia de los registros y los diferentes estados de las cuentas: PENDIENTE, ACTIVO y RECHAZADO.

### Integración con Android

Se realizaron pruebas funcionales desde un dispositivo Android físico, verificando el registro de usuarios, la aprobación y rechazo de solicitudes, el inicio de sesión, la asignación de trabajos y la actualización de sus estados.

## Seguridad

- Las contraseñas de base de datos se gestionan mediante variables de entorno.
- Las contraseñas de usuarios se almacenan mediante BCrypt.
- Los endpoints administrativos requieren autenticación y el rol ADMINISTRADOR.
- Las cuentas nuevas requieren aprobación antes de iniciar sesión.
- Las credenciales y archivos `.env` no deben publicarse en GitHub.
- Los registros de asistencia pueden contener datos personales y coordenadas GPS, por lo que no deben publicarse como evidencias sin anonimización.
- Las cuentas utilizadas durante las pruebas son exclusivamente de carácter académico.
- El uso de HTTP Basic en un entorno remoto requiere HTTPS para proteger las credenciales durante su transmisión.
- El backend corresponde a un prototipo académico y no está preparado para exposición pública sin controles adicionales de seguridad.

## Aplicación Android

https://github.com/BIngvab/dsy1105-electromechanics

## Proyecto académico

**ElectroTrack — Electromechanics Ingeniería SpA**  
**Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles  
**Institución:** Duoc UC