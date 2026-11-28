# ---------- Stage 1: Build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Download dependencies first so Docker can cache them
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Copy source and build the .war (tests run in the Jenkins Test stage)
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Stage 2: Run ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Run as a non-root user
RUN useradd -r -u 1001 spring
COPY --from=build /app/target/*.war app.war
USER spring

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.war"]
