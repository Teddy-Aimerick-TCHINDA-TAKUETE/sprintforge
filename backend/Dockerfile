# --- Etape 1 : compilation ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copie du pom.xml seul d'abord : Docker met cette couche en cache tant que
# les dependances ne changent pas, evitant de les re-telecharger a chaque build.
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# --- Etape 2 : execution ---
# Image finale minimale : seul le JRE et le jar construit sont embarques
# (l'image de build, avec Maven et les sources, n'est jamais expediee).
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /app/target/sprintforge-backend.jar app.jar
RUN chown spring:spring app.jar
USER spring:spring

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
