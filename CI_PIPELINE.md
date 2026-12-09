# CI/CD local con Jenkins

## Requisitos del agente Jenkins

- Java 21
- Docker + Docker Compose
- Jenkins user in the `docker` group
- Firefox + geckodriver (or Selenium Manager-capable installation)
- SonarQube on `http://localhost:9000`
- SonarScanner at `/opt/sonar-scanner/bin/sonar-scanner`
- Jenkins Secret Text credential with ID `sonar-token`
- JMeter 5.6.3 at `/home/diego/Downloads/apache-jmeter-5.6.3/bin/jmeter`

One-time Docker permission setup:

```bash
sudo usermod -aG docker jenkins
sudo systemctl restart jenkins
```

## Pipeline

Use the repository `Jenkinsfile`. It executes:

1. Spotless format check
2. Docker test infrastructure
3. Unit/integration tests and JaCoCo reports
4. Build
5. SonarQube analysis
6. Application startup
7. Selenium functional tests (headless Firefox)
8. JMeter performance test
9. OWASP ZAP baseline scan
10. Report archival and Docker cleanup

The ZAP stage archives findings but is report-only by default so known security findings do not hide results from later pipeline stages.
