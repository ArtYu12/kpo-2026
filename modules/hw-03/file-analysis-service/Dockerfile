# Сборка jar внутри контейнера
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :file-analysis-service:bootJar --no-daemon

# Запуск
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/file-analysis-service/build/libs/file-analysis-service.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
