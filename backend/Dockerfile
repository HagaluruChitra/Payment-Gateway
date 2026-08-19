# =========================================================================
# Stage 1: Build the Application using Maven & OpenJDK 17
# =========================================================================
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder

WORKDIR /app

# Copy Maven descriptor and dependency files first (for caching layers)
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Download dependencies offline (cached unless pom.xml changes)
RUN mvn dependency:go-offline -B

# Copy application source code
COPY src ./src

# Build the executable JAR without running tests (for fast container build)
RUN mvn clean package -DskipTests

# =========================================================================
# Stage 2: Minimal Production Runtime
# =========================================================================
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Create a non-root system user and group for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy compiled JAR from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose Spring Boot port
EXPOSE 8080

# Environment defaults
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# Run Spring Boot application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
