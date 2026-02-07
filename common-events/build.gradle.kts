plugins {
    `java-library`
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.rodiugurlu"
version = "0.0.1-SNAPSHOT"
description = "common-events - Shared Kafka Event Classes"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
}
// Spring Boot projesi olmadığı için bootJar'ı kapatıp normal jar üretiyoruz
tasks.register<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    enabled = false
}

tasks.getByName<Jar>("jar") {
    enabled = true
}