# Proyecto Final MOOC: Plataforma de Cursos con Pipeline CI/CD

> Proyecto Final de Ingeniería de Software II. Plataforma MOOC con arquitectura DDD (Java 21 + Spring Boot + Gradle) y un pipeline de integración y entrega continua en Jenkins.

## Índice

1. [Equipo de trabajo](#1-equipo-de-trabajo)
2. [Propósito del proyecto](#2-propósito-del-proyecto)
3. [Funcionalidades](#3-funcionalidades)
4. [Modelo de dominio](#4-modelo-de-dominio)
5. [Visión general de la arquitectura](#5-visión-general-de-la-arquitectura)
6. [Módulos y servicios REST (OpenAPI)](#6-módulos-y-servicios-rest-openapi)
7. [Pipeline CI/CD](#7-pipeline-cicd)
8. [Gestión de tareas y planificación de releases](#8-gestión-de-tareas-y-planificación-de-releases)
9. [Cómo ejecutar el proyecto](#9-cómo-ejecutar-el-proyecto)
10. [Estructura del repositorio](#10-estructura-del-repositorio)
11. [Créditos](#11-créditos)

---

## 1. Equipo de trabajo

**Nombre del equipo:** `<COMPLETAR: nombre del equipo>`

| Integrante |
|---|---|---|
| `DIEGO NICOLAS RAMOS LOPEZ` |
| `JEAN PAUL MOLLAPAZA APAZA` |
| `ANDRE JAFETH REVILLA CALDERON` |
| `LEONARDO ESTEBAN ROMERO AGUILAR` |
| `XAVIER ROMERO TICONA` |

Repositorio: <https://github.com/DiegoR-U/PROYECTO-FINAL>

---

## 2. Propósito del proyecto

El proyecto implementa una **plataforma MOOC** (cursos en línea) sobre una base de **Domain-Driven Design**, con el objetivo de:

- Gestionar **estudiantes**, **cursos** e **inscripciones**.
- Mantener un **contador de cursos** y un **backoffice** de consulta con filtros, alimentados por eventos de dominio.
- Demostrar un **pipeline CI/CD completo en Jenkins** que automatiza construcción, análisis estático, pruebas (unitarias, funcionales, de API, de rendimiento y de seguridad), gestión de issues y despliegue en contenedor Docker.

El código parte del ejemplo de [CodelyTV/java-ddd-example](https://github.com/CodelyTV/java-ddd-example), sobre el que el equipo añadió los módulos de **estudiantes** e **inscripciones**, las pruebas automatizadas y la infraestructura de CI/CD.

---

## 3. Funcionalidades

### 3.1 Casos de uso (alto nivel)

```mermaid
flowchart LR
    Est([Estudiante])
    Adm([Administrador del backoffice])
    Sis([Sistema / Bus de eventos])

    subgraph MOOC["Módulo MOOC"]
        UC1(Registrar estudiante)
        UC2(Crear curso)
        UC3(Consultar curso)
        UC4(Inscribirse en un curso)
        UC5(Consultar inscripciones de un estudiante)
        UC6(Consultar contador de cursos)
        UC7(Enviar newsletter de nuevos cursos)
        UC8(Verificar estado del servicio)
    end

    subgraph BO["Módulo Backoffice"]
        UC9(Listar cursos con filtros y orden)
        UC10(Crear curso desde formulario)
        UC11(Autenticarse con Basic Auth)
    end

    Est --> UC1
    Est --> UC4
    Est --> UC5
    Adm --> UC2
    Adm --> UC3
    Adm --> UC6
    Adm --> UC7
    Adm --> UC9
    Adm --> UC10
    Adm --> UC11
    Adm --> UC8
    Sis -. "CourseCreated" .-> UC6
    Sis -. "CourseCreated" .-> UC9
```

### 3.2 Prototipo (GUI)

El proyecto incluye interfaces web mínimas:

| Pantalla | URL | Descripción |
|---|---|---|
| Registro de estudiantes | `/students.html` | Formulario nombre, apellido y correo |
| Inscripciones | `/enrollments.html` | Inscribir un estudiante en un curso y consultar sus inscripciones |
| Backoffice: home | `http://localhost:8041/` | Página de inicio |
| Backoffice: cursos | `http://localhost:8041/courses` | Alta de cursos y listado con filtros dinámicos (campo, operador, valor) |

Estas pantallas son también el objetivo de las pruebas funcionales con Selenium.

---

## 4. Modelo de dominio

### 4.1 Diagrama de clases

```mermaid
classDiagram
    class AggregateRoot {
        <<abstract>>
        +pullDomainEvents() List~DomainEvent~
        #record(DomainEvent)
    }

    class Course {
        -CourseId id
        -CourseName name
        -CourseDuration duration
        +create(id, name, duration)$ Course
    }
    class CourseId
    class CourseName
    class CourseDuration

    class Student {
        -StudentId id
        -name
        -surname
        -email
    }
    class StudentId

    class Enrollment {
        -String id
        -StudentId studentId
        -CourseId courseId
        +matches(studentId, courseId) boolean
    }
    class EnrollmentPolicy {
        +ensureNotEnrolled(existing, studentId, courseId)
    }

    class CoursesCounter {
        -CoursesCounterId id
        -CoursesCounterTotal total
        -List~CourseId~ existingCourses
        +increment(CourseId)
        +hasIncremented(CourseId) boolean
    }

    class BackofficeCourse {
        -String id
        -String name
        -String duration
    }

    class AuthUser {
        -AuthUsername username
        -AuthPassword password
        +passwordMatches(AuthPassword) boolean
    }

    class CourseCreatedDomainEvent

    AggregateRoot <|-- Course
    Course *-- CourseId
    Course *-- CourseName
    Course *-- CourseDuration
    Course ..> CourseCreatedDomainEvent : publica
    Enrollment --> StudentId
    Enrollment --> CourseId
    Student *-- StudentId
    EnrollmentPolicy ..> Enrollment : valida
    CoursesCounter --> CourseId
    CourseCreatedDomainEvent ..> CoursesCounter : incrementa
    CourseCreatedDomainEvent ..> BackofficeCourse : proyecta
```

### 4.2 Módulos (bounded contexts)

| Módulo | Paquete | Responsabilidad |
|---|---|---|
| **mooc** | `tv.codely.mooc` | Núcleo del negocio: cursos, contador de cursos, estudiantes, inscripciones, notificaciones |
| **backoffice** | `tv.codely.backoffice` | Vista de lectura de cursos (Elasticsearch/MySQL) y autenticación del backoffice |
| **analytics** | `tv.codely.analytics` | Almacena los eventos de dominio publicados por el resto de módulos |
| **shared** | `tv.codely.shared` | Kernel compartido: buses, criterios, value objects, infraestructura común |

La comunicación entre módulos se hace mediante **eventos de dominio**. Por ejemplo, `CourseCreatedDomainEvent` actualiza el contador de cursos en *mooc* y la proyección de lectura en *backoffice*.

---

## 5. Visión general de la arquitectura

El proyecto aplica **Domain-Driven Design** con **arquitectura hexagonal (limpia)**. Cada módulo se divide en tres capas con dependencias hacia el dominio:

```
src/<modulo>/main/tv/codely/<modulo>/<agregado>/
├── domain/           Entidades, value objects, interfaces de repositorio, errores de dominio
├── application/      Casos de uso: commands, queries, handlers, servicios de aplicación
└── infrastructure/   Implementaciones: MySQL (Hibernate), Elasticsearch, en memoria
```

Los puntos de entrada (controladores REST, comandos de consola) viven fuera de los módulos, en `apps/`.

### 5.1 Diagrama de paquetes

```mermaid
flowchart TB
    subgraph APPS["apps/ (puntos de entrada)"]
        A1[mooc.backend :8030]
        A2[backoffice.backend :8040]
        A3[backoffice.frontend :8041]
    end

    subgraph SRC["src/ (módulos de negocio)"]
        subgraph MOOC[mooc]
            M1[courses]
            M2[courses_counter]
            M3[students]
            M4[enrollments]
            M5[notifications]
        end
        subgraph BO[backoffice]
            B1[courses]
            B2[auth]
        end
        subgraph AN[analytics]
            N1[domain_events]
        end
        SH[shared: buses, criteria, value objects, infraestructura]
    end

    subgraph INFRA[Infraestructura]
        DB[(MySQL)]
        RMQ[[RabbitMQ]]
        ES[(Elasticsearch)]
    end

    A1 --> MOOC
    A2 --> BO
    A3 --> BO
    A3 --> MOOC
    MOOC --> SH
    BO --> SH
    AN --> SH
    MOOC -.->|eventos de dominio| RMQ
    RMQ -.-> BO
    RMQ -.-> AN
    MOOC --> DB
    BO --> ES
    BO --> DB
```

### 5.2 Diagrama de clases de la capa de aplicación (flujo de un caso de uso)

```mermaid
classDiagram
    class CoursesPutController {
        +index(id, request) ResponseEntity
    }
    class CommandBus {
        <<interface>>
        +dispatch(Command)
    }
    class CreateCourseCommandHandler {
        +handle(CreateCourseCommand)
    }
    class CourseCreator {
        +create(id, name, duration)
    }
    class CourseRepository {
        <<interface>>
        +save(Course)
        +search(CourseId) Optional~Course~
        +matching(Criteria) List~Course~
    }
    class MySqlCourseRepository
    class InMemoryCourseRepository
    class EventBus {
        <<interface>>
        +publish(List~DomainEvent~)
    }

    CoursesPutController --> CommandBus
    CommandBus --> CreateCourseCommandHandler
    CreateCourseCommandHandler --> CourseCreator
    CourseCreator --> CourseRepository
    CourseCreator --> EventBus
    CourseRepository <|.. MySqlCourseRepository
    CourseRepository <|.. InMemoryCourseRepository
```

### 5.3 Patrones destacados

- **CQRS ligero:** `CommandBus` y `QueryBus` con handlers dedicados.
- **Repositorios** como interfaces del dominio con varias implementaciones (MySQL, Elasticsearch, en memoria, caché).
- **Eventos de dominio:** bus con RabbitMQ y *failover* a MySQL.
- **Patrón Criteria** para búsquedas con filtros, orden y paginación.
- **Políticas de dominio:** `EnrollmentPolicy` evita inscripciones duplicadas.

---

## 6. Módulos y servicios REST (OpenAPI)

La especificación completa en formato **OpenAPI 3.0** está en [`docs/openapi.yaml`](docs/openapi.yaml). Para visualizarla con Swagger UI:

```bash
docker run -p 8082:8080 -e SWAGGER_JSON=/spec/openapi.yaml \
  -v "$(pwd)/docs:/spec" swaggerapi/swagger-ui
# Abrir http://localhost:8082
```

También puedes pegar el contenido en <https://editor.swagger.io>.

### 6.1 Módulo MOOC (puerto 8030)

**Propósito:** gestión de estudiantes, cursos e inscripciones.

| Método | URL | Parámetros / Cuerpo | Respuestas |
|---|---|---|---|
| `GET` | `/health-check` | n/a | `200` |
| `POST` | `/students` | JSON `{name, surname, email}` | `201`, `400` (datos inválidos), `409` (correo duplicado) |
| `PUT` | `/courses/{id}` | Path `id` (UUID). JSON `{name, duration}` | `201` |
| `GET` | `/courses/{id}` | Path `id` (UUID) | `200`, `404` |
| `GET` | `/courses-counter` | n/a | `200` `{total}`, `404` si no está inicializado |
| `PUT` | `/newsletter/{id}` | Path `id` (UUID) | `201` |
| `POST` | `/enrollments` | JSON `{studentId, courseId}` | `201`, `400`, `404` (curso o estudiante), `409` (ya inscrito) |
| `GET` | `/students/{id}/enrollments` | Path `id` (UUID del estudiante) | `200` (lista, vacía si no hay), `400` |

### 6.2 Módulo Backoffice (puerto 8040)

**Propósito:** consulta de cursos con filtros y verificación de estado protegida.

| Método | URL | Parámetros | Respuestas |
|---|---|---|---|
| `GET` | `/courses` | Query: `filters[i][field]`, `filters[i][operator]`, `filters[i][value]`, `order_by`, `order`, `limit`, `offset` | `200` lista de cursos |
| `GET` | `/health-check` | Cabecera `Authorization: Basic ...` | `200`, `401` sin credenciales, `403` credenciales inválidas |

Operadores de filtro: `=`, `CONTAINS`, `>`, `<`.

### 6.3 Modelos clave

| Modelo | Tipo | Campos |
|---|---|---|
| `Course` | Agregado raíz | `id` (UUID), `name`, `duration` |
| `Student` | Agregado | `id`, `name`, `surname`, `email` |
| `Enrollment` | Entidad | `id`, `studentId`, `courseId` (único por par estudiante-curso) |
| `CoursesCounter` | Agregado | `id`, `total`, `existingCourses` |
| `BackofficeCourse` | Proyección de lectura | `id`, `name`, `duration` |
| `AnalyticsDomainEvent` | Entidad | `id`, `aggregateId`, `name`, `body` |

---

## 7. Pipeline CI/CD

El pipeline está definido en el [`Jenkinsfile`](Jenkinsfile) y se ejecuta en Jenkins (con SonarQube) levantado con `ci/jenkins/docker-compose.yml`. Se dispara por **commit** (`pollSCM('H/2 * * * *')`, o webhook de GitHub).

```mermaid
flowchart LR
    S1[1. Checkout] --> S2[2. Build]
    S2 --> S3[3. Infraestructura de pruebas]
    S3 --> S4[4. Pruebas unitarias]
    S4 --> S5[5. SonarQube]
    S5 --> S6[6. Selenium]
    S6 --> S7[7. REST Assured]
    S7 --> S8[8. JMeter]
    S8 --> S9[9. OWASP ZAP]
    S9 --> S10[10. Despliegue Docker]
    S10 --> S11[11. GitHub Issues]
```

| # | Etapa | Herramienta | Detalle de implementación |
|---|---|---|---|
| 1 | **Checkout** | Git | `checkout scm` del repositorio |
| 2 | **Construcción automática** | Gradle | `./gradlew clean bootJar -x test` genera el JAR ejecutable |
| 3 | **Infraestructura de pruebas** | Docker Compose | `ci/docker-compose.test.yml` levanta MySQL, RabbitMQ, Elasticsearch, la app (`ci/app/Dockerfile`) y Selenium (Chromium). `ci/init-db.sh` crea las bases `mooc` y `backoffice` |
| 4 | **Pruebas unitarias e integración** | JUnit 5 + JaCoCo | `./gradlew test jacocoTestReport`. Resultados publicados con `junit` en Jenkins |
| 5 | **Análisis estático** | SonarQube | `./gradlew sonar` con `withSonarQubeEnv('SonarQube')`. Proyecto `proyecto-final-mooc`. Cobertura importada desde el XML de JaCoCo. Muestra el Quality Gate en Jenkins |
| 6 | **Pruebas funcionales** | Selenium (Maven) | `mvn -f selenium-tests/pom.xml test`. Navegador remoto vía `SELENIUM_REMOTE_URL`. Cubre registro de estudiantes, inscripciones y consulta de cursos |
| 7 | **Pruebas de contrato de API** | REST Assured (Maven) | `mvn -f api-tests/pom.xml test`. Valida códigos de estado, cuerpos y tiempo de respuesta menor a 2 s |
| 8 | **Pruebas de rendimiento** | Apache JMeter | Contenedor `justb4/jmeter` ejecuta `performance-tests/mooc_load_test.jmx` (20 hilos x 3 iteraciones). Genera `results.jtl` y reporte HTML |
| 9 | **Pruebas de seguridad** | OWASP ZAP | `zap-baseline.py` contra la app. Genera `zap-report.html` y `zap-report.json` |
| 10 | **Gestión de entrega (despliegue)** | Docker | Levanta el contenedor `mooc-prod-app` (puerto 8031) y verifica `/health-check` con reintentos |
| 11 | **Gestión de issues** | GitHub Issues (API) | Comenta en los issues referenciados en los commits (`#N`). Si el pipeline falla, crea automáticamente un issue con etiqueta `bug` |

**Acciones posteriores (`post`):**

- Notificación al equipo mediante *webhook* (`team-webhook`).
- Archivado de artefactos: `docs/openapi.yaml`, resultados de JMeter y reportes de ZAP.
- Limpieza de la red Docker de pruebas.

**Credenciales de Jenkins requeridas:** `github-token` (API de GitHub), `team-webhook` (notificaciones), y la conexión **SonarQube** configurada en *Manage Jenkins → System*.

La guía detallada para levantar Jenkins y SonarQube está en [`ci/jenkins/README.md`](ci/jenkins/README.md).

---

## 8. Gestión de tareas y planificación de releases

La gestión del trabajo se realiza con **GitHub Projects** (tablero Kanban/Scrum), enlazado con issues, commits y releases.

- **Tablero:** `<COMPLETAR: URL del GitHub Project>`
- **Columnas sugeridas:** Backlog → Por hacer → En progreso → En revisión → Hecho
- **Tipos de issue:** requisito, mejora, corrección (etiquetas `enhancement`, `bug`, etc.)

**Flujo de trabajo:**

```mermaid
flowchart LR
    P[GitHub Project] --> I[Issue]
    I --> C[Commit con #N]
    C --> J[Pipeline Jenkins]
    J --> K[Comentario automático en el Issue]
    J --> R[GitHub Release]
```

1. Cada solicitud de cambio se registra como **Issue** y se asigna al tablero.
2. Los commits referencian el issue (`feat: inscripciones #12`).
3. Jenkins valida el commit y deja un comentario de seguimiento en el issue (etapa 11).
4. Si el pipeline falla, se crea automáticamente un issue de defecto.
5. Al cerrar un hito, se publica una **GitHub Release** con etiqueta de versión.

**Releases:** `<COMPLETAR: enlace a GitHub Releases y versiones publicadas>`

---

## 9. Cómo ejecutar el proyecto

**Requisitos:** Java 21, Docker y Docker Compose.

```bash
# 1. Clonar
git clone https://github.com/DiegoR-U/PROYECTO-FINAL.git
cd PROYECTO-FINAL

# 2. Levantar MySQL, RabbitMQ y Elasticsearch
make start            # usa docker-compose.ci.yml

# 3. Compilar y probar
make build
make run-tests

# 4. Arrancar las aplicaciones
make start-mooc_backend          # http://localhost:8030
make start-backoffice_frontend   # http://localhost:8041
```

**Levantar Jenkins y SonarQube:**

```bash
docker compose -f ci/jenkins/docker-compose.yml up -d --build
# Jenkins:   http://localhost:8080
# SonarQube: http://localhost:9000
```

**Ejecutar las pruebas por separado:**

```bash
./gradlew test jacocoTestReport        # unitarias + cobertura
mvn -f selenium-tests/pom.xml test     # funcionales (requiere app y Selenium)
mvn -f api-tests/pom.xml test          # contrato de API (APP_URL=http://localhost:8030)
```

---

## 10. Estructura del repositorio

```
.
├── apps/                  Puntos de entrada (controladores, configuración Spring)
│   ├── main/              mooc_backend, backoffice_backend, backoffice_frontend
│   └── test/              Pruebas de controladores
├── src/
│   ├── mooc/              Módulo MOOC (courses, students, enrollments, ...)
│   ├── backoffice/        Módulo Backoffice (courses, auth)
│   ├── analytics/         Módulo Analytics (domain_events)
│   └── shared/            Kernel compartido
├── api-tests/             Pruebas de contrato (REST Assured)
├── selenium-tests/        Pruebas funcionales (Selenium)
├── performance-tests/     Plan de carga JMeter
├── ci/                    Infraestructura CI (Jenkins, Docker, init de BD)
├── docs/openapi.yaml      Especificación OpenAPI 3.0
├── Jenkinsfile            Definición del pipeline
└── docker-compose*.yml    Entornos de desarrollo y CI
```

---

## 11. Créditos

Proyecto basado en [CodelyTV/java-ddd-example](https://github.com/CodelyTV/java-ddd-example). Extendido por el equipo `<COMPLETAR>` para el curso de Ingeniería de Software II.
