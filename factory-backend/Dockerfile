# syntax=docker/dockerfile:1
# Stage 1: Build the application using Maven
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY custom-settings.xml .
COPY src ./src
# Build the jar using custom settings and cache mount
RUN --mount=type=cache,target=/root/.m2 mvn -s custom-settings.xml clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
