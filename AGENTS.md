# Kris_uhabits Agent Guide

`Kris_uhabits` is a custom fork of Loop Habit Tracker (`uhabits`, GPLv3) synced from `upstream/dev`. Solve the real problem first — substantial edits to upstream files are allowed when genuinely needed, keeping merges practical and verified.

- **Modules:** `:uhabits-core` (Kotlin Multiplatform: `commonMain`, `jvmMain`, `jsMain`) and `:uhabits-android` (Android app, `kotlin-inject` DI, ViewBinding).
- **Upstream branch:** `upstream/dev` (local `dev` mirrors it; shallow/grafted at `82c1ff28` — never pass `--allow-unrelated-histories`).
- **Future distribution:** Plan for a custom public release complying with GPLv3 (`LICENSE.txt`/`NOTICE.md` kept, modification notices/dates added, matching source published, distinct branding/package ID/store assets).

## Core Fork Rules

1. **Variant & identity separation:** Keep debug/side-by-side overrides in `src/debug/` or `buildTypes.debug` (never core logic), with complete `src/debug/AndroidManifest.xml` label overrides (`tools:replace="android:label"`). Plan a dedicated release flavor with localized strings, distinct store assets, gitignored signing (`*.jks`, `*.keystore`, `keystore.properties`; validate all signing vars together), and safe `com.google.android.backup.api_key` handling before any public release.
2. **Coexistence & storage:** On core merge conflicts, combine custom and upstream logic intentionally and verify with tests. Avoid modifying sequential SQLite migrations (`09.sql`–`26.sql`) for fork-only data; prefer sidecar/separate storage.
3. **Commits & merge discipline:** Sync `Kris_uhabits` via `git merge upstream/dev` (**never rebase**), keep local `dev` mirroring `upstream/dev`, start from a clean tree, and keep `rerere.enabled=true` locally (reviewing auto-resolved hunks). Always use PowerShell 5.1 (`;` and `$LASTEXITCODE`, never `&&`/`||`); never `--amend`, squash, force-push, or override Git `user.name`/`user.email`.
4. **Isolated files, widgets & resources:** Put new features in separate files/packages (keeping KMP targets and DI hooks compiling) and custom resources in fork-named files (e.g., `strings_kris.xml`). Use **fork-isolated widgets** (dedicated classes, names, receivers, actions, and hosts — never share upstream receivers).

## Fork Trade-Off Check-In (Fast-Path Scoped)

- **Full check-in (pause first):** Trigger **only** when a change forces a real fork divergence (identity/package/authority, widget/intent isolation, storage/migration boundaries, or release/signing behavior). Ask a clear question with concrete options in plain layman's terms, and give pros/cons for **(a) future `upstream/dev` merge conflicts** and **(b) future custom release builds**.
- **Skip full check-in:** Bug fixes, tests, routine single-file edits, and already-locked defaults (fork-isolated widgets, `src/debug/` overrides, sidecar storage, `git merge upstream/dev`) unless a task forces breaking them.
- **Doc edits:** Use a **one-line permission ask** before routine factual/hotspot updates to `AGENTS.md` or `FORK_NOTES.md`; ask explicit permission naming what changes and why whenever a rule or assumption changes.

## Whitespace Discipline

Do **not** make drive-by whitespace, formatting, or import-order edits in existing files — they cause unnecessary merge conflicts.

## Verify-Before-Fix Rule

- For every bug-fix task, reproduce and verify that the problem actually exists **FIRST** (via relevant tests, manifest/code tracing, or failing checks) before making fix edits. Report the observed failure/root cause before or alongside the fix.

## Non-Regression & Fork-Compatibility Rule

