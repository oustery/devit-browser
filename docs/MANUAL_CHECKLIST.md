# DevSurf manual acceptance checklist

Use a physical Android device (API 26+) or an emulator with a current WebView provider. Run `./gradlew assembleDebug`, `./gradlew test` and `./gradlew lint` first. Record the device, Android/API, WebView version and build variant. Mark each item Pass/Fail and attach local diagnostics when appropriate; do not upload secrets.

## A — First launch and browser basics

- [ ] A1: A fresh install opens the wizard in the device language; English and Russian are complete. Complete it and confirm the offline home opens.
- [ ] A2: Open the address bar, enter a domain and a search phrase; confirm URL normalization and the selected search engine.
- [ ] A3: Open several tabs, switch with the pager and tab list/grid, close and undo, then kill and relaunch the process; tabs and active tab persist.
- [ ] A4: Open a Google result; the address and history show the real destination, not the Google wrapper. Test back/forward and a redirect without a resolvable URL.
- [ ] A5: Open a link in a new tab, verify favicon/title, page info and HTTPS certificate; test a deliberate SSL warning without accepting it by default.

## B — DevTools and native WebView

- [ ] B1: Open DevTools; log from `console.log`, `console.warn` and `console.error`, inspect details and clear/filter messages.
- [ ] B2: Run a console command; verify the result, command history and script attachment. Open a page that performs fetch/XHR and inspect request/response headers and body.
- [ ] B3: With Network enabled and proxy-all off, confirm main-frame GET/HEAD is proxied and subresources appear as metadata. Enable proxy-all and confirm full capture; disable Network and confirm main-frame GET/HEAD still proxies.
- [ ] B4: Inspect Elements, expand DOM nodes, select/pick an element, view computed styles and edit inline CSS/outer HTML. Verify find next/previous and zero-match behavior.
- [ ] B5: Save and run a JavaScript injector script; verify auto-injection and Eruda on/off. Release builds must expose Elements.
- [ ] B6: Change JavaScript, cookies, UA, zoom, darkening and cache settings while a page is open; verify runtime application without recreating the WebView.

## C — Downloads, save and media

- [ ] C1: Save a page as HTML, DOM, MHTML and PDF; capture a PNG screenshot and print a page. Confirm files are accessible and share through the FileProvider.
- [ ] C2: Download a link, image and file; verify the Downloads notification and local destination. Deny and re-grant storage permission on API 26–28.
- [ ] C3: Play media; verify the media notification, pause/resume and stop. Background playback follows its setting.
- [ ] C4: Create/edit/delete a home shortcut and verify that it opens the saved URL. Exercise content/file VIEW and SEND text/plain and text/html intents.

## D — AdBlock

- [ ] D1: Enable AdBlock and download/import a filter subscription; verify WorkManager status, update and local persistence.
- [ ] D2: Add a network and cosmetic custom rule; verify blocking/hiding, exception rules, invalid-line warnings and custom enable/disable.
- [ ] D3: Disable AdBlock for a site and re-enable it; check that the global setting and per-site setting are independent.
- [ ] D4: Block an element from Elements; verify it is added to the custom filter and hidden after reload.

## E — Tools and API Workbench

- [ ] E1: Open Network Lab, filter by host/method/status/type, pause/resume capture and export HAR with bodies/secrets off; then opt in and verify redaction behavior.
- [ ] E2: Inspect cookies and local/session storage; add/edit/delete a storage value. Confirm the UI explains unavailable cookie attributes and capture limitations.
- [ ] E3: Add an override for a GET subresource and reload; confirm it takes precedence over proxying, including when Network is disabled. Verify rule order and matching preview.
- [ ] E4: Create an environment, collection and saved API request; send GET/POST, inspect headers/body/status/timing and history. Verify environment variable substitution and cURL import/export.
- [ ] E5: Save a secret, restart, and confirm it remains available through AndroidKeyStore; verify it is not written to plaintext preferences/Room. Test timeout, TLS and redirect options.
- [ ] E6: Open an API response preview; verify that untrusted HTML is isolated and that downloads/exports are explicitly user initiated.

## F — Settings, privacy and reset

- [ ] F1: Switch English/Russian and theme; confirm runtime settings are applied to all existing WebViews and persisted across restart.
- [ ] F2: Verify no advertising, purchase, support/More apps or tracking UI and no server-side validation. Confirm the project/contact fields are empty unless intentionally configured by the builder.
- [ ] F3: Clear history, browsing data and site permissions independently; verify only the selected data changes.
- [ ] F4: Reset all data, confirm the next launch shows the wizard, and confirm no old tabs, history, secrets or overrides remain.
- [ ] F5: Check accessibility labels, keyboard/IME navigation, orientation changes and process/background lifecycle. Confirm no crashes or lint failures.
