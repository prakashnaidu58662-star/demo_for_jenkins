
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/demo_for_jenkins-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8090

ENTRYPOINT ["java", "-jar", "app.jar"]
