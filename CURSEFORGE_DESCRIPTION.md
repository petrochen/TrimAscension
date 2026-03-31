# Trim Ascension — Armor Trims Reimagined as a Full RPG Progression System

**Transform Minecraft's decorative armor trims into a deep class-based ability system, complete with unique bosses, combo classes, and a world-altering cooldown meta.**

---

## What Is Trim Ascension?

Trim Ascension is a Fabric mod for Minecraft 1.21.4 that turns every armor trim into a meaningful gameplay choice. Equip a full matching set to unlock a **passive ability**. Press **R** to trigger your trim's **active ability**. Combine the right color and trim to unlock a **hidden Combo Class** with its own identity, bonuses, and drawbacks.

Trims are no longer cosmetic — they are your build.

---

## How It Works

| Layer | Trigger | Effect |
|---|---|---|
| **Color Passive** | Wear a full matching-color set | Always-on passive buff |
| **Active Ability** | Press R (cooldown applies) | Powerful active effect |
| **Combo Class** | Specific color + trim pairing | Unique class with bonuses and drawbacks |

---

## Color Passives (9 Available)

Equip a full set of armor trimmed in the same material to activate the matching passive — always on, no keybind required.

| Material | Passive |
|---|---|
| **Redstone** | Emits a redstone signal beneath you |
| **Lapis** | Night Vision + XP boost |
| **Emerald** | Permanent Regeneration I |
| **Gold** | Luck I — better loot from every source |
| **Netherite** | Fire Resistance + lava walking |
| **Iron** | Resistance I + Knockback Resistance |
| **Copper** | Speed that increases the longer you sprint |
| **Amethyst** | 20% dodge chance + reduced ender pearl cooldown |
| **Resin** | Poison immunity + sticky aura that slows nearby enemies |

---

## Active Abilities — v1.0 (6 Trims)

Press **R** to activate. Ability triggers when wearing the matching trim on your armor set.

| Trim | Ability | Effect | Cooldown |
|---|---|---|---|
| **Eye** | Laser Beam | Fires a 20-block damaging ray | 10s |
| **Sentry** | Guardian Shield | Resistance IV + reflects incoming arrows | 10s |
| **Silence** | Invisibility Phase | Full invisibility + Speed I for 10 seconds | 15s |
| **Host** | Fire Nova | AOE fire explosion that ignites nearby enemies | 10s |
| **Bolt** | Overdrive Dash | Lightning-speed dash + damage + summons a lightning strike | 10s |
| **Flow** | Temporal Field | Slows everything in an 8-block radius (like /tick freeze) | 25s |

---

## Boss Progression System

Trim Templates cannot be crafted or found in loot tables. **They must be earned.**

### How It Works

1. **Craft a Trim Map** — combine diamonds + a map + the matching stone type at a crafting table
2. **Follow the map** to locate the boss's unique arena, generated somewhere in your world
3. **Defeat the boss** — each fight is mechanically unique and designed around the trim's theme
4. **Claim the Trim Template** — dropped only on first kill
5. **Duplicate if needed** — combine 7 diamonds + the matching stone type to copy a template

> **World-Lock Rule:** Each boss can only be defeated **once per world**. After that, the arena locks permanently. Choose wisely who gets the first kill.

### The Six Bosses

| Boss | Trim | Mechanics |
|---|---|---|
| **The Watcher** | Eye | Floating guardian construct — fights with sweeping laser beams |
| **The Eternal Guard** | Sentry | Heavy armored knight — reflects arrows back at the shooter |
| **The Void Stalker** | Silence | Fully invisible unless mid-attack — listen for the footsteps |
| **Blaze King** | Host | Commands fire storms and erupting lava from the arena floor |
| **Stormforged Sentinel** | Bolt | Places lightning rods, charges the player, creates lightning zones |
| **The Flow Architect** | Flow | Shifts the arena's corridors, reverses player movement direction |

---

## Combo Classes

Equip a specific **color + trim pairing** to unlock a hidden class identity with unique bonuses and a meaningful drawback.

### Silent Assassin
**Requirement:** Amethyst color + Silence trim

- Turns fully invisible in low-light environments
- Speed II passive
- Deals bonus backstab damage when attacking from behind

**Drawback:** Weakness effect during direct sunlight

---

### Infernal Berserker
**Requirement:** Gold color + Host trim

- Strength scales up as your HP drops — more powerful the closer to death you are
- Fire Resistance included
- Built for aggressive, high-risk play

**Drawback:** Constant hunger drain; you cannot stand still

---

## Additional Systems

**Cooldown HUD**
A visual bar and timer display above the hotbar shows your ability's remaining cooldown at a glance.

**Overheat System**
Use 3 or more abilities within 60 seconds and trigger an overheat state — a temporary Weakness debuff that prevents spam and encourages tactical use.

**Lore Books**
18 hand-written lore books are scattered throughout the world, telling the story of the Trim Architects and the six sealed bosses.

**Configuration File**
A full config file lets server admins adjust cooldown durations, damage multipliers, overheat thresholds, and more.

**Commands**

| Command | Description |
|---|---|
| `/trimascension boss` | Spawn a specific boss for testing |
| `/trimascension bossstatus` | Check which bosses have been defeated in this world |
| `/trimascension bossreset` | Reset a boss's world-lock (admin only) |
| `/trimascension lore` | Give yourself a specific lore book |

---

## Quick Start Guide

1. Install the mod (Fabric 1.21.4 required)
2. Craft a **Trim Map** at a crafting table (diamonds + map + stone type matching your target trim)
3. Follow the map to the boss arena
4. Defeat the boss and collect the **Trim Template**
5. Apply the trim to a full matching-color armor set
6. Equip the set — your **passive activates immediately**
7. Press **R** to use your **active ability**
8. Experiment with color + trim combos to unlock hidden **Combo Classes**

---

## Roadmap

### v1.1.0 — Coming Soon
- 6 new trim abilities: Tide, Vex, Snout, Rib, Spire, Dune
- 1 new Combo Class: **Stormbringer**
- 6 new bosses with unique arenas and mechanics

### v1.2.0 — Planned
- 6 more trim abilities: Coast, Ward, Wild, Wayfinder, Shaper, Raiser
- 2 new Combo Classes: **Immortal Warden**, **Nature Guardian**
- 6 new bosses

### v1.3.0 and Beyond
- Full set of all 18 vanilla trims supported
- Additional combo classes and cross-trim synergies
- Expanded lore and world-gen structures

---

## Requirements

- Minecraft 1.21.4
- Fabric Loader
- Fabric API

---

## Credits

Designed and developed as a complete RPG overhaul of Minecraft's armor trim system.

If you enjoy the mod, consider leaving a review or reporting issues on the project page. Feedback on boss difficulty, ability balance, and combo ideas is always welcome.

---

*Trim Ascension v1.0 — Six trims. Six bosses. One world lock. Choose your class.*
