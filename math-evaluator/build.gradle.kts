import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.1.10"
}

repositories { mavenCentral() }

dependencies {
    testImplementation(kotlin("test-junit5"))
}

// Pin Java + Kotlin to JVM 23 (Gradle runs on JDK 27, Kotlin 2.1.10 supports up to 23).
java {
    sourceCompatibility = JavaVersion.VERSION_23
    targetCompatibility = JavaVersion.VERSION_23
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_23)
    }
}

tasks.test {
    useJUnitPlatform()
}
