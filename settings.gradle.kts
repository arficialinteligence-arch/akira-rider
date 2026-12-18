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
        maven { url = uri("https://jitpack.io") }
    }
}
rootProject.name = "AkiraRider"
include(":app")
include(":core:data")
include(":core:domain")
include(":core:presentation")
include(":features:connectivity")
include(":features:navigation")
include(":features:trips")
include(":features:diagnostics")
include(":features:theming")