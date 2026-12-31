---
name: kris-uhabits-merge
description: Safely syncs and merges upstream/dev into Kris_uhabits in this Loop Habit Tracker (uhabits) fork using Windows PowerShell 5.1. Use this skill for any git fetch upstream, upstream/dev sync, merge-base check, shallow/grafted history-depth error, git merge, conflict resolution, rerere setup/review, post-merge verification gate, or final chore(merge) commit — even if the user does not say "merge." Defers normal commit rules and history guards to kris-uhabits-commit. Skip for standalone commits (use kris-uhabits-commit) or pure conceptual Git questions unrelated to syncing this repo.
---

# Kris_uhabits Upstream Merge Workflow

Use this skill as the single source of truth for pulling `upstream/dev` into `Kris_uhabits`, handling the shallow clone boundary at `82c1ff28`, resolving conflicts for coexistence, running the post-merge verification gate, and completing the `chore(merge)` commit.

## 1. Boundaries & Ownership

- **Sync method:** Always `git merge upstream/dev` into `Kris_uhabits` — **never rebase** `Kris_uhabits`. Keep local `dev` strictly mirroring `upstream/dev`.
- **Commit handoff:** Inherit all commit mechanics (`@' ... '@ | git commit -F -`), identity/history guards (no `--amend`, force-push, squash, or author overrides), and hash-only reporting from `.agents/skills/kris-uhabits-commit/SKILL.md`.
- **Merge-commit carve-out:** For `git merge upstream/dev` commits only, override the `Files changed:` enumeration rule: use `chore(merge): Merge upstream/dev into Kris_uhabits` and summarize **conflicts resolved + verification run** instead of listing every unchanged upstream file.
- **Fork boundary handoff:** If a conflict touches widget receivers/actions/URIs, manifest labels, `preferences.xml`, `com.google.android.backup.api_key`, signing, or SQLite migrations (`09.sql`–`26.sql`), load `kris-uhabits-fork` before finishing the resolution.

## 2. Pre-Flight & `rerere` Setup (Windows PowerShell 5.1)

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

## 3. Fetch, Merge-Base & Shallow History (`82c1ff28`)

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

## 4. Conflict Coexistence Rules

- Check [FORK_NOTES.md](../../../FORK_NOTES.md) Hotspot Table first for known modified upstream files.
- Combine custom and upstream logic intentionally so **both** keep working logically — never blindly take `ours` or `theirs` on core logic.
- Avoid drive-by whitespace, formatting, or import-order edits.
- For `rerere`-resolved files, inspect every hunk with `git --no-pager diff -- <file>`.

## 5. Post-Merge Verification Gate (Single Source of Truth)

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

## 6. Finalize & Record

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
