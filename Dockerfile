# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------------------------------
# Stage 1: build the executable jar. Tests are skipped here because they need a running database;
# run them separately with ./mvnw verify.
# ---------------------------------------------------------------------------------------------------
FROM eclipse-temurin:25-jdk AS build
WORKDIR /build

# Dependencies first: this layer is rebuilt only when pom.xml changes, not on every source change.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q dependency:go-offline

COPY src src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q -DskipTests package \
    && cp target/*.jar app.jar

# ---------------------------------------------------------------------------------------------------
# Stage 2: runtime. Only a JRE and the jar, running as an unprivileged user.
# ---------------------------------------------------------------------------------------------------
FROM eclipse-temurin:25-jre

# curl is used by the container health check (see docker-compose.yml)
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --home-dir /app --shell /usr/sbin/nologin app \
    && mkdir -p /app/.logs \
    && chown -R app:app /app

WORKDIR /app
COPY --from=build --chown=app:app /build/app.jar app.jar

USER app
EXPOSE 8080

# Heap is sized from the memory limit of the container; override the whole value with JAVA_OPTS if needed.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
