# Use an official Java 21 runtime as a parent image
FROM eclipse-temurin:21-jdk-alpine AS build

# Set the working directory
WORKDIR /app

# Copy the project files
COPY . .

# --- FIX START ---
# Grant execute permission to the Maven Wrapper script
RUN chmod +x ./mvnw
# --- FIX END ---

# Build the application
RUN ./mvnw clean package -DskipTests

# --- Second Stage: Run the App ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the JAR file from the build stage
COPY --from=build /app/target/*.jar app.jar

# Expose port 8080
EXPOSE 8080

# Run the jar file
ENTRYPOINT ["java", "-jar", "app.jar"]