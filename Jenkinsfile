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
                sshagent (credentials: [SSH_CRED_ID]) {
                    sh """
                    ssh -o StrictHostKeyChecking=no $SSH_HOST '
                        set -e
                        docker pull $IMAGE_NAME || exit 1

                        docker stop backend || true
                        docker rm backend || true

                        # 이전 동일한 이미지 ID 삭제 (dangling 방지)
                        docker image prune -f

                        docker run -d --name backend -p 8080:8080 $IMAGE_NAME
                    '
                    """
                }
            }
        }

    }
}
