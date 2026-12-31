---
name: kris-uhabits-merge
description: Safely syncs and merges upstream/dev into Kris_uhabits in this Loop Habit Tracker (uhabits) fork using Windows PowerShell 5.1. Use this skill whenever performing any git fetch upstream, upstream/dev sync, merge-base check, shallow/grafted history-depth error at 82c1ff28, git merge, conflict resolution, rerere setup/review, post-merge verification gate, or final chore(merge) commit — even if the user does not say "merge." Defers normal commit rules and history guards to kris-uhabits-commit. Do not use for standalone commits (use kris-uhabits-commit) or pure conceptual Git questions unrelated to syncing this repo.
---

# Kris_uhabits Upstream Merge Workflow

## Why This Matters

`Kris_uhabits` is a shallow/grafted fork (`82c1ff28`) of `iSoron/uhabits` (`upstream/dev`). Using a disciplined `git merge` flow (never rebase), guarding against `--allow-unrelated-histories`, verifying `rerere` resolutions manually, and running the exact non-`lint` Gradle/device gate prevents catastrophic bogus conflicts, broken builds, and dirty translator CSVs while preserving both custom and upstream behavior.

## Scope & Triggers

- **Use this skill whenever:**
  - Running `git fetch upstream`, syncing `upstream/dev`, or updating local `dev` to mirror `upstream/dev`.
  - Checking `git merge-base` or handling shallow/grafted history-depth errors at `82c1ff28` (`.git/shallow`).
  - Running `git merge upstream/dev`, resolving merge conflicts, setting up or reviewing `rerere`, executing the post-merge verification gate, or finalizing a `chore(merge)` commit — even if the user does not say "merge."
- **Do not use for:**
  - Standalone fork commits with no upstream sync (use `.agents/skills/kris-uhabits-commit/SKILL.md`).
  - Doc-only edits unrelated to an upstream sync.
  - Pure conceptual Git questions unrelated to syncing this repo.

## Exact Verbatim Rules (Zero Loss)

### 1. Boundaries & Ownership

- **Sync method:** Always `git merge upstream/dev` into `Kris_uhabits` — **never rebase** `Kris_uhabits`. Keep local `dev` strictly mirroring `upstream/dev`.
- **Commit handoff:** Inherit all commit mechanics (`@' ... '@ | git commit -F -`), identity/history guards (no `--amend`, force-push, squash, or author overrides), and hash-only reporting from `.agents/skills/kris-uhabits-commit/SKILL.md`.
- **Merge-commit carve-out:** For `git merge upstream/dev` commits only, override the `Files changed:` enumeration rule: use `chore(merge): Merge upstream/dev into Kris_uhabits` and summarize **conflicts resolved + verification run** instead of listing every unchanged upstream file.
- **Fork boundary handoff:** If a conflict touches widget receivers/actions/URIs, manifest labels, `preferences.xml`, `com.google.android.backup.api_key`, signing, or SQLite migrations (`09.sql`–`26.sql`), load `kris-uhabits-fork` before finishing the resolution.

### 2. Pre-Flight & `rerere` Setup (Windows PowerShell 5.1)

Chain with `;`, check `$LASTEXITCODE`, and never use `&&` or `||`:

```powershell
git branch --show-current; if ($LASTEXITCODE -ne 0) { throw "branch check failed" }
git status --short; if ($LASTEXITCODE -ne 0) { throw "status check failed" }
$rerere = git config --local --get rerere.enabled
if ($rerere -ne "true") {
    git config --local rerere.enabled true; if ($LASTEXITCODE -ne 0) { throw "rerere config failed" }
}
```

- Require a **clean working tree** on `Kris_uhabits` before fetching/merging.
- Verify `rerere.enabled` evaluates to `"true"` (not just exit code `0`), and **always manually review auto-resolved hunks** (`git --no-pager diff`) before committing — `rerere` can replay a stale resolution when upstream changes nearby logic.

### 3. Fetch, Merge-Base & Shallow History (`82c1ff28`)

This clone is shallow/grafted at `82c1ff28` (`.git/shallow`). Deepen only when syncing needs a merge base — do not force a 10-year download upfront, and **never** pass `--allow-unrelated-histories`:

```powershell
git fetch upstream dev; if ($LASTEXITCODE -ne 0) { throw "fetch failed" }
git merge-base Kris_uhabits upstream/dev
```

- If `git merge-base` exits `1` (no common ancestor found):
  ```powershell
  git fetch --deepen=50 upstream dev; if ($LASTEXITCODE -ne 0) { throw "deepen failed" }
  git merge-base Kris_uhabits upstream/dev
  ```
- Only if incremental deepening still cannot find the common ancestor:
  ```powershell
  git fetch --unshallow upstream; if ($LASTEXITCODE -ne 0) { throw "unshallow failed" }
  ```
- Once a merge base exists, update local `dev` and start the merge without auto-committing:
  ```powershell
  git branch -f dev upstream/dev; if ($LASTEXITCODE -ne 0) { throw "update dev failed" }
  git merge --no-commit upstream/dev
  ```

