# Backend latihan Katalog Kursus (Sesi 3).
#   docker build -t katalog-kursus-api .
#   docker run --rm -p 8080:8080 -e JWT_SECRET=ganti-dengan-rahasia-panjang katalog-kursus-api

FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
# Wrapper & konfigurasi dulu agar layer dependency bisa di-cache.
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
RUN ./gradlew --no-daemon dependencies > /dev/null
COPY src ./src
RUN ./gradlew --no-daemon installDist -x test

FROM eclipse-temurin:25-jre
RUN useradd --system --uid 10001 api
WORKDIR /app
COPY --from=build /src/build/install/android-kotlin-training-api ./
USER api
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q UP <&3"]
ENTRYPOINT ["./bin/android-kotlin-training-api"]
