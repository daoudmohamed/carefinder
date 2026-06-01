plugins {
    kotlin("jvm") version "2.3.21" apply false
    kotlin("plugin.allopen") version "2.3.21" apply false
    id("io.quarkus") version "3.36.0" apply false
}

allprojects {
    group = "com.carefinder"
    version = "0.1.0"
}

val awaitilityVersion = "4.3.0"
val assertjVersion = "3.27.3"
val jsonSchemaValidatorVersion = "3.0.0"
val restAssuredVersion = "5.5.6"
val testcontainersVersion = "1.21.3"

extra["awaitilityVersion"] = awaitilityVersion
extra["assertjVersion"] = assertjVersion
extra["jsonSchemaValidatorVersion"] = jsonSchemaValidatorVersion
extra["restAssuredVersion"] = restAssuredVersion
extra["testcontainersVersion"] = testcontainersVersion

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.jetbrains.kotlin.plugin.allopen")

    val isQuarkusApplication = path.startsWith(":apps:")
    if (isQuarkusApplication) {
        apply(plugin = "io.quarkus")
    }

    dependencies {
        if (isQuarkusApplication) {
            "implementation"(enforcedPlatform("io.quarkus.platform:quarkus-bom:3.36.0"))
            "implementation"("io.quarkus:quarkus-kotlin")
            "implementation"("com.fasterxml.jackson.module:jackson-module-kotlin")
            "testImplementation"("io.quarkus:quarkus-junit5")
        }
        "testImplementation"("io.rest-assured:rest-assured:$restAssuredVersion")
        "testImplementation"("org.assertj:assertj-core:$assertjVersion")
        "testImplementation"("org.awaitility:awaitility-kotlin:$awaitilityVersion")
        "testImplementation"("org.testcontainers:junit-jupiter:$testcontainersVersion")
        "testImplementation"("com.networknt:json-schema-validator:$jsonSchemaValidatorVersion")
    }

    extensions.configure<org.jetbrains.kotlin.allopen.gradle.AllOpenExtension>("allOpen") {
        annotation("jakarta.enterprise.context.ApplicationScoped")
        annotation("jakarta.persistence.Entity")
        annotation("jakarta.ws.rs.Path")
        annotation("jakarta.ws.rs.ext.Provider")
    }

    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        if (isQuarkusApplication) {
            systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
        }
    }
}
