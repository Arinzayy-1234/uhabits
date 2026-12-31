---
name: kris-uhabits-fork
description: Guides fork architecture, isolation audits, release readiness, and plain-language trade-off check-ins on Kris_uhabits (Loop Habit Tracker fork). Use this skill whenever working on fork-isolated widgets, widget Intent/PendingIntent/URI audits, src/debug/ or release flavor manifest/label overrides, preferences.xml hardcoded package refs, com.google.android.backup.api_key or HabitsBackupAgent, signingConfigs or .gitignore keystore safety, GPLv3 release obligations, SQLite sidecar storage decisions, or architectural trade-off check-ins. Do not use for routine bug fixes, unit tests, doc-only edits, normal commits (use kris-uhabits-commit), or code-only upstream merges that do not cross fork boundaries (use kris-uhabits-merge).
---

# Kris_uhabits Fork Isolation, Audit & Trade-Off Guide

## Why This Matters

Side-by-side debug installs and a future custom GPLv3 public release require clean separation from upstream `org.isoron.uhabits` widgets, manifests, settings targets, backup keys, signing secrets, and database migrations. Auditing both senders and receivers (and checking trade-offs in plain language before diverging) prevents silent cross-app crashes, leaked signing keys, duplicate widget pickers, and painful upstream merge conflicts.

## Scope & Triggers

- **Use this skill whenever:**
  - Creating, modifying, or auditing fork-isolated widgets, `Intent` actions, `PendingIntent`s, `content://` URIs, or `widget_*_info.xml` `android:configure` entries.
  - Working on `src/debug/` or release flavor manifest/label overrides, nested `<intent-filter>` checks, or fork-named resources (`strings_kris.xml`).
  - Auditing `res/xml/preferences.xml` hardcoded package refs, `com.google.android.backup.api_key`, or `HabitsBackupAgent` / backup rules.
  - Checking `signingConfigs`, `.gitignore` keystore safety, release flavor setup, or GPLv3 compliance obligations.
  - Deciding between sidecar/separate storage and upstream SQLite migrations (`09.sql`–`26.sql`).
  - Presenting a full Fork Trade-Off Check-In for a real architectural fork divergence.
- **Do not use for:**
  - Routine bug fixes, unit tests, or doc-only edits that do not cross fork boundaries.
  - Standalone commits (use `.agents/skills/kris-uhabits-commit/SKILL.md`).
  - Code-only upstream merges that do not touch fork boundaries (use `.agents/skills/kris-uhabits-merge/SKILL.md`).

## Exact Verbatim Rules (Zero Loss)

Use this skill when a task touches fork identity, isolation boundaries, widgets, manifest overrides, storage boundaries, or custom release readiness. Refer to [FORK_NOTES.md](../../../FORK_NOTES.md) for current repo facts and observed hardcoded references.

### 1. Fork-Isolated Widgets Audit

`Kris_uhabits` uses **dedicated widget classes, names, receivers, actions, and hosts** — never share upstream widget receivers. Do not rely on `AndroidManifest.xml` alone:

1. **Audit Kotlin/Java, XML, and widget providers** for hardcoded `org.isoron.uhabits` strings in `Intent` actions, `PendingIntent`s, `content://` URIs, and `android:configure` entries.
2. **Verify both senders and receivers:** Match every sender (`PendingIntentFactory`, `IntentFactory`, `WidgetUpdater`, fork picker dialogs) with its dedicated fork receiver/provider and manifest `<intent-filter>`.
3. **Check `widget_*_info.xml`:** Confirm fork metadata files set `android:configure` to the fork's Kotlin picker class names (class name, not `applicationId`).
4. **Watch upstream traps:** Do not copy `android:permission="false"` from upstream `WidgetReceiver`; do not silently alter `Habit.uriString` (`:uhabits-core`) without checking `HabitTest` and `IntentFactory`.
5. **Prevent duplicate widget pickers:** For the future custom release flavor, decide whether to remove/disable upstream widget receivers via `tools:node="remove"`.
6. **Verify builds:** Confirm with `.\gradlew.bat :uhabits-android:assembleDebug` and the planned release/flavor build task (plus a physical-device check).

### 2. Manifest, Labels & `preferences.xml` Audit

- **Debug label overrides:** Put overrides in `src/debug/AndroidManifest.xml` using `tools:replace="android:label"` on `<application>` and launcher entries so unqualified `resValue("string", "app_name", ...)` is not masked by the 44 localized `values-*-r*/strings.xml` files or `@string/main_activity_title`.
- **Nested `<intent-filter>` check:** `tools:replace` does not reliably deduplicate nested `<intent-filter android:label="...">` — always inspect the merged debug manifest to verify only one `MAIN`/`LAUNCHER` filter exists.
- **`res/xml/preferences.xml`:** Check the "About" entry (`targetPackage="org.isoron.uhabits"`) so side-by-side debug or custom release installs open their own `AboutActivity` instead of upstream's app (or crashing).
- **Custom resources:** Put fork strings/colors in fork-named files (e.g., `res/values/strings_kris.xml`) to reduce Crowdin churn.

