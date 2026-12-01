package app.stationtv.patches.tweaks

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.ControlInterfaceSetFsRootPathFingerprint
import app.stationtv.patches.shared.SdMountCheckerGetSdPathFingerprint
import app.stationtv.patches.shared.SdMountCheckerIsSdMountedFingerprint

val fixRecordingStoragePatch = patch(
    name = "Fix recording storage detection",
    description = "Un-stubs the SD mount checker and repairs the native FS recording initialization. Device logs showed: (1) this build hard-codes SdMountChecker.isSdMounted()=false and getSdPath()=\"\", so no root path ever reaches the native tuner library; (2) the native FSInitialize rejects every path on the emulated shared storage volume, but accepts app-private internal storage; (3) a successful FSInitialize leaves state inside the internal storage dir (app_nvram) that makes every later FSInitialize call fail (err=-1) - clearing the app data makes the first call succeed again, and a fresh external dir does not help. So this patch makes getSdPath() return a fresh dedicated subdirectory of the app-private files dir, rewrites the internal-storage argument of ControlInterface.setFsRootPath to the app-private files dir (which holds no FS state), and makes setFsRootPath call the native initializer only once per process (later calls report success without touching native). Note: the memory-usage dialog may still show 0 MB because the native device-state query appears to be stubbed; judge by whether recording actually starts. Experimental; use together with Enable recording.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        SdMountCheckerIsSdMountedFingerprint.method.returnEarly(true)
        SdMountCheckerGetSdPathFingerprint.method.returnEarly("/data/user/0/jp.pixela.px02.stationtv.localtuner.full.app/files/fsrec")

        // Once-only guard plus internal-dir redirect, inserted at the head of
        // ControlInterface.setFsRootPath(String internal, String external):
        // - if the flag property exists, return 0 without calling native again
        // - otherwise set the flag, overwrite the internal-dir argument (p1) with the
        //   app-private files dir, and fall through to the original body
        ControlInterfaceSetFsRootPathFingerprint.method.addInstructions(
            0,
            """
            const-string v0, "stationtv.fsroot.ok"
            invoke-static { v0 }, Ljava/lang/System;->getProperty(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :fsroot_not_done
            const/4 v0, 0x0
            return v0
            :fsroot_not_done
            const-string v0, "stationtv.fsroot.ok"
            const-string v1, "1"
            invoke-static { v0, v1 }, Ljava/lang/System;->setProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            const-string p1, "/data/user/0/jp.pixela.px02.stationtv.localtuner.full.app/files"
            """
        )
    }
}
