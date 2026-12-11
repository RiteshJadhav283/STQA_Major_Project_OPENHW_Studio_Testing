pipeline {
    agent any

    triggers {
        githubPush()
    }

    tools {
        maven 'Maven'
        jdk 'JDK'
    }

    stages {
        stage('Checkout') {
            when {
                branch 'main'
            }
            steps {
                checkout scm
            }
        }

        stage('Maven Selenium Tests') {
            when {
                branch 'main'
            }
            steps {
                sh 'mvn clean test'
            }
        }

        stage('Install Node Dependencies') {
            when {
                branch 'main'
            }
            steps {
                sh 'npm ci'
            }
        }

        stage('Cypress E2E Test') {
            when {
                branch 'main'
            }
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
