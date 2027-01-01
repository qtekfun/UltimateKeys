// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        // Google's mirror of Maven Central goes first: Maven Central limits how much one address downloads
        // and the CI starts empty every time. Every file is checked against verification-metadata.xml.
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "UltimateKeys"

include(
    ":app",
    ":core",
    ":ime",
    ":gesture",
    ":layouts",
    ":languages",
    ":style",
    ":screenshots",
    ":ui",
    ":engine",
    ":dictionaries",
    ":privacy",
    ":clipboard",
    ":emoji",
    ":voice",
    ":voice-models",
)
