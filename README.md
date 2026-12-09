# RC-N3 Link Control

[![CI](https://github.com/doesthings/rcn3-linkctl/actions/workflows/ci.yml/badge.svg)](https://github.com/doesthings/rcn3-linkctl/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/doesthings/rcn3-linkctl)](https://github.com/doesthings/rcn3-linkctl/releases/latest)

A small companion app for RC-N3 pilots. It applies the radio-link region you
choose — **worldwide (FCC)** or **Europe (CE)** — through the flight app's
own local link service. No accounts, no servers, no serial numbers, fully
offline.

Prefer control *inside* the flight app (auto-apply at startup + floating
toggle)? Use the patcher instead:
[doesthings/openfccrcn3](https://github.com/doesthings/openfccrcn3) — this
app is the standalone front-end for the same mechanism.

## Screenshots

![Main screen](docs/screenshots/main.png)

![Region details](docs/screenshots/region.png)

![Patch guide](docs/screenshots/guide.png)

## Download & install

Grab `linkctl-control.apk` from the
[latest release](https://github.com/doesthings/rcn3-linkctl/releases/latest),
then:

```sh
adb install linkctl-control.apk
```

Open the flight app with the aircraft connected, come back here, and tap a
region button. The result line confirms delivery (`FCC applied — 10 frames
delivered.`).

## What it does

- Shows whether the flight app is installed.
- **Worldwide region (FCC)** — full-power profile.
- **Europe region (CE)** — reduced-power profile.
- Each write is computed locally and sent over the flight app's local link
  (`127.0.0.1:40009`, abstract-socket fallback): a five-frame burst
  (`arm, guard, region, region, arm`) sent twice, fire-and-forget.

## Build from source

```sh
./scripts/build.sh
```

No Gradle: plain `javac` + `aapt2` + `d8`, signed with a local keystore.
Requires a JDK and Android SDK build-tools. CI builds the APK on every push
and attaches it to the workflow run; releases carry the signed APK.

## Safety

Radio limits are set by law — only select a region you are legally allowed
to operate in. Not affiliated with or endorsed by DJI.
