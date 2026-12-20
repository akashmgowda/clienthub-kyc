FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
ARG SERVICE
COPY . .
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -B -pl "${SERVICE}" -am package -DskipTests && cp "${SERVICE}/target/"*.jar /app.jar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app.jar /app/app.jar
USER 10001
ENTRYPOINT ["java","-jar","/app/app.jar"]
