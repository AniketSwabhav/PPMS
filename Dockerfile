
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/PPMS-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8085

USER 10001:10001

ENTRYPOINT ["java", "-Xms128m", "-Xmx256m", "-jar", "app.jar"]


#FROM eclipse-temurin:17-jre
#
#Downloads a base image containing the Java 17 runtime. You no longer need to install Java manually on the destination server to run this container.
#
#WORKDIR /app
#
#Creates or selects /app as the working directory inside the container.
#
#COPY target/PPMS-0.0.1-SNAPSHOT.jar app.jar
#
#Copies your locally built application into the image and renames it to app.jar.
#
#EXPOSE 8085
#
#Documents that PPMS is intended to listen on port 8085. It does not actually publish the port.
#
#USER 10001:10001
#
#Runs the application as a non-root user, reducing unnecessary privileges.
#
#ENTRYPOINT
#
#Executes the Java application when the container starts, using the same JVM heap settings we used on EC2.