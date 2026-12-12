FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
ARG SERVICE
RUN --mount=type=cache,target=/root/.gradle \
    sh gradlew ":${SERVICE}:bootJar" --no-daemon && \
    cp "${SERVICE}/build/libs/${SERVICE}.jar" /app/app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/app.jar app.jar
USER 10001
ENTRYPOINT ["java", "-jar", "app.jar"]
