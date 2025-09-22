pipeline {
  agent any

  environment {
    BACKEND_DIR = 'SRIHITA_MUSIC_STREMING_BACKEND'
    FRONTEND_DIR = 'Srihitha__Music__Streming__FRONTEND'
    BACKEND_IMAGE = 'hemanth140505/music-backend:${BUILD_NUMBER}'
    FRONTEND_IMAGE = 'hemanth140505/music-frontend:${BUILD_NUMBER}'
    DOCKERHUB_CREDENTIALS = 'dockerhub-creds'
  }

  stages {
    stage('Checkout') {
      steps { checkout scm }
    }
    stage('Build Backend') {
      steps {
        dir("${env.BACKEND_DIR}") {
          sh 'mvn -B -DskipTests clean package'
        }
      }
    }
    stage('Build Frontend') {
      steps {
        dir("${env.FRONTEND_DIR}") {
          sh 'npm ci --silent || true'
        }
      }
    }
    stage('Build Docker Images') {
      steps {
        sh "docker build -t ${BACKEND_IMAGE} ${BACKEND_DIR}"
        sh "docker build -t ${FRONTEND_IMAGE} ${FRONTEND_DIR}"
      }
    }
    stage('Push Images') {
      steps {
        withCredentials([usernamePassword(credentialsId: "${DOCKERHUB_CREDENTIALS}", usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
          sh 'echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin'
          sh "docker push ${BACKEND_IMAGE}"
          sh "docker push ${FRONTEND_IMAGE}"
          sh 'docker logout'
        }
      }
    }
  }
}
