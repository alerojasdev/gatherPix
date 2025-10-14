# Etapa 1: Build con Maven
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Ejecutar el JAR generado
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Carpeta para subidas
RUN mkdir -p /opt/uploads
RUN mkdir -p /opt/uploads/thumbnails

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
