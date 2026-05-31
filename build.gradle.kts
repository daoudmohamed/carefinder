plugins {
    kotlin("jvm") version "2.3.21" apply false
    kotlin("plugin.allopen") version "2.3.21" apply false
    id("io.quarkus") version "3.36.0" apply false
}

allprojects {
    group = "com.carefinder"
    version = "0.1.0"
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.jetbrains.kotlin.plugin.allopen")
    apply(plugin = "io.quarkus")

    dependencies {
        "implementation"(enforcedPlatform("io.quarkus.platform:quarkus-bom:3.36.0"))
        "implementation"("io.quarkus:quarkus-kotlin")
        "implementation"("com.fasterxml.jackson.module:jackson-module-kotlin")
        "testImplementation"("io.quarkus:quarkus-junit5")
        "testImplementation"("io.rest-assured:rest-assured")
        "testImplementation"("org.assertj:assertj-core:3.27.3")
        "testImplementation"("com.networknt:json-schema-validator:3.0.0")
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
        systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
    }
}
