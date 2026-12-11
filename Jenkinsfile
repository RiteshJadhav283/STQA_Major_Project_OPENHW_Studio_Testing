pipeline {
    agent any

    triggers {
        githubPush()
    }

    environment {
        PATH = "/opt/homebrew/bin:/Users/riteshjadhav/.nvm/versions/node/v22.17.0/bin:${env.PATH}"
    }

    stages {
        stage('Maven Selenium Tests') {
            steps {
                sh 'mvn clean test'
            }
        }

        stage('Install Node Dependencies') {
            steps {
                sh 'npm ci'
            }
        }

        stage('Cypress E2E Test') {
            steps {
                withCredentials([
                    string(credentialsId: 'openhw-email', variable: 'CYPRESS_email'),
                    string(credentialsId: 'openhw-password', variable: 'CYPRESS_password'),
                    string(credentialsId: 'openhw-expected-name', variable: 'CYPRESS_expectedName')
                ]) {
                    sh 'npx cypress run --spec cypress/e2e/complete-circuit-flow.cy.js'
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts artifacts: 'cypress/screenshots/**/*.png', allowEmptyArchive: true
        }
    }
}
