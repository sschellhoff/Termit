plugins {
    kotlin("jvm") version "2.2.20"
    application
}

group = "de.sschellhoff"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.googlecode.lanterna:lanterna:3.1.2")
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("de.sschellhoff.MainKt")
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}