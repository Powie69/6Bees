---
name: release-notes
description: Draft user-facing GitHub release notes for a tag and produce a release checklist. Use when the user asks for release notes, changelog entries, or is preparing a release.
---

# Release notes and release checklist

Draft release notes for a git tag by diffing it against the previous release tag. Read-only. Output everything in chat
and never edit files.

## Workflow

1. Find the tags. Run `git tag -l` for local tags and `git ls-remote --tags origin` for remote tags, which may include
   tags not fetched locally. Fetch a missing target tag before diffing.

2. Determine the previous tag. It is the highest semver tag below the target. Ask the user if it is ambiguous.

3. Get the commits and diff.
    - `git log --oneline <prev>..<tag>` for commit messages, which often reveal intent better than the diff.
    - `git diff --stat <prev>..<tag>` for scope.
    - `git diff <prev>..<tag> -- <paths>` for details. Skip files that only contain copyright headers, whitespace, or
      `this.` cleanup.

4. Classify changes.
    - User-facing: new features (modules, settings, HUD elements, commands, tabs, themes), features promoted from
      dev-only to public, behavior changes users notice, bugs users would hit.
    - Invisible: refactors, renames, comments, IDE files, internal APIs, dev-only features.

   Check how features are registered (for example `SixBees.java`). Features in the main registration list are public.
   Features gated behind `isDevEnvOrHasExtraArgs()` or dev lists are extra-only and must not appear in release notes or
   the README.

5. Write the notes draft using the format below.

## Output format

```
6Bees <version>
For Minecraft version: <mc version>

### Changes
- <one-line bullet per user-visible change>
```

- Keep it simple enough for any Minecrafter to understand.
- One bullet per change. No bold, no headers beyond `### Changes`.
- Lead with what changed. `Added`, `Fixed`, and `Changed` are the usual prefixes but not required. Use whatever reads
  naturally.
- New features get `Added <Name>: <description>`. Reuse the feature's `description` string or its README bullet for
  consistent wording.
- Features with multiple sub-features can use indented sub-bullets.
- Exclude extra/dev-only features.
- If the Minecraft version changed, update the "For Minecraft version" line or add an "Updated to Minecraft version X"
  bullet.
- Omit internal-only changes entirely. Allow one bullet for a notable cleanup.

## Other changes (for the dev)

After the notes draft and checklist, list every change the diff contained that was excluded from the notes. This covers
internal refactors, dev-only features, setting renames, file moves, dependency bumps, and anything else. One line each,
technical wording is fine. This section is a personal record of what shipped, not release-note material.

## Release checklist

After the notes draft, verify each item below against the repo and report pass or fail with evidence. Do not perform
fixes. The user applies them.

- [ ] Version bump. Check `mod-version` in `gradle/libs.versions.toml` (and `gradle.properties` if it carries a
  version) matches the target tag.
- [ ] README sync. Compare the diff's user-facing features against the `## Features` sections in `README.md`. Flag
  newly-public features missing a bullet and dev-only features still listed.
