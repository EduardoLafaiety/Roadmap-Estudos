# ---------- Estagio 1: build (imagem grande, com JDK + Maven) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline          # cache das dependencias (camada reaproveitada)
COPY src ./src
RUN mvn -q -B package -DskipTests

# ---------- Estagio 2: runtime (imagem pequena, so JRE) ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 app           # nao rodar como root
USER app
COPY --from=build /app/target/roadmap-estudos-1.0.0.jar app.jar
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
