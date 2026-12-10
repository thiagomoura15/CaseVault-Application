# This file will build CaseVault and package it into a small image that runs as a non-root user.

# Stage 1: build the jar (tests run in CI, so they are skipped here)
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# Stage 2: run the jar with only the Java runtime, no build tools
FROM eclipse-temurin:25-jre
RUN groupadd --system app && useradd --system --gid app --no-create-home app \
    && mkdir -p /data/evidence && chown app:app /data/evidence
WORKDIR /app
COPY --from=build /build/target/case-vault-*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
