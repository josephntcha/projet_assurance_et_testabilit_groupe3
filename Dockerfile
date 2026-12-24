# Construction avec le JDK 21, puis image finale avec le seul JRE
FROM eclipse-temurin:21-jdk-alpine AS construction
WORKDIR /source
COPY .mvn .mvn
COPY mvnw pom.xml ./
# Le script peut perdre son droit d'exécution ou prendre des fins de ligne Windows
# Construire sans le code télécharge seulement les dépendances utiles, gardées tant que pom.xml ne change pas
RUN sed -i 's/\r$//' mvnw && sh mvnw -q -B -DskipTests -Dspring-boot.repackage.skip package
COPY src src
RUN sh mvnw -q -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine
RUN adduser -D -u 1000 uv && mkdir -p /donnees/fichiers && chown -R uv /donnees
USER uv
WORKDIR /app
COPY --from=construction /source/target/uv.jar uv.jar
ENV UV_FICHIERS=/donnees/fichiers
EXPOSE 8080
# Mémoire bornée : l'application doit tenir dans 512 Mo (ENF-03)
ENTRYPOINT ["java", "-XX:+UseSerialGC", "-Xmx224m", "-XX:MaxMetaspaceSize=160m", "-XX:ReservedCodeCacheSize=48m", "-Xss512k", "-jar", "uv.jar"]
