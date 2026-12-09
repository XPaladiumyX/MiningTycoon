# MiningTycoon

MiningTycoon is a Paper mining-progression plugin: levels, coins, pickaxes, armor, pets, 40 mines, five rebirth portals, AFK rewards, community generators and global boosts. Version 2.1.4 adds a faster polynomial level curve and compressed EXP bonuses; native Bedrock forms arrived in 2.1.1.

## Requirements

- Paper 1.21.11+ (API 1.21)
- Java 21+
- Optional: Vault, PlaceholderAPI, WorldGuard, HeadDatabase, DeluxeMenus
- Optional Bedrock: Floodgate 2.2.5+ (Cumulus forms are shipped inside Floodgate)

## Features

- Configurable level curve and maximum level (live config: 2100).
- Vault economy with command fallback.
- Data-driven pickaxes, armor and pets with EXP/coin bonuses.
- Lucky Miner, Haste, Tempo, VeinMiner and GodPick upgrades.
- 40 fast-travel mines across five level-gated zones.
- Five rebirth portals with permanent EXP multipliers and rewards.
- AFK zone, community generators and global boost boss bar.
- Native Bedrock forms for menu, stats, fast travel, prestige, settings, leaderboards and help.
- Atomic YAML saves, autosave every 5 minutes, quit/shutdown saves and corrupt-file quarantine.
- PlaceholderAPI leaderboard/stat placeholders.

## Installation

1. Build with `mvn clean package` or use `target/MiningTycoon-2.1.4.jar`.
2. Put the JAR in `plugins/`.
3. Start the server once to generate `plugins/MiningTycoon/config.yml`, `items/` and `lang/`.
4. Set `settings.world-name`, spawn, economy and prestige portals.
5. Restart or run `/miningtycoon reload`.

## Main commands

| Command | Description |
|---|---|
| `/menu` | Main menu (DeluxeMenus on Java, form on Bedrock) |
| `/level` | Level and EXP |
| `/fasttp` | Fast-travel GUI/form |
| `/fasttp zone <1-40>` | Direct mine teleport |
| `/prestige` | Prestige information/form |
| `/prestige confirm` | Confirm inside a rebirth portal |
| `/afk` | AFK zone |
| `/booststatus` | Global boost status |
| `/lobby` | Return to lobby |

Admin commands and permissions are documented in [MININGTYCOON_DOCUMENTATION.md](MININGTYCOON_DOCUMENTATION.md).

## Bedrock

Floodgate detection is optional. When present, Bedrock players get native Cumulus forms for the plugin-owned UI. The DeluxeMenus shop/pets/armor pages remain chest GUIs translated by Geyser; a fully native shop is planned for a later release.

## Data

Player data is stored in `plugins/MiningTycoon/playerdata/`. Writes are atomic and autosaved. The `database.mysql` config block is reserved; 2.1.4 is YAML-only.

## Build

```bash
mvn clean package
```

Do not shade Floodgate/Cumulus; they are `provided` and supplied by the Floodgate plugin at runtime.

## License

© 2026 SkyXNetwork. All rights reserved.
