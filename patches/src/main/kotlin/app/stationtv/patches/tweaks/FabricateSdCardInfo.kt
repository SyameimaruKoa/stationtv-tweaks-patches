package app.stationtv.patches.tweaks

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters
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
// Register handling: the target methods only have 7-8 registers, but the SdCardInfo
// ctor needs 13 consecutive registers for its /range invoke. addFreeRegisters(24)
// clones each method with 24 extra registers and prepends copies that restore the
// parameters to their original registers (this = v4, storageType = v5).
//
// The prologue is inserted at index 0 of the clone, BEFORE those copies. This
// placement is load-bearing: labels inside a snippet inserted at a nonzero index
// resolve short by exactly the insertion offset in the Morphe patcher (measured
// on the dev.13 output: both skip branches targeted code unit 92 while the label
// sat at 98/100, landing mid-instruction / on an invoke whose receiver register
// was still undefined, so ART rejected the whole class with a VerifyError).
// At index 0 the label resolution is exact.
// At index 0 the parameters still sit in their pre-copy registers (v28+), which
// the 4-bit register formats used by if-ne and iget-wide cannot encode - and the
// Morphe assembler silently DROPS such instructions instead of failing (measured
// on the dev.14 output: both were missing and the method came out 4 code units
// short). So the prologue first copies this/storageType down to v4/v5 with
// move-object/from16 (16-bit format) and then works exactly like the original
// body expects. The scratch area is v8..v27, entirely free before the copies
// run, and the parameter registers (v28+) are never written by the prologue.
// Wide moves use move-wide/from16 because plain move-wide only encodes 4-bit
// registers and the scratch area lives above v15.
//
// The trailing const after the skip label gives the label a concrete instruction
// to attach to and normalizes v8, which holds a reference on one branch path and
// a long result on the other; execution then falls into the parameter copies and
// the original body.
private fun fabricateSmali(thisReg: Int, typeReg: Int) = """
    move-object/from16 v4, v$thisReg
    move-object/from16 v5, v$typeReg
    sget-object v8, Ljp/co/pixela/px02/AirTunerService/Message/StorageType;->EmbeddedStorage:Ljp/co/pixela/px02/AirTunerService/Message/StorageType;
    if-ne v5, v8, :fabricate_skip
    iget-wide v8, v4, Ljp/co/pixela/px02/AirTunerService/custom/ControlInterface;->NtInstance_:J
    const-wide/16 v10, 0x0
    cmp-long v8, v8, v10
    if-eqz v8, :fabricate_skip
    const-string v8, "/data/user/0/jp.pixela.px02.stationtv.localtuner.full.app/files/fsrec"
    new-instance v9, Ljava/io/File;
    invoke-direct {v9, v8}, Ljava/io/File;-><init>(Ljava/lang/String;)V
    invoke-virtual {v9}, Ljava/io/File;->mkdirs()Z
    move-result v9
    new-instance v9, Landroid/os/StatFs;
    invoke-direct {v9, v8}, Landroid/os/StatFs;-><init>(Ljava/lang/String;)V
    invoke-virtual {v9}, Landroid/os/StatFs;->getAvailableBytes()J
    move-result-wide v10
    invoke-virtual {v9}, Landroid/os/StatFs;->getTotalBytes()J
    move-result-wide v12
    const-wide/16 v14, 0x400
    div-long v16, v10, v14
    div-long v18, v12, v14
    const-wide/32 v14, 0xea60
    div-long v20, v10, v14
    const-wide/32 v14, 0x1cfde0
    div-long v22, v10, v14
    move-wide/from16 v24, v22
    move-wide/from16 v26, v20
    new-instance v10, Ljp/co/pixela/px02/AirTunerService/Message/SdCardInfo;
    const/4 v11, 0x1
    move-wide/from16 v12, v16
    const-wide/16 v14, 0x0
    move-wide/from16 v16, v26
    move-wide/from16 v20, v18
    const-wide/16 v18, 0x0
    const/16 v22, 0x63
    invoke-direct/range {v10 .. v22}, Ljp/co/pixela/px02/AirTunerService/Message/SdCardInfo;-><init>(ZJJJJJI)V
    move-wide/from16 v11, v12
    const-wide/16 v13, 0x0
    move-wide/from16 v15, v24
    const-wide/16 v17, 0x0
    const/16 v19, 0x63
    invoke-virtual/range {v10 .. v19}, Ljp/co/pixela/px02/AirTunerService/Message/SdCardInfo;->setFullsegInfo(JJJJI)V
    const/4 v11, 0x1
    invoke-virtual {v10, v11}, Ljp/co/pixela/px02/AirTunerService/Message/SdCardInfo;->setOnesegInfo(Z)V
    return-object v10
    :fabricate_skip
    const/4 v8, 0x0
"""

val fabricateSdCardInfoPatch = patch(
    name = "Fabricate SD card info",
    description = "Returns real filesystem capacity as SdCardInfo when the native query returns null. Device logs showed ControlInterface.getSdCardInfo always returns null for EmbeddedStorage even though setFsRootPath succeeds (err=0 on every process): the native device-state query is stubbed in this build, so the record button's capacity check never passes and recording never starts (setSdinfo silently drops a null result). This patch builds a SdCardInfo from StatFs on the patched recording dir (available/total space, recordable seconds derived from the segment bitrates) so the capacity gate and the record-length dialog see real values. It only applies to EmbeddedStorage while the tuner is connected; other storage types fall through to the original code. Experimental; use together with Fix recording storage detection. Whether the native write path actually records is still to be verified on device.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        ControlInterfaceGetSdCardInfoFingerprint.method.apply {
            val (cloned, added) = addFreeRegisters(24)
            // The clone's parameter registers start at registerCount - added
            // (one copy per parameter register; all parameters of these methods
            // are single-width). this is the first, storageType the second.
            val thisReg = cloned.implementation!!.registerCount - added
            cloned.addInstructions(0, fabricateSmali(thisReg, thisReg + 1))
        }
        ControlInterfaceGetSdCardInfo2ArgFingerprint.method.apply {
            val (cloned, added) = addFreeRegisters(24)
            val thisReg = cloned.implementation!!.registerCount - added
            cloned.addInstructions(0, fabricateSmali(thisReg, thisReg + 1))
        }
    }
}
