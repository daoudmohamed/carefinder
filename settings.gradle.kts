pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "carefinder"

include("apps:practitioner-api")
include("apps:practitioner-indexer")
include("apps:practitioner-search-api")
include("e2e-tests")
