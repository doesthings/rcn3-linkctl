# RC-N3 Link Control

A small companion app for RC-N3 pilots.  It talks to the flight
application already on your phone and applies the radio-link region you
choose — worldwide (FCC) or Europe (CE) — through the flight app's own
link service.  No accounts, no servers, no serial numbers.

The full story (including the patcher that adds the same control inside
the flight app) lives in the companion repository:
**doesthings/openfccrcn3** — this app is the standalone front-end.

## What it does

* Shows whether the flight app is installed.
* **Worldwide region (FCC)** — applies the full-power profile.
* **Europe region (CE)** — applies the reduced-power profile.
* Both writes are computed locally and sent over the flight app's local
  link (loopback port `40009`, abstract socket fallback).  The burst is
  `arm, guard, region, region, arm`, sent twice — fire-and-forget, no
  replies are read.

## Build

```sh
./scripts/build.sh
```

No Gradle needed: plain `javac` + `aapt2` + `d8`, signed with a local
keystore.  Requires a JDK and Android SDK build-tools.

## Screenshots

![Main screen](docs/screenshots/main.png)

![Region details](docs/screenshots/region.png)

![Patch guide](docs/screenshots/guide.png)

## Install

```sh
adb install app/build/linkctl-control.apk
```

Open the flight app with the aircraft connected, then use the buttons
here (or the floating toggle inside the patched flight app).

## Safety

Radio limits are set by law.  Only select a region you are legally allowed
to operate in.  This project is not affiliated with or endorsed by DJI.
