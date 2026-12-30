# API REST de Estudiantes (Quarkus + PostgreSQL)

Documentación esencial del proyecto **`pw_api_u3_p9_as`** enfocada únicamente en el módulo de **Estudiantes**, incluyendo la arquitectura, configuración, código indispensable y endpoints CRUD para que la API funcione correctamente.

---

## 1. Stack Tecnológico y Requisitos

- **Java**: 21 (`maven.compiler.release=21`)
- **Framework**: Quarkus `3.30.6`
- **Persistencia**: Hibernate ORM con Panache + PostgreSQL (`quarkus-jdbc-postgresql`)
- **REST & JSON**: RESTEasy Classic + JSON-B (`quarkus-resteasy`, `quarkus-resteasy-jsonb`)
- **Seguridad**: SmallRye JWT + Quarkus Security (`quarkus-smallrye-jwt`, `quarkus-security`)
- **Base de datos**: PostgreSQL en `localhost:5432` con la base de datos `pwebp9` creada.

---

## 2. Estructura de Archivos Esenciales (Módulo Estudiante)

Para que funcione únicamente la API de **Estudiantes**, los archivos necesarios del proyecto son:

```text
pw_api_u3_p9_as/
├── pom.xml
└── src/main/
    ├── resources/
    │   ├── application.properties
    │   └── publicKey.pem                 # Llave pública para validar tokens JWT
    └── java/uce/edu/web/api/matricula/
        ├── domain/
        │   └── Estudiante.java           # Entidad JPA (tabla Estudiante)
        ├── infrastructure/
        │   └── EstudianteRepository.java # Repositorio Panache (CRUD BD)
        ├── application/
        │   ├── EstudianteService.java    # Lógica de negocio y mappers
        │   └── representation/
        │       ├── EstudianteRepresentation.java # DTO de entrada/salida JSON
        │       └── LinkDto.java                  # Enlaces HATEOAS
        └── interfaces/
            └── EstudianteResource.java   # Endpoints REST (/estudiantes)
```

---

## 3. Configuración Indispensable

### 3.1 Dependencias en `pom.xml`

```xml
<dependencies>
    <!-- REST y serialización JSON -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-resteasy</artifactId>
    </dependency>
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-resteasy-jsonb</artifactId>
    </dependency>

    <!-- Persistencia con Hibernate Panache y PostgreSQL -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-hibernate-orm</artifactId>
    </dependency>
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-hibernate-orm-panache</artifactId>
    </dependency>
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-jdbc-postgresql</artifactId>
    </dependency>

    <!-- Inyección de dependencias (CDI) -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-arc</artifactId>
    </dependency>

    <!-- Seguridad JWT (opcional si la API será pública) -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-smallrye-jwt</artifactId>
    </dependency>
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-security</artifactId>
    </dependency>
</dependencies>
```

### 3.2 Propiedades en `src/main/resources/application.properties`

```properties
# Conexión a PostgreSQL
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=postgres
quarkus.datasource.password=postgres
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/pwebp9

# Hibernate ORM (crea/actualiza tablas automáticamente)
quarkus.hibernate-orm.database.generation=update
quarkus.hibernate-orm.log.sql=true

# Prefijo base de la API y puerto
quarkus.resteasy.path=matricula/api/v1.0
quarkus.http.port=8081

# CORS habilitado
quarkus.http.cors.enabled=true
quarkus.http.cors.origins=*

# Validación de token JWT
mp.jwt.verify.publickey.location=publicKey.pem
mp.jwt.verify.issuer=matricula-auth
```

> **URL Base de la API:** `http://localhost:8081/matricula/api/v1.0`

---

## 4. Endpoints de la API de Estudiantes

### Endpoints CRUD Principales

| Método | Ruta del recurso | URL completa (local) | Operación | Rol requerido | Código HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/estudiantes` | `http://localhost:8081/matricula/api/v1.0/estudiantes` | Crear un registro | `admin` | `201 Created` |
| `GET` | `/estudiantes` | `http://localhost:8081/matricula/api/v1.0/estudiantes` | Consultar todos los registros | `admin`, `estudiante` | `200 OK` |
| `GET` | `/estudiantes/{id}` | `http://localhost:8081/matricula/api/v1.0/estudiantes/{id}` | Consultar un registro | `admin` | `200 OK` |
| `PUT` | `/estudiantes/{id}` | `http://localhost:8081/matricula/api/v1.0/estudiantes/{id}` | Actualizar un registro | `admin` | `209` *(recomendado `200 OK`)* |
| `DELETE` | `/estudiantes/{id}` | `http://localhost:8081/matricula/api/v1.0/estudiantes/{id}` | Eliminar un registro | `admin` | `204 No Content` |

