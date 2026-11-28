FROM node:22-alpine AS ui
WORKDIR /app
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /app
COPY backend/ ./
COPY --from=ui /app/dist/ src/main/resources/static/
RUN mvn -q package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend /app/target/batting-analyzer-*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]
