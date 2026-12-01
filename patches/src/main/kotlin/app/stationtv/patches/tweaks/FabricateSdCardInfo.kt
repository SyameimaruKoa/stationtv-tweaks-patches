package app.stationtv.patches.tweaks

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.ControlInterfaceGetSdCardInfo2ArgFingerprint
import app.stationtv.patches.shared.ControlInterfaceGetSdCardInfoFingerprint

// Fabricates SdCardInfo from the real filesystem when the native query returns null.
//
// The native device-state query is stubbed in this build: ControlInterface.getSdCardInfo
// always returns null for EmbeddedStorage even though setFsRootPath succeeds (err=0),
// so the record button's capacity check never passes and recording never starts
// (LTScreenControllerKeyView.setSdinfo silently drops a null result).
//
// The inserted code runs at the head of both getSdCardInfo overloads and:
//  - only fabricates for StorageType.EmbeddedStorage while the tuner is connected
//    (NtInstance_ != 0); every other call falls through to the original body.
//  - builds a SdCardInfo from StatFs on the patched recording dir: available/total
//    space, recordable seconds derived from the segment bitrates (one-seg ~60 kB/s,
//    full-seg ~1.9 MB/s). The ctor fills the one-seg slot, setFullsegInfo fills the
//    full-seg slot, and both existence flags are set so setSdinfo() does not retry
//    the native query forever.
//
// Register dance: the target methods only have 7-8 registers, but the SdCardInfo
// ctor needs 13 consecutive registers for its /range invoke, so the patch first
// grows the method to 22 registers. Growing moves the parameters to the top
// (v18..v21 / v19..v21), so the checks read them there, the fabrication uses
// v0..v17 as scratch, and the fall-through path copies the parameters back down
// to v4..v7 where the original body expects them before falling through.
private fun fabricateSmali(thisReg: Int, storageReg: Int, copyBlock: String): String = """
    sget-object v0, Ljp/co/pixela/px02/AirTunerService/Message/StorageType;->EmbeddedStorage:Ljp/co/pixela/px02/AirTunerService/Message/StorageType;
    if-ne v$storageReg, v0, :fabricate_do_copies
    iget-wide v0, v$thisReg, Ljp/co/pixela/px02/AirTunerService/custom/ControlInterface;->NtInstance_:J
    const-wide/16 v2, 0x0
    cmp-long v0, v0, v2
    if-eqz v0, :fabricate_do_copies
    const-string v0, "/data/user/0/jp.pixela.px02.stationtv.localtuner.full.app/files/fsrec"
    new-instance v1, Ljava/io/File;
    invoke-direct {v1, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V
    invoke-virtual {v1}, Ljava/io/File;->mkdirs()Z
    move-result v1
    new-instance v1, Landroid/os/StatFs;
    invoke-direct {v1, v0}, Landroid/os/StatFs;-><init>(Ljava/lang/String;)V
    invoke-virtual {v1}, Landroid/os/StatFs;->getAvailableBytes()J
    move-result-wide v2
    invoke-virtual {v1}, Landroid/os/StatFs;->getTotalBytes()J
    move-result-wide v4
    const-wide/16 v6, 0x400
    div-long v8, v2, v6
    div-long v10, v4, v6
    const-wide/32 v12, 0xea60
    div-long v14, v2, v12
    const-wide/32 v12, 0x1cfde0
    div-long v16, v2, v12
    new-instance v0, Ljp/co/pixela/px02/AirTunerService/Message/SdCardInfo;
    const/4 v1, 0x1
    move-wide v2, v8
    const-wide/16 v4, 0x0
    move-wide v6, v14
    const-wide/16 v8, 0x0
    const/16 v12, 0x63
    invoke-direct/range {v0 .. v12}, Ljp/co/pixela/px02/AirTunerService/Message/SdCardInfo;-><init>(ZJJJJJI)V
    const/4 v1, 0x1
    invoke-virtual {v0, v1}, Ljp/co/pixela/px02/AirTunerService/Message/SdCardInfo;->setOnesegInfo(Z)V
    move-wide v1, v2
    const-wide/16 v3, 0x0
    move-wide v5, v16
    const-wide/16 v7, 0x0
    const/16 v9, 0x63
    invoke-virtual/range {v0 .. v9}, Ljp/co/pixela/px02/AirTunerService/Message/SdCardInfo;->setFullsegInfo(JJJJI)V
    return-object v0
    :fabricate_do_copies
$copyBlock
    :fabricate_orig
"""

val fabricateSdCardInfoPatch = patch(
    name = "Fabricate SD card info",
    description = "Returns real filesystem capacity as SdCardInfo when the native query returns null. Device logs showed ControlInterface.getSdCardInfo always returns null for EmbeddedStorage even though setFsRootPath succeeds (err=0 on every process): the native device-state query is stubbed in this build, so the record button's capacity check never passes and recording never starts (setSdinfo silently drops a null result). This patch builds a SdCardInfo from StatFs on the patched recording dir (available/total space, recordable seconds derived from the segment bitrates) so the capacity gate and the record-length dialog see real values. It only applies to EmbeddedStorage while the tuner is connected; other storage types fall through to the original code. Experimental; use together with Fix recording storage detection. Whether the native write path actually records is still to be verified on device.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        // 3-arg overload: registers 8, ins 4 -> params move to v18..v21 after the bump.
        ControlInterfaceGetSdCardInfoFingerprint.method.apply {
            implementation!!.registerCount = 22
            addInstructions(0, fabricateSmali(18, 19, """
                move-object v4, v18
                move-object v5, v19
                move v6, v20
                move v7, v21
            """.trimIndent()))
        }
        // 2-arg overload: registers 7, ins 3 -> params move to v19..v21 after the bump.
        ControlInterfaceGetSdCardInfo2ArgFingerprint.method.apply {
            implementation!!.registerCount = 22
            addInstructions(0, fabricateSmali(19, 20, """
                move-object v4, v19
                move-object v5, v20
                move v6, v21
            """.trimIndent()))
        }
    }
}
