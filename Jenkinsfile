pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK17'
    }

    environment {
        DOCKERHUB_CREDENTIALS = credentials('docker-hub-credentials')
        APP_NAME = 'springboot-ci-cd-demo'
        DOCKER_IMAGE = "yourdockerhub/${APP_NAME}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }

        stage('Build Docker Image') {
            steps {
                script {
                    docker.build("${DOCKER_IMAGE}:${BUILD_NUMBER}")
                }
            }
        }

        stage('Push Docker Image') {
            steps {
                script {
                    docker.withRegistry('https://index.docker.io/v1/', 'docker-hub-credentials') {
                        docker.image("${DOCKER_IMAGE}:${BUILD_NUMBER}").push()
                        docker.image("${DOCKER_IMAGE}:${BUILD_NUMBER}").push('latest')
                    }
                }
            }
        }

        stage('Deploy') {
            steps {
                script {
                    // Stop and remove existing container
                    sh 'docker stop ${APP_NAME} || true'
                    sh 'docker rm ${APP_NAME} || true'

                    // Run new container
                    sh """
                    docker run -d \
                        --name ${APP_NAME} \
                        -p 8080:8080 \
                        -e SPRING_PROFILES_ACTIVE=prod \
                        --restart unless-stopped \
                        ${DOCKER_IMAGE}:${BUILD_NUMBER}
                    """
                }
            }
        }

        stage('Health Check') {
            steps {
                script {
                    sleep 10
                    def response = sh(script: "curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/actuator/health", returnStdout: true).trim()
                    if (response != "200") {
                        error "Health check failed with status: ${response}"
                    } else {
                        echo "Application is healthy!"
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline succeeded! ✅'
            emailext (
                subject: "SUCCESS: Pipeline ${currentBuild.fullDisplayName}",
                body: "The pipeline ${env.BUILD_URL} completed successfully.",
                to: 'youremail@example.com'
            )
        }
        failure {
            echo 'Pipeline failed! ❌'
            emailext (
                subject: "FAILURE: Pipeline ${currentBuild.fullDisplayName}",
                body: "The pipeline ${env.BUILD_URL} failed. Please check logs.",
                to: 'youremail@example.com'
            )
        }
        always {
            echo 'Pipeline completed. Cleaning up workspace...'
            cleanWs()
        }
    }
}