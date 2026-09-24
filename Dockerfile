# --- Etapa 1: Build de la aplicación ---
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml .
# Descargar dependencias primero para aprovechar el caché de capas de Docker
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn package -DskipTests

# --- Etapa 2: Imagen de ejecución (ligera) ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Crear usuario sin privilegios por seguridad
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8088

# Limitar el uso de memoria RAM de la JVM para que encaje bien en el VPS
ENTRYPOINT ["java", "-Xms128m", "-Xmx256m", "-jar", "app.jar"]