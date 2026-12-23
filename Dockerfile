# ---- Build stage ----
FROM gradle:8.14-jdk17-alpine AS builder

WORKDIR /app

# Copy build configuration first to improve dependency-layer caching.
COPY settings.gradle build.gradle ./
RUN gradle dependencies --no-daemon

COPY src ./src
RUN gradle bootJar --no-daemon

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

# Run as an unprivileged user.
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=builder /app/build/libs/*.jar app.jar

USER spring:spring

# Render provides PORT at runtime; Spring reads it from application.properties.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
