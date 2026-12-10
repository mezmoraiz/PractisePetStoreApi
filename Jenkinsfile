// Verify automatic CI trigger using Poll SCM
pipeline {
    agent any
    parameters {
        choice(
            name: 'TEST_SUITE',
            choices: ['ALL', 'SMOKE', 'REGRESSION'],
            description: 'Select test suite to run'
        )

        booleanParam(
            name: 'GENERATE_ALLURE',
            defaultValue: true,
            description: 'Generate Allure Report'
        )
    }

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
                script {
                    if (params.TEST_SUITE == 'ALL') {
                        sh 'mvn -B test'
                    } else {
                        sh "mvn -B test -Dgroups=${params.TEST_SUITE.toLowerCase()}"
                    }
                }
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
                    if (params.GENERATE_ALLURE) {
                        allure([
                            commandline: 'Allure2',
                            includeProperties: false,
                            reportBuildPolicy: 'ALWAYS',
                            results: [[path: 'target/allure-results']]
                        ])
                    } else {
                        echo 'Allure Report generation skipped'
                    }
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
