# Network SpeedMeter

A lightweight Android app that shows your internet speed live in the status bar and notification, and tracks how much mobile and Wi-Fi data you use.

## Features

**Live speed**
- Download and upload speed in the status bar, with a large number and a clear unit (`KB/s`, `MB/s`, `Kbps` or `Mbps`).
- Choose what the status bar shows: download, upload, or both combined.
- Notification panel with **Down** and **Up** speeds, today's mobile and Wi-Fi usage, and current signal strength as a percentage with the exact dBm value.
- Ping shown under the live speed, updated every 5 seconds while the app is open. It can be turned off in Settings.

**Data usage**
- Daily mobile and Wi-Fi usage for the last 30 days.
- Weekly Wi-Fi vs mobile breakdown.
- Monthly data limit with alerts at 80% and 100%. Count mobile data only, or mobile + Wi-Fi.
- Billing cycle start day (1–28).
- Numbers come from Android's own network statistics, the same figures shown in Settings → Data usage.

**Speed test**
- Measures ping, download and upload using Cloudflare's speed servers.
- 30-day history with date stamps.
- Export history as a CSV file to your Downloads folder.

**Home screen widget**
- Live Down/Up speed and today's usage. Tap it to open the app.

**Customization**
- Theme: System, Light or Dark, with 5 accent colors.
- Font size: Small, Normal or Large.
- Languages: English, Bangla, Hindi, Arabic and Urdu (Arabic and Urdu use right-to-left layout).
- Speed units: KB/s · MB/s or Kbps · Mbps.

**Updates**
- Checks GitHub Releases for a newer version once a day (can be turned off).
- Settings → Check for updates to check manually.

## Install

1. Open the [Releases](https://github.com/shafinverse/Network-SpeedMeter/releases) page and download `Network-SpeedMeter.apk` from the newest release.
2. Open the file on your phone. Allow **Install unknown apps** when asked.
3. Allow notifications, so the status bar speed and notification can show.
4. Open the app → ⋮ → **Settings** → **Data limit & usage** → **Grant usage access**, and turn on Network SpeedMeter. Without this, mobile and Wi-Fi totals stay at zero.
5. For steady background running, set the app's battery usage to **Unrestricted** (Settings → More → Battery optimization).

**Updating:** the app checks for updates itself. Tap **Update** when it appears, then tap **Install**.

## Requirements

- Android 10 (API 29) or higher.

## Notes

- Data usage is counted from Android's network statistics, so the app must have usage access and should keep running in the background to record usage.
- The status bar speed is drawn as a small image each second, so it can look slightly different on different phones.
- On Samsung phones, if the status bar speed does not appear, enable **Show silent notifications in status bar** in notification settings.
- The app is signed with a fixed key, so updates install over the old version. If you installed an older build before this key was added, uninstall it once and install the new one.

## Build from source

**Android Studio:** open the project folder, let Gradle sync, then press Run or Build → Build APK(s).

**GitHub Actions:** push the project to the repository. The workflow in `.github/workflows/build.yml` builds the APK and publishes it to Releases automatically.

## Privacy

Network SpeedMeter does not send your usage data anywhere. Speed tests contact Cloudflare's speed servers, and update checks contact GitHub's API. Everything else is stored on your phone.

## License

Personal project. Add a license here if you plan to share or accept contributions.