### 4. Conflict Coexistence Rules

- Check [FORK_NOTES.md](../../../FORK_NOTES.md) Hotspot Table first for known modified upstream files.
- Combine custom and upstream logic intentionally so **both** keep working logically — never blindly take `ours` or `theirs` on core logic.
- Avoid drive-by whitespace, formatting, or import-order edits.
- For `rerere`-resolved files, inspect every hunk with `git --no-pager diff -- <file>`.

### 5. Post-Merge Verification Gate (Single Source of Truth)

Run all relevant checks before finalizing the merge commit:

```powershell
.\gradlew.bat :uhabits-core:jvmTest; if ($LASTEXITCODE -ne 0) { throw "jvmTest failed" }
# Run jsTest only if commonMain or jsMain changed:
.\gradlew.bat :uhabits-core:jsTest; if ($LASTEXITCODE -ne 0) { throw "jsTest failed" }
.\gradlew.bat :uhabits-android:assembleDebug; if ($LASTEXITCODE -ne 0) { throw "assembleDebug failed" }
.\gradlew.bat :uhabits-android:testDebugUnitTest; if ($LASTEXITCODE -ne 0) { throw "testDebugUnitTest failed" }
```

- Spot-check custom features on a **physical Android device** (preferred on this 8 GB RAM / dual-core machine where the emulator times out) or emulator.
- **Do not run `lint` as the post-merge gate** — `uhabits-android/build.gradle.kts` ties `compileLint` to `updateTranslators` and can unexpectedly modify translator CSVs.

### 6. Finalize & Record

1. Explicitly stage any manually resolved files (`git add <resolved-files>`), then commit using the `chore(merge)` carve-out (keep the closing `'@` at column 0 with no leading indentation):
   ```powershell
   git add <resolved-files>; if ($LASTEXITCODE -ne 0) { throw "git add failed" }
   @'
   chore(merge): Merge upstream/dev into Kris_uhabits

   Problem:
   Bring in the latest upstream Loop Habit Tracker fixes and features from `upstream/dev` while keeping Kris_uhabits customizations working.

   Conflicts resolved:
   - <file>: <plain-language note of how both sides were kept working, or "None">

   Verification:
   - <list the Gradle tasks run + device spot-check result>
   '@ | git commit -F -; if ($LASTEXITCODE -ne 0) { throw "merge commit failed" }
   git rev-parse --short HEAD; if ($LASTEXITCODE -ne 0) { throw "rev-parse failed" }
   ```
2. Reply with the short commit hash (and follow `AGENTS.md` with a one-line ask before updating `FORK_NOTES.md`'s Merge Log or Hotspot Table).

## Step-by-Step Execution Checklist

1. **Run pre-flight checks & verify `rerere`:**
   - Confirm active branch is `Kris_uhabits` with a clean working tree (`git status --short`).
   - Check `git config --local --get rerere.enabled` equals `"true"` (not just exit code `0`); enable it if not.
2. **Fetch `upstream/dev` & verify merge base:**
   - Run `git fetch upstream dev` and `git merge-base Kris_uhabits upstream/dev`.
   - If exit code `1` at the `82c1ff28` shallow boundary, run `git fetch --deepen=50 upstream dev` (or `git fetch --unshallow upstream` only if incremental deepening still fails). **Never** pass `--allow-unrelated-histories`.
3. **Update `dev` mirror & start merge:**
   - Run `git branch -f dev upstream/dev` and `git merge --no-commit upstream/dev` (never rebase).
4. **Resolve conflicts for coexistence & review `rerere`:**
   - Consult `FORK_NOTES.md` Hotspot Table first; if a conflict touches widget/manifest/URI/`preferences.xml`/backup-key/signing/SQLite (`09.sql`–`26.sql`) boundaries, load `kris-uhabits-fork`.
   - Combine both sides intentionally without drive-by whitespace edits, and manually review every `rerere`-resolved hunk with `git --no-pager diff -- <file>`.
5. **Run the post-merge verification gate:**
   - Run `:uhabits-core:jvmTest`, conditional `:uhabits-core:jsTest` (if `commonMain`/`jsMain` changed), `:uhabits-android:assembleDebug`, and `:uhabits-android:testDebugUnitTest` — **never** `lint` (`compileLint` runs `updateTranslators`).
   - Spot-check custom features on a physical Android device (preferred on this 8 GB RAM / dual-core machine) or emulator.
6. **Stage, commit with `chore(merge)` carve-out, and report:**
   - Explicitly stage resolved files with `git add <resolved-files>`.
   - Commit via `@' ... '@ | git commit -F -` (closing `'@` at column 0) using the `chore(merge): Merge upstream/dev into Kris_uhabits` template, obeying all `kris-uhabits-commit` history/identity guards (PowerShell 5.1 `;` / `$LASTEXITCODE`, no `--amend`/force-push/squash/author override).
   - Run `git rev-parse --short HEAD`, reply with the short commit hash, and ask a one-line permission check before updating `FORK_NOTES.md`'s Merge Log or Hotspot Table.
