plugins {
    kotlin("jvm")
}

dependencies {
    // The mutation tester reuses the coverage pipeline (Gradle runner, JaCoCo/Kover
    // parser, coverage index) and core's parser, walker and report models.
    api(project(":coverage"))

    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    // Gradle 9 no longer puts the JUnit Platform launcher on the test runtime classpath.
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    // SampleAppEndToEndTest runs mutate against a temporary copy of the sample app.
    val sampleApp = rootProject.layout.projectDirectory.dir("sample-apps/todolist")
    systemProperty("slopguard.sampleApp", sampleApp.asFile.absolutePath)
    inputs.files(sampleApp.asFileTree.matching { exclude("build/**", ".gradle/**") })
        .withPropertyName("sampleApp")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
