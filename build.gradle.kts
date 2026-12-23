plugins {
    java
    `maven-publish`
    alias(libs.plugins.lavalink)
}

group = "org.andrew264"
version = "0.1.1"

repositories {
    mavenCentral()
}

lavalinkPlugin {
    name = "assistantfx"
    apiVersion = libs.versions.lavalink.api
    serverVersion = libs.versions.lavalink.server
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(27)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}