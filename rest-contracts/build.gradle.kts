plugins {
    kotlin("jvm")
}

group = "com.lmalecic.iis"
version = "unspecified"

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.1.1"))
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("jakarta.xml.bind:jakarta.xml.bind-api")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}