# Twidere for Android

[![Android Arsenal](https://img.shields.io/badge/Android%20Arsenal-Twidere-brightgreen.svg?style=flat)](http://android-arsenal.com/details/3/2453)
[![Travis status](https://img.shields.io/travis/TwidereProject/Twidere-Android.svg)](https://travis-ci.org/TwidereProject/Twidere-Android/)
[![Crowdin](https://d322cqt584bo4o.cloudfront.net/twidere/localized.svg)](https://crowdin.com/project/twidere)
[<img a src="https://c5.patreon.com/external/logo/become_a_patron_button.png" width="100" herf="https://www.patreon.com/bePatron?u=36020799"/>](https://www.patreon.com/bePatron?u=36020799)

Material Design ready and feature rich Twitter/Mastodon/Fanfou app for Android 4.1+. Enjoy Fediverse now!

本fork版本目前由 [@raptorz](https://github.com/raptorz) 维护，主要使用vibe coding进行bug修复，暂不考虑新增功能。

因为不是官方版本，所以仅在本项目的[Release](https://github.com/raptorz/Twidere-Android/releases)页发布更新，无法更新Google Play版本，并且因为没有官方签名，所以也不能直接替换已安装的Google Play版本，需要卸载后安装本版本。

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

Use JDK 17, Android SDK Platform 37.0 and Android SDK Build Tools 36.0.0.
Set `ANDROID_HOME` to your local Android SDK or set `sdk.dir` in the untracked
`local.properties` file. The Gradle wrapper supplies Gradle 9.9.4.

```sh
./gradlew :twidere:assembleFdroidDebug
```

The signed debug APK is written to
`twidere/build/outputs/apk/fdroid/debug/twidere-fdroid-debug.apk`.
The F-Droid variant builds without Google services configuration. The media viewer
modules are included in `media-viewer/` from MediaViewerLibrary revision
`e875fbf008979eebb84cb648297810f9e199a8ff`.

## GitHub Releases

The Android release workflow in `.github/workflows/android-release.yml` can be
run manually from Actions to build an unsigned F-Droid release APK. Pushing a
version tag matching `projectVersionName` in `build.gradle` (such as `4.1.13`)
also signs the APK and publishes it with its SHA-256 checksum on GitHub Releases.

Before pushing a release tag, configure these repository Actions secrets.

* `ANDROID_SIGNING_KEYSTORE_BASE64` — the release keystore encoded with Base64
  (for example, `base64 -w0 release.jks` on Linux).
* `ANDROID_SIGNING_STORE_PASSWORD` — keystore password.
* `ANDROID_SIGNING_KEY_ALIAS` — signing key alias.
* `ANDROID_SIGNING_KEY_PASSWORD` — signing key password.

Reuse the signing key of the previous GitHub releases so existing installations
can be updated. Keep the keystore and passwords outside version control.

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
