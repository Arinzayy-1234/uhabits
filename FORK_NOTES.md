# Kris_uhabits Fork Notes

Repo-specific **facts and state** for maintaining `Kris_uhabits` alongside `iSoron/uhabits` (`upstream/dev`). Core rules live in [AGENTS.md](AGENTS.md). Procedures live in the skills:

- Upstream sync, shallow history, `rerere`, conflict coexistence, post-merge Gradle gate, and `chore(merge)` carve-out → [kris-uhabits-merge](.agents/skills/kris-uhabits-merge/SKILL.md)
- Fork-isolated widget audits, manifest/backup-key/signing/GPLv3 checklists, and trade-off template → [kris-uhabits-fork](.agents/skills/kris-uhabits-fork/SKILL.md)
- Normal commit rules, PowerShell 5.1 commit mechanics, and reporting → [kris-uhabits-commit](.agents/skills/kris-uhabits-commit/SKILL.md)

## 1. Upstream File Hotspot Table

Ask a one-line permission check (per [AGENTS.md](AGENTS.md)) before adding/updating rows when a new upstream file is intentionally modified or a fork assumption changes.

| Upstream File | Why `Kris_uhabits` Modifies It | How to Keep Both Sides Working on Merges |
| :--- | :--- | :--- |
| `gradle.properties` | Added `org.gradle.java.installations.auto-download=false` to lock builds to local JDK 17 and avoid unwanted downloads. | Keep upstream Gradle/Android flags and preserve `org.gradle.java.installations.auto-download=false`. |
| `uhabits-android/build.gradle.kts` | Added `applicationIdSuffix = ".arinze"` and `resValue("string", "app_name", "Kris_uhabits")` inside `buildTypes.debug` for side-by-side device installs. *(Commit `3bb9afda` message referenced `"Loop Arinze"`, while current `HEAD` sets `"Kris_uhabits"`.)* | Keep upstream dependency/SDK/plugin updates; preserve `debug` overrides, any future release flavor, and atomic signing validation. Note `compileLint` depends on `updateTranslators`. |
| `uhabits-android/src/main/AndroidManifest.xml` | Changed `FileProvider` `android:authorities` from `"org.isoron.uhabits"` to `"${applicationId}"` to avoid `INSTALL_FAILED_CONFLICTING_PROVIDER`. | Accept upstream manifest additions; keep `${applicationId}` on `FileProvider`. Audit `com.google.android.backup.api_key` and widget receivers before public release. |

### Unmodified High-Churn Watch List

- `uhabits-android/src/main/res/values/strings.xml` and `values-*-r*/strings.xml` (Crowdin) — put custom strings in `values/strings_kris.xml`. Unqualified `resValue` is masked by the 44 localized `app_name` files on non-English devices, and the launcher currently reads `@string/main_activity_title`.
- `uhabits-android/src/main/res/xml/preferences.xml` — the "About" preference hardcodes `android:targetPackage="org.isoron.uhabits"` and `android:targetClass="org.isoron.uhabits.activities.about.AboutActivity"`.
- `uhabits-android/lint-baseline.xml` — large generated baseline; prefer upstream or regenerate instead of hand-merging.
- `translators-classic.csv` / `translators-crowdin.csv` — accept upstream updates (avoid `lint` in the post-merge gate).
- `uhabits-android/src/main/play/` — upstream store listing assets; replace/separate before any public release.
- `uhabits-android/src/main/java/org/isoron/uhabits/widgets/` — monitor upstream widget bug fixes to port into fork-isolated widgets when relevant.

## 2. Observed Hardcoded `org.isoron.uhabits` Inventory

Audit procedure: see [kris-uhabits-fork](.agents/skills/kris-uhabits-fork/SKILL.md). Current upstream references observed in the repo:

- `uhabits-android/src/main/AndroidManifest.xml` — `WidgetReceiver` (`ACTION_SET_NUMERICAL_VALUE`, `ACTION_TOGGLE_REPETITION`, `ACTION_ADD_REPETITION`, `ACTION_REMOVE_REPETITION`, `android:host="org.isoron.uhabits"`, and unusual `android:permission="false"`).
- `uhabits-android/src/main/java/org/isoron/uhabits/receivers/WidgetReceiver.kt` — `ACTION_ADD_REPETITION`, `ACTION_DISMISS_REMINDER` (unused branch in `onReceive`), `ACTION_REMOVE_REPETITION`, `ACTION_TOGGLE_REPETITION`, `ACTION_UPDATE_WIDGETS_VALUE`.
- `uhabits-android/src/main/java/org/isoron/uhabits/intents/PendingIntentFactory.kt` — sends explicit `Intent(context, WidgetReceiver::class.java)` with those actions.
- `uhabits-android/src/main/java/org/isoron/uhabits/intents/IntentFactory.kt` — `content://org.isoron.uhabits/habit/$habitId`.
- `uhabits-android/src/main/res/xml/widget_*_info.xml` (6 files) — hardcode `android:configure="org.isoron.uhabits.widgets.activities.*HabitPickerDialog"` (class name, not `applicationId`).
- `uhabits-android/src/main/java/org/isoron/uhabits/widgets/WidgetUpdater.kt` — sends `ACTION_APPWIDGET_UPDATE`; wire fork provider classes so fork widgets refresh automatically.
- `uhabits-core/src/commonMain/kotlin/org/isoron/uhabits/core/models/Habit.kt` & `HabitTest.kt` — `uriString` returns `"content://org.isoron.uhabits/habit/$id"`.
- `uhabits-android/src/androidTest/java/org/isoron/uhabits/intents/IntentSchedulerTest.kt` — references `WidgetReceiver` directly.

## 3. Repository Boundaries & Facts

- **SQLite migrations (`09.sql`–`26.sql`):** Sequential integer SQL files live in `uhabits-core/assets/main/migrations/`. Fork-only data stays in sidecar/separate storage so upstream can safely claim `27.sql`+. *(If a core migration ever becomes unavoidable, record file, version, schema change, and reconciliation plan here.)*
- **Shallow/grafted base:** `.git/shallow` exists; repository is grafted at `82c1ff28` (`upstream/dev`, *"Implement habit categories"*). Sync/deepening commands live in [kris-uhabits-merge](.agents/skills/kris-uhabits-merge/SKILL.md).
- **Backup metadata:** `AndroidManifest.xml` pairs `com.google.android.backup.api_key` with `HabitsBackupAgent.kt` (`BackupAgentHelper` targeting `"preferences"` and `"../databases/uhabits.db"`; `minSdk = 28`, `targetSdk = 36`).
- **Signing hygiene:** `.gitignore` excludes `*.jks`, `*.keystore`, and `keystore.properties`. Local `rerere.enabled` is already `true`.
- **Hardware constraint:** Local machine has 8 GB RAM / dual-core CPU where the Android emulator times out; physical device testing is preferred.

## 4. Merge Log

| Date | Upstream Commit Merged | Conflicts Resolved / Notes |
| :--- | :--- | :--- |
| Base | `82c1ff28` (*Implement habit categories*) | Initial grafted fork point on `Kris_uhabits`. |
