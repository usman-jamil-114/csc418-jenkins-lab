pipeline {
    agent any

    environment {
        REG_NO = 'FA23-BSE-192'
        APP_NAME = 'calc-app'
        IMAGE = "calc-app:${BUILD_NUMBER}"
    }

    options {
        skipDefaultCheckout()
        timeout(time: 20, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '5'))
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B -DskipTests package'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t $IMAGE .'
            }
        }

        stage('Approval') {
            options {
                timeout(time: 5, unit: 'MINUTES')
            }
            steps {
                input message: "Deploy build #${BUILD_NUMBER} to the server?", ok: 'Deploy'
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f $APP_NAME || true
                    docker run -d --name $APP_NAME -p 8081:8080 \
                        -e REG_NO=$REG_NO -e BUILD_NO=$BUILD_NUMBER $IMAGE
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    sleep 5
                    curl -fsS http://localhost:8081/
                    curl -fsS "http://localhost:8081/add?a=2&b=3" | grep -x 5
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: ${IMAGE} is running on port 8081"
        }
        failure {
            echo 'FAILED: open the red stage and read its log'
        }
        always {
            sh 'docker image prune -f || true'
        }
    }
}
