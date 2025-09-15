FROM openjdk:17-slim as build
WORKDIR /workspace/app

# Install Maven
RUN apt-get update && apt-get install -y maven && apt-get clean

# Copy pom.xml and download dependencies (for better caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src src
RUN mvn clean package -DskipTests -B

FROM openjdk:17-slim
VOLUME /tmp

# Create logs directory
RUN mkdir -p /app/logs

# Copy the JAR file
COPY --from=build /workspace/app/target/*.jar /app/app.jar

# Expose port
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]