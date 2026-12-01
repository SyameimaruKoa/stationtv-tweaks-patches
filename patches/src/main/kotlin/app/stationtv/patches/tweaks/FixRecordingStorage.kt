package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.SdMountCheckerGetSdPathFingerprint
import app.stationtv.patches.shared.SdMountCheckerIsSdMountedFingerprint

val fixRecordingStoragePatch = patch(
    name = "Fix recording storage detection",
    description = "Un-stubs the SD mount checker: this build hard-codes isSdMounted()=false and getSdPath()=\"\", so the service never passes a root path to the native tuner library. Makes it report mounted and return the app-private internal files directory (/data/user/0/jp.pixela.px02.stationtv.localtuner.full.app/files). Device logs showed the native FS recording initialization fails (setFsRootPath err=-1, getSdCardInfo returns null) for every path on the emulated shared storage volume (/storage/emulated/0 and the app-owned directory on it), so the recording target is moved to internal storage on a real filesystem. Experimental; use together with Enable recording.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        SdMountCheckerIsSdMountedFingerprint.method.returnEarly(true)
        SdMountCheckerGetSdPathFingerprint.method.returnEarly("/data/user/0/jp.pixela.px02.stationtv.localtuner.full.app/files")
    }
}
