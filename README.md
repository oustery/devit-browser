# DevSurf

DevSurf is a clean-room, open-source Android browser with native WebView, a Compose-only interface, developer tools and an unrestricted local API workbench. It has no subscriptions, purchases, advertising SDKs, analytics, tracking endpoints or server-side validation. The default application ID is `com.opensource.devsurf`.

## Build

- JDK 17; Android SDK platform 36 and a compatible build-tools release.
- Gradle 8.13 is supplied through the checked-in wrapper; AGP 8.10.1 and Kotlin 2.1.20 are pinned in the version catalog.
- Run `./gradlew assembleDebug`, `./gradlew test`, and `./gradlew lint`. The debug APK is written to `app/build/outputs/apk/debug/`.
- On Windows, use `gradlew.bat`. Set `ANDROID_HOME` or `ANDROID_SDK_ROOT` if the SDK is not auto-detected. Install missing SDK components with `sdkmanager "platforms;android-36" "build-tools;35.0.0"`.
- `:app` contains Android/Compose integration; `:ad-filter` is a pure Kotlin/JVM module and can also be tested with `./gradlew :ad-filter:test`.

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
