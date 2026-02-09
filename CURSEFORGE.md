# CurseForge Release Checklist

This project provides a staging task that prepares upload-ready files:

```bash
./gradlew prepareCurseForgeRelease
```

Staged output directory:

`build/curseforge/`

## Files to Upload

- Primary file: `ExamplePlugin-<version>-all.jar`
- Optional attachments/reference: `manifest.json`, `README.md`
- Changelog template: `CURSEFORGE_NOTES.md`

## Suggested CurseForge Metadata

- Project name: `AffixPlugin`
- Game: `Hytale`
- Version string: match `gradle.properties` -> `version`
- Release type:
  - `Release` for stable semantic versions (example: `1.0.2`)
  - `Beta` or `Alpha` for prerelease tags (example: `1.1.0-beta.1`)
- Game version/loader: set to the Hytale release line used in this project (`patchline` in `gradle.properties`)

## Pre-Upload Validation

1. Run: `./gradlew clean prepareCurseForgeRelease`
2. Confirm file exists: `build/curseforge/ExamplePlugin-<version>-all.jar`
3. Confirm `src/main/resources/manifest.json` has correct:
   - `Name`
   - `Main`
   - `Version`
4. Smoke-test on local server with `./gradlew runServer`
5. Fill out changelog in `build/curseforge/CURSEFORGE_NOTES.md`

## Git Tag Flow (Optional)

```bash
git add build.gradle README.md CURSEFORGE.md
git commit -m "chore(release): prepare curseforge packaging and checklist"
git tag v1.0.2
git push origin main --tags
```

Use a different tag if you bump `version` first.
