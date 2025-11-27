# syntax=docker/dockerfile:1.7

FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
COPY --from=build /workspace/target/clustered-data-warehouse-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENV JVM_OPTS=""
ENTRYPOINT ["sh","-c","java $JVM_OPTS -jar /app/app.jar"]
