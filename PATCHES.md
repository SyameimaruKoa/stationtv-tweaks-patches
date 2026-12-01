# Patches

> Generated from `patches-list.json` — **v1.0.0-dev.12** (`dev`) · **22 patches** across **1 app** · back to [README](README.md)

---

## StationTV (jp.pixela.px02.stationtv.localtuner.full.app)

**Supported versions:** `2.0028-r47276`

| Patch | Details |
|---|---|
| **Allow dGuide cooperation** | Controls dGuide intent cooperation independently of PIXELA transmissions.<br><sub>Options: Allow dGuide cooperation</sub> |
| **Allow screenshots** | Removes the FLAG_SECURE flag so playback screens can be captured. |
| **Block PIXELA transmissions** | Stops viewing ranking and syslog transmissions to PIXELA servers. |
| **Disable web browser** | Disables the built-in web browser: hides the web button, removes the web browser settings and the split web view (ENABLE_WEB_BROWSER=false; the key is absent by default, which the app treats as enabled). |
| **Don't steal audio focus** | Every screen of the app requests AUDIOFOCUS_GAIN when its window gains focus (BaseActivity.onWindowFocusChanged -&gt; AudioOutputManager.audioFocus), which stops music playing in other apps as soon as the app is opened. This replaces the AudioManager.requestAudioFocus call inside audioFocus() with a constant AUDIOFOCUS_REQUEST_GRANTED result, so the app behaves as if focus had been granted (its post-focus actions and unmute still run) but other apps are never interrupted. Trade-off: the app no longer receives audio focus loss events, so it does not auto-mute when another app takes focus. Experimental. |
| **Enable background playback by default** | Changes the initial background playback setting to on. |
| **Enable camera launch** | Enables the QR code camera function. |
| **Enable debug displays** | Shows antenna intensity and fullseg debug information. |
| **Enable experimental features** | Adds feature flags for trick play, bookmarks, rotation and other hidden options. |
| **Enable file logging** | Turns the app logging on and writes it to a file under the app external files directory (files/Logger), as well as to logcat. Two off-switches are overridden: the release build hard-gates every Logger call behind BuildMode.isDebugBuild()=false (Logger.isLoggable is patched to always true), and file output is off unless IS_LOGING_TO_FILE=true. For diagnosing the tuner service, storage and recording behaviour. |
| **Enable recording** | Enables recording UI and the tuner service recording path. |
| **Fabricate SD card info** | Returns real filesystem capacity as SdCardInfo when the native query returns null. Device logs showed ControlInterface.getSdCardInfo always returns null for EmbeddedStorage even though setFsRootPath succeeds (err=0 on every process): the native device-state query is stubbed in this build, so the record button's capacity check never passes and recording never starts (setSdinfo silently drops a null result). This patch builds a SdCardInfo from StatFs on the patched recording dir (available/total space, recordable seconds derived from the segment bitrates) so the capacity gate and the record-length dialog see real values. It only applies to EmbeddedStorage while the tuner is connected; other storage types fall through to the original code. Experimental; use together with Fix recording storage detection. Whether the native write path actually records is still to be verified on device. |
| **Fix recording storage detection** | Un-stubs the SD mount checker and repairs the native FS recording initialization. Device logs showed: (1) this build hard-codes SdMountChecker.isSdMounted()=false and getSdPath()="", so no root path ever reaches the native tuner library; (2) the native FSInitialize rejects every path on the emulated shared storage volume, but accepts app-private internal storage; (3) a successful FSInitialize leaves state inside the internal storage dir (app_nvram) that makes every later FSInitialize call fail (err=-1) - clearing the app data makes the first call succeed again, and a fresh external dir does not help. So this patch makes getSdPath() return a fresh dedicated subdirectory of the app-private files dir, rewrites the internal-storage argument of ControlInterface.setFsRootPath to the app-private files dir (which holds no FS state), and makes setFsRootPath call the native initializer only once per process (later calls report success without touching native). Note: the memory-usage dialog may still show 0 MB because the native device-state query appears to be stubbed; judge by whether recording actually starts. Experimental; use together with Enable recording. |
| **Grant storage permissions** | Adds external storage permissions to the manifest so the tuner service can detect recording storage. Experimental: the app declares no storage permission and its SD mount check is stubbed, so this alone may not make recording work. The added permissions still have to be granted in Android settings. |
| **Ignore external display** | Reports that no external display is connected so playback keeps running. |
| **Override config entries** | Writes user supplied key/value pairs into app_settings.dat.<br><sub>Options: Config entries</sub> |
| **Relax reception thresholds** | Lowers the signal levels required for fullseg playback. |
| **Relax shutdown limits** | Relaxes battery, memory and tuner timeout limits. |
| **Relax while-watching restrictions** | Keeps TV volume control active when other audio is playing. |
| **Replace web pages** | Replaces the in-app web top page and Google search with a blank page. |
| **Retain original signature** | Keeps the original signature blocks for apps that read their own certificate. |
| **Shorten reception refresh** | Shortens reception level refresh intervals. |

---
