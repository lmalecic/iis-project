plugins {
    // Apply the shared build logic from a convention plugin.
    // The shared code is located in `buildSrc/src/main/kotlin/kotlin-jvm.gradle.kts`.
    id("buildsrc.convention.kotlin-jvm")

    kotlin("plugin.compose") version "2.4.20"

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation("com.jakewharton.mosaic:mosaic-runtime:0.18.0")
    implementation("com.jakewharton.mosaic:mosaic-animation:0.18.0")
    implementation(project(":protocol-contracts"))
    implementation(project(":rest-contracts"))
    testImplementation("com.jakewharton.mosaic:mosaic-testing:0.18.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("org.junit.jupiter:junit-jupiter:6.0.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.0.3")
    implementation("io.grpc:grpc-netty-shaded")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core")
    implementation("io.github.vinceglb:filekit-dialogs-compose:0.17.1")
    implementation("net.java.dev.jna:jna:5.19.1")
    implementation(ktorLibs.client.core)
    implementation(ktorLibs.client.cio)
    implementation(ktorLibs.client.contentNegotiation)
    implementation(ktorLibs.serialization.jackson3)
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("jakarta.xml.bind:jakarta.xml.bind-api")
}

application {
    // Define the Fully Qualified Name for the application main class
    // (Note that Kotlin compiles `App.kt` to a class with FQN `com.example.app.AppKt`.)
    mainClass = "com.lmalecic.iis.client.ApplicationKt"
}
