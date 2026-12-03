import org.gradle.api.tasks.JavaExec
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.1.10"
    application
}

repositories { mavenCentral() }

dependencies { testImplementation(kotlin("test")) }

// Align Java and Kotlin to the same JVM target (23).
// Gradle runs on JDK 27 (so Java targeted 27), but Kotlin 2.1.10
// only supports up to JVM 23 — pinning both to 23 makes them agree.
java {
    sourceCompatibility = JavaVersion.VERSION_23
    targetCompatibility = JavaVersion.VERSION_23
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_23)
    }
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

application { mainClass.set("MainKt") }
