# AffixPlugin

A Hytale plugin that adds randomized item affixes to eligible weapons, tools, and armor.

## What It Does

- Rolls affixes on eligible crafted and looted items.
- Stores affix metadata on the item stack.
- Applies stat effects such as damage, mining speed, durability, damage taken, and stamina drain.
- Adds a Reforge Orb item and UI flow for rerolling affixes.
- Ships a large generated set of affix item variants in `src/main/resources/Server/Item/Items/AffixVariants`.

## Project Layout

- Plugin entrypoint: `src/main/java/com/example/affixplugin/AffixPlugin.java`
- Core service: `src/main/java/com/example/affixplugin/AffixService.java`
- Affix enum and tuning: `src/main/java/com/example/affixplugin/enums/AffixType.java`
- Systems: `src/main/java/com/example/affixplugin/systems/`
- Reforge UI page logic: `src/main/java/com/example/affixplugin/ui/AffixReforgeSelectPage.java`
- Plugin manifest: `src/main/resources/manifest.json`
- Variant generator: `tools/generate_affix_variants.py`

## Requirements

- Java 25
- Hytale installed via official launcher

If auto-detection fails, set `hytale_home` in `gradle.properties`.

## Build

```bash
# macOS helper (sets JAVA_HOME)
./gradle-wrapper.sh shadowJar

# standard Gradle wrapper
./gradlew shadowJar
```

Output jar is generated under `build/libs/`.

## Run Local Server

```bash
./gradle-wrapper.sh runServer
# or
./gradlew runServer
```

This starts the Hytale server with assets and your plugin resources in the `run/` directory.

## Useful Tasks

```bash
# compile
./gradlew compileJava

# build plugin jar
./gradlew shadowJar

# clean and rebuild
./gradlew clean shadowJar

# generate VSCode launch config
./gradlew generateVSCodeLaunch

# stage CurseForge upload files
./gradlew prepareCurseForgeRelease
```

## Commands

Registered plugin commands:

- `rollaffix` (creative permission)
- `reforgeui` (creative permission)

## Release Notes / CurseForge

Use:

```bash
./gradlew prepareCurseForgeRelease
```

Staged files are placed in `build/curseforge/`. See `CURSEFORGE.md` for the release checklist.