### Endpoints Adicionales en `EstudianteResource`

| Método | Ruta del recurso | Operación | Rol requerido |
| :--- | :--- | :--- | :--- |
| `PATCH` | `/estudiantes/{id}` | Actualizar parcialmente un estudiante | `admin` |
| `GET` | `/estudiantes/provincia/genero?provincia=X&genero=Y` | Filtrar estudiantes por provincia y género | `admin` |

---

## 5. Ejemplos de Peticiones y Respuestas (JSON)

> **Nota de autenticación:** Si mantienes `@RolesAllowed`, debes incluir el header `Authorization: Bearer <TU_TOKEN_JWT>` en cada petición. Si deseas probar la API sin autenticación, reemplaza `@RolesAllowed(...)` por `@PermitAll` en `EstudianteResource.java`.

### 5.1 Crear un estudiante — `POST /estudiantes`

**Request:**
```http
POST http://localhost:8081/matricula/api/v1.0/estudiantes
Content-Type: application/json
Authorization: Bearer <TOKEN_JWT>
```

```json
{
  "nombre": "Juan",
  "apellido": "Pérez",
  "fechaNacimiento": "2001-05-15T00:00:00",
  "provincia": "Pichincha",
  "genero": "M"
}
```

**Response (`201 Created`):**
```json
{
  "nombre": "Juan",
  "apellido": "Pérez",
  "fechaNacimiento": "2001-05-15T00:00:00",
  "provincia": "Pichincha",
  "genero": "M"
}
```

---

### 5.2 Consultar todos los estudiantes — `GET /estudiantes`

**Request:**
```http
GET http://localhost:8081/matricula/api/v1.0/estudiantes
Authorization: Bearer <TOKEN_JWT>
```

**Response (`200 OK`):**
```json
[
  {
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez",
    "fechaNacimiento": "2001-05-15T00:00:00",
    "provincia": "Pichincha",
    "genero": "M",
    "links": [
      {
        "href": "http://localhost:8081/matricula/api/v1.0/estudiantes/1",
        "rel": "self"
      }
    ]
  }
]
```

---

### 5.3 Consultar un estudiante por ID — `GET /estudiantes/{id}`

**Request:**
```http
GET http://localhost:8081/matricula/api/v1.0/estudiantes/1
Authorization: Bearer <TOKEN_JWT>
```

**Response (`200 OK`):**
```json
{
  "id": 1,
  "nombre": "Juan",
  "apellido": "Pérez",
  "fechaNacimiento": "2001-05-15T00:00:00",
  "provincia": "Pichincha",
  "genero": "M",
  "links": [
    {
      "href": "http://localhost:8081/matricula/api/v1.0/estudiantes/1",
      "rel": "self"
    }
  ]
}
```

---

### 5.4 Actualizar un estudiante — `PUT /estudiantes/{id}`

**Request:**
```http
PUT http://localhost:8081/matricula/api/v1.0/estudiantes/1
Content-Type: application/json
Authorization: Bearer <TOKEN_JWT>
```

```json
{
  "nombre": "Juan Carlos",
  "apellido": "Pérez Gómez",
  "fechaNacimiento": "2001-05-15T00:00:00",
  "provincia": "Guayas",
  "genero": "M"
}
```

**Response (`209` / `200 OK`):**
```json
{
  "nombre": "Juan Carlos",
  "apellido": "Pérez Gómez",
  "fechaNacimiento": "2001-05-15T00:00:00",
  "provincia": "Guayas",
  "genero": "M"
}
```

---

### 5.5 Eliminar un estudiante — `DELETE /estudiantes/{id}`

**Request:**
```http
DELETE http://localhost:8081/matricula/api/v1.0/estudiantes/1
Authorization: Bearer <TOKEN_JWT>
```

**Response:** `204 No Content` (sin cuerpo).

---

## 6. Código Esencial por Capa (Solo Estudiante)

### 6.1 Capa de Dominio — `Estudiante.java`

Define la tabla `Estudiante` y la secuencia `estudiante_sequencia` en PostgreSQL.

```java
package uce.edu.web.api.matricula.domain;

import java.time.LocalDateTime;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "Estudiante")
@SequenceGenerator(name = "estudiante_Seq", sequenceName = "estudiante_sequencia", allocationSize = 1)
public class Estudiante extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "estudiante_Seq")
    public Integer id;
    public String nombre;
    public String apellido;
    public LocalDateTime fechaNacimiento;
    public String provincia;
    public String genero;
}
```

