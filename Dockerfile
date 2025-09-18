FROM openjdk:17-jdk-alpine

WORKDIR /app

EXPOSE 8099

COPY bank-cards-impl/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]