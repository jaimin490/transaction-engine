# syntax=docker/dockerfile:1.6

# Stage 1: Build stage
FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp \
    -Dmaven.wagon.http.retryHandler.count=5 \
    dependency:go-offline \
    org.springframework.boot:spring-boot-maven-plugin:3.3.1:help \
    -Ddetail=false \
    -Dgoal=repackage
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp \
    -Dmaven.wagon.http.retryHandler.count=5 \
    clean package -DskipTests

# Stage 2: Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/transaction-categorisation-engine-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
