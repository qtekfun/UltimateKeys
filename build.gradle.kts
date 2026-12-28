// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

plugins {
    base
    id("uk.root")
    alias(libs.plugins.kover)
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}

dependencies {
    subprojects.forEach { sub -> kover(sub) }
}

kover {
    reports {
        filters {
            excludes {
                // Generated code, vendored third-party code and pure Compose UI are not measured.
                classes("*.R", "*.R\$*", "*.BuildConfig", "*ComposableSingletons*", "*\$DefaultImpls")
                annotatedBy("androidx.compose.ui.tooling.preview.Preview", "*Generated*")
                // Android glue and pure Compose UI, covered by emulator tests instead.
                classes(
                    "com.alforjadigital.ultimatekeys.MainActivity*",
                    "com.alforjadigital.ultimatekeys.ImeStatus*",
                    // Compose screens of the app; the data they show is tested (LicenseCatalog).
                    "com.alforjadigital.ultimatekeys.LicensesActivity*",
                    "com.alforjadigital.ultimatekeys.UserDictionaryActivity*",
                    // The design system and the app's settings screens: Compose glue, covered by the
                    // Robolectric layout and screenshot tests; their logic is in tested classes.
                    "com.alforjadigital.ultimatekeys.ui.*Kt*",
                    "com.alforjadigital.ultimatekeys.ui.Uk*",
                    "com.alforjadigital.ultimatekeys.ui.ScreenInsets*",
                    "com.alforjadigital.ultimatekeys.settings.*Kt*",
                    "com.alforjadigital.ultimatekeys.ime.surface.KeyboardAccessibilityLayerKt*",
                    "com.alforjadigital.ultimatekeys.ime.UltimateKeysService*",
                    "com.alforjadigital.ultimatekeys.ime.AndroidEditorConnection",
                    "com.alforjadigital.ultimatekeys.ime.Feedback",
                    "com.alforjadigital.ultimatekeys.ime.surface.KeyboardSurface*",
                    "com.alforjadigital.ultimatekeys.ime.surface.SurfaceRenderer*",
                    "com.alforjadigital.ultimatekeys.ime.surface.KeyboardPreview*",
                    "com.alforjadigital.ultimatekeys.ime.surface.KeyIcons",
                    "com.alforjadigital.ultimatekeys.ime.surface.FontCatalog",
                    "com.alforjadigital.ultimatekeys.ime.surface.AngleGradient",
                    "com.alforjadigital.ultimatekeys.ime.surface.ToneSource\$Companion",
                    "com.alforjadigital.ultimatekeys.styles.*",
                    // Compose panels (screenshot-tested), Room's generated code and Android glue.
                    "com.alforjadigital.ultimatekeys.ime.panels.*Kt",
                    "com.alforjadigital.ultimatekeys.ime.panels.PanelTheme*",
                    "com.alforjadigital.ultimatekeys.ime.panels.EmojiUi",
                    "com.alforjadigital.ultimatekeys.ime.panels.EmojiActions",
                    "com.alforjadigital.ultimatekeys.ime.panels.ClipboardUi",
                    "com.alforjadigital.ultimatekeys.ime.panels.ClipboardActions",
                    "com.alforjadigital.ultimatekeys.ime.panels.SkinToneButton",
                    "com.alforjadigital.ultimatekeys.clipboard.*_Impl*",
                    "com.alforjadigital.ultimatekeys.clipboard.SystemClipboardWatcher",
                    "com.alforjadigital.ultimatekeys.clipboard.RoomClipStoreKt",
                    "com.alforjadigital.ultimatekeys.emoji.EmojiDataKt",
                    "com.alforjadigital.ultimatekeys.core.SettingsStoreKt*",
                    // Dictation: JNI glue, Android audio and permission plumbing and the panel's
                    // drawing. Their logic lives in tested classes; the emulator test covers JNI.
                    "com.alforjadigital.ultimatekeys.voice.NativeWhisper",
                    "com.alforjadigital.ultimatekeys.voice.JniWhisperBackend",
                    "com.alforjadigital.ultimatekeys.voice.MicrophoneSource",
                    "com.alforjadigital.ultimatekeys.voice.MicrophonePermission\$Companion*",
                    "com.alforjadigital.ultimatekeys.voice.MicrophonePermissionFlow",
                    "com.alforjadigital.ultimatekeys.voice.RecordAudioPermissionActivity*",
                    "com.alforjadigital.ultimatekeys.ime.voice.VoicePanelKt*",
                    "com.alforjadigital.ultimatekeys.ime.voice.AndroidDictationActions",
                    // Model manager: Compose screens and per-flavor Android glue (WorkManager, assets).
                    // Their logic (catalog, store, downloader, importer, controller) is in :voice-models.
                    "com.alforjadigital.ultimatekeys.UltimateKeysApp",
                    "com.alforjadigital.ultimatekeys.models.*",
                    "com.alforjadigital.ultimatekeys.voicemodels.ModelsAndroidKt",
                    "com.alforjadigital.ultimatekeys.voicemodels.ModelCatalogHolder",
                )
                
            }
        }
        verify {
            rule("Minimum line coverage") {
                minBound(80)
            }
        }
    }
}

// Unit tests of the version-code logic live in the build-logic included build.
tasks.named("check") {
    dependsOn(gradle.includedBuild("build-logic").task(":test"))
    dependsOn("koverVerify")
    dependsOn(":privacy:koverVerify")
    dependsOn("originalityCheck")
    dependsOn("translationCheck")
}
