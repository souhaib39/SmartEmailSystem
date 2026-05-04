# Stage 1: Download dependencies
FROM maven:3.9-eclipse-temurin-21-alpine AS dependencies

WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Stage 2: Build the application
FROM dependencies AS builder

COPY src ./src
RUN mvn package -DskipTests -B

# Stage 3: Run the application
FROM eclipse-temurin:21-jre-alpine AS runtime


WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar

COPY src/main/resources/serviceAccountKey.json serviceAccountKey.json

EXPOSE 9090
ENTRYPOINT ["java", "-jar", "app.jar"]