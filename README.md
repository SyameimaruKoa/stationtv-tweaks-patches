# StationTV Tweaks

Patches for the PIX-DT300N Android StationTV app (`jp.pixela.px02.stationtv.localtuner.full.app`).

Add this patch source to Morphe Manager on your Android device:

<a href="https://morphe.software/add-source?github=SyameimaruKoa/stationtv-tweaks-patches&name=StationTV+Tweaks">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or manually add this repository URL to Morphe Manager: `https://github.com/SyameimaruKoa/stationtv-tweaks-patches`

## Patches

Default on:

- Allow screenshots
- Ignore external display
- Relax while-watching restrictions
- Block PIXELA transmissions
- Allow dGuide cooperation (Morphe option toggle, default on)
- Enable recording

Implemented but default off (enable any time in Expert mode):

- Enable camera launch
- Shorten reception refresh
- Relax reception thresholds
- Relax shutdown limits
- Enable background playback by default
- Enable experimental features
- Enable debug displays
- Replace web pages
- Override config entries
- Retain original signature
- Grant storage permissions (experimental)
- Fix recording storage detection (experimental)

## Build

Java 21 is required.

```bash
./gradlew buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`.

## Notes

- `assets/app_settings.dat` edits replace existing values and add keys only when missing.
- Recording and other feature flags must be verified on a device with the tuner attached.
- Do not commit original APKs, keys, logs or recordings.
