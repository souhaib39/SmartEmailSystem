
FROM maven:3.9.6-eclipse-temurin-21-alpine AS dependencies

WORKDIR /build
COPY pom.xml .

RUN --mount=type=cache,target=/root/.m2 mvn dependency:go-offline -B

FROM dependencies AS builder

COPY src ./src

RUN --mount=type=cache,target=/root/.m2 mvn package -DskipTests -B


FROM eclipse-temurin:21-jre-alpine AS runtime


RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

WORKDIR /app

COPY --from=builder --chown=spring:spring /build/target/SmartEmailSystem-0.0.1-SNAPSHOT.jar app.jar


EXPOSE 9090


ENTRYPOINT ["java", "-XX:+UseG1GC", "-XX:+UseContainerSupport", "-jar", "app.jar"]
