# LumenDrownedCopper

![LumenDrownedCopper](docs/thumbnail.png)

Drowned drop copper ingots much more often. The vanilla rules stay: only player kills drop copper, and Looting raises the chance. Server-side only, players don't need to install it.

Vanilla is 11% (13% with Looting I, +2% per extra level). The default here is 40%, +5% per Looting level.

## Config
`config/lumendrownedcopper.json`, created on first start:

```json
{ "enabled": true, "baseChance": 0.4, "lootingBonusPerLevel": 0.05, "amount": 1 }
```

- `baseChance`: chance (0 to 1) per player-killed drowned with no Looting.
- `lootingBonusPerLevel`: with Looting level L, chance = `baseChance + bonus * L`, capped at 1.
- `amount`: ingots per drop.
- `/lumendrownedcopper reload` (op) re-reads the file; run `/reload` afterwards to apply it, because loot tables load with datapacks.
- A datapack that overrides `entities/drowned` takes priority over this mod.

## Renamed from DrownedCopper (1.1.0)
Mod id is now `lumendrownedcopper`. On first start, an existing `config/drownedcopper.json` is copied once to `config/lumendrownedcopper.json` (the old file is kept). `/drownedcopper` still works as an alias. The mod registers no blocks, items or entities and stores nothing in the world, so existing worlds are unaffected.

Requires Fabric API, Minecraft 26.3, Java 25.

## Tests
`./gradlew test` (config and table vs. vanilla) and `./gradlew runServerTest` (headless dedicated server on port 25856).

Report issues: https://github.com/lumenmcsmp/LumenDrownedCopper/issues
