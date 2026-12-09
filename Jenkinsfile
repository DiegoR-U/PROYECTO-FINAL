pipeline {
    agent any

    triggers {
        pollSCM('H/2 * * * *')
    }

    environment {
        SONAR_HOST_URL = 'http://sonarqube:9000'
        APP_URL        = 'http://app:8030'
        SELENIUM_REMOTE_URL = 'http://selenium:4444/wd/hub'
        GITHUB_REPO    = 'DiegoR-U/PROYECTO-FINAL'
    }

    stages {
        stage('1. Checkout') {
            steps {
                checkout scm
            }
        }

        stage('2. Build') {
            steps {
                sh './gradlew clean bootJar -x test'
            }
        }

        stage('3. Start Test Infrastructure') {
            steps {
                sh '''
                    docker compose -p ci-test -f ci/docker-compose.test.yml down -v || true
                    docker compose -p ci-test -f ci/docker-compose.test.yml up -d --build --wait
                    ./ci/init-db.sh
                    docker network connect ci-test_default $(hostname) || true
                '''
            }
        }

        stage('4. Unit & Integration Tests (JaCoCo)') {
            steps {
                sh './gradlew test jacocoTestReport'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/build/test-results/test/*.xml'
                }
            }
        }

        stage('5. Static Analysis (SonarQube)') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        ./gradlew sonar \
                          -Dsonar.projectKey=proyecto-final-mooc \
                          -Dsonar.projectName="Proyecto Final MOOC" \
                          -Dsonar.java.binaries=build/classes \
                          -Dsonar.coverage.jacoco.xmlReportPaths=build/reports/jacoco/test/jacocoTestReport.xml
                    '''
                }
            }
        }

        stage('6. Functional UI Tests (Selenium)') {
            steps {
                sh 'mvn -f selenium-tests/pom.xml test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'selenium-tests/target/surefire-reports/*.xml'
                }
            }
        }

        stage('7. API Contract Tests (REST Assured)') {
            steps {
                sh 'mvn -f api-tests/pom.xml test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'api-tests/target/surefire-reports/*.xml'
                }
            }
        }

        stage('8. Performance Tests (Apache JMeter)') {
            steps {
                sh '''
                    docker run --rm --volumes-from $(hostname) alpine rm -rf "${WORKSPACE}/performance-tests/report" "${WORKSPACE}/performance-tests/results.jtl"
                    mkdir -p performance-tests/report
                    docker run --rm --network ci-test_default \
                      --volumes-from $(hostname) -w "${WORKSPACE}/performance-tests" \
                      justb4/jmeter:latest \
                      -n -t mooc_load_test.jmx \
                      -JTARGET_HOST=app \
                      -JTARGET_PORT=8030 \
                      -l results.jtl \
                      -e -o report
                '''
            }
        }

        stage('9. Security Scan (OWASP ZAP)') {
 	   steps {
 	       sh '''
        	docker run --rm --volumes-from $(hostname) alpine rm -rf "${WORKSPACE}/security-tests"
            	mkdir -p security-tests
            	chmod 777 security-tests

            	# Ruta real en el host del volumen montado en /var/jenkins_home
            	HOST_HOME=$(docker inspect $(hostname) \
              	--format '{{range .Mounts}}{{if eq .Destination "/var/jenkins_home"}}{{.Source}}{{end}}{{end}}')
            	[ -n "$HOST_HOME" ] || { echo "No se encontró el mount de /var/jenkins_home"; exit 1; }

            	HOST_WS="${HOST_HOME}${WORKSPACE#/var/jenkins_home}"
            	echo "ZAP bind mount: ${HOST_WS}/security-tests -> /zap/wrk"

            	docker run --rm --network ci-test_default -u 0 \
              	-v "${HOST_WS}/security-tests:/zap/wrk:rw" \
              	ghcr.io/zaproxy/zaproxy:stable \
              	zap-baseline.py -t http://app:8030 -r zap-report.html -J zap-report.json -I
       		'''
	    }
	}

        stage('10. Deploy Production Container') {
            steps {
                sh '''
                    docker rm -f mooc-prod-app || true
                    docker run -d \
                      --name mooc-prod-app \
                      --network ci-test_default \
                      -p 8031:8030 \
                      ci-test-app:latest
                    for i in $(seq 1 20); do
                      if curl -sf http://mooc-prod-app:8030/health-check >/dev/null; then
                        echo "Despliegue productivo verificado en puerto 8031 (contenedor mooc-prod-app)"
                        curl -s http://mooc-prod-app:8030/health-check
                        exit 0
                      fi
                      sleep 2
                    done
                    echo "Timeout esperando el contenedor productivo"
                    exit 1
                '''
            }
        }
        stage('11. Issue Management (GitHub Issues)') {
            steps {
                script {
                    try {
                        withCredentials([string(credentialsId: 'github-token', variable: 'GITHUB_TOKEN')]) {
                            sh '''
                                COMMIT=$(git rev-parse HEAD)
                                DESDE="${GIT_PREVIOUS_SUCCESSFUL_COMMIT:-${COMMIT}~1}"
                                ISSUES=$(git log --format=%B "${DESDE}..${COMMIT}" 2>/dev/null | grep -oE '#[0-9]+' | tr -d '#' | sort -un || true)
                                if [ -z "$ISSUES" ]; then
                                    echo "No hay issues referenciados en los commits de esta ejecucion"
                                    exit 0
                                fi
                                for N in $ISSUES; do
                                    printf '{"body":"Validado por el pipeline CI/CD: build #%s en verde (construccion, SonarQube, pruebas unitarias, funcionales, API, rendimiento y seguridad).\\\\nCommit: %s\\\\nDetalle: %s"}' "${BUILD_NUMBER}" "${COMMIT}" "${BUILD_URL}" > comentario.json
                                    CODIGO=$(curl -s -o /dev/null -w '%{http_code}' -X POST \
                                      -H "Authorization: Bearer ${GITHUB_TOKEN}" \
                                      -H "Accept: application/vnd.github+json" \
                                      "https://api.github.com/repos/${GITHUB_REPO}/issues/${N}/comments" \
                                      --data @comentario.json)
                                    echo "Issue #${N}: comentario de seguimiento (HTTP ${CODIGO})"
                                done
                            '''
                        }
                    } catch (error) {
                        echo "Gestion de issues omitida: ${error}"
                    }
                }
            }
        }
    }

    post {
        failure {
            script {
                try {
                    withCredentials([string(credentialsId: 'github-token', variable: 'GITHUB_TOKEN')]) {
                        sh '''
                            COMMIT=$(git rev-parse HEAD)
                            printf '{"title":"Pipeline fallido: build #%s (commit %.7s)","body":"El pipeline CI/CD fallo en el build #%s.\\\\nCommit: %s\\\\nConsola: %s","labels":["bug"]}' "${BUILD_NUMBER}" "${COMMIT}" "${BUILD_NUMBER}" "${COMMIT}" "${BUILD_URL}" > issue.json
                            CODIGO=$(curl -s -o /dev/null -w '%{http_code}' -X POST \
                              -H "Authorization: Bearer ${GITHUB_TOKEN}" \
                              -H "Accept: application/vnd.github+json" \
                              "https://api.github.com/repos/${GITHUB_REPO}/issues" \
                              --data @issue.json)
                            echo "Issue de defecto creado en GitHub (HTTP ${CODIGO})"
                        '''
                    }
                } catch (error) {
                    echo "No se pudo crear el issue de defecto: ${error}"
                }
            }
        }
        always {
            script {
                try {
                    withEnv(["RESULTADO=${currentBuild.currentResult}"]) {
                        withCredentials([string(credentialsId: 'team-webhook', variable: 'TEAM_WEBHOOK')]) {
                            sh '''
                                COMMIT=$(git rev-parse --short HEAD)
                                MENSAJE="Pipeline PROYECTO-FINAL build #${BUILD_NUMBER}: ${RESULTADO} (commit ${COMMIT}). Detalle: ${BUILD_URL}"
                                printf '{"text":"%s","content":"%s"}' "$MENSAJE" "$MENSAJE" > notificacion.json
                                CODIGO=$(curl -s -o /dev/null -w '%{http_code}' -X POST \
                                  -H "Content-Type: application/json" \
                                  "${TEAM_WEBHOOK}" --data @notificacion.json)
                                echo "Notificacion enviada al equipo (HTTP ${CODIGO})"
                            '''
                        }
                    }
                } catch (error) {
                    echo "Notificacion al equipo omitida: ${error}"
                }
            }
            sh 'docker network disconnect ci-test_default $(hostname) || true'
            archiveArtifacts artifacts: 'docs/openapi.yaml, performance-tests/results.jtl, performance-tests/report/**, security-tests/**', allowEmptyArchive: true
        }
    }
}
