---
name: kris-uhabits-commit
description: Creates safe, layman-friendly, properly scoped Git commits on the Kris_uhabits branch of this Loop Habit Tracker (uhabits) Android fork using Windows PowerShell 5.1. Use this skill whenever the user asks to commit changes, stage files, write or format a commit message, save a completed milestone/fix/feature, split multi-part edits into commits, or wrap up verified work in uhabits — even if they do not name the skill directly.
---

# Kris_uhabits Git Commit Workflow

This skill standardizes how changes are verified, scoped, staged, committed, and reported on the `Kris_uhabits` branch of the Loop Habit Tracker (`uhabits`) fork. Follow it so commit history stays easy for anyone to read, upstream merges stay clean, and broken or unintended edits never land on the branch.

## 1. Branch, Repository Separation & Scoping

Before staging anything, confirm the work is properly placed and focused:

- **Target branch:** Verify the active branch is `Kris_uhabits`. If it is on another branch (such as `dev`), stop and confirm with the user before committing.
- **One logical change per commit:** Keep each commit focused on a single cohesive goal (one fix, feature, or config adjustment). If a prompt or working tree contains multiple unrelated changes, split them into separate commits so each one is easy to understand, review, or revert independently.
- **Keep `src/debug/` strictly for overrides:** Only place resource or configuration overrides (such as debug app names, icons, or build-variant config) under `uhabits-android/src/debug/`. Do not put business logic or feature code there.
- **Core logic lives on `Kris_uhabits`:** Make core behavior edits on the `Kris_uhabits` branch.
- **Isolate new features:** When adding new features, place them in separate files or packages where possible instead of heavily editing existing upstream files, so future merges with upstream `uhabits` stay low-friction.

## 2. Verification Gate (Never Commit Broken Builds)

Only commit once the feature, fix, or milestone works locally and the relevant `uhabits` Gradle checks pass. Do **not** run unrelated web or game QA checks.

Choose the smallest relevant Gradle verification for the modules you touched (run from the repo root using `.\gradlew.bat` in Windows PowerShell 5.1):

- **`:uhabits-android` changes** (UI, manifest, resources, Android Gradle config):
  ```powershell
  .\gradlew.bat :uhabits-android:assembleDebug; if ($LASTEXITCODE -ne 0) { throw "assembleDebug failed" }
  .\gradlew.bat :uhabits-android:testDebugUnitTest; if ($LASTEXITCODE -ne 0) { throw "testDebugUnitTest failed" }
  ```
- **`:uhabits-core` changes** (shared Kotlin Multiplatform habit logic):
  ```powershell
  .\gradlew.bat :uhabits-core:jvmTest; if ($LASTEXITCODE -ne 0) { throw "jvmTest failed" }
  ```
  Run `.\gradlew.bat :uhabits-core:jsTest` as well only when editing JS/multiplatform-specific code.
- **Cross-module changes:**
  ```powershell
  .\gradlew.bat test; if ($LASTEXITCODE -ne 0) { throw "unit tests failed" }
  ```
- **When verification involves UI/device behavior:** Also confirm the change works locally on a connected device or emulator before committing. (Skip instrumented tests unless relevant to the change, since `uhabits` instrumented tests expect a clean emulator setup.)

If a build or test fails, fix it first — do not commit broken work. If verification could not be run in the current environment, tell the user and do not commit without explicit approval.

## 3. History & Identity Guards

Preserve existing Git history and the user's configured Git identity:

- Never run `git commit --amend`.
- Never force-push (`git push --force`, `git push -f`, or `--force-with-lease`).
- Never squash into earlier commits (no interactive rebasing or soft-reset squashing over prior commits).
- Never override Git `user.name` or `user.email` (no `-c user.name=...`, no `--author=...`, and no `git config user.name` / `user.email` edits).

Always create a new, forward-only commit using the repository's existing author identity.

## 4. Pre-Commit Inspection

Before staging or committing, inspect the working tree and diff summary:

```powershell
git branch --show-current; if ($LASTEXITCODE -ne 0) { throw "git branch failed" }; git status; if ($LASTEXITCODE -ne 0) { throw "git status failed" }; git --no-pager diff --stat; if ($LASTEXITCODE -ne 0) { throw "git diff --stat failed" }
```

Use `--no-pager` on `git diff`, `git log`, and `git show` in automated shells so a pager never blocks execution. Verify that every file you plan to stage belongs to this single logical change and that no build outputs, temporary files, or unrelated edits are included.

## 5. Commit Message Format

Write every commit message so a non-developer can quickly understand *what* changed and *why*, while still keeping enough accuracy for developers.

Required structure:

