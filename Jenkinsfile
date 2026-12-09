pipeline {
    agent any

    environment {
        SONAR_TOKEN = credentials('sonar-token')
        JMETER = '/home/diego/Downloads/apache-jmeter-5.6.3/bin/jmeter'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Prepare source') {
            steps {
                sh '''
                    rsync -a --delete \
                      --exclude='.git' \
                      --exclude='build' \
                      --exclude='.gradle' \
                      /home/diego/java-ddd-example/ "$WORKSPACE/"
                    chmod +x gradlew ci/*.sh
                    rm -rf reports
                    mkdir -p reports/jmeter reports/zap
                '''
            }
        }

        stage('Preflight') {
            steps {
                sh '''
                    java -version
                    docker --version
                    docker compose version
                    /opt/sonar-scanner/bin/sonar-scanner --version
                    test -x "$JMETER"
                    curl -fsS http://127.0.0.1:9000/api/system/status >/dev/null
                '''
            }
        }

        stage('Static format check') {
            steps {
                sh './gradlew spotlessCheck'
            }
        }

        stage('Start test infrastructure') {
            steps {
                sh '''
                    docker compose -f docker-compose.ci.yml down --remove-orphans || true
                    docker compose -f docker-compose.ci.yml up -d --build
                    for i in $(seq 1 60); do
                      mysql_ok=0
                      es_ok=0
                      rabbit_ok=0
                      docker exec codely-java_ddd_example-mysql mysqladmin --user=root --password= --host 127.0.0.1 ping --silent >/dev/null 2>&1 && mysql_ok=1
                      curl -fsS http://127.0.0.1:9200 >/dev/null 2>&1 && es_ok=1
                      (echo > /dev/tcp/127.0.0.1/5630) >/dev/null 2>&1 && rabbit_ok=1
                      if [ "$mysql_ok" = 1 ] && [ "$es_ok" = 1 ] && [ "$rabbit_ok" = 1 ]; then
                        echo "Test infrastructure is ready"
                        exit 0
                      fi
                      sleep 2
                    done
                    echo "Test infrastructure did not become ready" >&2
                    docker compose -f docker-compose.ci.yml ps
                    exit 1
                '''
            }
        }

        stage('Unit + integration tests') {
            steps {
                sh './gradlew clean test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/build/test-results/test/*.xml'
                }
            }
        }

        stage('Build') {
            steps {
                sh './gradlew build -x test'
            }
        }

        stage('SonarQube') {
            steps {
                sh '''
                    /opt/sonar-scanner/bin/sonar-scanner \
                      -Dsonar.host.url=http://localhost:9000 \
                      -Dsonar.token=$SONAR_TOKEN
                '''
            }
        }

        stage('Start application') {
            steps {
                sh '''
                    docker compose up -d --build \
                      backoffice_backend_server_java \
                      backoffice_frontend_server_java \
                      mooc_backend_server_java
                    ./ci/wait-for-http.sh http://127.0.0.1:8040/health-check backoffice-backend 90
                    ./ci/wait-for-http.sh http://127.0.0.1:8041/health-check backoffice-frontend 90
                    ./ci/wait-for-http.sh http://127.0.0.1:8030/health-check mooc-backend 90
                '''
            }
        }

        stage('Functional tests') {
            steps {
                sh './gradlew functionalTest'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'build/test-results/functionalTest/*.xml'
                }
            }
        }

        stage('Performance - JMeter') {
            steps {
                sh '''
                    rm -rf reports/jmeter/html
                    "$JMETER" -n \
                      -t performance/course-performance.jmx \
                      -Jusers=50 -Jramp=10 -Jloops=1 \
                      -l reports/jmeter/results.jtl \
                      -e -o reports/jmeter/html
                '''
            }
        }

        stage('Security - OWASP ZAP') {
            steps {
                sh './ci/zap-scan.sh'
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'reports/**/*, **/build/reports/**/*', allowEmptyArchive: true
            sh 'docker compose down --remove-orphans || true'
            sh 'docker compose -f docker-compose.ci.yml down --remove-orphans || true'
        }
    }
}
