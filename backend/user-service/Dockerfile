FROM eclipse-temurin:21-jdk
WORKDIR /app

COPY mvnw .
COPY .mvn/ .mvn/
RUN chmod +x mvnw

COPY pom.xml .
COPY src ./src

RUN ./mvnw -q clean package
RUN mv target/*.jar ./user-service.jar
ENTRYPOINT ["java", "-jar", "user-service.jar"]