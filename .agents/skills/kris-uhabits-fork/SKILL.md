---
name: kris-uhabits-fork
description: Guides fork architecture, isolation audits, release readiness, and plain-language trade-off check-ins on Kris_uhabits (Loop Habit Tracker fork). Use this skill whenever working on fork-isolated widgets, widget Intent/PendingIntent/URI audits, src/debug/ or release flavor manifest/label overrides, preferences.xml hardcoded package refs, com.google.android.backup.api_key or HabitsBackupAgent, signingConfigs or .gitignore keystore safety, GPLv3 release obligations, or SQLite sidecar storage decisions. Skip for routine bug fixes, normal commits (kris-uhabits-commit), or code-only upstream merges (kris-uhabits-merge).
---

# Kris_uhabits Fork Isolation, Audit & Trade-Off Guide

Use this skill when a task touches fork identity, isolation boundaries, widgets, manifest overrides, storage boundaries, or custom release readiness. Refer to [FORK_NOTES.md](../../../FORK_NOTES.md) for current repo facts and observed hardcoded references.

## 1. Fork-Isolated Widgets Audit

`Kris_uhabits` uses **dedicated widget classes, names, receivers, actions, and hosts** — never share upstream widget receivers. Do not rely on `AndroidManifest.xml` alone:

1. **Audit Kotlin/Java, XML, and widget providers** for hardcoded `org.isoron.uhabits` strings in `Intent` actions, `PendingIntent`s, `content://` URIs, and `android:configure` entries.
2. **Verify both senders and receivers:** Match every sender (`PendingIntentFactory`, `IntentFactory`, `WidgetUpdater`, fork picker dialogs) with its dedicated fork receiver/provider and manifest `<intent-filter>`.
3. **Check `widget_*_info.xml`:** Confirm fork metadata files set `android:configure` to the fork's Kotlin picker class names (class name, not `applicationId`).
4. **Watch upstream traps:** Do not copy `android:permission="false"` from upstream `WidgetReceiver`; do not silently alter `Habit.uriString` (`:uhabits-core`) without checking `HabitTest` and `IntentFactory`.
5. **Prevent duplicate widget pickers:** For the future custom release flavor, decide whether to remove/disable upstream widget receivers via `tools:node="remove"`.
6. **Verify builds:** Confirm with `.\gradlew.bat :uhabits-android:assembleDebug` and the planned release/flavor build task (plus a physical-device check).

## 2. Manifest, Labels & `preferences.xml` Audit

- **Debug label overrides:** Put overrides in `src/debug/AndroidManifest.xml` using `tools:replace="android:label"` on `<application>` and launcher entries so unqualified `resValue("string", "app_name", ...)` is not masked by the 44 localized `values-*-r*/strings.xml` files or `@string/main_activity_title`.
- **Nested `<intent-filter>` check:** `tools:replace` does not reliably deduplicate nested `<intent-filter android:label="...">` — always inspect the merged debug manifest to verify only one `MAIN`/`LAUNCHER` filter exists.
- **`res/xml/preferences.xml`:** Check the "About" entry (`targetPackage="org.isoron.uhabits"`) so side-by-side debug or custom release installs open their own `AboutActivity` instead of upstream's app (or crashing).
- **Custom resources:** Put fork strings/colors in fork-named files (e.g., `res/values/strings_kris.xml`) to reduce Crowdin churn.

## 3. Backup API Key & Storage Audit

- **`com.google.android.backup.api_key`:** Before any public release build, check whether Gradle/manifest merging or `HabitsBackupAgent` expects a placeholder or flavor-specific value first. Inspect `git diff` (never delete blindly), review `allowBackup` / `dataExtractionRules` (`targetSdk = 36`), and verify with `.\gradlew.bat :uhabits-android:assembleDebug` and the planned release/flavor build task.
- **SQLite migrations (`09.sql`–`26.sql`):** Avoid claiming `27.sql`+ for fork-only data. Use sidecar/separate storage (`SharedPreferences`/DataStore or a fork-owned SQLite DB), and check whether backup/restore needs to include it.

## 4. Release Flavor, Signing & GPLv3 Checklist

*(Not legal advice — verify obligations before distributing.)*

- Confirm `.gitignore` excludes `*.jks`, `*.keystore`, and `keystore.properties` before creating any release keystore; never hardcode secrets.
- Define a dedicated release product flavor/identity with matching localized strings and distinct branding/store assets (replace/separate `src/main/play/`).
- Validate **all** required signing env vars/properties together (never `LOOP_KEY_ALIAS != null` alone) or fall back gracefully.
- Preserve `LICENSE.txt` and `NOTICE.md`, add prominent modification notices/dates on modified files (GPLv3 §5(a)), and publish exact corresponding source (tagged commit minus private keys) for every released APK/AAB (GPLv3 §6).

## 5. Fork Trade-Off Check-In Template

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
