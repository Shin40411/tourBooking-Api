## Build stage
#FROM maven:3-openjdk-17 AS build
#WORKDIR /app
#
#COPY . .
#RUN mvn clean package -DskipTests
#
## Run stage
#FROM openjdk:17-jdk-slim
#WORKDIR /app
#COPY --from=build /app/target/tourbook-0.0.1-SNAPSHOT.jar tourbook.jar
#EXPOSE 8080
#ENTRYPOINT ["java", "-jar", "tourbook.jar"]
FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY . ./

RUN chmod +x mvnw

RUN ./mvnw -DoutputFile=target/mvn-dependency-list.log -B -DskipTests clean dependency:list install

CMD ["sh", "-c", "java -jar target/*.jar"]