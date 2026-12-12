# The CI pipeline runs Maven verification/package before building this runtime image.
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system --gid 10001 app && useradd --system --uid 10001 --gid app --no-create-home app
COPY --chown=10001:10001 target/provider-service-*.jar /app/app.jar
ENV JAVA_TOOL_OPTIONS="-Duser.timezone=UTC"
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
