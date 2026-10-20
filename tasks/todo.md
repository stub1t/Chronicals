# Android app (standalone) + GitHub releases

Plan: data layer runs unchanged on both server (better-sqlite3) and phone (sql.js);
one API route table serves both the SvelteKit server and an in-process phone transport.

- [x] 1. Move queries/weather/seed/security to `src/lib/data`, add swappable `db`
- [x] 2. Single API route table (`src/lib/data/api.ts`) + catch-all server route
- [x] 3. `api()` client transport; `+page.server.ts` → `+page.ts` loads
- [x] 4. On-device sql.js database with migrations, seed, persistence
- [x] 5. Mobile build target (adapter-static, no PWA/service worker)
- [x] 6. Capacitor Android project, icons, back button, safe areas, system bar style
- [x] 7. Release keystore (`.signing/`, gitignored) + GitHub Actions release workflow
- [x] 8. Docs (AGENTS.md)
- [x] Verify (see review)
- [ ] Publish: push + tag v0.1.0 (needs GitHub credentials + secrets from user)

## Review

- `npm run check`: only the 3 pre-existing errors in `src/lib/stores/locale.ts` (untouched).
- Web: 62-request diff (every API route incl. validation errors, CSRF, all SSR pages)
  between the previous build and this one → 0 differences. Web bundle contains no
  sql.js/Capacitor code.
- Mobile build in headless Chromium: all 10 routes render; add trigger + log symptom,
  reload → both persisted; 0 `/api` network requests; 0 console errors.
- APK: `assembleRelease` with JDK 21 / SDK 36 → 3.9 MB, `apksigner verify` OK,
  `io.github.stub1t.chronicals` versionName 0.1.0 / versionCode 100.
- Not verified here: running on a device/emulator (no KVM in sandbox). Capacitor
  Filesystem/SystemBars native behavior needs a real-device check.
- Workflow passes actionlint + shellcheck; first real run happens on tag push.
- Pre-existing, unrelated: Docker healthcheck uses `localhost`, which resolves to ::1
  while the server binds 0.0.0.0 → container reports unhealthy (also on the previous commit).

# Backup, DNS rebinding fix, medications (2026-10-13)

- [x] Host allowlist in hooks.server.ts (421), ALLOWED_HOSTS, Docker healthcheck on 127.0.0.1
- [x] Medications: stop/start side effects in data layer; edit, stop, restart, delete in UI
- [x] Backup: GET/POST /api/backup, server + sql.js restore, settings UI, share sheet on Android, SW excludes /api/backup
- [x] Docs (README, AGENTS.md), verify, commit per item, container rebuild, push

## Review (2026-10-13)

- Host check: unknown Host gets 421 on /api and pages, with and without ORIGIN; localhost, IPs,
  ORIGIN host and ALLOWED_HOSTS names served; SSR loads work; container reports healthy.
  The first version broke the mobile build (fallback page rendered at build time); fixed by
  skipping the check while `building`.
- Medications: 11/11 browser checks (add, edit, stop to past list with end date, take again,
  delete keeps history as "Deleted medication", reload).
- Backup API: 19/19 checks (round trip, trigger, newer version, foreign, damaged, oversized,
  wrong type and cross-origin uploads rejected, data intact, survives restart).
- Backup UI: web 8/8 (download, import, bad file), mobile build 9/9 (fresh device imports a
  server backup, persists, bad file); sql.js export imports on the server.
- APK builds with @capacitor/share registered. Native share sheet and file picker are not
  tested on a device.

# CI and tests, search, report, reminders, app lock (2026-10-14)

