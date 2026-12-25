# DevSurf

DevSurf is a clean-room, open-source Android browser with native WebView, a Compose-only interface, developer tools and an unrestricted local API workbench. It has no subscriptions, purchases, advertising SDKs, analytics, tracking endpoints or server-side validation. The default application ID is `com.opensource.devsurf`.

## Build

- JDK 17; Android SDK platform 36 and a compatible build-tools release.
- Gradle 8.13 is supplied through the checked-in wrapper; AGP 8.10.1 and Kotlin 2.1.20 are pinned in the version catalog.
- Run `./gradlew assembleDebug`, `./gradlew test`, and `./gradlew lint`. Debug APKs are written to `app/build/outputs/apk/debug/`.
- Run `./gradlew :app:assembleRelease` for signed release APKs at `app/build/outputs/apk/release/`: `app-armeabi-v7a-release.apk` (32-bit ARM) and `app-arm64-v8a-release.apk` (64-bit ARM). No universal or x86 APK is produced.
- On Windows, use `gradlew.bat`. Set `ANDROID_HOME` or `ANDROID_SDK_ROOT` if the SDK is not auto-detected. Install missing SDK components with `sdkmanager "platforms;android-36" "build-tools;35.0.0"`.
- `:app` contains Android/Compose integration; `:ad-filter` is a pure Kotlin/JVM module and can also be tested with `./gradlew :ad-filter:test`.

## GitHub releases

- Push a stable semantic tag such as `v1.0.0` to trigger `.github/workflows/release.yml`: `git tag v1.0.0 && git push origin v1.0.0`. The workflow can also be run manually from Actions with a tag input; if that tag does not exist, it is created at the selected workflow ref. The workflow must be on the default branch before it can be dispatched manually.
- The GitHub release includes `devsurf-v1.0.0-armv7.apk`, `devsurf-v1.0.0-arm64.apk` and `SHA256SUMS`. The workflow verifies both APK signatures and checksums before publication. It can be rerun to replace those three assets; it preserves notes on an existing release.
- To package an existing local build, run `python3 scripts/package_release.py --tag v1.0.0`. The output is written to `dist/`; verify with `cd dist && sha256sum -c SHA256SUMS`. Run packaging tests with `python3 -m unittest discover -s scripts/tests`.
- For production signing, set repository Actions secrets `ANDROID_KEYSTORE_BASE64` (base64-encoded JKS/PKCS12 keystore), `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD`. The aliases `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` are also accepted. Set all four together; never commit the keystore or passwords. For a local signed build, export `ANDROID_KEYSTORE_PATH` (absolute or relative to the project root), `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD`.
- If none of the signing secrets are configured, release APKs are signed with the Android debug key and marked **for testing only** in the workflow and release notes. They can be installed for testing, but debug and production signatures are incompatible: uninstall before switching, and do not reuse a debug-signed tag for a production update. Keep the same production key for future releases.
- `VERSION_NAME` and `VERSION_CODE` may be set when building locally. By default, version name `1.0.0` and matching Android version codes are used; tag builds set the version name from the tag and generate monotonically increasing, architecture-specific version codes (32-bit and 64-bit differ).

## Features

- Single Activity, Material 3, English and Russian; additional locale fallbacks are provided. The first-run wizard and reset flow are local.
- Persistent tabs, history, search suggestions, bookmarks/shortcuts, offline home, native WebView settings and a live combined settings flow.
- Console, network capture, Elements/DOM, find-in-page, JavaScript injector and vendored Eruda. Network metadata is available for native subresources; full capture is opt-in and does not claim to capture Service Workers or early page requests reliably.
- Ad-block subscriptions, a custom filter editor and cosmetic rules. The bundled EasyList subscription is opt-in to download; no advertising SDK is included.
- Network Lab, HAR export, storage inspection, overrides and API Workbench with environments, collections, history and AndroidKeyStore-backed secrets.
- Page saving/printing, downloads and media controls. Exported files are shared through a FileProvider restricted to `cache/pro_exports`.

## Data and privacy

- Preferences: `devsurf_preferences`. Browser Room database: `browser.db`; tools Room database: `tools.db`; exported v1 schemas are in `app/schemas/`.
- KeyStore alias: `devsurf_tools_v1`. Secrets are encrypted locally using AES/GCM; they are never sent to a DevSurf server.
- Browser content, filter subscriptions and API requests contact only the destinations the user selects. Search suggestions are sent to the selected search provider when the address field is used. No third-party email, ID or endpoint is hardcoded for diagnostics or support.
- The Network Lab explains capture boundaries: Service Workers/Workers and requests made before injection may not be visible. Cookie attributes not exposed by Android are not fabricated; preview isolation and cross-origin limitations are shown in the UI.

## Development

- Navigation is an enum/overlay state in the ViewModel; there is no Navigation Compose graph.
- Koin is configured in the single `AppModule`. Room repositories and SharedPreferences are local; WorkManager handles filter subscriptions.
- Pure core unit tests cover URL resolution, UA presets/constructor, cURL, HAR, cookie attributes and glob matching. Filter tests cover rules, exceptions, types, domains and cosmetic matching.
- Run `python3 scripts/generate_strings.py` to regenerate the English/Russian resources and fallback locales; `scripts/generate_room_schemas.py` regenerates the checked-in v1 schemas.
- See [the manual checklist](docs/MANUAL_CHECKLIST.md) for device acceptance A–F.

## License and attribution

DevSurf is licensed under [Apache-2.0](LICENSE). [NOTICE](NOTICE) records the MIT license and attribution for the explicitly requested, vendored [Eruda](https://github.com/liriliri/eruda) developer console. No external browser application source, branding or assets were copied.
