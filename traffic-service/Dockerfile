FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY build/libs/traffic-service.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
