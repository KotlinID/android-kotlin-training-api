# Backend latihan Katalog Kursus (Sesi 3).
#   docker build -t katalog-kursus-api .
#   docker run --rm -p 8080:8080 -e JWT_SECRET=ganti-dengan-rahasia-panjang katalog-kursus-api

# Stage build selalu jalan di arsitektur mesin pembangun ($BUILDPLATFORM), tanpa emulasi:
# hasil installDist berupa bytecode JVM yang sama untuk amd64 maupun arm64.
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk AS build
WORKDIR /src
# Wrapper & konfigurasi dulu agar layer dependency bisa di-cache.
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
RUN ./gradlew --no-daemon dependencies > /dev/null
COPY src ./src
RUN ./gradlew --no-daemon installDist -x test

# Dasar runtime, dibuat per arsitektur target (linux/amd64, linux/arm64).
FROM eclipse-temurin:25-jre AS runtime-dasar
RUN useradd --system --uid 10001 api
WORKDIR /app
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q UP <&3"]
ENTRYPOINT ["./bin/android-kotlin-training-api"]

# Dipakai CI (target: prebuilt): ./gradlew installDist sudah dijalankan di runner dengan cache Gradle,
# jadi di dalam Docker tidak ada unduhan dependency sama sekali.
FROM runtime-dasar AS prebuilt
COPY build/install/android-kotlin-training-api ./
# Artifact GitHub Actions tidak menyimpan permission file: pulihkan bit executable skrip start.
RUN chmod 755 bin/android-kotlin-training-api
USER api

# Bawaan untuk `docker build .` (laptop): kompilasi di stage build di atas.
FROM runtime-dasar AS runtime
COPY --from=build /src/build/install/android-kotlin-training-api ./
USER api
