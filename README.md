<div align="center">

<img src="web/icon.png" width="96" alt="Flat Mates icon" />

# Flat Mates

An Android app for shared flats that tracks who paid, whose turn it is to clean and what's for dinner.

**[Website](https://flatmaates.vercel.app)** · [Download](#download-for-android) · [Features](#features) · [Build it](#build-it) · [Contact](mailto:hrishabh@quadengineers.online)

</div>

## Download for Android

**[Download flat-mates.apk](https://github.com/krhrishabh14/FLATMAATES/releases/latest/download/flat-mates.apk)** (Android 7.0 or newer)

1. Open the link on your phone and download the file.
2. Tap the downloaded file. If Android asks, allow your browser to install apps.
3. Tap **Install**, then open **Flat Mates**.

This is a debug build for testing. Each build is signed with a new key, so to update you must uninstall the old app first, which also deletes the data saved in it.

## Features

- **Expenses:** log purchases, see each balance and settle up in as few payments as possible
- **Charts:** see where the money went over six months
- **Bills:** reminders before rent, electricity and WiFi are due
- **Kitchen:** suggest meals for the week and vote on dinner
- **Chores:** assign jobs and earn karma points for finishing them
- **Shopping:** keep one list and split the cost
- **Chat:** talk to your flatmates in the app

## Status

In development, and not on Google Play yet. The current version saves everything on one phone, so flatmates do not sync between devices.

## Tech stack

- Kotlin with Jetpack Compose
- Room for on-device storage
- Gradle with the Kotlin DSL
- Android 7.0 (API 24) or newer

## Build it

You need a recent version of Android Studio with Android SDK 36.

1. Clone the repository:

   ```bash
   git clone https://github.com/krhrishabh14/FLATMAATES.git
   cd FLATMAATES
   ```

2. Create the debug signing key. The build looks for it in the project root, and it is not stored in Git:

   ```bash
   keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug"
   ```

3. Copy `.env.example` to `.env`.
4. Open the folder in Android Studio, let Gradle sync, then run the `app` configuration.

The repository does not include the Gradle wrapper, so build from Android Studio or with your own Gradle install.

## Project layout

```text
FLATMAATES/
├── app/          Android app
├── web/          Landing page, deployed to Vercel
├── gradle/       Dependency versions
└── .env.example  Settings template
```

## About

Made by [Hrishabh Kumar](https://github.com/krhrishabh14) as part of [Quad Engineers](https://quadengineers.online).

© 2026 Quad Engineers. All rights reserved.
