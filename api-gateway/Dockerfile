# Small Linux with Java 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Don't run the app as root
RUN adduser -D payflow
USER payflow

# Put our app in the image
COPY target/*.jar app.jar

# The command that starts the app
ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]