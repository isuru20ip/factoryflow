# ──────────────────────────────────────────────────────────────────────────────
# factory-flow — multi-stage Dockerfile
# Stage 1 : build the JAR with Maven (no local toolchain required)
# Stage 2 : run the JAR in a lean JRE image
# ──────────────────────────────────────────────────────────────────────────────

# ── Stage 1: Build ────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /build

# Copy dependency descriptors first — Docker caches this layer until pom.xml changes
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Pre-download all dependencies (cached layer)
RUN ./mvnw dependency:go-offline -q

# Copy source and build the fat JAR (skip tests — run them in CI separately)
COPY src/ src/
RUN ./mvnw package -DskipTests -q

# ── Stage 2: Runtime ──────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine AS runtime

# Create a non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy only the fat JAR from the builder stage
COPY --from=builder /build/target/factory-flow-*.jar app.jar

# Give ownership to the non-root user
RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 8080

# Use exec form for proper signal handling (graceful shutdown)
ENTRYPOINT ["java", "-jar", "app.jar"]
