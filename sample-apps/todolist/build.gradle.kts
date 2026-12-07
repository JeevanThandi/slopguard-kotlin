plugins {
    kotlin("jvm") version "2.5.0"
    // Kover is slopguard-kotlin's default coverage tool. koverXmlReport emits
    // build/reports/kover/report.xml with XML enabled out of the box.
    id("org.jetbrains.kotlinx.kover") version "0.9.9"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    // Gradle 9 no longer puts the JUnit Platform launcher on the test runtime classpath.
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
