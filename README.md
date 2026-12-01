# StationTV Tweaks

Patches for the PIX-DT300N Android StationTV app (`jp.pixela.px02.stationtv.localtuner.full.app`).

Add this repository URL to Morphe Manager: `https://github.com/SyameimaruKoa/stationtv-tweaks-patches`

## Patches

Default on:

- Allow screenshots
- Ignore external display
- Relax while-watching restrictions
- Block PIXELA transmissions
- Allow dGuide cooperation (Morphe option toggle, default on)
- Skip first-run guides
- Enable recording

Implemented but default off (enable any time in Expert mode):

- Enable MiniTV
- Enable camera launch
- Show antenna and sound settings
- Shorten reception refresh
- Relax reception thresholds
- Relax shutdown limits
- Enable background playback by default
- Enable experimental features
- Enable debug displays
- Replace web pages
- Override config entries
- Retain original signature

## Build

Java 21 is required.

```bash
./gradlew buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`.

## Notes

- `assets/app_settings.dat` edits replace existing values and add keys only when missing.
- MiniTV, recording and other feature flags must be verified on a device with the tuner attached.
- Do not commit original APKs, keys, logs or recordings.
