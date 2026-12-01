package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringsOption
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.LoggerIsLoggableFingerprint
import app.stationtv.patches.shared.ConfigEditor

val enableCameraLaunchPatch = patch(
    name = "Enable camera launch",
    description = "Enables the QR code camera function.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute { ConfigEditor.edit("ENABLE_LAUNCH_CAMERA" to "true") }
}

val shortenReceptionRefreshPatch = patch(
    name = "Shorten reception refresh",
    description = "Shortens reception level refresh intervals.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit(
            "RECEPTION_REFRESH_PERIOD_IN_MILLIS" to "1000",
            "RECEPTION_REFRESH_PERIOD_IN_MILLIS_FOR_SERVICE" to "1000"
        )
    }
}

val relaxReceptionThresholdsPatch = patch(
    name = "Relax reception thresholds",
    description = "Lowers the signal levels required for fullseg playback.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit(
            "RECEPTION_AVAILABLE_FULLSEG_LEVEL_WHEN_ONESEG" to "40",
            "RECEPTION_MINIMUM_LEVEL_FOR_FULLSEG" to "1"
        )
    }
}

val relaxBatteryMemoryAndTunerTimeoutsPatch = patch(
    name = "Relax shutdown limits",
    description = "Relaxes battery, memory and tuner timeout limits.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit(
            "APP_FINISH_BATTERY_LEVEL_THRESHOLD" to "-1",
            "APP_START_DATA_MEMORY_THRESHOLD" to "0",
            "TUNER_SERVICE_MONITORING_TIMEOUT_MSEC" to "60000"
        )
    }
}

val enableBackgroundPlayByDefaultPatch = patch(
    name = "Enable background playback by default",
    description = "Changes the initial background playback setting to on.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute { ConfigEditor.edit("DEFAULT_BACKGROUND_PLAY" to "true") }
}

val enableExperimentalFeaturesPatch = patch(
    name = "Enable experimental features",
    description = "Adds feature flags for trick play, bookmarks, rotation and other hidden options.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit(
            "ENABLE_TRICK_PLAY_IN_FULLSEG_MODE" to "true",
            "ENABLE_BOOKMARK" to "true",
            "ENABLE_VIDEO_SMOOTH" to "true",
            "ENABLE_AUTO_ROTATE_SCREEN" to "true",
            "ENABLE_APP_EXIT_ON_STOP" to "false",
            "ENABLE_FIXED_ONESEG_MODE_SETTING" to "false",
            "ENABLE_EVENT_RESERVATION_TRACKING" to "true",
            "ENABLE_POWER_SAVE_MUTE" to "false"
        )
    }
}

val enableDebugDisplaysPatch = patch(
    name = "Enable debug displays",
    description = "Shows antenna intensity and fullseg debug information.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit(
            "ANTENNA_INTENSITY_DEBUG_MODE" to "1",
            "DEBUG_FULLSEG_AVAILABLE" to "true",
            "DEBUG_NATIVE_SETTING" to "true"
        )
    }
}

val replaceWebPagesPatch = patch(
    name = "Replace web pages",
    description = "Replaces the in-app web top page and Google search with a blank page.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit("WEB_TOP_PAGE_URL" to "about:blank")
        app.morphe.patcher.patch.replaceStrings(
            app.morphe.patcher.string("https://www.google.co.jp/search?q=%s") to "about:blank"
        )
    }
}

val genericConfigOverridePatch = patch(
    name = "Override config entries",
    description = "Writes user supplied key/value pairs into app_settings.dat.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    val entries by stringsOption(
        key = "Config entries",
        default = emptyList(),
        description = "One KEY=VALUE per entry. Only missing keys are added; existing values are replaced."
    )

    execute {
        val pairs = (entries ?: emptyList()).mapNotNull { entry ->
            val index = entry.indexOf('=')
            if (index <= 0) null else entry.substring(0, index).trim() to entry.substring(index + 1).trim()
        }
        if (pairs.isNotEmpty()) ConfigEditor.edit(*pairs.toTypedArray())
    }
}

val disableWebBrowserPatch = patch(
    name = "Disable web browser",
    description = "Disables the built-in web browser: hides the web button, removes the web browser settings and the split web view (ENABLE_WEB_BROWSER=false; the key is absent by default, which the app treats as enabled).",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute { ConfigEditor.edit("ENABLE_WEB_BROWSER" to "false") }
}

val enableFileLoggingPatch = patch(
    name = "Enable file logging",
    description = "Turns the app logging on and writes it to a file under the app external files directory (files/Logger), as well as to logcat. Two off-switches are overridden: the release build hard-gates every Logger call behind BuildMode.isDebugBuild()=false (Logger.isLoggable is patched to always true), and file output is off unless IS_LOGING_TO_FILE=true. For diagnosing the tuner service, storage and recording behaviour.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        ConfigEditor.edit("IS_LOGING_TO_FILE" to "true")
        LoggerIsLoggableFingerprint.method.returnEarly(true)
    }
}
