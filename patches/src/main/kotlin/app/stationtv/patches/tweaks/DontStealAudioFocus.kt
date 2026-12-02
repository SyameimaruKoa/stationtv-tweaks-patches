package app.stationtv.patches.tweaks

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.stationtv.patches.shared.AudioOutputManagerAudioFocusFingerprint
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

val dontStealAudioFocusPatch = patch(
    name = "Don't steal audio focus",
    description = "Prevents the app from taking audio focus and stopping other apps' music. Experimental.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        val method = AudioOutputManagerAudioFocusFingerprint.method
        val instructions = method.implementation!!.instructions
        val invokeIndex = instructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.contains("requestAudioFocus") == true
        }
        check(invokeIndex >= 0) { "requestAudioFocus call not found in AudioOutputManager.audioFocus" }
        val resultRegister = (instructions[invokeIndex + 1] as OneRegisterInstruction).registerA
        method.replaceInstruction(invokeIndex, "const/4 v$resultRegister, 0x1")
        method.replaceInstruction(invokeIndex + 1, "nop")
    }
}
