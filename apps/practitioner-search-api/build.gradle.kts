dependencies {
    implementation("io.quarkus:quarkus-rest-jackson")
    implementation("io.quarkus:quarkus-smallrye-openapi")
    implementation("io.quarkus:quarkus-smallrye-health")

    val testcontainersVersion = rootProject.extra["testcontainersVersion"] as String
    testImplementation("org.testcontainers:elasticsearch:$testcontainersVersion")
}
