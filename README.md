# DrownedCopper

![DrownedCopper](docs/thumbnail.png)

Drowned drop copper ingots much more often. The vanilla rules stay: only player kills drop copper, and Looting raises the chance. Server-side only, players don't need to install it.

Vanilla is 11% (13% with Looting I, +2% per extra level). The default here is 40%, +5% per Looting level.

## Config
`config/drownedcopper.json`, created on first start:

```json
{ "enabled": true, "baseChance": 0.4, "lootingBonusPerLevel": 0.05, "amount": 1 }
```

- `baseChance`: chance (0 to 1) per player-killed drowned with no Looting.
- `lootingBonusPerLevel`: with Looting level L, chance = `baseChance + bonus * L`, capped at 1.
- `amount`: ingots per drop.
- `/drownedcopper reload` (op) re-reads the file; run `/reload` afterwards to apply it, because loot tables load with datapacks.
- A datapack that overrides `entities/drowned` takes priority over this mod.

Requires Fabric API, Minecraft 26.3, Java 25.

Report issues: https://github.com/LeivurGargiulo/DrownedCopper/issues
