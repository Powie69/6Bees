---
name: release-notes
description: Draft user-facing GitHub release notes for a tag and produce a release checklist. Use when the user asks for release notes, changelog entries, or is preparing a release.
---

# Release notes and release checklist

Draft release notes for the version being released by diffing the previous release tag against the working tree.
Read-only. Output everything in chat and never edit files.

## Workflow

1. Find the tags. Run `git tag -l` for local tags and `git ls-remote --tags origin` for remote tags, which may include
   tags not fetched locally.

2. Determine the target and previous versions.
    - Target: read `mod-version` from `gradle/libs.versions.toml`. This is the version being released — the tag does not
      exist yet. Use it as the notes header version.
    - Previous: the highest semver tag below the target version. Ask the user if it is ambiguous.

3. Get the commits and diff against the working tree.
    - `git log --oneline <prev>..HEAD` for commit messages, which often reveal intent better than the diff.
    - `git diff --stat <prev>` and `git diff <prev>` (working tree included, so uncommitted changes are covered) for
      scope and details. Skip files that only contain copyright headers, whitespace, or `this.` cleanup.

4. Classify changes.
    - User-facing: new features (modules, settings, HUD elements, commands, tabs, themes), features promoted from
      dev-only to public, behavior changes users notice, bugs users would hit.
    - Invisible: refactors, renames, comments, IDE files, internal APIs, dev-only features.

   Check how features are registered (for example `SixBees.java`). Features in the main registration list are public.
   Features gated behind `isDevEnvOrHasExtraArgs()` or dev lists are extra-only and must not appear in release notes or
   the README.

5. Write the notes draft using the format below, inside a fenced code block.

## Output format

Release Title:
```
6Bees <version>
```

Release Body:
```
For Minecraft version: <mc version>

### Changes
- <one-line bullet per user-visible change>
```

- Keep it simple enough for any Minecrafter to understand.
- One bullet per change. Bold only for `Added` feature names.
- Lead with what changed. `Added`, `Fixed`, and `Changed` are the usual prefixes but not required. Use whatever reads
  naturally.
- New features get `Added <**Name**>: <description>`. Reuse the feature's `description` string or its README bullet for
  consistent wording.
- Features with multiple sub-features can use indented sub-bullets.
- Exclude extra/dev-only features.
- If the Minecraft version changed, update the "For Minecraft version" line and add an "Updated to Minecraft version X"
  bullet.
- Omit internal-only changes entirely. Allow one bullet for a notable cleanup.

## Release checklist

After the notes draft, verify each item below against the repo and report pass or fail with evidence. Do not perform
fixes. The user applies them.

- [ ] Version bump. `mod-version` in `gradle/libs.versions.toml` matches the intended release version.
- [ ] README sync. Compare the diff's user-facing features against the `## Features` sections in `README.md`. Flag
  newly-public features missing a bullet and dev-only features still listed.

## Other changes (for the dev)

After the notes draft and checklist, list every change the diff contained that was excluded from the notes. This covers
everything else not mentioned. One line each, technical wording is fine. This section is a personal record of what
shipped, not release-note material.
