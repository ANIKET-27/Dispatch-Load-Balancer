# Stage 1: Build Stage
# This stage uses a Maven image to build the Java application.
FROM maven:3.9-eclipse-temurin-17 AS builder

# Set the working directory for the build
WORKDIR /app

# Copy the pom.xml and source code
COPY pom.xml .
COPY src ./src

# Run the Maven command to build the project and create the JAR file.
# The JAR will be located in /app/target/
RUN mvn clean package -DskipTests


# Stage 2: Production Stage
# This stage uses a lightweight Java runtime image for the final container.
FROM openjdk:17-jdk-slim

# Set the working directory for the application
WORKDIR /app

# This is the most reliable way to copy the single JAR file from the builder stage.
# It uses a wildcard to find the JAR, regardless of its exact version name.
COPY --from=builder /app/target/*.jar app.jar

# The command that will be executed when the container starts.
ENTRYPOINT ["java","-jar","/app.jar"]