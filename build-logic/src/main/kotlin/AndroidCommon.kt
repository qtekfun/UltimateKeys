// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

internal fun Project.configureAndroidCommon(android: CommonExtension) {
    android.apply {
        // Compose 1.13 is built against API 37.1.
        compileSdk { version = release(COMPILE_SDK) { minorApiLevel = COMPILE_SDK_MINOR } }
        defaultConfig.minSdk = MIN_SDK
        compileOptions.sourceCompatibility = JavaVersion.VERSION_17
        compileOptions.targetCompatibility = JavaVersion.VERSION_17
        lint.warningsAsErrors = true
        lint.abortOnError = true
        // Dependabot owns version bumps; a new upstream release must not turn CI red.
        lint.disable += setOf("NewerVersionAvailable", "GradleDependency", "AndroidGradlePluginVersion")
        lint.checkReleaseBuilds = true
        testOptions.unitTests.all { it.useJUnitPlatform() }
    }
    extensions.configure(KotlinAndroidProjectExtension::class.java) {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            allWarningsAsErrors.set(true)
        }
    }
    tasks.withType<Test>().configureEach {
        // Deterministic, quiet unit-test runs.
        systemProperty("junit.jupiter.execution.parallel.enabled", "false")
        // Temporary files of the tests go under the build directory, not the system temp (often RAM).
        val tmp = layout.buildDirectory.dir("tmp/test-files").get().asFile
        doFirst { tmp.mkdirs() }
        systemProperty("java.io.tmpdir", tmp.path)
        // Robolectric downloads Android by itself: from the same mirror as settings.gradle.kts.
        systemProperty("robolectric.dependency.repo.id", "maven-central-mirror")
        systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
    }
    dependencies {
        add("testImplementation", platform(libs.findLibrary("junit-bom").get()))
        add("testImplementation", libs.findLibrary("junit-jupiter").get())
        add("testImplementation", libs.findLibrary("kotlinx-coroutines-test").get())
        add("testImplementation", libs.findLibrary("turbine").get())
        add("testRuntimeOnly", libs.findLibrary("junit-platform-launcher").get())
    }
}
