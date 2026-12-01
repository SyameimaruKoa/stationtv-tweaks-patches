package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.GetDremoteGuideDialogShowFlagFingerprint
import app.stationtv.patches.shared.GetFirstOperationHistoryDialogFlagFingerprint
import app.stationtv.patches.shared.GetGestureGuideDialogShowFlagFingerprint
import app.stationtv.patches.shared.GetOnesegOnlyAlertShowFlagFingerprint
import app.stationtv.patches.shared.GetRecordingAlertShowFlagFingerprint
import app.stationtv.patches.shared.GetStartupMessageShowFlagFingerprint
import app.stationtv.patches.shared.GetWalkthroughShowFlagFingerprint
import app.stationtv.patches.shared.GetZoom1GuideDialogShowFlagFingerprint
import app.stationtv.patches.shared.GetZoom2GuideDialogShowFlagFingerprint

val skipFirstRunGuidesPatch = patch(
    name = "Skip first-run guides",
    description = "Marks first-run guides and dialogs as already shown.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        listOf(
            GetFirstOperationHistoryDialogFlagFingerprint,
            GetGestureGuideDialogShowFlagFingerprint,
            GetDremoteGuideDialogShowFlagFingerprint,
            GetZoom1GuideDialogShowFlagFingerprint,
            GetZoom2GuideDialogShowFlagFingerprint,
            GetWalkthroughShowFlagFingerprint,
            GetOnesegOnlyAlertShowFlagFingerprint,
            GetRecordingAlertShowFlagFingerprint,
            GetStartupMessageShowFlagFingerprint
        ).forEach { it.method.returnEarly(false) }
    }
}
