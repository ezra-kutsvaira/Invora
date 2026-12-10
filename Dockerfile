FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY . .
RUN chmod +x mvnw && ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 --create-home invora
COPY --from=build /workspace/target/*.jar /app/invora.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/invora.jar"]
