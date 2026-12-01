package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.SdMountCheckerGetSdPathFingerprint
import app.stationtv.patches.shared.SdMountCheckerIsSdMountedFingerprint

val fixRecordingStoragePatch = patch(
    name = "Fix recording storage detection",
    description = "Un-stubs the SD mount checker: this build hard-codes isSdMounted()=false and getSdPath()=\"\", so the service reports 0 MB / 0 min for SD storage and never passes a root path to the native tuner library. Makes it report mounted and return the primary shared storage path (/storage/emulated/0). Experimental; use together with Grant storage permissions and grant the storage permission in Android settings.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        SdMountCheckerIsSdMountedFingerprint.method.returnEarly(true)
        SdMountCheckerGetSdPathFingerprint.method.returnEarly("/storage/emulated/0")
    }
}
