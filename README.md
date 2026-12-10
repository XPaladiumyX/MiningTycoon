# MiningTycoon

MiningTycoon is a Paper mining-progression plugin: levels, coins, pickaxes, armor, pets, 40 mines, five rebirth portals, AFK rewards, community generators and global boosts. Version 3.4.0 adds additive pickaxe specializations, armor set bonuses, pet levels and four evolution stages, daily contracts with progression-scaled rewards, Mine Mastery across all 40 mines, paginated leaderboards with player heads and a complete My Stats overview for Java and Bedrock.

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
- Batched AFK rewards, cached WorldGuard lookups and cached leaderboard snapshots for 100+ players.
- Granular admin wipe command for one stat or a full player reset.
- Native Bedrock shop, pet and armor forms with paginated items and purchase confirmation.
- Mine Mastery: five tiers per mine, 200 stars and up to +20% global EXP and coin bonus.
- Daily contracts: three objectives per day with level and wealth scaled rewards, plus a completion bonus.
- Pet levels and evolution: equipped pets gain EXP from mining, with four stages, increasing bonuses and tradeable item-bound progression.
- Pickaxes and armor keep their stats through trade and auction storage because their bonuses are tied to the item.
- Armor sets: two or three matching pieces grant Fortune, Greed, Haste or Lucky bonuses.
- Pickaxe Workshop: Fortune rewards or Velocity speed and VeinMiner, with bonuses that add to current enchants, a pickaxe selector and trade-safe item data.
- Zentium Shop: permanent upgrades for EXP, coins, Lucky Drop and VeinMiner.
- Rebirth Forge: rebirth fragments craft the Ascendant Pickaxe and permanent Rebirth Cores.
- My Stats: a complete Java GUI and Bedrock form for progression, economy, gear, forge, pets, mastery and ranks.
- Native Bedrock forms for menu, stats, fast travel, prestige, settings, leaderboards, mastery, contracts, pet levels, collection and help, with distinct category colors and icons.
- Atomic YAML saves, autosave every 5 minutes, quit/shutdown saves and corrupt-file quarantine.
- PlaceholderAPI leaderboard/stat placeholders.

## Installation

1. Build with `mvn clean package` or use `target/MiningTycoon-3.1.0.jar`.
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
| `/collection` (`/cl`) | Collection log |
| `/leaderboard` (`/lb`) | All leaderboards |
| `/mastery` (`/mm`) | Mine mastery log |
| `/contracts` (`/daily`, `/dc`) | Daily contracts |
| `/petlevels` (`/petlvl`, `/petprogress`) | Pet levels and evolution |
| `/specialize` (`/spec`, `/pickaxespec`) | Pickaxe specialization |
| `/zshop` (`/zentiumshop`) | Zentium Shop |
| `/reforge` (`/rebirthforge`) | Rebirth Forge |
| `/mystats` (`/mystat`) | Complete stats overview |
| `/mtwipe <player> <flags...>` | Admin stat reset (requires `--confirm`) |

Admin commands and permissions are documented in [MININGTYCOON_DOCUMENTATION.md](MININGTYCOON_DOCUMENTATION.md).

## Bedrock

Floodgate detection is optional. When present, Bedrock players get native Cumulus forms for the plugin-owned UI. The shop, pets and armor pages now use native Bedrock forms; Java keeps the DeluxeMenus chest GUIs.

## Data

Player data is stored in `plugins/MiningTycoon/playerdata/`. Writes are atomic and autosaved. The `database.mysql` config block is reserved; 3.4.0 is YAML-only.

## Build

```bash
mvn clean package
```

Do not shade Floodgate/Cumulus; they are `provided` and supplied by the Floodgate plugin at runtime.

## License

© 2026 SkyXNetwork. All rights reserved.