- [x] locale.ts type errors fixed; vitest suite (backup, API, analysis, dates, search, report, reminders): 42 tests
- [x] CI workflow: check, tests, web + mobile builds, Android debug build
- [x] Search: from/to range API, on-device matching incl. translations, /search page
- [x] Doctor report: summary builder, PDF (jsPDF), CSV (BOM, ; or ,, formula guard), /analysis/report
- [x] Reminders (Android): daily + per medication, inexact, re-planned on changes
- [x] App lock (Android): biometric or screen lock, relock after 1 min, privacy screen
- [ ] Release (user's call)

## Review

- Found by tests: withoutWalFlag mutated Buffers (Buffer#slice is a view); latin1() split emoji
  surrogate pairs; the lock screen stayed German (not inside the language key block).
- Browser checks: search 17/17 web and 17/17 mobile, report 10/10 web and 6/6 mobile (PDF
  rendered and inspected, layout fixed twice), reminders 10/10 (recorder for the browser
  stub), app lock 11/11 (controllable biometric stub).
- Not verifiable here: real notifications, biometric prompt, privacy screen on a phone.

# Dependencies, edit screens, About, cleanup, license (2026-10-14)

- [x] Dependencies updated within majors; npm audit 25 (12 high) to 12 (0 high, all dev tooling or unused); Dependabot
- [x] svelte-check 0 warnings; em dashes out of the UI; README custom-type claim corrected
- [x] Edit custom entry types; rename and recategorise custom triggers
- [x] About section: version (APK version on Android), AGPL notice, source link
- [x] LICENSE (AGPL-3.0-or-later)
- [x] History scan (gitleaks + manual: no secrets, only stub1t@github.com), repo made public after the user's OK; Obtainium works without a token

# Redesign: soft UI, Today/Calendar/Insights/Me, 15 languages, new insights (2026-10-14)

- [x] 1. Foundation: tokens, Nunito, base components, icons, haptics
- [x] 2. i18n infrastructure (en/de), language picker, RTL (+ no SSR, moved here from 3)
- [x] 3. Data: wellbeing column + API, weather range API, route moves + redirects (Today tab comes with 4)
- [x] 4. Today screen + log sheet
- [x] 5. Calendar: month grid + day summary, week agenda, day page (shared DayView), search; old calendar/entry components and the offline write queue removed
- [x] 6. Me: hub with profile header, Health and App groups, language sheet; entry types with icon picker and a show-on-Today switch (migration 0003 `hidden`); triggers incl. the environment group; profile; medications with a dose-change sheet that updates the dose; in-use entry types answer 409 instead of a foreign key error
- [x] 7. Insights: pure engine in src/lib/insights (tracked days, Fisher test, same-day and day-before triggers, weather, weekday, time of day, cycle phases, medication before/after, trend), screen with four cards, printable HTML report via @capgo/capacitor-printer, CSV separator by locale; old analysis code, routes and jsPDF removed
- [ ] 8. 13 more languages + completeness tests
- [ ] 9. Polish, a11y, dark/RTL passes, screenshots, README, AGENTS.md

## Round 2: feedback on the redesign (plan: ~/.claude/plans/enchanted-sprouting-castle.md)

- [x] R1. Names (Eintragen, Trigger heute, Wo es weh tut, Auswertung, Bericht exportieren, Alle Schmerztypen, Stärke), time format setting, word scale for well-being, intensity 1-5 everywhere with data upgrade, "x/5"
- [x] R2. Built-in triggers editable and deletable, Medikamente group, medication change becomes a trigger, dose changes count, "Etwas dagegen genommen?"
- [x] R3. Own options in forms (extra_options), "+ Neu" tile, Blutzucker, meal type with foods
- [x] R4. Reminder for ongoing logs (Android) and web banner, onboarding
- [x] R5. Place per day, automatic location (Android), weather backfill, pollen
- [x] R6. Analysis rework from the two reviews (statistics fixes, exact period, one timeline, "Alle" view, foods/pollen/medication as exposures)
- [x] R7. Report export: structure, columns, x/5, day grouping, type selection, CSV
- [ ] Then phase 8 (languages) and phase 9 (polish)

## Bug hunt (2026-10-14)

- [x] API: impossible dates (2026-02-31) refused; duplicate type names give 409; adding a trigger twice is harmless; unknown ids give 404 instead of 500; a log can't end before it starts
- [x] Weather: two requests storing the same day no longer fail on the unique date (upsert)
- [x] Triggers: typing a translated built-in name ("Koffein") picks the built-in one; a restored trigger is listed once; a double tap can't undo or repeat itself
- [x] Log form: "Until" starts after the start instead of at it (an equal end used to save 24 hours); an empty time can't be saved
- [x] Calendar months with fewer than 31 days, broken dates in day and week URLs
- [x] Offline queue gives up on server errors after 10 tries; unused date helpers removed
- [x] Checks: 95 unit tests, all browser suites plus a new regression suite (16 checks) on web and app

## Round 3: feedback from a Signal screenshot (2026-10-15)

- [x] F1. Introduction: Meal no longer in the list of types (meals get their own tab)
- [x] F2. "Nachfragen, wenn Schmerz noch anhält" instead of "wenn etwas noch anhält"
- [x] F3. Today: no "Wie geht es dir heute?" card (also not on the calendar day page; old ratings stay)
- [x] F4. Today: "Eintragen" becomes "Schmerzart", with the hint "Tippe auf eine Kachel, wenn du Schmerzen hast"
- [x] F5. Tiles all the same size; the Meal tile goes (F1)
- [x] F6. "+ Neu" everywhere: triggers ("+ Mehr"), own options ("+ Eigenes"), relief ("+ Andere")
- [x] F7. Weather: name the pollen even when all are low
- [x] F8. Today: no "Diese Woche" strip
- [x] F9. New drawn headache icon
- [x] F10. "Etwas dagegen genommen?" becomes "Schmerzmittel" for pain types; own entries are kept on the type
- [x] F11. Period: own symptoms with "+ Neu", bleeding as a 1 to 5 scale (light/medium/heavy upgraded), painkillers
- [x] F12. Meals tab: always opens on today, sections Frühstück, Mittagessen, Abendessen, Snacks, each with "+ Neu"
- [x] Checks: unit tests, svelte-check, both builds, browser run on web and app build, commit, container rebuild

## Review

- Meals stay entry type logs of `builtin-meal`, so insights (foods as exposures), the report and the calendar keep working. The tab ignores the type's hidden flag; the Me list shows Meal without a switch.
- Old period logs: light, medium, heavy become 2, 3, 4 on start (seed, tested). The report shows the scale as x/5.
- Own painkillers are stored in the type's extra options under `relief` and can be removed under Me, like other own options.
- Found in the browser run: the Me tab was also highlighted on /meals (`startsWith('/me')`); fixed.
- Checks: svelte-check 0 problems, 98 unit tests, web and mobile builds, 33 browser checks in German and 10 in English on the web build, 5 on the mobile build (introduction, meals on the device, reload).
- README screenshots still show the mood faces and the old headache icon.

## Privacy: nothing leaves the device unless turned on (2026-10-15)

- [x] P1. Profile setting "Wetter und Pollen" (`weather_enabled`), off on a fresh install. Existing installs that already have a place keep it on.
- [x] P2. Data layer refuses to contact Open-Meteo while it is off: no weather fetch, no place search (web server and app alike)
- [x] P3. UI: toggle under Me with what is sent; place search and automatic location only when it is on; Today shows a short "off" line; introduction asks first
- [x] P4. Android: replace @capacitor/geolocation (Google Play Services) with a small plugin on Android's LocationManager
- [x] P5. Android: drop the google-services Gradle plugin; WebView Safe Browsing and metrics off; diary not in Google cloud backup (device to device transfer stays)
- [x] P6. Web: CSP without Open-Meteo (the server fetches, the browser never does)
- [x] P7. README privacy section, AGENTS.md, tests
- [x] Also: npm overrides for cookie, uuid (Capacitor CLI) and esbuild (drizzle-kit), so the three Dependabot alerts are fixed; Referrer-Policy no-referrer

### Review

- Existing installs with a home place or a day elsewhere keep weather on (migration 0008); fresh installs start with it off. Old stored weather stays readable when it is turned off.
- Checked: unit test that no fetch happens while off and the place search answers 403; 19 browser checks on the web build and 19 on the app build (no request to any other host on six pages, switch, profile, introduction, turning it off again); the place, welcome, me and bug suites still pass where they test current screens.
- The debug APK builds with JDK 21 and SDK 36; it contains no com.google.android.gms or Firebase classes, and the manifest has the backup rules and the WebView meta-data. The location plugin was not tried on a phone (no emulator here).
- Old browser scripts today.mjs and calendar.mjs still look for the mood faces removed in round 3; they need updating separately.

## Bug sweep (2026-10-16)

- [x] B1. Today "Noch nichts eingetragen": with reduced motion on (Android "Remove animations"), the floating blobs restarted every 0.01ms and jittered. Endless animations now run once and stop.
- [x] B2. The app left open overnight still showed yesterday on Today, and new logs landed on yesterday. Coming back on a new day reloads the data and rebuilds the page.
- [x] B3. A "still going?" notification tapped while Today was open did not open the log's sheet (only checked on mount).
- [x] B4. The daily reminder opened the calendar day page instead of Today.
- [x] B5. Android app: weather fetched by a page load was never written to disk, so every start fetched it again.
- [x] B6. A past day keeps the forecast it was fetched with during that day; it is now fetched once more after the day is over.
- [x] B7. The place search asked Open-Meteo for German names in English too.
- [x] B8. vitest started directly (not via npm test) ran in UTC, so one report test failed; the time zone is now in the vitest config.
- [x] B9. Stale comment said Android backup includes the database.

### Review

- Browser checks on web and app builds: blob still with reduced motion and floating without, Today moves to the new day on return and logs go there, notification link opens the sheet (web), weather stored across a restart (app; the old code fetched 3 times). Privacy suite 19/19 on both builds.
- Unit test for B6 fails without the fix. svelte-check 0, 100 tests.

## New logo (2026-10-16)

- [x] L1. An open diary with coloured entry lines and a sprout growing from the spine, on the purple tile (replaces the C with three dots)
- [x] L2. static/icon.svg, icon-192/512.png, docs/assets/icon.svg, Capacitor sources in assets/, Android launcher icons and splash via @capacitor/assets (manifest restored afterwards)
- [x] L3. Notification icon redrawn as the same book and sprout silhouette
- [x] L4. README banner re-rendered from docs/assets/src/banner.html

### Review

- Checked at 256 to 32 px on light and dark, as adaptive icon in circle and rounded-square masks, the splash in light and dark, the introduction screen, and a debug APK build.

## Logo from the design canvas (2026-10-16)

- [x] D1. Icon from the "Funkeln" board of the Chronicals Logo canvas: open diary with two gold sparkles on a flat purple tile
- [x] D2. Web icons, Capacitor sources, Android launcher icons and splash regenerated (manifest restored)
- [x] D3. Themed icon layer (`<monochrome>`, drawable/ic_launcher_monochrome.xml) so Android 13+ tints it from the wallpaper
- [x] D4. Notification icon and README banner updated

### Review

- Checked the launcher icon, three tinted themed versions, the notification icon at 24 px and the splash in light and dark; debug APK builds and its ic_launcher.xml has the monochrome layer. Not tried on a phone.

## Pain category icons (2026-10-16)

- [x] P1. Headache: head in profile with three short pain rays instead of a bolt inside the head
- [x] P2. Stomachache: rounder stomach with the same pain rays
- [x] P3. Low blood sugar: drop with a solid arrow pointing down instead of up and down arrows
- [x] P4. Period: one bigger drop with a small solid drop; hay fever: symmetrical flower with pollen
- [x] P5. README screenshots and banner re-shot with the new icons

### Review

- Compared old and new at 96, 23 (tile badge), 18 and 14 px on light and dark. Today, log sheet, calendar, day page and Analysis checked in the web build; mobile build compiles.

## Sharp, themed start screen (2026-10-16)

- [x] S1. Launcher icon layers as vectors (drawable/ic_launcher_foreground.xml, colour background) instead of 192 px PNGs, which Android 12+ scaled up on the start screen
- [x] S2. Android 12+ start screen in wallpaper colours: neutral background, accent circle, diary and sparkles in one accent tone (values-v31, values-night-v31)
- [x] S3. Launch theme uses Theme.SplashScreen.IconBackground so the circle colour is applied
- [x] S4. WebView background follows the system mode, so a dark phone gets no light flash after the start screen

### Review

- Checked on an Android 14 emulator (no hardware acceleration): start screen sharp and tinted with the default, green light and green dark palettes. The emulator's WebView renderer crashed (SIGTRAP in its sandbox), so the app itself could not be checked there.

## Native Android app (started 2026-10-16)

Goal: Android only, rebuilt in Kotlin with Jetpack Compose so tabs switch instantly and the app feels native (Material You colours). Lives in `native/` until it has every feature; the Capacitor app in `android/` keeps shipping until then. Same applicationId and signing key, so it installs as an update; on first start it opens the existing diary (`files/chronicals.db`, written by sql.js) in place, with the same tables. No new network access: weather stays opt-in, no Play Services, FOSS libraries only (AndroidX, Kotlin).

- [x] N0. Gradle project in native/ (AGP 8.13, Kotlin, Compose BOM, Material 3 with dynamic colour), bottom bar with Today, Meals, Calendar, Analysis, Me; English and German strings
- [x] N1. Data layer on the existing SQLite file: schema identical to migrations/, seed of built-in types and triggers, repository with flows so screens update after writes
- [x] N2. Today: tiles, log sheet with the form fields from each type's metric schema, ongoing logs with "End now", triggers, note
- [x] N3. Meals tab
- [x] N4. Calendar: month, week, day page, search
- [x] N5. Analysis: port insights engine (frequency, trend, links with Fisher test, timing, period, medications) and draw the charts with Canvas
- [x] N6. Me: profile, medications and dose changes, entry types, triggers, theme, language, weather and home place
- [x] N7. Android parts: reminders and notifications, app lock, location, weather fetch, backup and restore, CSV and PDF report, share
- [x] N8. Introduction screen
- [x] N9. Switch: native app replaces android/, the web app, server, Docker, PWA and Capacitor are gone. The workflows needed no change: package.json keeps `npm ci`, `android:sync` (now a no-op) and `npm test` (the Kotlin tests) working

### Notes so far

- Library versions are the newest that build with AGP 8.13 and SDK 36 (Compose BOM 2026.05, Navigation 2.9.8); newer ones need AGP 9.1 and SDK 37.
- Settings that lived in the WebView's localStorage (theme, language, time format, app lock, reminders, automatic location) do not carry over; the switch notes have to say so.
- 26 JVM unit tests: time and JSON formats, search, and every case of the web app's insights tests.
- Checked on an Android 14 emulator without acceleration: the native app opens the Capacitor app's diary file in place and Today shows the same tiles and triggers in the same order. That emulator draws app windows black and drops touches, so the screens are checked through the accessibility tree.
- Report: summary, CSV and the printable HTML ported with their tests; the PDF goes through the system print dialog like before. The emulator's WebView crashes, so printing is untested here; a crashed renderer now shows an error instead of ending the app.
- 37 JVM unit tests in native/ (formats, search, insights, report).
- README and AGENTS.md rewritten for the native app; screenshots and banner taken from the native app on the emulator (demo data, purple wallpaper colours).

## Review sweep of the native app (2026-10-17)

- [x] Database: one lock around every access, so a fast double tap can't create two entries for one day and a restore can't close the file under a read; atomic change counter (two writes at once could leave a screen without the second); opened on first use instead of on the main thread at start; no write-ahead log, so a backup is a plain copy; table check skipped once adopted
- [x] Own options added quickly both stay (read from the database, not a stale copy)
- [x] Note: saved when the screen is left within the 0.7 s pause
- [x] Trigger sheet scrolls and moves above the keyboard; a second tap on a trigger while the first is saving is ignored
- [x] "Still going" text updates while the screen is open and asks "still there?" after the hours set for the reminder
- [x] Note type can't be saved empty
- [x] App lock: no second prompt on Android 7 and 8; no lockout when the phone's screen lock was removed
- [x] Status bar icons follow the app's theme, not only the phone's
- [x] Medication reminder times ask for the notification permission on Android 13+
- [x] Automatic location: at most once an hour (and on a new day); the description says so
- [x] Restore confirmation shows the file name; no flash of Today before the introduction; Meals opens on today again
- [x] Weather card: no "no weather data" while the first fetch runs
- [x] Speed: hidden tabs stop reloading after each change, Analysis reuses its last result, links work out the days once, search builds each day's text once, icons are built once, day grid scrolls to today reliably, reminder planning runs one at a time

### Review

- 37 unit tests pass. On the emulator: a fresh install, two triggers tapped at once on an empty day give one entry, the note saves, the trigger sheet scrolls to the new-trigger field, dark app theme on a light phone keeps the status bar readable.

## Bug hunt (2026-10-20)

Found by reading every file, Android lint and the compiler warnings. Fixed unless marked otherwise.

### Bugs

- [x] App lock crashed the app on Android 9 and newer: the manifest lacked `USE_BIOMETRIC`, so the fingerprint prompt threw a SecurityException the moment the lock was turned on or asked for
- [x] App lock crashed on Android 9 (API 28): `setDeviceCredentialAllowed` only exists from Android 10; Android 9 now uses the screen-lock confirmation like 7 and 8. A prompt that fails to open falls back to the screen lock too
- [x] Turning the phone, or a change of the phone's dark mode, locked the app again and asked to unlock: the lock state is now kept across the activity being recreated (and after the system ends the app in the background, the one-minute rule still applies)
- [x] After opening a "still there?" notification, turning the phone opened the log sheet again: the notification is only handled once
- [x] Blood sugar reading: the unit shown was only saved when tapped, so a reading in the remembered unit was stored without one (the report showed no unit, and a later change of the remembered unit changed how old readings look). Numbers over 999 were shown with a thousands separator and read back wrong ("1,500" became 1.5)
- [x] A reminder time that is not HH:MM (from an old or edited backup) ended the reminder planning: the receiver thread crashed the app in the background and reminders stopped following changes until the next start
- [x] Reminders stayed on the old time zone after travelling until something else replanned them; they now replan on time zone, clock and language changes
- [x] A stored time with an offset or no zone (hand-edited backup) crashed every screen showing it; times are now read leniently
- [x] Restore copied the backup over the diary in place: a full storage halfway would leave a broken diary. It now replaces the file with one rename, and stops reading a picked file once it passes 50 MB instead of copying all of it first
- [x] Place sheet "Here": without the location permission it only said the place was not found; it now asks for the permission. Messages inside the sheet were shown as snackbars hidden behind it
- [x] Place search: Enter on the keyboard did nothing, and an empty result showed nothing at all
- [x] Me showed deleted triggers in the trigger count
- [x] Reminder times (daily and medication) ignored the 12-hour setting
- [x] Saving a backup gave no confirmation; the import message cut its own text at the first ". "
- [x] Printing the report kept every WebView it ever made (and the activity with it); it now destroys the last one and blocks network and file access in it
- [x] Deleting a meal showed no confirmation (Today did)
- [x] Leftovers from the web app: 159 unused strings (en and de), "diaries.ts." and "Day search.ts." in comments, an invisible byte-order mark in Report.kt, unused code (`triggerUse`, `Divider`), two `return`s that become errors in Kotlin 2.5, needless `!!` and casts

### Known, not fixed

- A permission dialog open while the phone is turned loses its answer (the callback lives in the old activity); harmless, the switch stays off
- Place search treats "offline" like "no place found"
- The month grid opens future days, the day page's arrow stops at today
- Lint warnings left on purpose: Recycle (cursors are closed with `use`), UseKtx (style), VectorRaster (splash icon), localeConfig (ignored before Android 13 as intended)

### Dependencies

- Updated within what AGP 8.13 and SDK 36 allow: AGP 8.13.2, Kotlin 2.4.21, Gradle 8.14.6 (Kotlin 2.5 will need at least 8.14.4), Compose BOM 2026.06.01, core-ktx 1.18.0, activity-compose 1.13.0, lifecycle 2.10.0, org.json (tests) 20260814
- Still behind, all blocked on AGP 9.1 and compileSdk 37: AGP 9.4.1, Gradle 9.8.2, Compose BOM 2026.09.00, core-ktx 1.19.1, lifecycle 2.11.0, navigation-compose 2.10.2. AGP 9 also changes the Kotlin setup (built-in Kotlin replaces the kotlin-android plugin), so it is a migration of its own; CI needs platform 37 on the runner
- desugar_jdk_libs 2.1.5, core-splashscreen 1.2.0, material-icons-extended 1.7.8 (the last release) are current

### Feature ideas

- Well-being per day (1 to 5): the column, the calendar colours and the Analysis line exist, but nothing sets it
- Notification actions: "End now" on "still there?", "Taken" on a medication reminder
- Medication intake log (taken or skipped) and adherence in Analysis and the report
- Launcher shortcuts and a Quick Settings tile to log a headache in one tap; a home screen widget for today
- Automatic backups to a folder the user picks (Storage Access Framework), optionally encrypted with a passphrase
- Ask before throwing away a log sheet with changes when it is swiped away
- First day of the week from the phone's locale (Sunday in the US)
- Stop a medication on a chosen date, not only today
- Share the report PDF directly, and a doctor-friendly one-page summary
- Repeat a meal from an earlier day

### Review

- 38 unit tests pass, debug and staging build, lint has no errors. The staging APK keeps every string the report looks up by name.
- On the emulator (staging build, PIN set): turning on the app lock opens the system prompt with no crash and switches the lock on; turning the phone afterwards keeps the app unlocked. Not checked here: a fingerprint, Android 9, blood sugar units in the report, the place permission prompt.
