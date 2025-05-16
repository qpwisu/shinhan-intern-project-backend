pipeline {
    agent any

    environment {
        IMAGE_NAME = 'leesky0075/backend:latest'   // DockerHub or private registry
        SSH_HOST = 'ubuntu@192.168.20.63'          // Bastion 통해 접근 가능해야 함
        SSH_CRED_ID = '2-ssh-key'                   // Jenkins Credentials (SSH private key)

    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'develop', credentialsId: 'github-signin', url: 'https://github.com/shinhan-intern-project/backend.git'
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t $IMAGE_NAME .'
            }
        }

        stage('Push to Docker Registry') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds-id', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push $IMAGE_NAME
                    '''
                }
            }
        }

        stage('Deploy to WAS Server') {
            steps {
                withCredentials([
                    string(credentialsId: 'spring-db-url', variable: 'SPRING_DATASOURCE_URL'),
                    string(credentialsId: 'spring-db-username', variable: 'SPRING_DATASOURCE_USERNAME'),
                    string(credentialsId: 'spring-db-password', variable: 'SPRING_DATASOURCE_PASSWORD'),
                    string(credentialsId: 'spring-redis-host', variable: 'SPRING_REDIS_HOST')
                ]) {
                    sshagent (credentials: [SSH_CRED_ID]) {
                        sh """
                        ssh -o StrictHostKeyChecking=no $SSH_HOST '
                            set -e
                            docker pull $IMAGE_NAME || exit 1

                            docker stop backend || true
                            docker rm backend || true

                            docker image prune -f

                            docker run -d --name backend \\
                              -e SPRING_DATASOURCE_URL=$SPRING_DATASOURCE_URL \\
                              -e SPRING_DATASOURCE_USERNAME=$SPRING_DATASOURCE_USERNAME \\
                              -e SPRING_DATASOURCE_PASSWORD=$SPRING_DATASOURCE_PASSWORD \\
                              -e SPRING_REDIS_HOST=$SPRING_REDIS_HOST \\
                              -e SPRING_REDIS_PORT=6379 \\
                              -p 8080:8080 $IMAGE_NAME
                        '
                        """
                    }
                }
            }
        }

    }
}
