# Changelog

## 1.3.0
- Commands: everything the mod offers now hangs from the single `/lumen` root (see the table in LumenMC `docs/COMANDOS.md`). The old `/lumen*` roots are gone, with no aliases.

## 1.2.0
- Every command now starts with `/lumen` (see the README); the old short names and aliases were removed.

## 1.1.2
- Command messages in Spanish for es_* clients (resolved on the server) and es_ar mod description.

## 1.1.1
- Fixed (important): the replacement loot table used the old format, which 26.3 silently ignores. Every drowned death dropped 1 copper ingot (player or not, farms included), rotten flesh was always 1, and `baseChance`, Looting and `amount` had no effect.
- Fixed: `reload` reported success when the config file could not be read.

## 1.1.0
- Renamed from DrownedCopper to LumenDrownedCopper. Mod id `lumendrownedcopper`, package `dev.lumenmc.drownedcopper`, jar `lumendrownedcopper-<ver>+26.3.jar`.
- Config moved to `config/lumendrownedcopper.json`; the old `config/drownedcopper.json` is copied once on first start (not deleted).
- `/drownedcopper` kept as an alias of `/lumendrownedcopper`.
- Nothing registered in the world (loot table replacement only), so no world data is affected.

## 1.0.0
- First release.
