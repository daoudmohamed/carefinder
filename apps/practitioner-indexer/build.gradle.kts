dependencies {
    implementation("io.quarkus:quarkus-rest-client-jackson")
    implementation("io.quarkus:quarkus-messaging-kafka")
    implementation("io.quarkus:quarkus-smallrye-health")

    val testcontainersVersion = rootProject.extra["testcontainersVersion"] as String
    testImplementation("org.testcontainers:kafka:$testcontainersVersion")
    testImplementation("org.testcontainers:elasticsearch:$testcontainersVersion")
}