> *Nota:* En el proyecto actual `Estudiante` también tiene una lista `@OneToMany` de `Hijo`. Si solo necesitas el CRUD de Estudiante, puedes omitir ese campo.

---

### 6.2 Capa de Infraestructura — `EstudianteRepository.java`

Proporciona las operaciones CRUD contra PostgreSQL usando `PanacheRepository`.

```java
package uce.edu.web.api.matricula.infrastructure;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import uce.edu.web.api.matricula.domain.Estudiante;

@ApplicationScoped
public class EstudianteRepository implements PanacheRepository<Estudiante> {

}
```

---

### 6.3 Capa de Representación (DTOs)

#### `EstudianteRepresentation.java`

```java
package uce.edu.web.api.matricula.application.representation;

import java.time.LocalDateTime;
import java.util.List;

public class EstudianteRepresentation {

    public Integer id;
    public String nombre;
    public String apellido;
    public LocalDateTime fechaNacimiento;
    public String provincia;
    public String genero;
    public List<LinkDto> links;
}
```

#### `LinkDto.java`

```java
package uce.edu.web.api.matricula.application.representation;

public class LinkDto {
    public String href;
    public String rel;

    public LinkDto(String href, String rel) {
        this.href = href;
        this.rel = rel;
    }
}
```

---

### 6.4 Capa de Aplicación — `EstudianteService.java`

Contiene la lógica CRUD, manejo de transacciones (`@Transactional`) y conversión entre la entidad `Estudiante` y el DTO `EstudianteRepresentation`.

```java
package uce.edu.web.api.matricula.application;

import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import uce.edu.web.api.matricula.application.representation.EstudianteRepresentation;
import uce.edu.web.api.matricula.domain.Estudiante;
import uce.edu.web.api.matricula.infrastructure.EstudianteRepository;

@ApplicationScoped
public class EstudianteService {

    @Inject
    EstudianteRepository estudianteRepository;

    public List<EstudianteRepresentation> listarTodos() {
        List<EstudianteRepresentation> list = new ArrayList<>();
        for (Estudiante est : this.estudianteRepository.listAll()) {
            list.add(mapperToER(est));
        }
        return list;
    }

    public EstudianteRepresentation consultarPoId(Integer id) {
        return mapperToER(this.estudianteRepository.findById(id.longValue()));
    }

    @Transactional
    public void crear(EstudianteRepresentation estu) {
        this.estudianteRepository.persist(mapperToEstudiante(estu));
    }

    @Transactional
    public void actualizar(Integer id, EstudianteRepresentation est) {
        Estudiante estu = this.estudianteRepository.findById(id.longValue());
        estu.nombre = est.nombre;
        estu.apellido = est.apellido;
        estu.fechaNacimiento = est.fechaNacimiento;
        estu.provincia = est.provincia;
        estu.genero = est.genero;
        // Se actualiza automáticamente por dirty checking al cerrar la transacción
    }

    @Transactional
    public void actualizarParcial(Integer id, EstudianteRepresentation est) {
        Estudiante estu = this.estudianteRepository.findById(id.longValue());
        if (est.nombre != null) estu.nombre = est.nombre;
        if (est.apellido != null) estu.apellido = est.apellido;
        if (est.fechaNacimiento != null) estu.fechaNacimiento = est.fechaNacimiento;
        if (est.provincia != null) estu.provincia = est.provincia;
        if (est.genero != null) estu.genero = est.genero;
    }

    @Transactional
    public void eliminar(Integer id) {
        this.estudianteRepository.deleteById(id.longValue());
    }

    public List<EstudianteRepresentation> buscarPorProvincia(String provincia, String genero) {
        List<EstudianteRepresentation> list = new ArrayList<>();
        List<Estudiante> estudiantes = this.estudianteRepository
                .find("provincia = ?1 and genero = ?2", provincia, genero).list();
        for (Estudiante est : estudiantes) {
            list.add(mapperToER(est));
        }
        return list;
    }

    private EstudianteRepresentation mapperToER(Estudiante est) {
        EstudianteRepresentation estuR = new EstudianteRepresentation();
        estuR.id = est.id;
        estuR.nombre = est.nombre;
        estuR.apellido = est.apellido;
        estuR.fechaNacimiento = est.fechaNacimiento;
        estuR.provincia = est.provincia;
        estuR.genero = est.genero;
        return estuR;
    }

    private Estudiante mapperToEstudiante(EstudianteRepresentation est) {
        Estudiante estuR = new Estudiante();
        estuR.id = est.id;
        estuR.nombre = est.nombre;
        estuR.apellido = est.apellido;
        estuR.fechaNacimiento = est.fechaNacimiento;
        estuR.provincia = est.provincia;
        estuR.genero = est.genero;
        return estuR;
    }
}
```

