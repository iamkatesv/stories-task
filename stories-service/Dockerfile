FROM openjdk:21-jdk-slim
WORKDIR /app
RUN apt-get update && apt-get install -y netcat-openbsd && rm -rf /var/lib/apt/lists/*
COPY build/libs/stories-service.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]
