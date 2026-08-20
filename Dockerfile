# ==========================================
# Unified Multi-Stage Full-Stack Dockerfile
# ==========================================

# Stage 1: Build React Frontend
FROM node:20-alpine AS frontend-builder
WORKDIR /frontend
COPY src/main/frontend/package*.json ./
RUN npm ci
COPY src/main/frontend ./
RUN npm run build

# Stage 2: Build Spring Boot Application (With bundled UI static assets)
FROM maven:3.9.6-eclipse-temurin-17 AS backend-builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
# Ensure static resources are present from frontend build
COPY --from=frontend-builder /app/src/main/resources/static ./src/main/resources/static
RUN mvn clean package -DskipTests

# Stage 3: Lightweight Production JRE + Native FFmpeg Runner
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Install native FFmpeg for video processing & keyframe extraction
RUN apt-get update && \
    apt-get install -y --no-install-recommends ffmpeg && \
    rm -rf /var/lib/apt/lists/*

# Create persistent storage folder for uploads
RUN mkdir -p /app/uploads

COPY --from=backend-builder /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