- Fixes and new features must not corrupt or break existing functionalities (including fork-specific debug settings such as `applicationIdSuffix = ".arinze"`).
- Inspect related callers, manifests, activities, and tests for side effects; if a change introduces or exposes a regression in another area, fix it within the scope (or split into a separate scoped commit if unrelated) and run the relevant Gradle unit tests (`:uhabits-core:jvmTest`, `:uhabits-android:testDebugUnitTest`, etc.) to confirm.
- Keep the existing Build & Test Split Rule intact: run unit tests yourself, do **NOT** run `:uhabits-android:assembleDebug` or `adb install -r`.

## Build & Test Split Rule (Credit-Conscious Workflow)

- The agent **MUST** always run the relevant Gradle unit tests (`:uhabits-core:jvmTest`, `:uhabits-android:testDebugUnitTest`, etc.) itself to verify a fix works before reporting completion.
- The agent **MUST NOT** run `:uhabits-android:assembleDebug` or `adb install -r`; the user handles rebuilding the APK and pushing it to their phone locally after receiving the agent's green light.

## Post-Merge Verification Gate (Summary)

Every `upstream/dev` merge must pass `:uhabits-core:jvmTest`, conditional `:uhabits-core:jsTest`, `:uhabits-android:assembleDebug`, `:uhabits-android:testDebugUnitTest`, and a **physical Android device** spot-check (preferred over the emulator on this 8 GB RAM / dual-core machine). Do **not** use `lint` as the merge gate (`compileLint` runs `updateTranslators`). See `kris-uhabits-merge` for the single-source command list.

## Skills & Mandatory Triggers

- **`kris-uhabits-commit`** (`.agents/skills/kris-uhabits-commit/SKILL.md`): Trigger whenever staging, committing, formatting commit messages, splitting multi-part edits, or wrapping up verified work on `Kris_uhabits` — enforce branch check, verification gate, PowerShell 5.1 `;`/`$LASTEXITCODE`, explicit `git add <files>`, `@' ... '@ | git commit -F -`, no `--amend`/squash/force-push/author override, prefixed layman-friendly `Problem:` + `Files changed:` format, and hash-only reporting (plus brief split summary when splitting).
- **`kris-uhabits-merge`** (`.agents/skills/kris-uhabits-merge/SKILL.md`): Trigger on any `git fetch upstream`, `upstream/dev` sync, merge-base check, shallow/grafted history-depth error at `82c1ff28`, `git merge`, conflict resolution, `rerere` setup/review, post-merge verification gate, or final `chore(merge)` commit — run the single-source merge/gate workflow (no rebase, no `--allow-unrelated-histories`, no `lint`/`updateTranslators`), hand off boundary conflicts to `kris-uhabits-fork`, and override only `Files changed:` with the `chore(merge)` carve-out while keeping `kris-uhabits-commit/SKILL.md` intact.
- **`kris-uhabits-fork`** (`.agents/skills/kris-uhabits-fork/SKILL.md`): Trigger whenever touching fork-isolated widgets, `Intent`/`PendingIntent`/URI/`android:configure` audits, `src/debug/` or release flavor manifest/label overrides, `preferences.xml` hardcoded package refs, `com.google.android.backup.api_key` or `HabitsBackupAgent`, `signingConfigs`/`.gitignore` keystore safety, GPLv3 release obligations, SQLite sidecar storage decisions, or architectural trade-off check-ins — run the matching audit checklist and layman trade-off template before editing.

## Skills, Mandatory and Reference Triggers

