# Use an official Java runtime as parent image
FROM amazoncorretto:21-alpine

# Set the working directory
WORKDIR /app

# Copy Maven build artifact
COPY rest/target/rest-0.0.1-SNAPSHOT.jar app.jar

# Expose port the app will run on
EXPOSE 8080

# Run the application
ENTRYPOINT ["java","-jar","app.jar"]

## Stage 1: Build
#FROM maven:3.9.11-amazoncorretto-21 AS build
#WORKDIR /app
#COPY pom.xml .
#COPY src ./src
#RUN mvn clean package -DskipTests
#
## Stage 2: Runtime
#FROM amazoncorretto:21-alpine
#WORKDIR /app
#COPY --from=build /app/target/rest-0.0.1-SNAPSHOT.jar app.jar
#EXPOSE 8080
#ENTRYPOINT ["java","-jar","app.jar"]
