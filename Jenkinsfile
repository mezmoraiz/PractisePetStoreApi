// Verify automatic CI trigger using Poll SCM
pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    options {
        timestamps()
        skipDefaultCheckout()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '30'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Run API Tests') {
            steps {
                sh 'mvn -B test'
            }
        }
    }

    post {
        always {
            sh '''
                mkdir -p target/allure-results

                cat > target/allure-results/environment.properties <<EOF
Project=PetStore API
Test.Type=API Automation
Java.Version=$(java -version 2>&1 | head -n 1)
Maven.Version=$(mvn -version | head -n 1)
OS=$(uname -s)
Architecture=$(uname -m)
Infrastructure=Docker / WSL2
CI.System=Jenkins
Build.Number=$BUILD_NUMBER
Git.Branch=$GIT_BRANCH
Git.Commit=$GIT_COMMIT
EOF
            '''

            script {
                try {
                    junit testResults: 'target/surefire-reports/TEST-TestSuite.xml'
                } finally {
                    allure([
                        commandline: 'Allure2',
                        includeProperties: false,
                        reportBuildPolicy: 'ALWAYS',
                        results: [[path: 'target/allure-results']]
                    ])
                }
            }
        }

        success {
            echo 'Build completed successfully!'
        }

        failure {
            echo 'Build failed! Check Console Output.'
        }
    }
}
// CI verification after environment migration