- **`kris-uhabits-commit` (mandatory):** Load before any standalone commit, staging, commit-message drafting, or multi-part commit split on `Kris_uhabits`; keep `.agents/skills/kris-uhabits-commit/SKILL.md` untouched and never skip its verification gate or history/identity guards.
- **`kris-uhabits-merge` (mandatory):** Load before any `git fetch upstream`, `upstream/dev` sync, merge-base/shallow-history check, `git merge`, conflict resolution, `rerere` review, post-merge Gradle/device gate, or final `chore(merge): Merge upstream/dev into Kris_uhabits` commit — even when the user does not say "merge."
- **`kris-uhabits-fork` (mandatory):** Load before any fork-isolated widget work, `org.isoron.uhabits` code/XML/manifest audit, `src/debug/` or release flavor label override, `preferences.xml` target check, `com.google.android.backup.api_key`/backup review, release signing/GPLv3 check, SQLite sidecar boundary decision, or full Fork Trade-Off Check-In.
- **`FORK_NOTES.md` (reference):** Read when you need current repo state — modified upstream hotspots, unmodified watch list, observed `org.isoron.uhabits` inventory, `09.sql`–`26.sql` boundary, `82c1ff28` shallow base, `rerere.enabled`/`.gitignore`/hardware facts, or the Merge Log.
- **New skills (permission-first):** Ask explicit user permission before adding any new `.agents/skills/<name>/SKILL.md` or editing this routing table — state the skill name, trigger scope, and why existing skills/docs are not enough.

## Skills and Reference Routing Table

Read and follow the matching file **before** performing any task in its triggers. Canonical procedures, commands, checklists, and repo facts stay in their single-source files below (zero loss, no duplicated Gradle blocks):

| Skill File | Trigger Conditions (MUST Read & Follow) | Exclusions |
| :--- | :--- | :--- |
| [`.agents/skills/kris-uhabits-commit/SKILL.md`](.agents/skills/kris-uhabits-commit/SKILL.md) | Standalone commits on `Kris_uhabits`, pre-commit `git status` / `git --no-pager diff --stat`, splitting multi-part requests, explicit `git add <files>`, `@' ... '@ \| git commit -F -`, prefixed layman-friendly `Problem:` + `Files changed:` format, verification gate, and post-commit hash-only reporting. Preserve this file untouched. | Pure read-only audits/questions with no edits and no commit; upstream merge sync flow and `chore(merge)` carve-out (owned by `kris-uhabits-merge`). |
| [`.agents/skills/kris-uhabits-merge/SKILL.md`](.agents/skills/kris-uhabits-merge/SKILL.md) | Any `git fetch upstream`, `upstream/dev` sync, `git merge-base`, shallow/grafted boundary (`82c1ff28`, no `--allow-unrelated-histories`), `git merge --no-commit`, conflict coexistence (with handoff to `kris-uhabits-fork` on fork-boundary conflicts), `rerere.enabled` `"true"` check + manual hunk review, post-merge gate (`jvmTest`, conditional `jsTest`, `assembleDebug`, `testDebugUnitTest`, physical device, no `lint`), explicit `git add <resolved-files>`, and `chore(merge)` commit carve-out. | Standalone fork commits with no upstream sync (use `kris-uhabits-commit`); doc-only edits; pure conceptual Git questions unrelated to syncing this repo. |
| [`.agents/skills/kris-uhabits-fork/SKILL.md`](.agents/skills/kris-uhabits-fork/SKILL.md) | Fork-isolated widgets (dedicated classes/receivers/actions/hosts + Kotlin/Java/XML/`PendingIntent`/`widget_*_info.xml` sender-and-receiver audit), `src/debug/AndroidManifest.xml` label + nested `<intent-filter>` check, `res/xml/preferences.xml` hardcoded package check, `com.google.android.backup.api_key`/`HabitsBackupAgent` review, release flavor/atomic signing/GPLv3 checklist, SQLite sidecar vs. `09.sql`–`26.sql` decision, and layman trade-off check-in template. | Routine bug fixes, unit tests, doc-only edits, standalone commits (`kris-uhabits-commit`), and code-only upstream merges that do not cross fork boundaries (`kris-uhabits-merge`). |
| [`FORK_NOTES.md`](FORK_NOTES.md) | Checking modified upstream file hotspots before/during merges, auditing the observed `org.isoron.uhabits` reference inventory, verifying `09.sql`–`26.sql`, `82c1ff28`, `rerere.enabled`, `.gitignore` keystore, or hardware facts, and reading/recording the Merge Log (after a one-line permission ask for updates). | Pure conceptual questions unrelated to repo state; replacing skill procedures or duplicating Gradle/Git command blocks. |
