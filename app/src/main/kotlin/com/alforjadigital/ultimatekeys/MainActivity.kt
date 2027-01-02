// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.alforjadigital.ultimatekeys.core.KeyboardSettings
import com.alforjadigital.ultimatekeys.core.ScreenProfile
import com.alforjadigital.ultimatekeys.core.ScreenProfileTracker
import com.alforjadigital.ultimatekeys.core.SettingsRepository
import com.alforjadigital.ultimatekeys.core.settingsRepository
import com.alforjadigital.ultimatekeys.ime.MainRoutes
import com.alforjadigital.ultimatekeys.models.ModelsActivity
import com.alforjadigital.ultimatekeys.settings.AboutScreen
import com.alforjadigital.ultimatekeys.settings.BackupScreen
import com.alforjadigital.ultimatekeys.settings.ClipboardScreen
import com.alforjadigital.ultimatekeys.settings.FeedbackScreen
import com.alforjadigital.ultimatekeys.settings.GesturesScreen
import com.alforjadigital.ultimatekeys.settings.HomeScreen
import com.alforjadigital.ultimatekeys.settings.HomeTarget
import com.alforjadigital.ultimatekeys.settings.LanguagesScreen
import com.alforjadigital.ultimatekeys.settings.PrivacyScreen
import com.alforjadigital.ultimatekeys.settings.SettingsRoute
import com.alforjadigital.ultimatekeys.settings.SetupScreen
import com.alforjadigital.ultimatekeys.settings.SuggestionsScreen
import com.alforjadigital.ultimatekeys.settings.TypingScreen
import com.alforjadigital.ultimatekeys.settings.rememberRouteStack
import com.alforjadigital.ultimatekeys.styles.StylesActivity
import com.alforjadigital.ultimatekeys.ui.setUkContent
import kotlinx.coroutines.launch

/**
 * The app's home: a list of settings groups, each opening a sub-screen of this activity (a small
 * back stack, see [com.alforjadigital.ultimatekeys.settings.RouteStack]) or, for the style gallery, the
 * dictation settings, the user dictionary and the licenses, an activity of its own.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = settingsRepository()
        val start = if (intent.getStringExtra(MainRoutes.EXTRA_ROUTE) == MainRoutes.LANGUAGES) {
            listOf(SettingsRoute.Home, SettingsRoute.Typing, SettingsRoute.Languages)
        } else {
            listOf(SettingsRoute.Home)
        }
        setUkContent { SettingsHost(repository, start) }
    }
}

/** The screen whose size settings the typing screen edits: on a foldable one of its two, else the only one. */
private class EditedScreen(
    val foldable: Boolean,
    val profile: ScreenProfile,
    val settings: KeyboardSettings,
    val update: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    val select: (ScreenProfile) -> Unit
)

/** Starts on the screen in use; the user can pick the other one of a foldable. */
@Composable
private fun rememberEditedScreen(
    repository: SettingsRepository,
    active: KeyboardSettings
): EditedScreen {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    // A fold or an unfold changes the configuration, and with it the screen in use.
    LaunchedEffect(configuration) { ScreenProfileTracker.refresh(context) }
    val foldable = remember(context) { ScreenProfileTracker.isFoldableDevice(context) }
    val inUse by ScreenProfileTracker.profile.collectAsState()
    var chosen by rememberSaveable { mutableStateOf<ScreenProfile?>(null) }
    val profile = if (foldable) chosen ?: inUse else ScreenProfile.NORMAL
    val settings by remember(repository, profile) {
        repository.settingsOf(profile)
    }.collectAsState(initial = active)
    return EditedScreen(
        foldable,
        profile,
        settings,
        update = { transform -> scope.launch { repository.updateOf(profile, transform) } },
        select = { chosen = it }
    )
}

/** The route table of the settings: one branch per screen, so it is as long as the list. */
@Suppress("CyclomaticComplexMethod")
@Composable
private fun SettingsHost(repository: SettingsRepository, start: List<SettingsRoute>) {
    val context = LocalContext.current
    var status by remember { mutableStateOf(ImeStatus.read(context)) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) status = ImeStatus.read(context)
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val settings by repository.settings.collectAsState(initial = KeyboardSettings())
    val scope = rememberCoroutineScope()
    val update: ((KeyboardSettings) -> KeyboardSettings) -> Unit = { transform ->
        scope.launch { repository.update(transform) }
    }
    val edited = rememberEditedScreen(repository, settings)
    var stack by rememberRouteStack(SettingsRoute.Home, SettingsRoute.entries, start)
    BackHandler(enabled = stack.canGoBack) { stack = stack.back() }
    val back = { stack = stack.back() }

    when (stack.current) {
        SettingsRoute.Home -> HomeScreen(
            settings,
            status,
            remember(context) {
                AppVersion.read(context)
            },
            onOpen = { target ->
                target.route?.let { stack = stack.open(it) } ?: context.openExternal(target)
            }
        )

        SettingsRoute.Setup -> SetupScreen(
            status = status,
            onEnable = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
            onSelect = {
                context.getSystemService(InputMethodManager::class.java).showInputMethodPicker()
            },
            onBack = back
        )

        SettingsRoute.Typing -> TypingScreen(
            edited.settings,
            edited.update,
            onOpenLanguages = { stack = stack.open(SettingsRoute.Languages) },
            onBack = back,
            screen = edited.profile.takeIf { edited.foldable },
            onScreenChange = edited.select
        )

        SettingsRoute.Languages -> LanguagesScreen(settings, update, back)

        SettingsRoute.Suggestions -> SuggestionsScreen(
            settings,
            update,
            onOpenDictionary = { context.open(UserDictionaryActivity::class.java) },
            onBack = back
        )

        SettingsRoute.Gestures -> GesturesScreen(settings, update, back)

        SettingsRoute.Feedback -> FeedbackScreen(settings, update, back)

        SettingsRoute.Clipboard -> ClipboardScreen(settings, update, back)

        SettingsRoute.Privacy -> PrivacyScreen(settings, update, back)

        SettingsRoute.Backup -> BackupScreen(back)

        SettingsRoute.About -> {
            val version = remember(context) { AppVersion.read(context) }
            AboutScreen(
                version,
                onOpenLicenses = { context.open(LicensesActivity::class.java) },
                onOpenSource = { openLink(context, SOURCE_URL) },
                onBack = back
            )
        }
    }
}

private const val SOURCE_URL = "https://github.com/alforjadigital/UltimateKeys"

private fun Context.open(activity: Class<*>) = startActivity(Intent(this, activity))

/** The rows of the home list that are separate activities. */
private fun Context.openExternal(target: HomeTarget) {
    when (target) {
        HomeTarget.Appearance -> open(StylesActivity::class.java)

        HomeTarget.Dictation -> startActivity(
            Intent(this, ModelsActivity::class.java).putExtra(ModelsActivity.EXTRA_SETTINGS, true)
        )

        else -> Unit
    }
}
