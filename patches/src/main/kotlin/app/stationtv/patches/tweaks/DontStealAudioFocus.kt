package app.stationtv.patches.tweaks

import app.morphe.patcher.extensions.InstructionExtensions.getInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.stationtv.patches.shared.AudioOutputManagerAudioFocusFingerprint
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

val dontStealAudioFocusPatch = patch(
    name = "Don't steal audio focus",
    description = "Every screen of the app requests AUDIOFOCUS_GAIN when its window gains focus (BaseActivity.onWindowFocusChanged -> AudioOutputManager.audioFocus), which stops music playing in other apps as soon as the app is opened. This replaces the AudioManager.requestAudioFocus call inside audioFocus() with a constant AUDIOFOCUS_REQUEST_GRANTED result, so the app behaves as if focus had been granted (its post-focus actions and unmute still run) but other apps are never interrupted. Trade-off: the app no longer receives audio focus loss events, so it does not auto-mute when another app takes focus. Experimental.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        val method = AudioOutputManagerAudioFocusFingerprint.method
        val instructions = method.getInstructions()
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
