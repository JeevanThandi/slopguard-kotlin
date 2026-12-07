plugins {
    kotlin("jvm")
}

dependencies {
    // The only third-party runtime dependency: the Kotlin compiler's PSI parser,
    // used purely to build a syntax tree. Analogous to slopguard-swift's SwiftSyntax
    // and slopguard-typescript's `typescript` compiler API.
    implementation("org.jetbrains.kotlin:kotlin-compiler-embeddable:2.5.0")

    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    // Gradle 9 no longer puts the JUnit Platform launcher on the test runtime classpath.
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
