plugins {
    java
    id("org.springframework.boot") version "4.0.2"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.rodiugurlu"
version = "0.0.1-SNAPSHOT"
description = "notification-service"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {

    implementation(project(":common-events"))
    // Spring Boot Web
    implementation("org.springframework.boot:spring-boot-starter-web")

    // MongoDB
    implementation("org.springframework.boot:spring-boot-starter-data-mongodb")

    // Mail
    implementation("org.springframework.boot:spring-boot-starter-mail")

    // Kafka
    implementation("org.springframework.boot:spring-boot-starter-kafka:4.1.0-M1")

    // Jackson (JSON)
    implementation("com.fasterxml.jackson.core:jackson-databind")

    // Prometheus Monitoring için gerekli
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")

    // Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