---

### 6.5 Capa de Interfaces (Recurso REST) — `EstudianteResource.java`

Expone los endpoints HTTP bajo `/estudiantes`.

```java
package uce.edu.web.api.matricula.interfaces;

import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import uce.edu.web.api.matricula.application.EstudianteService;
import uce.edu.web.api.matricula.application.representation.EstudianteRepresentation;
import uce.edu.web.api.matricula.application.representation.LinkDto;

@Path("/estudiantes")
public class EstudianteResource {

    @Inject
    private EstudianteService estudianteService;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({ "admin", "estudiante" })
    public List<EstudianteRepresentation> listarTodos() {
        List<EstudianteRepresentation> estudiantes = new ArrayList<>();
        for (EstudianteRepresentation er : this.estudianteService.listarTodos()) {
            estudiantes.add(this.construirLinks(er));
        }
        return estudiantes;
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed("admin")
    public EstudianteRepresentation consultarPorId(@PathParam("id") Integer iden) {
        return construirLinks(estudianteService.consultarPoId(iden));
    }

    @POST
    @Path("")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed("admin")
    public Response guardar(EstudianteRepresentation estu) {
        this.estudianteService.crear(estu);
        return Response.status(Response.Status.CREATED).entity(estu).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed("admin")
    public Response actualizar(@PathParam("id") Integer iden, EstudianteRepresentation estu) {
        this.estudianteService.actualizar(iden, estu);
        return Response.status(209).entity(estu).build();
    }

    @PATCH
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed("admin")
    public Response actualizarParcial(@PathParam("id") Integer iden, EstudianteRepresentation estu) {
        this.estudianteService.actualizarParcial(iden, estu);
        return Response.status(210).entity(null).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("admin")
    public Response eliminar(@PathParam("id") Integer iden) {
        this.estudianteService.eliminar(iden);
        return Response.status(Response.Status.NO_CONTENT).entity(null).build();
    }

    @GET
    @Path("/provincia/genero")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed("admin")
    public List<EstudianteRepresentation> buscarPorProvincia(
            @QueryParam("provincia") String provincia,
            @QueryParam("genero") String genero) {
        return this.estudianteService.buscarPorProvincia(provincia, genero);
    }

    private EstudianteRepresentation construirLinks(EstudianteRepresentation er) {
        String self = this.uriInfo.getBaseUriBuilder()
                .path(EstudianteResource.class)
                .path(String.valueOf(er.id))
                .build().toString();
        er.links = List.of(new LinkDto(self, "self"));
        return er;
    }
}
```

---

## 7. Cómo Ejecutar la API Localmente

1. **Crear la base de datos en PostgreSQL:**
   ```sql
   CREATE DATABASE pwebp9;
   ```
   Asegúrate de que PostgreSQL esté corriendo en el puerto `5432` con usuario `postgres` y contraseña `postgres` (o ajusta `application.properties`).

2. **Iniciar Quarkus en modo desarrollo:**
   - **Windows (PowerShell/CMD):**
     ```powershell
     .\mvnw.cmd quarkus:dev
     ```
   - **Linux / macOS:**
     ```bash
     ./mvnw quarkus:dev
     ```

3. **Verificar que está levantada:**
   La API escuchará en `http://localhost:8081/matricula/api/v1.0/estudiantes`.

---

## 8. Puntos Importantes a Tener en Cuenta

- **Seguridad JWT (`401 Unauthorized` / `403 Forbidden`)**: Todos los endpoints tienen `@RolesAllowed` y requieren un token JWT válido firmado con la llave correspondiente a `src/main/resources/publicKey.pem` e issuer `matricula-auth`. Si vas a desplegar o probar sin servicio de autenticación, cambia `@RolesAllowed(...)` por `@PermitAll` (de `jakarta.annotation.security.PermitAll`).
- **Formato de fecha (`fechaNacimiento`)**: Al ser `LocalDateTime`, el JSON debe enviarse en formato ISO-8601 con hora, por ejemplo `"2001-05-15T00:00:00"`.
- **Manejo de IDs inexistentes**: En el código actual, `consultarPoId`, `actualizar` y `actualizarParcial` asumen que el `id` existe en base de datos; si no existe, `findById` retorna `null` y lanzará `NullPointerException` (se recomienda validar `if (estu == null)` y retornar `404 Not Found`).
- **Código HTTP en `PUT`**: Actualmente `EstudianteResource.actualizar` retorna status `209`. Para seguir estrictamente el estándar REST, se recomienda cambiarlo a `Response.Status.OK` (`200`).
