plugins {
    java
    application
    kotlin("jvm") version "2.3.0"
}

group = "ua.kpi.comsys"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

kotlin {
    jvmToolchain(25)

    compilerOptions {
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25
        )
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

application {
    mainClass.set("ua.kpi.comsys.java.HybridApp")
}

dependencies {
    implementation(libs.jspecify)
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.jdk8)

    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn("compileKotlin")
}