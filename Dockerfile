# --- build stage -------------------------------------------------------------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Copy the wrapper + pom first so dependency resolution is cached across builds.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -q clean package -DskipTests

# --- runtime stage -----------------------------------------------------------
FROM eclipse-temurin:21-jre
WORKDIR /app

# curl is the ECS container health check's probe, install explicitly
# because the temurin JRE images are not guaranteed to ship it.
# skip optional packages and delete package index metadata (bloat)
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Pin UID/GID 10001 to match the EFS access point in infra/terraform/efs.tf
# 10001 because the UID's before it are in use
RUN groupadd --system --gid 10001 spring \
    && useradd --system --uid 10001 --gid 10001 --create-home \
       --shell /usr/sbin/nologin spring \
       # x:x sets both owner and group to 1001
    && mkdir -p /app/uploads && chown spring:spring /app/uploads
USER spring

COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
