# PROYECTO-FINAL

Proyecto final de **Ingeniería de Software II** basado en el proyecto Open Source `CodelyTV/java-ddd-example`.

El objetivo fue evolucionar la aplicación incorporando nuevas funcionalidades, pruebas automatizadas y un pipeline de integración continua con Jenkins, siguiendo una arquitectura modular basada en **Domain-Driven Design (DDD)**.

Repositorio:

```text
https://github.com/DiegoR-U/PROYECTO-FINAL
```

---

## Índice

1. Propósito
2. Funcionalidades
3. Arquitectura y módulos
4. Tecnologías utilizadas
5. Pruebas
6. Pipeline CI/CD
7. Gestión del proyecto
8. Ejecución

---

## 1. Propósito

El proyecto busca aplicar prácticas de Ingeniería de Software sobre una aplicación Java real, incluyendo:

- Desarrollo modular.
- Domain-Driven Design.
- GitFlow.
- Pruebas automatizadas.
- Análisis estático.
- Cobertura de código.
- Pruebas funcionales.
- Pruebas de API.
- Pruebas de rendimiento.
- Pruebas de seguridad.
- Integración continua mediante Jenkins.
- Gestión del trabajo mediante GitHub Projects e Issues.

---

## 2. Funcionalidades

El proyecto original fue ampliado principalmente en los módulos relacionados con **Courses, Students, Enrollment y Reviews**.

### Courses

Se trabajaron funcionalidades como:

- Crear cursos.
- Buscar cursos.
- Listar cursos.
- Filtrar cursos por diferentes criterios.
- Validar datos de creación.
- Persistir cursos mediante repositorios.
- Probar operaciones de búsqueda y filtrado.

Entre los escenarios funcionales probados se encuentran:

```text
create_and_find_a_course
reject_a_course_with_empty_name
filter_an_existing_course_by_name
```

---

### Students

Se incorporó un módulo para la gestión de estudiantes.

Entre las operaciones desarrolladas y probadas están:

- Registrar estudiantes.
- Listar estudiantes.
- Buscar estudiantes.
- Validar nombres vacíos.
- Validar correos electrónicos.
- Evitar registros con emails duplicados.
- Recuperar estudiantes para utilizarlos en otras operaciones.

Entre las pruebas implementadas se encuentran:

```text
StudentRegistrarShould
AllStudentsSearcherShould
InMemoryStudentRepositoryShould
```

---

### Enrollment

Se incorporó la funcionalidad de matrícula o inscripción de estudiantes.

El flujo permite relacionar:

```text
Student
   +
Course
   ↓
Enrollment
```

Esta funcionalidad fue validada mediante pruebas automatizadas y pruebas funcionales con Selenium.

---

### Reviews

También se incorporaron cambios relacionados con el módulo de Reviews, manteniendo la estructura modular y DDD del proyecto.

---

## 3. Arquitectura y módulos

El proyecto mantiene la arquitectura del proyecto base `java-ddd-example`.

Los módulos principales son:

```text
analytics
backoffice
mooc
shared
```

Cada módulo mantiene separación entre:

```text
Domain
Application
Infrastructure
```

### Domain

Contiene:

- Entidades.
- Agregados.
- Value Objects.
- Interfaces de repositorios.
- Eventos de dominio.

### Application

Contiene:

- Commands.
- Command Handlers.
- Queries.
- Query Handlers.
- Casos de uso.

### Infrastructure

Contiene:

- Controllers.
- Persistencia.
- Repositorios.
- Configuración de Spring.
- Integraciones externas.

De forma simplificada:

```text
HTTP / Web
    ↓
Controller
    ↓
Application
    ↓
Domain
    ↓
Repository
    ↓
MySQL
```

---

## 4. Tecnologías utilizadas

### Backend

- Java.
- Spring Boot.
- Spring MVC.
- Gradle.
- MySQL.

### Arquitectura

- Domain-Driven Design.
- Arquitectura modular.
- Clean Code.
- Principios SOLID.

### Testing

- JUnit.
- Mocking.
- Selenium.
- Apache JMeter.
- OWASP ZAP.

### Calidad

- JaCoCo.
- SonarQube.
- Spotless.

### DevOps

- Jenkins.
- Docker.
- Docker Compose.
- Git.
- GitHub.

---

## 5. Pruebas

