FROM gradle:9.1-jdk21 AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src
RUN gradle :backend:buildFatJar --no-daemon

FROM eclipse-temurin:21-jre-jammy
EXPOSE 8080
RUN mkdir /app
COPY --from=build /home/gradle/src/backend/build/libs/*-all.jar /app/ktor-library-service.jar
ENTRYPOINT ["java", "-jar", "/app/ktor-library-service.jar"]
