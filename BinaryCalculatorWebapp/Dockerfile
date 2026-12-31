# Stage 1: build the war file with Maven and JDK 25
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

# Stage 2: a small image that only runs the application
FROM eclipse-temurin:25-jre
COPY --from=build /app/target/BinaryCalculatorWebapp.war /app.war
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.war"]
