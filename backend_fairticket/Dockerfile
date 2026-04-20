FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY . .
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew bootJar -x test
EXPOSE 6001
ENTRYPOINT ["java", "-jar", "build/libs/fairticket-0.0.1-SNAPSHOT.jar"]
