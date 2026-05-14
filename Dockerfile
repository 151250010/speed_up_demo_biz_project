FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/*.jar app.jar

EXPOSE 8080 20880

ENTRYPOINT ["java", "-jar", "app.jar"]
