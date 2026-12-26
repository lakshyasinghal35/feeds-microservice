# Skill: Add a Dockerfile and Local Compose Setup

Used by: `ai/agents/08-devops.md`

## Steps

1. Create a multi-stage `Dockerfile` at the project root: stage 1 builds with Maven (copy `pom.xml` and `.mvn/` first and resolve dependencies so the layer caches, then copy `src/` and package with tests skipped, since CI runs them); stage 2 runs on a slim Java 21 JRE image.
2. Pin base image tags (for example `eclipse-temurin:21-jre`), never `latest`.
3. Run as a non-root user; expose only the app port; use `ENTRYPOINT ["java", "-jar", "app.jar"]` with container-aware JVM options (`-XX:MaxRAMPercentage=75`).
4. Add `.dockerignore` (`target/`, `.git/`, `.env`, IDE files).
5. Create `docker-compose.yml` for local dev: a `mysql:8.4` service with a named volume, env-based credentials, and a `healthcheck`; the app service uses `depends_on` with `condition: service_healthy`.
6. Commit `.env.example` listing every variable with placeholder values; git-ignore the real `.env`.
7. Set `server.shutdown=graceful` so containers drain requests on stop.

## Example shape

```dockerfile
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:21-jre
RUN useradd --system --uid 1001 app
USER app
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
```
