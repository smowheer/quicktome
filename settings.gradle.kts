pluginManagement {
    repositories {
        google()
        // Google's mirror of Maven Central, which itself refuses busy build servers.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        // Google's mirror of Maven Central, which itself refuses busy build servers.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}
rootProject.name = "quicktome"
include(":app")
