plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

group = "id.my.jvm.katalogkursus"
version = "1.0.0"

kotlin {
    jvmToolchain(25)
}

application {
    mainClass = "id.my.jvm.katalogkursus.api.ApplicationKt"
    // Netty memakai native access; tanpa ini JDK 25 mencetak peringatan saat start.
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

dependencies {
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.auth.jwt)
    implementation(libs.ktor.serialization.kotlinx.json)
    // Swagger UI di /swagger dari src/main/resources/openapi/documentation.yaml (padanan springdoc di Spring).
    implementation(libs.ktor.server.swagger)
    implementation(libs.logback.classic)

    // Database: MySQL lewat Exposed (DSL SQL type-safe), pool HikariCP, skema & data awal oleh Flyway.
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.java.time)
    implementation(libs.hikari)
    implementation(libs.flyway.core)
    implementation(libs.flyway.mysql)
    runtimeOnly(libs.mysql.connector)

    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.ktor.client.content.negotiation)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.testcontainers.mysql)
}

tasks.test {
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
