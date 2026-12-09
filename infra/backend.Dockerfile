FROM gradle:8.11.1-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle :applications:regplatform-core:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build --chown=app:app /app/applications/regplatform-core/build/libs/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
