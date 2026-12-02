
FROM maven:3.9-eclipse-temurin-21

WORKDIR /app

COPY . .

RUN chmod +x mvnw && ./mvnw clean package -DskipTests
RUN ./mvnw -q dependency:build-classpath -Dmdep.outputFile=dependency-classpath.txt

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar target/api-contract-guardian-0.0.1-SNAPSHOT.jar"]
