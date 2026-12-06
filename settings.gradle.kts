pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "PROMETEO_ULTIMATE"
include(":shared", ":androidApp", ":desktopApp", ":evolutionApp")
project(":shared").projectDir = file("pom 0.12.0/shared")
project(":androidApp").projectDir = file("pom 0.12.0/androidApp")
project(":desktopApp").projectDir = file("pom 0.12.0/desktopApp")
project(":evolutionApp").projectDir = file("pom 0.12.0/evolutionApp")
