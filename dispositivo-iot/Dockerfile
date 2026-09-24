FROM gradle:9.3.1-jdk25-alpine AS build
WORKDIR /codigo-java
COPY . .
RUN gradle installDist

FROM eclipse-temurin:25-jre-alpine
WORKDIR /aplicacao
COPY --from=build /codigo-java/app/build/install/app /aplicacao
ENTRYPOINT ["./bin/app"]