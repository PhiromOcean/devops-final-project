// CI/CD pipeline for devops-final-project
// GitFlow rules:
//   feature/*, release/*, hotfix/*  -> Test + Build Image
//   develop                          -> Test + Build Image + Push
//   main                             -> Test + Build Image + Push + Deploy to Swarm

pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        DOCKERHUB_USER = 'promphirom'          // <-- CHANGE THIS (lowercase)
        IMAGE   = "${DOCKERHUB_USER}/devops-final-project"
        TAG     = "${env.BRANCH_NAME.replaceAll('/', '-')}-${env.BUILD_NUMBER}"
        LEADER  = 'ubuntu@10.0.0.190'                       // Swarm Leader private IP
        APP_DIR = 'cicd'                                    // Spring Boot project folder
    }

    stages {
        stage('Test') {
            steps {
                dir(APP_DIR) {
                    sh 'chmod +x mvnw && ./mvnw -B clean test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: "${APP_DIR}/target/surefire-reports/*.xml"
                }
            }
        }

        stage('Build Image') {
            steps {
                sh "docker build -t ${IMAGE}:${TAG} ${APP_DIR}"
            }
        }

        stage('Push Image') {
            when { anyOf { branch 'main'; branch 'develop' } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-cred',
                        usernameVariable: 'DH_USER', passwordVariable: 'DH_TOKEN')]) {
                    sh 'echo "$DH_TOKEN" | docker login -u "$DH_USER" --password-stdin'
                    sh "docker push ${IMAGE}:${TAG}"
                    script {
                        if (env.BRANCH_NAME == 'main') {
                            sh "docker tag ${IMAGE}:${TAG} ${IMAGE}:latest"
                            sh "docker push ${IMAGE}:latest"
                        }
                    }
                }
            }
        }

        stage('Deploy to Swarm') {
            when { branch 'main' }
            steps {
                sshagent(['swarm-ssh']) {
                    sh "scp -o StrictHostKeyChecking=no docker-stack.yml ${LEADER}:~/docker-stack.yml"
                    sh "ssh -o StrictHostKeyChecking=no ${LEADER} 'IMAGE_TAG=${TAG} docker stack deploy -c docker-stack.yml demo'"
                }
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
            sh "docker image rm ${IMAGE}:${TAG} ${IMAGE}:latest || true"
        }
        success {
            echo "Pipeline succeeded: ${IMAGE}:${TAG}"
        }
        failure {
            echo "Pipeline failed on branch ${env.BRANCH_NAME}"
        }
    }
}
