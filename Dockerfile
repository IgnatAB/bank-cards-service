FROM openjdk:17-jdk-alpine

WORKDIR /app

EXPOSE 8089

COPY bank-cards-impl/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]