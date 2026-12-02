# C210 multi-stage Java 21 image; build context is the repository root.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY m18-security-delivery/src/main/java/ ./
RUN mkdir -p /out && find . -name '*.java' -print0 | xargs -0 javac --release 21 -d /out

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /out ./classes
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-cp", "/app/classes", "com.roadmap.m18.Main"]
