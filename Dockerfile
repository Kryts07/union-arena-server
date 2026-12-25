FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY RoomServer.java .
RUN javac --add-modules jdk.httpserver RoomServer.java
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/*.class ./
CMD ["java", "--add-modules", "jdk.httpserver", "RoomServer"]