Durante el proyecto se incorporaron diferentes niveles de pruebas.

### Pruebas unitarias

Se utilizaron JUnit y mocking para validar los casos de uso y componentes individuales.

Ejemplo:

```text
CreateCourseCommandHandlerShould
StudentRegistrarShould
```

---

### Pruebas de integración

Se realizaron pruebas sobre repositorios y persistencia utilizando MySQL.

Durante el desarrollo fue necesario corregir la configuración de los `TransactionManager` utilizados por los diferentes contextos.

---

### Pruebas funcionales

Se utilizaron Selenium, Firefox y GeckoDriver.

Se validaron escenarios de:

```text
Courses
Students
Enrollment
```

La batería funcional estable utilizada en el pipeline alcanzó:

```text
17 de 18 pruebas funcionales ejecutadas correctamente
```

La prueba de filtrado de cursos por nombre presentó un problema de Selenium relacionado con `StaleElementReferenceException` y fue separada de la ejecución estable.

---

### Cobertura

La cobertura se genera mediante:

```text
JaCoCo
```

para los principales módulos del proyecto.

---

### Pruebas de API

El pipeline ejecuta validaciones automáticas de los endpoints antes de las pruebas funcionales.

Estas pruebas permiten comprobar:

- códigos HTTP;
- respuesta del servicio;
- valores esperados;
- comportamiento de los endpoints.

---

### Pruebas de rendimiento

Se utilizó:

```text
Apache JMeter
```

para realizar pruebas de carga.

La configuración final del pipeline permitió ejecutar pruebas con:

```text
100 usuarios
```

---

### Pruebas de seguridad

Se utilizó:

```text
OWASP ZAP
```

para realizar análisis dinámico de seguridad sobre la aplicación.

---

## 6. Pipeline CI/CD

Se implementó un pipeline declarativo mediante:

```text
Jenkinsfile
```

El flujo general es:

```text
GitHub
   ↓
Jenkins
   ↓
Prepare / Preflight
   ↓
Spotless
   ↓
Docker / Infraestructura
   ↓
Unit Tests
   ↓
Integration Tests
   ↓
JaCoCo
   ↓
Build
   ↓
SonarQube
   ↓
API Tests
   ↓
Selenium
   ↓
JMeter
   ↓
OWASP ZAP
```

### Etapas principales

#### Construcción automática

Gradle se utiliza para:

- gestionar dependencias;
- compilar;
- ejecutar pruebas;
- generar artefactos.

#### Análisis estático

Se utiliza SonarQube integrado con Jenkins.

#### Pruebas unitarias

JUnit y mocking.

#### Pruebas funcionales

Selenium con Firefox y GeckoDriver.

#### Performance

Apache JMeter.

#### Seguridad

OWASP ZAP.

#### Contenedores

Docker se utiliza para levantar la infraestructura requerida por las pruebas.

La ejecución integrada del pipeline llegó a finalizar correctamente con:

```text
Finished: SUCCESS
```

---

## 7. Gestión del proyecto

Se utiliza GitFlow mediante las ramas:

```text
main
development
feature/*
```

El flujo de trabajo es:

```text
main
  ↓
development
  ↓
feature/*
  ↓
development
  ↓
main
```

Se utilizaron ramas como:

```text
feature/cicd-pipeline
feature/consolidacion-pipeline
feature/course-tests
feature/courses-counter-tests
feature/functional-tests-xavier
feature/course-pipeline
```

Además, se utiliza:

```text
GitHub Projects
+
GitHub Issues
```

para gestionar:

- nuevos requisitos;
- mejoras;
- correcciones;
- pruebas;
- tareas técnicas.

El objetivo es mantener trazabilidad entre:

```text
Issue
  ↓
Branch
  ↓
Commit
  ↓
Pull Request
```

---

## 8. Ejecución

### Compilar

Linux:

```bash
./gradlew build
```

Windows:

```cmd
gradlew.bat build
```

### Ejecutar pruebas

Linux:

```bash
./gradlew test
```

Windows:

```cmd
gradlew.bat test
```

Ejemplo de una prueba concreta:

```cmd
gradlew.bat :mooc:test --tests "*CreateCourseCommandHandlerShould"
```

### Docker

Levantar infraestructura:

```bash
docker compose up -d
```

Detener infraestructura:

```bash
docker compose down
```

---
