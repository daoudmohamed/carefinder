dependencies {
    val testcontainersVersion = rootProject.extra["testcontainersVersion"] as String

    testImplementation(enforcedPlatform("io.quarkus.platform:quarkus-bom:3.36.0"))
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("commons-logging:commons-logging:1.3.5")
    testImplementation("org.testcontainers:postgresql:$testcontainersVersion")
    testImplementation("org.testcontainers:kafka:$testcontainersVersion")
    testImplementation("org.testcontainers:elasticsearch:$testcontainersVersion")
}

tasks.test {
    dependsOn(
        ":apps:practitioner-api:quarkusBuild",
        ":apps:practitioner-indexer:quarkusBuild",
        ":apps:practitioner-search-api:quarkusBuild"
    )
}
