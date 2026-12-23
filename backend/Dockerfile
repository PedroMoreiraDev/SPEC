# ============================================================================
# SPEC Backend — Multi-Stage Production Dockerfile (Java 21 / Spring Boot 3)
# Otimizado para containers gratuitos de 512MB (Render / Koyeb) e VPS Docker
# ============================================================================
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

RUN apk add --no-cache curl \
    && addgroup -S spec \
    && adduser -S spec -G spec \
    && mkdir -p /app/data/tts-cache \
    && chown -R spec:spec /app

COPY --from=builder --chown=spec:spec /build/target/english-platform-backend-*.jar /app/app.jar

USER spec

EXPOSE 8080

# UseSerialGC + MaxRAMPercentage=62.0 mantém footprint baixo e estável em containers 512MB
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=62.0 -XX:+UseSerialGC -Djava.security.egd=file:/dev/./urandom" \
    SPRING_PROFILES_ACTIVE="prod"

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD sh -c 'curl -fsS http://localhost:${PORT:-8080}/actuator/health || exit 1'

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
