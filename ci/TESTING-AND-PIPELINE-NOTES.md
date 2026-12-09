# Testing and pipeline notes

The project keeps browser and API checks separated from regular unit tests so Jenkins can report each rubric item independently.

## Unit tests (JUnit + Mockito)

```bash
./gradlew :shared:test :mooc:test :backoffice:test :analytics:test
```

Student, Course and Enrollment application tests use JUnit 5. Mockito is used for collaborators/repositories in the application-service tests.

## Functional tests (Selenium)

Requires the application services already running on ports 8030, 8040 and 8041 and Firefox/geckodriver available.

```bash
./gradlew functionalTest
```

The functional suite covers Courses, Student registration and the Student -> Course Enrollment flow.

## API tests

Requires the same running services:

```bash
./gradlew apiTest
```

The API suite validates HTTP status codes, response time and business behaviour (including duplicate student validation).

## Performance and security

Existing assets remain in:

- `performance/course-performance.jmx` (JMeter)
- `ci/zap-scan.sh` (OWASP ZAP)

These should remain independent Jenkins stages so the rubric evidence is visible in the stage view.
