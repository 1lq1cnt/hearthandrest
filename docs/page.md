# Hearth & Rest

*Rest by a warm campfire (or on a cozy cushion!) to gain a Valheim-style Rested buff that wards off the 26.4 Deep Freeze — plus Hot Cocoa for the road.*

Give campfires and cushions real gameplay value without breaking Vanilla balance. **Hearth & Rest** brings Valheim-style resting to Minecraft **26.4.1**: pause by a lit campfire to warm up, relax twice as fast on a **26.3 Cushion**, and brew **Hot Cocoa** to brave the **26.4 Deep Freeze** and Ice Caves.

## Features

### Rested Status Effect (`hearthandrest:rested`)
- **Deep Freeze protection:** Progressively clears accumulated freezing (`ticksFrozen`), keeping light cold and snow at bay and making Ice Caves far more manageable.
- **Balanced Vanilla+ boosts:** Grants **+10% block mining speed** and **+5% movement speed** via standard attribute modifiers.
- **Peaceful rest:** Resets your insomnia timer (`TIME_SINCE_REST`) when granted or refreshed, keeping Phantoms away without forcing you to move your bed.

### Campfire Resting & 26.3 Cushion Synergy
- Stay calm (not in water, not taking damage or fighting) within **5 blocks** of any **lit** Campfire or Soul Campfire.
- **Standing or crouching:** Rest for **10 seconds** to gain **Rested** for **10 minutes**.
- **Sitting on a Cushion (MC 26.3):** Rest **2× faster (5 seconds)** and extend the **Rested** buff to **15 minutes**.
- **Cozy feedback, zero spam:** Displays a subtle actionbar warming indicator each second, followed by a warm confirmation message, gentle sound, and embers/particles when Rested activates. Never shortens an already-longer Rested duration.
- **Server-friendly:** Checks active players once per second using zero-allocation block scanning.

### Hot Cocoa (`hearthandrest:hot_cocoa`)
- Portable warmth for long expeditions and Ice Caves when there is no time to pitch camp.
- **Shapeless recipe:** `1× Milk Bucket` + `1× Cocoa Beans` + `1× Sugar` + `2× Glass Bottle` → **`2× Hot Cocoa`** (leaves an empty bucket behind).
- **Drinkable anytime:** Stacks up to **16**, plays the drink animation, restores **4 hunger** (2 shanks) with solid saturation, and returns an empty Glass Bottle.
- **Instant warmth:** Immediately clears all freezing (`ticksFrozen = 0`), resets insomnia, and grants or extends **Rested** by **+3 minutes** (up to the **15-minute** cap).
- Available in the **Food & Drinks** creative tab.

### Localization
- Built-in **English (`en_us`)** and **Russian (`ru_ru`)** translations.

## Categories & Tags
- **Categories:** Game Mechanics, Food, Adventure / Vanilla+
- **Tags:** `campfire`, `rested`, `cozy`, `vanilla+`, `deep freeze`, `warmth`, `cushions`, `hot cocoa`, `valheim`

## Requirements & Compatibility
- **Minecraft:** 26.4.1
- **Mod Loader:** Fabric Loader 0.20.1+
- **Dependencies:** Fabric API only (zero third-party libraries)
- **Java:** 25+
- **Environment:** Client & Server (required on both)
- **License:** MIT

<!--
=== Published Project Links (1.0.0) ===
Modrinth:   https://modrinth.com/mod/hearth-rest (ID: BKb1wU8R)
CurseForge: https://www.curseforge.com/minecraft/mc-mods/hearth-rest (ID: 1908580)
Web icon:   docs/icon-512.png (32x32->512x512 NearestNeighbor pixel art; live on both Modrinth & CurseForge)
JAR icon:   src/main/resources/assets/hearthandrest/icon.png synced to 256x256 pixel art for next release (1.0.1)
-->
