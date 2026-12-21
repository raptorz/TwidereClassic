# TwidereClassic

[![Android Arsenal](https://img.shields.io/badge/Android%20Arsenal-Twidere-brightgreen.svg?style=flat)](http://android-arsenal.com/details/3/2453)
[![Android release](https://github.com/raptorz/TwidereClassic/actions/workflows/android-release.yml/badge.svg)](https://github.com/raptorz/TwidereClassic/actions/workflows/android-release.yml)
[![Crowdin](https://d322cqt584bo4o.cloudfront.net/twidere/localized.svg)](https://crowdin.com/project/twidere)
[<img a src="https://c5.patreon.com/external/logo/become_a_patron_button.png" width="100" herf="https://www.patreon.com/bePatron?u=36020799"/>](https://www.patreon.com/bePatron?u=36020799)

Material Design ready and feature rich Twitter/Mastodon/Fanfou app for Android 5.0+. Enjoy Fediverse now!

本fork版本目前由 [@raptorz](https://github.com/raptorz) 维护，主要使用vibe coding进行bug修复，暂不考虑新增功能。

从 5.0 起，本项目以独立应用 TwidereClassic（`com.github.raptorz.twidereclassic`）发布，可以与旧版 Twidere 同时安装。账户和应用数据分别保存，原应用用户需要在新应用中重新登录。发行版本见本项目的 [Releases](https://github.com/raptorz/TwidereClassic/releases) 页面。

---

## Features

* Customizable Material Design
* Night mode
* Customizable tabs
* Tweet with photos and videos
* Powerful mute filters
* Multiple account support
* Custom API settings
* Free, open source, NO ads, forever!

## Enhanced Features (Available on Google Play)

* Data sync with your cloud drive (Dropbox, Google Drive)
* Filters subscription
* Filters import
* Schedule tweets even when you're offline by [Buffer](https://buffer.com/)
* Search & share GIFs by [GIPHY](https://giphy.com/)

## Build locally

Use JDK 17, Android Gradle Plugin 9.4.0, Android SDK Platform 37.0 and Android SDK
Build Tools 36.0.0.
Set `ANDROID_HOME` to your local Android SDK or set `sdk.dir` in the untracked
`local.properties` file. The Gradle wrapper supplies Gradle 9.9.4.

```sh
./gradlew :twidere:assembleFdroidDebug
```

The signed debug APK is written to
`twidere/build/outputs/apk/fdroid/debug/twidereclassic-fdroid-debug.apk`.
The F-Droid variant builds without Google services configuration. The media viewer
modules are included in `media-viewer/` from MediaViewerLibrary revision
`e875fbf008979eebb84cb648297810f9e199a8ff`.

## GitHub Releases

The Android release workflow in `.github/workflows/android-release.yml` can be
run manually from Actions to build an unsigned F-Droid release APK. Pushing a
version tag matching `projectVersionName` in `build.gradle` (such as `5.0`)
also signs the APK and publishes it with its SHA-256 checksum on GitHub Releases.

Before pushing a release tag, configure these repository Actions secrets.

* `ANDROID_SIGNING_KEYSTORE_BASE64` — the release keystore encoded with Base64
  (for example, `base64 -w0 release.jks` on Linux).
* `ANDROID_SIGNING_STORE_PASSWORD` — keystore password.
* `ANDROID_SIGNING_KEY_ALIAS` — signing key alias.
* `ANDROID_SIGNING_KEY_PASSWORD` — signing key password.

TwidereClassic 5.0 has a new application ID, so a dedicated signing key can be
created for its first release. Future releases must reuse that key to update
existing TwidereClassic installations. Keep a secure backup and keep the
keystore and passwords outside version control.

Generate a key locally and configure GitHub Actions using the GitHub CLI.

```sh
mkdir -p .signing
keytool -genkeypair -keystore .signing/twidereclassic.p12 -storetype PKCS12 \
  -alias twidereclassic -keyalg RSA -keysize 4096 -validity 10000
base64 -w0 .signing/twidereclassic.p12 | gh secret set ANDROID_SIGNING_KEYSTORE_BASE64 --repo raptorz/TwidereClassic
gh secret set ANDROID_SIGNING_STORE_PASSWORD --repo raptorz/TwidereClassic
gh secret set ANDROID_SIGNING_KEY_ALIAS --repo raptorz/TwidereClassic --body twidereclassic
gh secret set ANDROID_SIGNING_KEY_PASSWORD --repo raptorz/TwidereClassic
```

Enter the PKCS12 keystore password when prompted for both password secrets.
After pushing the release commit to GitHub, create and push the `5.0` tag to
start the automatic release workflow.

## F-Droid submission

The [F-Droid inclusion guide](https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide/)
describes how to submit a new app via a merge request to
[fdroiddata](https://gitlab.com/fdroid/fdroiddata). The store listing is in
`fastlane/metadata/android/en-US/`. Publish the source and tag in the public
GitHub repository, then submit `metadata/com.github.raptorz.twidereclassic.yml`
in a fork of fdroiddata. This initial build recipe is for review and validation
with fdroidserver.

```yaml
AntiFeatures:
  NonFreeNet:
    en-US: Supports proprietary Twitter and Fanfou network services.
Categories:
  - Internet
License: GPL-3.0-or-later
SourceCode: https://github.com/raptorz/TwidereClassic
IssueTracker: https://github.com/raptorz/TwidereClassic/issues
Changelog: https://github.com/raptorz/TwidereClassic/releases
RepoType: git
Repo: https://github.com/raptorz/TwidereClassic.git

Builds:
  - versionName: '5.0'
    versionCode: 521
    commit: '5.0'
    subdir: twidere
    gradle:
      - fdroid

AutoUpdateMode: Version
UpdateCheckMode: Tags
UpdateCheckData: build.gradle|projectVersionCode\s*=\s*(\d+)|.|projectVersionName\s*=\s*'([^']+)'
CurrentVersion: '5.0'
CurrentVersionCode: 521
```

Run `fdroid lint com.github.raptorz.twidereclassic` and
`fdroid build --verbose --test com.github.raptorz.twidereclassic:521` before
submitting. The F-Droid maintainers will review dependency sources, licenses,
network service Anti-Features and build-server compatibility. F-Droid can sign
its build with a dedicated key. To use the same signing certificate as GitHub
Releases, establish [reproducible builds](https://f-droid.org/en/docs/Reproducible_Builds/)
and add the release APK URL and the certificate fingerprint to the build
metadata.

---

## Credits

### Initiator

* [@mariotaku](https://twitter.com/mariotaku)
  
  ### Maintainor
* [@MTlaster](https://twitter.com/MTlaster)
  
  ### Material re-design
* [@Uucky_Lee](https://twitter.com/Uucky_Lee)
  
  ### Icon designers
* [@NovaDNG](https://twitter.com/NovaDNG)
* [@Linkzero](https://twitter.com/Linkzero)
* [@lordfriend](https://twitter.com/lordfriend)
* [@ilovinheart](https://twitter.com/ilovinheart)
* [@Rieya](https://twitter.com/Rieya)

Thanks to their excellent design!

### Open source projects

See dependencies in `build.gradle`

---

## Support my work

### Translation

I started a crowdin project, so anyone can do something for Twidere. Visit this [crowdin project page](http://crowdin.net/project/twidere)

### Donation

**Donation methods**

Enhanced features on Google Play

Patreon: [<img a src="https://c5.patreon.com/external/logo/become_a_patron_button.png" width="100" herf="https://www.patreon.com/bePatron?u=36020799"/>](https://www.patreon.com/twidere)

PayPal:  http://paypal.me/yisiliu2

AliPay: `String.format("%s@%s", "mariotaku.lee", "gmail.com");`

Bitcoin: `3HGDdf9ptTPNaY7C53gREMUnUsUVUoqm8G`

Ethereum & ERC20 Tokens: `0x6ff82FC45aff81D4081DA7B257fb8ee5F71A2CeC`

**Sponsors**

<a href='http://www.sujitech.com/'><img src='resources/logos/sujitech_logo.png' width='160'/></a>

If you donate on behalf of an organization or company, feel free to contact us. I'll add your logo to this list. 

---

## License

    /*
     * Copyright (C) 2012-2017 Mariotaku Lee <mariotaku.lee@gmail.com>
     *
     * This program is free software: you can redistribute it and/or modify
     * it under the terms of the GNU General Public License as published by
     * the Free Software Foundation, either version 3 of the License, or
     * (at your option) any later version.
     *
     * This program is distributed in the hope that it will be useful,
     * but WITHOUT ANY WARRANTY; without even the implied warranty of
     * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
     * GNU General Public License for more details.
     *
     * You should have received a copy of the GNU General Public License
     * along with this program.  If not, see <http://www.gnu.org/licenses/>.
     */
