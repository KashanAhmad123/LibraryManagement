# Use focal (Ubuntu-based) variant — supports arm64 on Apple Silicon
FROM eclipse-temurin:17-jdk-focal

# Create volume for temp files
VOLUME /tmp

# Copy the built JAR
COPY target/LibraryManagement-0.0.1-SNAPSHOT.jar app.jar

# Run the app
ENTRYPOINT ["java", "-jar", "/app.jar"]