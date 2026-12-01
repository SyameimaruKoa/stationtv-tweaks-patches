package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.SdMountCheckerGetSdPathFingerprint
import app.stationtv.patches.shared.SdMountCheckerIsSdMountedFingerprint

val fixRecordingStoragePatch = patch(
    name = "Fix recording storage detection",
    description = "Un-stubs the SD mount checker: this build hard-codes isSdMounted()=false and getSdPath()=\"\", so the service never passes a root path to the native tuner library. Makes it report mounted and return the app-specific external files directory (/storage/emulated/0/Android/data/jp.pixela.px02.stationtv.localtuner.full.app/files), which the app can always write without any permission. Device logs showed the shared storage root /storage/emulated/0 is accepted by setSdRootPath (err=0) but the FS recording initialization fails there (setFsRootPath err=-1, getSdCardInfo returns null), so the recording target is moved into the app-owned directory. Experimental; use together with Enable recording.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        SdMountCheckerIsSdMountedFingerprint.method.returnEarly(true)
        SdMountCheckerGetSdPathFingerprint.method.returnEarly("/storage/emulated/0/Android/data/jp.pixela.px02.stationtv.localtuner.full.app/files")
    }
}
