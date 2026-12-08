FROM eclipse-temurin:25-jdk-alpine AS builder

LABEL maintainer="cf <${mail}>"

# Copy the executable JAR from the build directory to the container
COPY build/libs/bkp-root-services-1.0.0.jar /app/app.jar

# Sets the working directory inside the container
WORKDIR /app

# Command to run Spring Boot application when container starts
CMD ["java", "-jar", "app.jar"]
