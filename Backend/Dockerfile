# API Java: compila com Maven e roda só o .jar numa imagem menor
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
# A porta vem de PORT (application.properties). O heap usa até 75% da memória do container
# (o padrão da JVM é 25%, pouco para os 512 MB do plano gratuito do Render)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
