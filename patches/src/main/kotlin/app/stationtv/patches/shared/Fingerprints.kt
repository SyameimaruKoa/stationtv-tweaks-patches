package app.stationtv.patches.shared

import app.morphe.patcher.Fingerprint

private const val COMMON = "Ljp/pixela/px02/stationtv/common/"
private const val CUSTOM = "Ljp/pixela/px02/stationtv/localtuner/custom/"
private const val FULL = "Ljp/pixela/px02/stationtv/localtuner/full/"
private const val SERVICE = "Ljp/co/pixela/px02/AirTunerService/common/"

object BaseActivityDisableScreenCaptureFingerprint : Fingerprint(
    definingClass = "${COMMON}BaseActivity;",
    name = "disableScreenCapture",
    returnType = "V"
)

object BaseListActivityDisableScreenCaptureFingerprint : Fingerprint(
    definingClass = "${COMMON}BaseListActivity;",
    name = "disableScreenCapture",
    returnType = "V"
)

object IsExternalDisplayConnectedFingerprint : Fingerprint(
    definingClass = "${CUSTOM}PxDisplayManager;",
    name = "isExternalDisplayConnected",
    returnType = "Z"
)

object CheckPlayingMusicWhileWatchingTVFingerprint : Fingerprint(
    definingClass = "${FULL}LTScreenActivity;",
    name = "checkPlayingMusicWhileWatchingTV",
    parameters = listOf("Z"),
    returnType = "Z"
)

object IsEnablePlayingMusicWhileWatchingTVFingerprint : Fingerprint(
    definingClass = "${COMMON}AppUtility;",
    name = "isEnablePlayingMusicWhileWatchingTV",
    returnType = "Z"
)

object SendLogToEventHubSendFingerprint : Fingerprint(
    definingClass = "${CUSTOM}SendLogToEventHub;",
    name = "send",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V"
)

object ViewingPointRequestFingerprint : Fingerprint(
    definingClass = "${CUSTOM}ViewingPointApiClient;",
    name = "requestViewingPoint",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "[Ljava/lang/Integer;"
    )
)

object ViewingPointClientRequestFingerprint : Fingerprint(
    definingClass = "${CUSTOM}ViewingPointApiClient;",
    name = "request",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "[Ljava/lang/Integer;"
    ),
    returnType = "Z"
)

object GetEnableGGuideCooperationFingerprint : Fingerprint(
    definingClass = "${FULL}AppGeneralSetting;",
    name = "getEnableGGuideCooperation",
    returnType = "Z"
)

object GetFirstOperationHistoryDialogFlagFingerprint : Fingerprint(
    definingClass = "${CUSTOM}LTSharedPreferences;",
    name = "getFirstOperationHistoryDialogFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object GetGestureGuideDialogShowFlagFingerprint : Fingerprint(
    definingClass = "${CUSTOM}LTSharedPreferences;",
    name = "getGestureGuideDialogShowFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object GetDremoteGuideDialogShowFlagFingerprint : Fingerprint(
    definingClass = "${CUSTOM}LTSharedPreferences;",
    name = "getDremoteGuideDialogShowFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object GetZoom1GuideDialogShowFlagFingerprint : Fingerprint(
    definingClass = "${CUSTOM}LTSharedPreferences;",
    name = "getZoom1GuideDialogShowFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object GetZoom2GuideDialogShowFlagFingerprint : Fingerprint(
    definingClass = "${CUSTOM}LTSharedPreferences;",
    name = "getZoom2GuideDialogShowFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object GetWalkthroughShowFlagFingerprint : Fingerprint(
    definingClass = "${CUSTOM}LTSharedPreferences;",
    name = "getWalkthroughShowFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object GetOnesegOnlyAlertShowFlagFingerprint : Fingerprint(
    definingClass = "${CUSTOM}LTSharedPreferences;",
    name = "getOnesegOnlyAlertShowFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object GetRecordingAlertShowFlagFingerprint : Fingerprint(
    definingClass = "${CUSTOM}LTSharedPreferences;",
    name = "getRecordingAlertShowFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object GetStartupMessageShowFlagFingerprint : Fingerprint(
    definingClass = "${COMMON}BaseSharedPreferences;",
    name = "getStartupMessageShowFlag",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z"
)

object AppGeneralSettingGetEnableRecordingFingerprint : Fingerprint(
    definingClass = "${FULL}AppGeneralSetting;",
    name = "getEnableRecording",
    returnType = "Z"
)

object AppSettingLoaderGetEnableRecordingFingerprint : Fingerprint(
    definingClass = "${SERVICE}AppSettingLoader;",
    name = "getEnableRecording",
    returnType = "Z"
)
