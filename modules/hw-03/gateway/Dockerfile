# Сборка jar внутри контейнера
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :gateway:bootJar --no-daemon

# Запуск
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/gateway/build/libs/gateway.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
