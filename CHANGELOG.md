## 1.0.0
- Initial release for Minecraft 26.4.1 (Fabric).
- Added the **Rested** (`hearthandrest:rested`) beneficial status effect: progressively clears freezing (`ticksFrozen`) against the 26.4 Deep Freeze, grants `+10%` mining speed and `+5%` movement speed, and resets the Phantom insomnia timer.
- Added campfire resting: stay calm within 5 blocks of a lit Campfire or Soul Campfire for 10 seconds to gain 10 minutes of Rested, with subtle per-second actionbar progress, cozy sound, and warm particles (never shortens an existing longer Rested timer).
- Added **26.3 Cushion synergy**: sitting on a cushion near a lit campfire doubles resting speed (5 seconds) and boosts Rested duration to 15 minutes.
- Added **Hot Cocoa** (`hearthandrest:hot_cocoa`): shapeless recipe (`1× Milk Bucket` + `1× Cocoa Beans` + `1× Sugar` + `2× Glass Bottle` → `2× Hot Cocoa`), stacks to 16, drinkable anytime, restores 4 hunger with good saturation, returns a Glass Bottle, instantly clears freezing, and grants or extends Rested by `+3` minutes (up to 15 minutes).
- Included custom pixel-art textures (`hot_cocoa`, `rested`, mod icon) and `en_us` / `ru_ru` translations.
