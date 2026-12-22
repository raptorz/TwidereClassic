# TwidereClassic

[![Android release](https://github.com/raptorz/TwidereClassic/actions/workflows/android-release.yml/badge.svg)](https://github.com/raptorz/TwidereClassic/actions/workflows/android-release.yml)

TwidereClassic is a maintained fork of the original [Twidere Android client](https://github.com/TwidereProject/Twidere-Android), providing a customizable client for Mastodon and Fanfou, with legacy Twitter/X and StatusNet support subject to each service's API availability and account requirements.

本 fork 版本由 [@raptorz](https://github.com/raptorz) 维护，主要使用 vibe coding 进行 bug 修复和 Android 兼容性适配，暂不考虑新增功能。

## App information

| Item | Value |
| --- | --- |
| Application name | TwidereClassic |
| Android application ID (package name) | `com.github.raptorz.twidereclassic` |
| Current version | 5.0 (`versionCode` 521) |
| Minimum Android version (`minSdk`) | Android 5.0 (API 21) |
| Target and compile SDK | API 37 |

The original source-code namespace, `org.mariotaku.twidere`, remains in use internally. Android identifies the installed application by its application ID.

Android 5.0 is the declared minimum in the APK. Recent runtime testing has focused on newer Android versions, including Android 15; compatibility with every older device and service has not been verified.

从 5.0 起，TwidereClassic 使用独立的应用 ID，可以与旧版 Twidere 同时安装。账号和应用数据分别保存，原应用用户需要在新应用中重新登录。发布后的安装包见本项目的 [GitHub Releases](https://github.com/raptorz/TwidereClassic/releases)。

---

## Features

* Customizable Material Design
* Night mode
* Customizable tabs
* Post with photos and videos (where supported by the selected service)
* Powerful mute filters
* Multiple account support
* Custom API settings
* Free, open-source F-Droid build without ads

The current release workflow builds the `fdroid` variant, which does not require Google Play Services. Premium features from the original Google Play version (including cloud synchronization, paid filter tools, Buffer scheduling and GIPHY integration) are unavailable in this build.

## Build locally

Use JDK 17, Android Gradle Plugin 9.4.0, Android SDK Platform 37.0 and Android SDK
Build Tools 36.0.0.
Set `ANDROID_HOME` to your local Android SDK or set `sdk.dir` in the untracked
`local.properties` file. The Gradle wrapper supplies Gradle 9.9.4.

```sh
./gradlew :twidere:assembleFdroidDebug :twidere:assembleFdroidRelease
```

The builds produce these APKs.

* Debug (signed with the local debug key by default)
  `twidere/build/outputs/apk/fdroid/debug/twidereclassic-fdroid-debug.apk`
* Release (unsigned unless local release signing is configured)
  `twidere/build/outputs/apk/fdroid/release/twidereclassic-fdroid-release-unsigned.apk`

The F-Droid variant builds without Google services configuration. The media viewer
modules are included in `media-viewer/`, based on MediaViewerLibrary revision
`e875fbf008979eebb84cb648297810f9e199a8ff` and updated in this repository.
Current CI uses GitHub Actions; the inherited Travis CI configuration is historical.

## GitHub Releases

The Android release workflow in `.github/workflows/android-release.yml` can be
run manually from Actions to build an unsigned F-Droid release APK. Pushing a
version tag matching `projectVersionName` in `build.gradle` (such as `5.0` or
`v5.0`) also signs the APK and publishes it with its SHA-256 checksum on GitHub
Releases. For version 5.0, the assets are `twidereclassic-5.0.apk` and
`twidereclassic-5.0.apk.sha256`.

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
After pushing the release commit to GitHub, create and push the matching version tag (e.g., `5.0`) to start the automatic release workflow. A later release must increase `projectVersionCode` and use a new version tag.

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
    commit: 'v5.0'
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
metadata. The listing and build recipe above are preparation for submission;
F-Droid inclusion requires review and a successful build on its infrastructure.

---

## Credits

The original Twidere project and its contributors created the application on which TwidereClassic is based.

* Original author [@mariotaku](https://twitter.com/mariotaku)
* Original maintainer [@MTlaster](https://twitter.com/MTlaster)
* Material redesign [@Uucky_Lee](https://twitter.com/Uucky_Lee)
* Original icon designers [@NovaDNG](https://twitter.com/NovaDNG), [@Linkzero](https://twitter.com/Linkzero), [@lordfriend](https://twitter.com/lordfriend), [@ilovinheart](https://twitter.com/ilovinheart), [@Rieya](https://twitter.com/Rieya)
* TwidereClassic maintainer [@raptorz](https://github.com/raptorz)

See `build.gradle` and module build files for open-source dependencies.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Report TwidereClassic issues in this repository's [issue tracker](https://github.com/raptorz/TwidereClassic/issues).

The original project's [Crowdin translation project](https://crowdin.com/project/twidere) and [Patreon](https://www.patreon.com/twidere) belong to upstream Twidere. The original project also credited [SujiTech](https://www.sujitech.com/) as a sponsor. TwidereClassic's translations and changes can be submitted to this repository.

---

## License

TwidereClassic retains the original application license, [GPL-3.0-or-later](twidere/LICENSE.txt). The common component library is licensed under [Apache License 2.0](twidere.component.common/LICENSE.txt), and bundled third-party components retain their respective licenses.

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
