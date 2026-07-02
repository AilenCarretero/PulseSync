# ============================================================================
#  Dockerfile del backend (Spring Boot). Build multi-stage:
#   1) compila el .jar con Maven.
#   2) lo corre sobre una imagen JRE liviana.
# ============================================================================

# ---------- Etapa 1: build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Copiamos el pom primero para aprovechar la caché de dependencias.
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
# Sin tests: los de integración usan Testcontainers (Docker), que no está disponible
# dentro del build de la imagen.
RUN mvn -q -B -DskipTests clean package

# ---------- Etapa 2: runtime ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
