plugins {
    kotlin("jvm") version "2.0.0"
    application
    id("com.github.johnrengelman.shadow") version "8.1.1"
    kotlin("plugin.serialization") version "1.9.22"
}

group = "com.example"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Kotlin Standard Library
    implementation(kotlin("stdlib"))

    // Recommended for easy JSON parsing (instead of manual string manipulation)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")

    // Optional: For making HTTP requests easier than standard Java HttpClient
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}

application {
    mainClass = "com.example.AIChatAppKt"
}

tasks {
    jar {
        manifest {
            attributes(
                "Main-Class" to application.mainClass
            )
        }
    }

    shadowJar {
        archiveBaseName.set("ai-chat-app")
        archiveClassifier.set("")
        archiveVersion.set("")
    }

    build {
        dependsOn(shadowJar)
    }
}

kotlin {
    jvmToolchain(17)
}