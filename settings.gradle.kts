// settings.gradle.kts (PROJECT-LEVEL fajl)

pluginManagement {
    repositories {
        google() // <-- OVO MORA BITI PRVO!
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        // Koristi tačne verzije iz libs.versions.toml
        id("com.android.application") version "8.9.0" apply false
        id("org.jetbrains.kotlin.android") version "2.0.21" apply false
        id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
        id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false // <-- OVDE KORISTI TVOJU VERZIJU!
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Zavrsni Mobilne"
include(":app")