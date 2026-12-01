FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
RUN sed -i 's/<Server port="8005" shutdown="SHUTDOWN">/<Server port="-1" shutdown="SHUTDOWN">/' /usr/local/tomcat/conf/server.xml
COPY --from=build /app/target/HelpDeskPro.war /usr/local/tomcat/webapps/ROOT.war
ENV CATALINA_OPTS="-Djava.net.preferIPv4Stack=true"
EXPOSE 8080
CMD ["catalina.sh", "run"]