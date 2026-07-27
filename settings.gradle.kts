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
        // Maven repository for FFmpeg-kit Android binaries
        maven { url = java.net.URI("https://jitpack.io") }
    }
}

rootProject.name = "Hamza Method"
include(":app")