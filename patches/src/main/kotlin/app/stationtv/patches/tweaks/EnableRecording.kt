package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.AppGeneralSettingGetEnableRecordingFingerprint
import app.stationtv.patches.shared.AppSettingLoaderGetEnableRecordingFingerprint
import app.stationtv.patches.shared.ConfigEditor
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV

val enableRecordingPatch = patch(
    name = "Enable recording",
    description = "Enables recording UI and the tuner service recording path.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        ConfigEditor.edit("ENABLE_RECORDING" to "true")
        AppGeneralSettingGetEnableRecordingFingerprint.method.returnEarly(true)
        AppSettingLoaderGetEnableRecordingFingerprint.method.returnEarly(true)
    }
}
