# PROYECTO-FINAL – Plataforma MOOC y Backoffice

Proyecto académico desarrollado para el curso de **Ingeniería de Software II** de la Universidad Católica San Pablo (UCSP). Consiste en una plataforma de gestión de cursos y estudiantes, organizada mediante módulos y servicios REST, con procesos automatizados de integración y entrega continua (CI/CD).

---

## Índice

1. [Equipo de trabajo](#1-equipo-de-trabajo)
2. [Propósito del proyecto](#2-propósito-del-proyecto)
3. [Funcionalidades principales](#3-funcionalidades-principales)
4. [Modelo de dominio y módulos](#4-modelo-de-dominio-y-módulos)
5. [Arquitectura del sistema](#5-arquitectura-del-sistema)
6. [Servicios REST y documentación OpenAPI](#6-servicios-rest-y-documentación-openapi)
7. [Tecnologías utilizadas](#7-tecnologías-utilizadas)
8. [Instalación y ejecución](#8-instalación-y-ejecución)
9. [Pipeline de CI/CD con Jenkins](#9-pipeline-de-cicd-con-jenkins)
10. [Pruebas y análisis de calidad](#10-pruebas-y-análisis-de-calidad)
11. [Despliegue mediante Docker](#11-despliegue-mediante-docker)

---

## 1. Equipo de trabajo

**Universidad:** Universidad Católica San Pablo (UCSP)  
**Curso:** Ingeniería de Software II  
**Proyecto:** Plataforma MOOC y Backoffice

**Integrantes:**

- [Nombre del integrante 1]
- [Nombre del integrante 2]
- [Nombre del integrante 3]
- [Nombre del integrante 4]
- [Nombre del integrante 5]

---

## 2. Propósito del proyecto

El propósito del proyecto es desarrollar una plataforma que permita gestionar información relacionada con cursos y estudiantes mediante servicios REST y una interfaz de administración.

El sistema contempla funcionalidades para registrar estudiantes, crear y consultar cursos, gestionar inscripciones y consultar información de los cursos desde un módulo Backoffice.

Asimismo, se busca aplicar principios de diseño orientado al dominio (DDD), organización modular y automatización del ciclo de desarrollo mediante herramientas de integración continua, pruebas automatizadas y despliegue con contenedores.

---

## 3. Funcionalidades principales

El sistema contempla las siguientes funcionalidades:

### 3.1. Gestión de estudiantes

- Registrar estudiantes.
- Validar los datos de registro.
- Evitar registros duplicados mediante el correo electrónico.

### 3.2. Gestión de cursos

- Crear cursos mediante un identificador UUID.
- Consultar cursos por su identificador.
- Consultar el contador de cursos registrados.

### 3.3. Gestión de inscripciones

- Inscribir estudiantes en cursos.
- Validar la existencia del estudiante y del curso.
- Consultar las inscripciones asociadas a un estudiante.
- Evitar inscripciones duplicadas.

### 3.4. Notificaciones

- Disparar el envío de boletines relacionados con nuevos cursos.

### 3.5. Backoffice

- Visualizar cursos registrados.
- Consultar información como identificador, nombre y duración.
- Filtrar cursos mediante criterios de búsqueda.
- Administrar la visualización de la información de cursos.

### 3.6. Vista general de casos de uso

```mermaid
flowchart TD
    A[Estudiante] --> B[Registrar estudiante]
    A --> C[Consultar cursos]
    A --> D[Inscribirse en un curso]
    A --> E[Consultar inscripciones]

    F[Administrador] --> G[Crear curso]
    F --> H[Consultar curso]
    F --> I[Visualizar listado de cursos]
    F --> J[Filtrar cursos]
    F --> K[Consultar contador de cursos]
    F --> L[Gestionar notificaciones]
```

*Nota: representación funcional simplificada de las principales operaciones del sistema.*

---

## 4. Modelo de dominio y módulos

El proyecto está organizado en cuatro módulos Gradle:

| Módulo | Propósito |
|---|---|
| `shared` | Contiene componentes e infraestructura compartida entre los módulos. |
| `analytics` | Módulo destinado a funcionalidades de analítica. |
| `backoffice` | Contiene funcionalidades relacionadas con la administración y consulta de cursos. |
| `mooc` | Contiene funcionalidades del dominio MOOC, como estudiantes, cursos, inscripciones y contador de cursos. |

### 4.1. Diagrama de módulos

```mermaid
flowchart TD
    APP[Aplicación principal: apps]
    APP --> SH[shared]
    APP --> BO[backoffice]
    APP --> MO[mooc]
    APP --> AN[analytics]

    BO --> SH
    MO --> SH
    AN --> SH
```

Los módulos `backoffice`, `mooc` y `analytics` utilizan el módulo compartido `shared`.

### 4.2. Modelo de dominio conceptual

Las principales entidades y conceptos del sistema incluyen:

- **Course:** representa un curso registrado en la plataforma.
- **Student:** representa un estudiante.
- **Enrollment:** representa la inscripción de un estudiante en un curso.

```mermaid
classDiagram
    class Course {
        UUID id
        String name
        String duration
    }

    class Student {
        UUID id
        String name
        String surname
        String email
    }

    class Enrollment {
        UUID id
        UUID studentId
        UUID courseId
    }

    Student "1" --> "*" Enrollment
    Course "1" --> "*" Enrollment
```

*Nota: modelo conceptual basado en los modelos expuestos por la API. No representa necesariamente todas las clases internas de implementación.*

---

## 5. Arquitectura del sistema

El proyecto utiliza una organización basada en Domain-Driven Design (DDD), separando responsabilidades relacionadas con el dominio, la aplicación y la infraestructura.

La estructura general diferencia:

- **Dominio:** contiene los conceptos y reglas de negocio.
- **Aplicación:** contiene los casos de uso y operaciones del sistema.
- **Infraestructura:** implementa mecanismos técnicos como persistencia, comunicación y exposición de servicios.
- **Aplicaciones:** contiene los puntos de entrada y controladores que permiten interactuar con el sistema.

### 5.1. Organización general del código

```text
PROYECTO-FINAL/
│
├── apps/
│   ├── main/
│   │   ├── tv/codely/apps/
│   │   └── resources/
│   └── test/
│
├── src/
│   ├── shared/
│   │   ├── main/
│   │   └── test/
│   │
│   ├── backoffice/
│   │   ├── main/
│   │   └── test/
│   │
│   ├── mooc/
│   │   ├── main/
│   │   └── test/
│   │
│   └── analytics/
│       ├── main/
│       └── test/
│
├── api-tests/
├── selenium-tests/
├── performance-tests/
├── ci/
├── docs/
│   └── openapi.yaml
│
├── Jenkinsfile
├── Dockerfile
├── docker-compose.yml
├── build.gradle
└── settings.gradle
```

La separación de los módulos permite mantener las funcionalidades organizadas y reutilizar componentes compartidos.

---

## 6. Servicios REST y documentación OpenAPI

Los servicios REST permiten la comunicación con las funcionalidades del sistema.

La especificación de la API se encuentra en [`docs/openapi.yaml`](docs/openapi.yaml).

Esta especificación utiliza OpenAPI 3.0.3 y documenta los servicios del backend MOOC.

### 6.1. Módulo MOOC

**Propósito:** gestionar estudiantes, cursos, inscripciones, contador de cursos y notificaciones.

Servidor documentado: `http://localhost:8030`

| Método | URL | Descripción |
|---|---|---|
| GET | `/health-check` | Verificar el estado del servicio. |
| POST | `/students` | Registrar un estudiante. |
| PUT | `/courses/{id}` | Crear un curso con UUID. |
| GET | `/courses/{id}` | Consultar un curso por UUID. |
| GET | `/courses-counter` | Consultar el total de cursos. |
| PUT | `/newsletter/{id}` | Disparar el envío de un boletín. |
| POST | `/enrollments` | Registrar una inscripción. |
| GET | `/students/{id}/enrollments` | Consultar las inscripciones de un estudiante. |

### 6.2. Parámetros y modelos principales

**Registro de estudiantes – POST `/students`**

```json
{
  "name": "Ana",
  "surname": "Torres",
  "email": "ana.torres@ucsp.edu.pe"
}
```

**Creación de cursos – PUT `/courses/{id}`**

Parámetro de ruta:

- `id`: identificador UUID del curso.

Cuerpo de la solicitud:

```json
{
  "name": "Ingeniería de Software II",
  "duration": "16 semanas"
}
```

**Registro de inscripciones – POST `/enrollments`**

```json
{
  "studentId": "UUID_DEL_ESTUDIANTE",
  "courseId": "UUID_DEL_CURSO"
}
```

Los principales modelos documentados son:

- `StudentRequest`
- `CourseRequest`
- `CourseResponse`
- `CoursesCounterResponse`
- `EnrollmentRequest`
- `EnrollmentResponse`
- `HealthCheckResponse`

### 6.3. Módulo Backoffice

**Propósito:** proporcionar funcionalidades de administración y consulta de cursos.

Servidor local: `http://localhost:8040`

| Método | URL | Descripción |
|---|---|---|
| GET | `/courses` | Consultar y filtrar el listado de cursos. |

Parámetros de consulta disponibles:

- `filters[n][field]`: campo por el cual filtrar.
- `filters[n][operator]`: operador de comparación.
- `filters[n][value]`: valor utilizado en el filtro.
- `order_by`: campo de ordenamiento.
- `order`: dirección del ordenamiento.
- `limit`: cantidad máxima de resultados.
- `offset`: desplazamiento de resultados.

La respuesta del listado incluye los campos:

- `id`
- `name`
- `duration`

**Nota:** la especificación OpenAPI existente documenta los servicios MOOC. El endpoint Backoffice se documenta aquí a partir de su controlador implementado.

---

## 7. Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java 21 | Lenguaje de programación. |
| Spring Boot 3.1.5 | Desarrollo de servicios y aplicaciones web. |
| Gradle 8.4 | Construcción y gestión de dependencias. |
| MySQL 8 | Base de datos relacional. |
| RabbitMQ | Mensajería y comunicación asíncrona. |
| Elasticsearch 6.8.4 | Búsqueda e indexación. |
| JUnit 5 | Pruebas unitarias. |
| Mockito | Simulación de dependencias en pruebas. |
| JaCoCo | Medición de cobertura de pruebas. |
| SonarQube | Análisis estático del código. |
| Selenium | Pruebas funcionales de interfaz. |
| REST Assured | Pruebas de servicios REST. |
| Apache JMeter | Pruebas de rendimiento. |
| OWASP ZAP | Análisis de seguridad. |
| Docker | Contenerización de servicios. |
| Jenkins | Automatización del pipeline CI/CD. |

---

## 8. Instalación y ejecución

### 8.1. Requisitos

- Java 21.
- Docker y Docker Compose.
- Git.
- Maven, para ejecutar los proyectos de pruebas que utilizan Maven.
- Acceso a los puertos requeridos por los servicios.

### 8.2. Clonar el repositorio

```bash
git clone https://github.com/DiegoR-U/PROYECTO-FINAL.git
cd PROYECTO-FINAL
```

### 8.3. Iniciar la infraestructura

```bash
docker compose up -d
```

### 8.4. Construir el proyecto

```bash
./gradlew clean build
```

### 8.5. Ejecutar las pruebas unitarias

```bash
./gradlew unitTest
```

### 8.6. Detener los servicios

```bash
docker compose down
```

---

## 9. Pipeline de CI/CD con Jenkins

El proyecto cuenta con un pipeline declarativo implementado en el archivo [`Jenkinsfile`](Jenkinsfile), cuyo propósito es automatizar el proceso de construcción, validación y despliegue de la aplicación.

El pipeline contiene las siguientes etapas:

| N.º | Etapa | Herramienta / proceso |
|---|---|---|
| 1 | Checkout SCM | Obtención del código fuente. |
| 2 | Checkout | Preparación del repositorio. |
| 3 | Build | Gradle. |
| 4 | Start Test Infrastructure | Docker Compose. |
| 5 | Unit & Integration Tests | JUnit y JaCoCo. |
| 6 | Static Analysis | SonarQube. |
| 7 | Functional UI Tests | Selenium. |
| 8 | API Contract Tests | REST Assured. |
| 9 | Performance Tests | Apache JMeter. |
| 10 | Security Scan | OWASP ZAP. |
| 11 | Deploy Production Container | Docker. |
| 12 | Post Actions | Publicación de resultados y limpieza. |

### 9.1. Flujo general

```mermaid
flowchart TD
    A[Checkout del código] --> B[Construcción con Gradle]
    B --> C[Inicio de infraestructura de pruebas]
    C --> D[Pruebas unitarias e integración]
    D --> E[Análisis estático SonarQube]
    E --> F[Pruebas funcionales Selenium]
    F --> G[Pruebas API REST Assured]
    G --> H[Pruebas de rendimiento JMeter]
    H --> I[Análisis de seguridad OWASP ZAP]
    I --> J[Despliegue con Docker]
    J --> K[Acciones posteriores y publicación de resultados]
```

El pipeline permite centralizar las actividades de validación del software y mantener un historial de ejecuciones y resultados en Jenkins.

---

## 10. Pruebas y análisis de calidad

El proyecto incorpora diferentes tipos de pruebas y herramientas para evaluar su funcionamiento y calidad.

### 10.1. Pruebas unitarias e integración

Se utiliza JUnit 5 para ejecutar pruebas automatizadas y Mockito para simular dependencias. JaCoCo permite generar reportes de cobertura.

### 10.2. Análisis estático

Se utiliza SonarQube para analizar el código fuente e identificar problemas relacionados con calidad, mantenibilidad, confiabilidad y seguridad.

### 10.3. Pruebas funcionales

Se utiliza Selenium para automatizar interacciones con la interfaz web y verificar el comportamiento de funcionalidades.

### 10.4. Pruebas de API

Se utiliza REST Assured para validar las operaciones y respuestas de los servicios REST.

### 10.5. Pruebas de rendimiento

Se utiliza Apache JMeter para ejecutar escenarios de carga y recopilar métricas de rendimiento.

### 10.6. Pruebas de seguridad

Se utiliza OWASP ZAP para realizar análisis automatizados de seguridad sobre la aplicación.

Los resultados y reportes generados por estas herramientas pueden consultarse en las ejecuciones correspondientes de Jenkins.

---

## 11. Despliegue mediante Docker

Docker se utiliza para contenerizar y ejecutar los servicios del proyecto, junto con la infraestructura necesaria para su funcionamiento.

El archivo `docker-compose.yml` define servicios como:

- MySQL.
- RabbitMQ.
- Elasticsearch.
- Backend Backoffice.
- Frontend Backoffice.
- Backend MOOC.
- Servidor de pruebas.

El pipeline también contempla la creación y ejecución de un contenedor de producción como parte de su etapa de despliegue.

---

## Repositorio

**Repositorio del proyecto:**  
[https://github.com/DiegoR-U/PROYECTO-FINAL](https://github.com/DiegoR-U/PROYECTO-FINAL)

**Documentación de API:**  
[`docs/openapi.yaml`](docs/openapi.yaml)

**Pipeline CI/CD:**  
[`Jenkinsfile`](Jenkinsfile)

**Configuración de contenedores:**  
[`docker-compose.yml`](docker-compose.yml)

---

**Proyecto académico – Ingeniería de Software II**  
Universidad Católica San Pablo (UCSP)
