# Guía del Deber: Despliegue Automatizado de API RESTful de Estudiantes en AWS

**Universidad Central del Ecuador (UCE)**  
**Calificación:** 5,00 puntos  
**Entidad seleccionada:** `Estudiante`  
**Stack recomendado:** Java 21 + Quarkus (Maven) + PostgreSQL + Docker + Terraform + AWS

---

## 1. Objetivo
Diseñar, desarrollar y desplegar de forma 100 % automatizada una API RESTful en AWS para gestionar registros de **Estudiantes** mediante operaciones CRUD, integrando persistencia compartida, balanceo de carga, alta disponibilidad, seguridad por capas e infraestructura como código (IaC).

---

## 2. Requisitos de la Aplicación (API RESTful)

### 2.1. Entidad `Estudiante`
Debe contar con un identificador único y al menos 4 atributos adicionales:
* `id` (`Long`, clave primaria autogenerada)
* `nombre` (`String`)
* `apellido` (`String`)
* `correo` (`String`, único)
* `carrera` (`String`)
* `semestre` (`Integer`)

### 2.2. Endpoints CRUD y códigos HTTP
Todas las peticiones y respuestas deben usar formato **JSON** y códigos de estado HTTP adecuados (`200 OK`, `201 Created`, `404 Not Found`, etc.):

| Método | Ruta | Operación | Código esperado |
| :--- | :--- | :--- | :--- |
| `POST` | `/estudiantes` | Crear un estudiante | `201 Created` |
| `GET` | `/estudiantes` | Consultar todos los estudiantes | `200 OK` |
| `GET` | `/estudiantes/{id}` | Consultar un estudiante por ID | `200 OK` / `404 Not Found` |
| `PUT` | `/estudiantes/{id}` | Actualizar un estudiante | `200 OK` / `404 Not Found` |
| `DELETE` | `/estudiantes/{id}` | Eliminar un estudiante | `200 OK` / `404 Not Found` |

### 2.3. Identificación de la instancia EC2
* **Requisito obligatorio:** Cada respuesta de la API debe identificar qué instancia EC2 atendió la petición mediante su **hostname** o **IP privada**.
* **Recomendación:** Incluir un campo `"instancia"` en el cuerpo JSON de respuesta y/o la cabecera HTTP `X-EC2-Instance`, alimentado desde una variable de entorno inyectada en el `user_data` de la EC2.

### 2.4. Health Check
* Exponer un endpoint de salud (por ejemplo, `/q/health/ready` con `quarkus-smallrye-health`) que responda `200 OK` para que el Application Load Balancer verifique el estado de cada instancia.

---

## 3. Arquitectura Requerida en AWS

El cliente debe consumir la API **únicamente** a través del DNS público del Application Load Balancer (ALB).

| Componente | Configuración mínima obligatoria |
| :--- | :--- |
| **Red (VPC)** | Subredes distribuidas en al menos **2 Zonas de Disponibilidad (AZs)**. Subredes públicas para el ALB (y EC2 si no se usa NAT Gateway) y subredes privadas para RDS. |
| **ELB (ALB)** | Balanceador de carga **público**, Listener HTTP (puerto `80`), Target Group apuntando al puerto de la API (ej. `8080`) y Health Checks configurados. Las 3 instancias deben aparecer como **Healthy**. |
| **EC2** | Al menos **3 instancias** ejecutando la misma versión de la API de Estudiantes, distribuidas en al menos **2 AZs**. |
| **RDS PostgreSQL** | **1 única instancia** de base de datos (**Single-AZ**, no clúster), **sin acceso público** (`publicly_accessible = false`), asociada a un **DB Subnet Group** en subredes privadas. |

---

## 4. Seguridad (3 Security Groups Independientes)

Debes crear exactamente tres Security Groups separados siguiendo el principio de mínimo privilegio:

1. **SG del ALB (`sg-alb-estudiantes`)**
   * **Entrada:** Puerto `80` (HTTP) desde `0.0.0.0/0`.
   * **Salida:** Todo el tráfico saliente necesario hacia las EC2.
2. **SG de EC2 (`sg-ec2-estudiantes`)**
   * **Entrada:** Puerto de la API (`8080`) **únicamente desde el SG del ALB**.
   * **Entrada SSH (opcional):** Puerto `22` restringido exclusivamente a tu IP pública (`/32`).
   * **Salida:** Tráfico saliente necesario (descarga de paquetes/imagen Docker y conexión a RDS).
