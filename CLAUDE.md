# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Set Java 25 (required for MC 26.1)
export JAVA_HOME=$(/usr/libexec/java_home -v 25)

# Build (always bump mod_version in gradle.properties before building)
./gradlew clean build

# Output JAR
build/libs/trim-ascension-<version>.jar
```

**Version bumping:** Increment the patch version in `gradle.properties` (`mod_version=1.0.X+mc26.1`) before every build. This is a hard requirement from the user.

## Tech Stack

- **Minecraft 26.1** (unobfuscated — uses Mojang names directly, no Yarn mappings)
- **Fabric Loader 0.18.5**, **Fabric API 0.144.4+26.1**, **Fabric Loom 1.15.5**
- **Java 25**, **Gradle 9.4.1**
- Mod ID: `trim_ascension`, package: `com.trimascension`

## Architecture

The mod is an RPG ability system based on Minecraft's armor trim mechanic. Three pillars:

1. **Passives** (9 colors) — always-on effects when wearing full armor set with matching trim *material* (e.g., redstone, netherite, amethyst)
2. **Actives** (6 in v1.0, 18 total) — triggered by pressing R key when wearing full set with matching trim *pattern* (e.g., eye, flow, bolt)
3. **Combos** (2 in v1.0, 5 total) — bonus effects when a specific color+trim combination is worn (e.g., amethyst+silence = Silent Assassin)

### Core Detection Flow

`TickHandler` (runs every 20 ticks) → `ArmorSetDetector.detectArmorColor()` + `detectFullTrimSet()` → apply passives via `EffectManager` → check combos via `ComboRegistry.findCombo()`

### Ability Activation Flow

Client: R key → `TrimAscensionClient` → `AbilityPackets.sendActivateAbility()` (C2S packet) → Server: validate trim set → check cooldown → `ability.activate(player)` → `DrawbackManager.recordUse()` → send `CooldownSyncPacket` (S2C) → Client: `CooldownHudRenderer` shows bar

### Adding a New Ability

1. Create class in `ability/impl/` extending `TrimAbility`
2. Implement `activate()`, `getCooldownTicks()`, `getTrimId()`, `getDisplayName()`
3. If it needs tick updates (like Eye laser or Flow field), add a static `registerTickHandler()` using `ServerTickEvents.END_SERVER_TICK`
4. Register in `AbilityRegistry.init()` and call `registerTickHandler()` if needed

### Adding a New Passive

1. Create class in `passive/impl/` extending `PassiveAbility`
2. Implement `applyTick()`, `onRemove()`, `getColorId()`, `getDisplayName()`
3. Effect duration should be 40 ticks (refreshes smoothly with 20-tick interval)
4. Register in `PassiveRegistry.init()`

### Boss System

`BossData` (extends `SavedData`) persists defeated boss IDs per world. Bosses are spawned via `/trimascension boss <id>`, tagged with `trim_boss_{trimId}`, and detected on death by `BossDeathHandler`. Each boss drops its vanilla smithing template and is permanently locked after defeat.

## Versioning Strategy

v1.0 ships 6 trims; remaining 12 are **code-complete but disabled** via `// v1.1` comment markers in registries. Recipe JSONs for disabled trims live in `recipe/disabled/`. To enable v1.1 content: uncomment registry lines + move recipe JSONs back to `recipe/`.

**Active v1.0:** eye, sentry, silence, host, bolt, flow
**Disabled v1.1:** tide, vex, snout, rib, spire, dune, coast, ward, wild, wayfinder, shaper, raiser

## Key MC 26.1 API Notes

- `Identifier` (not `ResourceLocation`) — MC 26.1 uses `net.minecraft.resources.Identifier`
- Items require `Item.Properties.setId(ResourceKey)` at construction time
- `damage()` → `hurtServer(ServerLevel, DamageSource, float)`
- `teleport()` → `teleportTo(ServerLevel, x, y, z, Set, yaw, pitch, boolean)`
- Effects: `MobEffects.MOVEMENT_SPEED` (not `SPEED`), `DAMAGE_BOOST` (not `STRENGTH`), `MOVEMENT_SLOWDOWN` (not `SLOWNESS`), `DAMAGE_RESISTANCE` (not `RESISTANCE`), `DIG_SLOWDOWN` (not `MINING_FATIGUE`)
- `player.level()` not `getWorld()`, `player.blockPosition()` not `getBlockPos()`, `player.getUUID()` not `getUuid()`
- `ServerLevel.sendParticles()` not `spawnParticles()`
- `PayloadTypeRegistry.serverboundPlay()` / `clientboundPlay()` (not `playC2S`/`playS2C`)

## Commands

```
/trimascension boss <trimId>       — spawn a boss (op level 2)
/trimascension bossstatus          — list all boss states (op level 2)
/trimascension bossreset <trimId>  — reset a boss lock (op level 4)
/trimascension lore <trimId>       — get a lore book
```
