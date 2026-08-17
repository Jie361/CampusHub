FROM node:20-alpine AS frontend-build

WORKDIR /workspace/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

FROM maven:3.9.9-eclipse-temurin-17 AS backend-build

WORKDIR /workspace/backend
COPY backend/pom.xml ./
RUN mvn --batch-mode --no-transfer-progress dependency:go-offline
COPY backend/ ./
COPY --from=frontend-build /workspace/frontend/dist ./src/main/resources/static
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S campushub && adduser -S campushub -G campushub
WORKDIR /app
COPY --from=backend-build /workspace/backend/target/*.jar app.jar

USER campushub
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
