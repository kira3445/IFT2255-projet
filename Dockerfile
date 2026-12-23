# ============================================================
# Planificateur de session — image Docker (D4)
# Construit l'application Spring Boot et l'exécute sur un JRE 17.
# ============================================================

# ---- Étape 1 : construction et tests (image Maven) ----
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /workspace

# Copie du projet Maven (le code est sous application/)
COPY application/pom.xml pom.xml
COPY application/src src

# Compilation et empaquetage du jar exécutable
RUN mvn -q -B clean package -DskipTests

# ---- Étape 2 : exécution (image JRE minimale) ----
FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app

COPY --from=builder /workspace/target/planificateur-1.0.0.jar app.jar
# Copie datée du catalogue, utilisée quand l'API Planifium est injoignable (E12)
COPY application/data data

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