3. **SG de RDS (`sg-rds-estudiantes`)**
   * **Entrada:** Puerto `5432` (PostgreSQL) **únicamente desde el SG de EC2**.
   * **Salida:** Reglas estándar.

---

## 5. Automatización con Terraform y Base de Datos

* **Cero configuración manual:** Todo debe crearse y quedar funcional al ejecutar `terraform apply` (VPC, subredes, tablas de ruteo, Internet Gateway, Security Groups, RDS, ALB, Target Group, Listener, instancias EC2 y asociaciones).
* **Despliegue automático de la API:** Usar `user_data` en las EC2 para instalar Docker, obtener el hostname/IP privada mediante IMDSv2 y levantar el contenedor de la API conectado al endpoint de RDS.
* **Esquema de BD automático:** Automatizar la creación de la tabla `estudiantes` al iniciar la aplicación usando **Flyway** (`V1__create_estudiantes.sql`) o un script de inicialización automatizado. No se permite crear la tabla manualmente.

---

## 6. Checklist de Entregables y Evidencias Obligatorias

### A. Repositorios de GitHub (2 enlaces)
- [ ] **Repositorio 1 (API RESTful):** Código fuente en Quarkus (Maven), `Dockerfile` y migraciones de Flyway.
- [ ] **Repositorio 2 (Terraform):** Archivos `.tf` organizados (`providers.tf`, `variables.tf`, `network.tf`, `security.tf`, `rds.tf`, `alb.tf`, `ec2.tf`, `user_data.sh`, `outputs.tf`).

### B. Evidencias de Infraestructura AWS y Terraform
- [ ] Captura de la ejecución exitosa de `terraform apply` (mostrando los outputs, incluido el DNS del ALB).
- [ ] Captura de las **3 instancias EC2** en estado `Running` y distribuidas en al menos 2 AZs.
- [ ] Captura del **Application Load Balancer (ALB)** activo y su Listener HTTP.
- [ ] Captura del **Target Group** mostrando las **3 instancias en estado `Healthy`**.
- [ ] Captura de la instancia **RDS PostgreSQL** (evidenciando `Publicly accessible: No` y `Single-AZ`).
- [ ] Captura de los **3 Security Groups** con sus reglas de entrada configuradas correctamente.

### C. Pruebas Funcionales (usando exclusivamente el DNS del ALB)
- [ ] `POST /estudiantes`: Creación de un estudiante (`201 Created`).
- [ ] `GET /estudiantes`: Listado general (`200 OK`).
- [ ] `GET /estudiantes/{id}`: Consulta individual (`200 OK`).
- [ ] `PUT /estudiantes/{id}`: Actualización de datos (`200 OK`).
- [ ] `DELETE /estudiantes/{id}`: Eliminación de un registro (`200 OK`).

### D. Pruebas de Balanceo de Carga y Persistencia Compartida
- [ ] Evidencia (Postman o `curl`) de múltiples peticiones atendidas por las **3 instancias EC2 distintas** (mostrando 3 hostnames o IPs privadas diferentes).
- [ ] Evidencia de que un estudiante creado mediante `POST` en la **Instancia A** es consultado correctamente mediante `GET` desde la **Instancia B** (y/o **Instancia C**).

### E. Prueba de Disponibilidad (Tolerancia a fallos)
- [ ] Detener temporalmente **1 de las 3 instancias EC2** desde la consola de AWS.
- [ ] Captura de la instancia detenida y del Target Group reflejando 2 instancias saludables.
- [ ] Evidencia de peticiones `GET` y `POST` al ALB demostrando que la API sigue respondiendo sin errores usando las 2 instancias restantes.

---

## 7. Rúbrica de Evaluación

| Criterio | Aspectos evaluados | Puntos |
| :--- | :--- | :---: |
| **API RESTful** | CRUD completo de Estudiantes y respuestas correctas con identificación de instancia. | 0,75 |
| **EC2 y automatización** | Tres instancias con despliegue automático mediante Terraform. | 0,75 |
| **Balanceador ALB** | Listener HTTP, Target Group y Health Checks funcionales. | 0,75 |
| **RDS PostgreSQL** | Base de datos compartida, privada, Single-AZ y persistente. | 0,75 |
| **Seguridad** | Reglas mínimas y 3 Security Groups independientes. | 0,50 |
| **Pruebas de integración** | Balanceo entre los 3 servidores y persistencia compartida. | 0,75 |
| **Prueba de disponibilidad** | Continuidad del servicio al detener una instancia EC2. | 0,75 |
| **TOTAL** | | **5,00** |