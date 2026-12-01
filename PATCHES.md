# Patches

> Generated from `patches-list.json` — **v1.0.0-dev.7** (`dev`) · **20 patches** across **1 app** · back to [README](README.md)

---

## StationTV (jp.pixela.px02.stationtv.localtuner.full.app)

**Supported versions:** `2.0028-r47276`

| Patch | Details |
|---|---|
| **Allow dGuide cooperation** | Controls dGuide intent cooperation independently of PIXELA transmissions.<br><sub>Options: Allow dGuide cooperation</sub> |
| **Allow screenshots** | Removes the FLAG_SECURE flag so playback screens can be captured. |
| **Block PIXELA transmissions** | Stops viewing ranking and syslog transmissions to PIXELA servers. |
| **Disable web browser** | Disables the built-in web browser: hides the web button, removes the web browser settings and the split web view (ENABLE_WEB_BROWSER=false; the key is absent by default, which the app treats as enabled). |
| **Enable background playback by default** | Changes the initial background playback setting to on. |
| **Enable camera launch** | Enables the QR code camera function. |
| **Enable debug displays** | Shows antenna intensity and fullseg debug information. |
| **Enable experimental features** | Adds feature flags for trick play, bookmarks, rotation and other hidden options. |
| **Enable file logging** | Turns the app logging on and writes it to a file under the app external files directory (files/Logger), as well as to logcat. Two off-switches are overridden: the release build hard-gates every Logger call behind BuildMode.isDebugBuild()=false (Logger.isLoggable is patched to always true), and file output is off unless IS_LOGING_TO_FILE=true. For diagnosing the tuner service, storage and recording behaviour. |
| **Enable recording** | Enables recording UI and the tuner service recording path. |
| **Fix recording storage detection** | Un-stubs the SD mount checker: this build hard-codes isSdMounted()=false and getSdPath()="", so the service never passes a root path to the native tuner library. Makes it report mounted and return the app-specific external files directory (/storage/emulated/0/Android/data/jp.pixela.px02.stationtv.localtuner.full.app/files), which the app can always write without any permission. Device logs showed the shared storage root /storage/emulated/0 is accepted by setSdRootPath (err=0) but the FS recording initialization fails there (setFsRootPath err=-1, getSdCardInfo returns null), so the recording target is moved into the app-owned directory. Experimental; use together with Enable recording. |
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
