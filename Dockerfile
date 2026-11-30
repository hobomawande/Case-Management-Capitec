
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Download dependencies
RUN mvn dependency:go-offline

# Copy application source
COPY src ./src

# Build application
RUN mvn clean package -DskipTests


FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy packaged application
COPY --from=build /app/target/*.jar app.jar

# Application port
EXPOSE 8082

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
