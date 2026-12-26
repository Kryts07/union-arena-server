FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY *.java ./
RUN javac --add-modules jdk.httpserver -encoding UTF-8 -d /app/out *.java
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/out/ ./
CMD ["java", "--add-modules", "jdk.httpserver", "RoomServer"]
