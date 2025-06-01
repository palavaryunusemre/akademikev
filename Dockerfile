FROM amazoncorretto:17.0.10-alpine3.19

# PostgreSQL 17 istemci araçlarını yükle
RUN apk add --no-cache --repository http://dl-cdn.alpinelinux.org/alpine/edge/main postgresql-client

COPY target/questionWorld-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]