### 3. Backup API Key & Storage Audit

- **`com.google.android.backup.api_key`:** Before any public release build, check whether Gradle/manifest merging or `HabitsBackupAgent` expects a placeholder or flavor-specific value first. Inspect `git diff` (never delete blindly), review `allowBackup` / `dataExtractionRules` (`targetSdk = 36`), and verify with `.\gradlew.bat :uhabits-android:assembleDebug` and the planned release/flavor build task.
- **SQLite migrations (`09.sql`–`26.sql`):** Avoid claiming `27.sql`+ for fork-only data. Use sidecar/separate storage (`SharedPreferences`/DataStore or a fork-owned SQLite DB), and check whether backup/restore needs to include it.

### 4. Release Flavor, Signing & GPLv3 Checklist

*(Not legal advice — verify obligations before distributing.)*

- Confirm `.gitignore` excludes `*.jks`, `*.keystore`, and `keystore.properties` before creating any release keystore; never hardcode secrets.
- Define a dedicated release product flavor/identity with matching localized strings and distinct branding/store assets (replace/separate `src/main/play/`).
- Validate **all** required signing env vars/properties together (never `LOOP_KEY_ALIAS != null` alone) or fall back gracefully.
- Preserve `LICENSE.txt` and `NOTICE.md`, add prominent modification notices/dates on modified files (GPLv3 §5(a)), and publish exact corresponding source (tagged commit minus private keys) for every released APK/AAB (GPLv3 §6).

### 5. Fork Trade-Off Check-In Template

Use this template **only** for real architectural fork divergences (skip trivial fixes, tests, and already-locked defaults — use a one-line ask for routine `FORK_NOTES.md` factual/hotspot updates):

```text
Quick fork decision before I make this change:

Question: <plain-language question with no heavy jargon>

Option A — <short plain name>
- Future upstream/dev merges: <pro/con in everyday words>
- Future custom release build: <pro/con in everyday words>

Option B — <short plain name>
- Future upstream/dev merges: <pro/con in everyday words>
- Future custom release build: <pro/con in everyday words>

Recommendation: <Option A or B> because <1 plain sentence>.
Doc impact: <"None" OR "If you pick Option X, may I update <file/section> because <reason>?">
```

## Step-by-Step Execution Checklist

1. **Check repo state in `FORK_NOTES.md`:**
   - Review the Hotspot Table, Watch List, and Observed Hardcoded `org.isoron.uhabits` Inventory before editing.
2. **Pause for Fork Trade-Off Check-In (only when diverging):**
   - If the task forces breaking an already-locked default or deciding a new fork boundary, send the verbatim plain-language check-in template covering **(a) future `upstream/dev` merges** and **(b) future custom release builds**, and ask explicit permission before changing docs/rules.
3. **Run the matching isolation audits:**
   - **Widgets:** Audit Kotlin/Java, XML, `widget_*_info.xml` (`android:configure`), `PendingIntent`s, and URIs; verify both senders and receivers; avoid copying `android:permission="false"` and check `HabitTest`/`IntentFactory` before touching `Habit.uriString`; decide on `tools:node="remove"` for upstream receivers in release.
   - **Manifest/labels/preferences:** Verify `src/debug/AndroidManifest.xml` uses `tools:replace="android:label"`, inspect merged debug manifest for a single `MAIN`/`LAUNCHER` filter, check `res/xml/preferences.xml` `targetPackage`, and keep custom resources in fork-named files (`strings_kris.xml`).
   - **Backup & storage:** Check `com.google.android.backup.api_key`, `HabitsBackupAgent`, `allowBackup`/`dataExtractionRules`, and `git diff` before altering backup metadata; keep fork-only data in sidecar storage outside `09.sql`–`26.sql`.
4. **Run release & GPLv3 checks (before any public release build):**
   - Verify `.gitignore` excludes `*.jks`, `*.keystore`, and `keystore.properties` (never hardcode secrets).
   - Verify dedicated release flavor/branding/localized strings/assets (`src/main/play/` replaced/separated), atomic signing var validation, `LICENSE.txt`/`NOTICE.md` preservation, GPLv3 §5(a) modification notices/dates, and GPLv3 §6 corresponding source tagging.
5. **Verify builds & device behavior:**
   - Confirm changes with `.\gradlew.bat :uhabits-android:assembleDebug` and the planned release/flavor build task (PowerShell 5.1 `;` and `$LASTEXITCODE`), plus a physical-device spot-check when UI/widget/manifest behavior changes.
6. **Hand off commit / doc updates:**
   - Commit verified changes via `.agents/skills/kris-uhabits-commit/SKILL.md` (or return to `.agents/skills/kris-uhabits-merge/SKILL.md` if resolving a merge conflict).
   - Ask a one-line permission check before adding/updating factual rows in `FORK_NOTES.md`.