1. **Line 1 (Header):** Must begin with a conventional/type prefix followed by a colon and space, then a plain, descriptive summary of the goal or fix (for example: `feat: ...`, `fix: ...`, `refactor: ...`, `chore: ...`, `docs: ...`, `test: ...`, with an optional scope like `feat(streaks): ...`). Keep the summary after the prefix in plain, easy-to-understand language.
2. **Blank line.**
3. **`Problem:` paragraph:** Explain what the problems were in plain, everyday language so anyone can easily follow why the change happened.
4. **`Files changed:` bullet list:** List every changed file with a layman-friendly explanation of what changed and why. Technical terms (such as class names, Gradle tasks, or Android APIs) are allowed when they help accuracy — just briefly explain what they mean in plain words so the message stays accessible.

Additional writing rules:

- **Do not include brittle line-number claims** (for example, avoid "changed line 52" or "updated lines 84-85"), because line numbers go stale as soon as files shift. Refer to component names, resource keys, or roles instead.
- **No filler or vague labels:** Avoid headers like "update files" or "misc fixes", and avoid dumping raw diffs into the message.
- **Match what is actually staged:** Every file listed under `Files changed:` must be in the commit, and every staged file must appear in the list.

### Example commit message

```text
fix(debug): Make the debug app show Kris_uhabits in the phone app drawer

Problem:
Even after setting a separate debug app name in the build setup, the phone launcher still displayed "Habits" for the test build. That happened because the main launcher entry told Android to use the screen title instead of the app's name, making the debug build look like the regular app.

Files changed:
- uhabits-android/src/main/AndroidManifest.xml: Updated the launcher entry (`MainActivity` alias and its `LAUNCHER` intent filter, which tells Android what name to show under the home screen icon) to use `@string/app_name` instead of `@string/main_activity_title`, so the debug build shows "Kris_uhabits" while keeping the inside screen title unchanged.
```

## 6. Windows PowerShell 5.1 Staging & Commit Commands

Use Windows PowerShell 5.1 syntax at all times:

- Chain commands with `;`, never `&&` or `||` (PowerShell 5.1 does not support them).
- Check `$LASTEXITCODE` after native commands (`git`, `gradlew.bat`) and halt on any non-zero exit code.
- Stage explicit file paths with `git add <file1> <file2>` rather than `git add .` or `git add -A`, so unrelated edits are never swept in.
- Commit with `git commit -F -` piped from a single-quoted here-string (`@' ... '@`) so quotes, `$` signs, and backticks are passed literally without shell escaping issues. Keep the closing `'@` at column 0 (no leading indentation).

```powershell
git add path/to/file1 path/to/file2; if ($LASTEXITCODE -ne 0) { throw "git add failed" }
@'
Plain descriptive header stating the overall problem or goal

Problem:
Explain what the problems were in plain, everyday language so anyone can follow why this change happened.

Files changed:
- path/to/file1: Layman-friendly explanation of what changed and why (briefly explain any technical term used).
- path/to/file2: Layman-friendly explanation of what changed and why.
'@ | git commit -F -; if ($LASTEXITCODE -ne 0) { throw "git commit failed" }
```

Retrieve the new commit hash immediately afterward:

```powershell
git rev-parse --short HEAD; if ($LASTEXITCODE -ne 0) { throw "git rev-parse failed" }
```

## 7. Post-Commit Reporting

- **Split multi-part requests and complete every valid part:** Never refuse or skip a valid part of a request just because it needs splitting. Create separate logical commits for each scope (for example, one commit for `:uhabits-core` and one for `:uhabits-android`) after each scope passes verification.
- **Single-scope commits:** After a normal single-scope commit, **report only the commit hash** (for example, `a1b2c3d4`). Do **not** repeat the full commit message or the changed-files list in your reply.
- **Split commit runs:** Reply with the commit hashes plus **one brief note** summarizing how the commits were split (do not repeat the full commit messages or full changed-files lists).

## Quick Checklist

- [ ] On `Kris_uhabits` (or confirmed branch) and change is one logical unit
- [ ] `src/debug/` holds only resource/config overrides; new features isolated where practical
- [ ] Relevant `uhabits` Gradle build/unit tests pass locally
- [ ] No `--amend`, force-push, squash, or `user.name`/`user.email` override
- [ ] Ran `git status` and `git --no-pager diff --stat` before staging
- [ ] Staged explicit files with `git add <files>` (PowerShell 5.1 `;` and `$LASTEXITCODE`)
- [ ] Committed with `git commit -F -` using `@' ... '@`, prefixed plain header (`type: ...` or `type(scope): ...`), `Problem:`, `Files changed:`, and no line numbers
- [ ] Reply contains only the commit hash (or hashes plus one brief split summary for split runs)
