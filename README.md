# HB APK Store for Android

[Download the signed APK](https://hb-apk-store-v3.thq-hospital-5216.chatgpt.site/HB-APK-Store.apk) · [GitHub releases](https://github.com/haiderbilal6969-code/HB-APK-Store/releases) · [Privacy policy](https://hb-apk-store-v3.thq-hospital-5216.chatgpt.site/android-privacy.html)

Search 1,088 Android listings offline, save favorites and refresh the catalog on demand. App pages open in your browser so you can review screenshots, versions and available download options.

## Install a package

1. Choose **Install APK or XAPK from files** and select a package you trust.
2. Compare the displayed package name, version and SHA-256 with the publisher’s details.
3. Review Android’s confirmation prompt before installing. You can revoke installation access in Android Settings afterward.

Compatible XAPK files must include the base APK and appropriate splits for your device. OBB expansion files and mixed packages are unsupported. The compressed and extracted limits are each 1.5 GiB.

## Release 1.0.0

- Android 8.0 or newer
- Package ID `store.hb.apk`
- APK SHA-256 `89f90faa1b88e50e5ed363a50c2eedfca0ca1e99cc835e6337f59c2372e3bc20`
- Signing certificate SHA-256 `05225e251319612a39896a7704dc609faa9ead5c472f53e3b2c68e78392d2bcb`

This repository distributes official builds from HB Digital Services. For support, email [haiderbilal6969@gmail.com](mailto:haiderbilal6969@gmail.com).

## F-Droid

[Add the independent HB repository](https://fdroid.link/#https://raw.githubusercontent.com/haiderbilal6969-code/HB-APK-Store/main/fdroid/repo?fingerprint=E794A90FCA7FC9D32AAE2D60570F5AEC3F762A2B1B18AECD2A97BD3F2DC6E671) in a client that supports the v2 index. Confirm the repository, refresh and search for **HB APK Store**. HB signs this repository and distributes its own Android release. This is separate from the main F-Droid collection.

If the link does not open, paste the following address into F-Droid under Settings → Repositories → Add.

`https://raw.githubusercontent.com/haiderbilal6969-code/HB-APK-Store/main/fdroid/repo?fingerprint=E794A90FCA7FC9D32AAE2D60570F5AEC3F762A2B1B18AECD2A97BD3F2DC6E671`

![Scan with F-Droid](fdroid/repo/index.png)

## Build Android 1.0.0

Use a clean checkout, Java 17, Android SDK platform 36, recent Android build tools, Eclipse ECJ and zip. Set TOOLS to the build-tools directory, ANDROID_JAR to platform 36's android.jar and ECJ to the compiler jar. Run `bash build.sh` from the project root. The unsigned output is `out/HB-unsigned.apk`. For your own signed build, provide KEYSTORE and STORE_PASS privately in your environment. Do not commit credentials.

The Android source code and build script are released under [Apache License 2.0](LICENSE). This license does not grant rights to third-party trademarks or listing content. The fdroid directory holds distribution files and is not required to build. The catalog includes proprietary apps. Downloads from linked websites are outside F-Droid review.
