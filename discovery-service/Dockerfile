# Contexte de build : la racine du depot (voir docker-compose.yml),
# car chaque module depend du pom.xml parent.
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn -q -B -pl discovery-service -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/discovery-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
