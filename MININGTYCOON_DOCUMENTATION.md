# MiningTycoon Plugin Documentation

**Version:** 3.4.1  
**Author:** XPaladiumyX  
**Website:** skyxnetwork.net  
**API version:** 1.21  
**Tested on:** Paper 1.21.11 (Java 25) and Paper 26.1.2 (plugin startup only; Floodgate itself was not compatible with 26.1.2 at test time)

---

## 1. Overview

MiningTycoon is a mining progression mode: players break mine blocks, earn EXP and coins, upgrade pickaxes/armor/pets, unlock level-gated mines, use AFK/community generators, and reset through five rebirth portals.

The plugin is intentionally lightweight: mines are client-side "instant respawn" blocks backed by real server blocks, while player progression, item definitions and leaderboards are managed by the plugin.

### Main features

| Feature | Description |
|---|---|
| **Levels** | Configurable maximum (live config: 2100), multiplier-based EXP curve |
| **Economy** | Vault or console-command currency, coin/EXP bonuses from gear |
| **Equipment** | Data-driven pickaxes, armor and pets with EXP/coin bonuses, Lucky Miner, Haste, Tempo, VeinMiner and GodPick |
| **Prestige** | Five rebirth portals with level gates, permanent EXP multipliers and rewards |
| **Mines** | 40 fast-travel mines across five zones with WorldGuard region checks |
| **AFK** | Passive EXP/coin loop in the configured AFK zone |
| **Community generators** | Per-zone generators with cooldowns, rewards and global boosts |
| **Boosts** | Global EXP/coins/both boosts with boss bar countdown |
| **Bedrock** | Floodgate detection and native Cumulus forms for main menu, stats, fast travel, prestige, settings, leaderboards and help |
| **Data safety** | Atomic YAML writes, periodic autosave, quit/shutdown save, corrupt-file quarantine |

---

## 2. Architecture

```
skyxnetwork.miningTycoon/
├── MiningTycoon.java          Plugin lifecycle, manager wiring, autosave task
├── bedrock/                   Floodgate/Cumulus bridge and native forms
├── commands/                  Player and admin command executors
├── config/                    Community generator configuration
├── data/                      PlayerData and atomic YAML storage
├── gui/                       Admin, prestige and native Java menu GUIs
├── listeners/                 Block, movement, portal, AFK and inventory events
├── managers/                  Progression, items, economy, zones, boosts, prestige
├── models/                    Community generator models
├── placeholders/              PlaceholderAPI expansion
├── tasks/                     Level, AFK, region and autosave tasks
└── utils/                     Color, numbers, action bar, item builder, language
```

### Managers

| Class | Role |
|---|---|
| `PlayerDataManager` | In-memory player cache, EXP addition, level-up handling |
| `ItemManager` | Loads pickaxes/armor/pets, resolves item IDs, stamps persistent item identity |
| `BedrockShopService` | Reads DeluxeMenus shop/pets/armor pages and powers the native Bedrock forms |
| `EconomyManager` | Vault hook with command fallback |
| `BoostManager` | Global boost state, timer and boss bar |
| `ZoneManager` | Zone level requirements and WorldGuard/legacy zone fallback |
| `MineManager` | Block reward table and per-zone block lists |
| `PrestigeManager` | Rebirth definitions, rewards, permanent multipliers |
| `PrestigePortalManager` | Coordinate-based portal detection and execution |
| `AFKManager` | AFK state, activity tracking and async AFK-data persistence |
| `FastTPManager` | Mine teleport locations and display configuration |
| `AreaGateManager` | Level/prestige/Zentium area gates |
| `WorldGuardManager` | Optional region queries |
| `CommunityGeneratorConfig` | Community generator zones and reward tables |

### Data layer

- `PlayerData` is the per-player POJO.
- `DataStorage` writes one YAML file per UUID in `plugins/MiningTycoon/playerdata/`.
- Writes go to a temporary file and are moved atomically over the target.
- The periodic autosave takes a snapshot on the server thread and writes on a single background IO thread.
- Corrupt files are moved to `{uuid}.yml.corrupt-{timestamp}` instead of being overwritten silently.
- `database.type: yaml` is the supported backend in 3.4.1. The `database.mysql` block is reserved and currently unused.

---

## 3. Feature reference

### 3.0 Collection Log

`/collection` (or `/cl`) opens a persistent collection log:

- 40 mines discovered by mining them or using fast travel.
- 35 pickaxes discovered when owned/held.
- 29 armor sets (87 pieces); a set is complete when all three pieces are discovered.
- 31 pets discovered when owned/equipped.
- Progress is stored in `collection.pickaxes`, `collection.armor`, `collection.pets` and `collection.mines`.
- Java gets a chest GUI; Bedrock gets native forms.
- No stat bonuses are attached yet; it is an objective/collection system.

### 2.3.0 Mine Mastery

`/mastery` (or `/mm`) opens the mine mastery log:

- Every one of the 40 mines tracks how many blocks the player mined there.
- Five tiers per mine: 50, 250, 1,000, 5,000 and 15,000 blocks.
- Each tier grants one mastery star. All stars together give a global EXP and coin bonus of 0.1% per star, capped at +20% for 200 stars.
- Progress is stored under `mastery.mines` in player data and is saved by the normal autosave.
- Mining a block, including VeinMiner blocks, advances the matching mine.
- Java gets a paginated chest GUI; Bedrock gets a paginated native form.
- The tier thresholds and bonus are configurable under `mastery` in `config.yml`.

### 2.4.0 Daily Contracts

`/contracts` (or `/daily`, `/dc`) opens the daily contract board:

- Each player gets three contracts per day: Ore Rush, Mine Specialist and Mine Tour.
- Ore Rush asks for a number of ore blocks mined anywhere.
- Mine Specialist asks for a number of ore blocks mined in a chosen unlocked mine.
- Mine Tour asks the player to mine in several different mines.
- Targets scale with level and the player's highest unlocked mine.
- EXP rewards scale with the current level requirement, so they stay relevant at every level.
- Coin rewards scale with level and player wealth, using balance or lifetime earnings, with a cap.
- Each contract rewards EXP and coins. Claiming all three unlocks a daily bonus.
- Rewards are frozen when the day starts, so levelling up cannot change an active contract.
- Contracts reset at midnight in `contracts.timezone` (UTC by default).
- Progress, claimed state and visited mines are stored under `contracts` in player data.
- Java gets a chest GUI; Bedrock gets a native form with the specialist mine shown.
- Filler blocks do not count as ore blocks.

### 3.0.3 Pet Levels and Evolution

`/petlevels` (or `/petlvl`, `/petprogress`) opens the pet progression menu:

- The equipped pet gains EXP from every ore block mined.
- Each pet has 50 levels, with EXP requirements that grow per level.
- Evolution stages unlock at levels 10, 25 and 50.
- Every level grants +2% to the pet bonus, and each evolution adds another bonus.
- At max level a pet reaches Stage IV and keeps its final bonus.
- Java gets a paginated chest GUI; Bedrock gets a paginated native form with a detail view.
- Pet level, stage, EXP and effective bonus are shown in the pet item lore and the Pet Levels menu. The collection log tracks species discovery and points to `/petlevels`.
- Level-ups use action bar feedback; evolutions and max level use chat messages.
- Level, EXP and evolution are stored on the pet item itself, so trade and auction systems transfer the stats with the item.
- Each pet copy has independent progression.
- Existing player-bound levels from 2.5.1 are migrated to owned pet items on join.
- Values are configurable under `pets` in `config.yml`.

### 3.0.4 Item Transfer Compatibility

- Pickaxes and armor store their item identity on the ItemStack. Their EXP and coin bonuses are read from that identity and the item config, so trading or auctioning keeps the same stats.
- Item identity and lore are refreshed after inventory changes and trades.
- Pets store level, EXP and evolution on the ItemStack, so their progression transfers with the item.
- Collection discovery, mine mastery, daily contracts and rebirth progress stay player-bound and are not transferred by trading.
- Any future per-item pickaxe specialization should also be stored on the item to remain trade-safe.

### 3.0.5 Armor Set Bonuses

Wearing two or three pieces of the same armor set unlocks a set bonus:

- Each set cycles through one of four roles based on its position: Fortune (EXP), Greed (coins), Haste or Lucky.
- Fortune grants bonus EXP, Greed grants bonus coins, Haste keeps Haste I or II active and Lucky adds to the Lucky Drop chance.
- 2-piece bonuses are smaller; 3-piece bonuses are stronger.
- Bonuses scale with the equipped set, not with player-owned collection progress.
- Set bonuses apply to mining, VeinMiner blocks and AFK rewards where relevant.
- Armor lore and the Collection Log show the 2-piece and 3-piece bonuses and the equipped piece count.
- Because bonuses are based on equipped pieces, traded armor keeps its value.
- Percentages are configurable under `armor-sets` in `config.yml`.

### 3.0.6 Pickaxe Specializations

Run `/specialize` (or `/spec`, `/pickaxespec`) to choose a branch. If a pickaxe is held it is selected automatically; otherwise the workshop lists the pickaxes in your inventory.

- **Fortune**: +10% EXP, +30% coins and +1 effective Lucky Miner tier.
- **Velocity**: upgrades existing Haste procs by +1 level and +50% duration, or grants Haste I while held when the pickaxe has no Haste.
- Velocity adds +15% VeinMiner chance when the enchant exists, or a 10% base chance when it does not.
- Armor set EXP, coin and Haste bonuses add to the pickaxe bonuses instead of replacing them.
- Pickaxe Haste procs add on top of permanent Haste from armor sets and Velocity.
- Lucky Miner chances now use the full table: 15, 35, 50, 65 and 80 percent.
- Specialization is stored on the pickaxe item, so trade and auction storage keep it.
- Specializations can be switched freely and are only active while the pickaxe is held.
- Java gets the Pickaxe Workshop chest GUI; Bedrock gets a native form with the same pickaxe selector.
- Values are configurable under `pickaxe-specialization` in `config.yml`.

### 3.0.7 Zentium Shop

`/zshop` (or `/zentiumshop`) opens the Zentium Shop:

- Fortune Core: +5% coins per rank, up to 10 ranks.
- Wisdom Core: +5% EXP per rank, up to 10 ranks.
- Lucky Core: +1% Lucky Drop chance per rank, up to 10 ranks.
- Vein Core: +2% VeinMiner chance per rank, up to 5 ranks.
- Costs increase with each rank and are paid in Zentium.
- Ranks are permanent account upgrades stored under `zentium-upgrades` in player data.
- Bonuses add to armor set, pickaxe specialization and other mining bonuses.
- Java gets a chest GUI; Bedrock gets a native form.
- Zentium is earned through mining, rebirths and community generators.

### 3.0.8 Rebirth Fragments and Forge

Rebirth portals no longer give diamond items. They grant Rebirth Fragments:

- Rebirth 1: 3 fragments
- Rebirth 2: 6 fragments
- Rebirth 3: 12 fragments
- Rebirth 4: 20 fragments
- Rebirth 5: 35 fragments

Fragments are tradeable ECHO_SHARD items identified by persistent data. Players who completed rebirths before this update receive fragments retroactively on their next join.

`/reforge` (or `/rebirthforge`) opens the Rebirth Forge:

- **Ascendant Pickaxe**: 1 Omniscient Pickaxe, 30 fragments and 1,000,000,000 coins.
- **Rebirth Core**: 8 fragments and 250,000,000 coins, up to 5 cores.
- Each Rebirth Core grants +2% EXP and coins.
- Core bonuses add to armor, specialization and Zentium bonuses.
- Java gets a chest GUI; Bedrock gets a native form.

### 3.0.9 My Stats

`/mystats` (or `/mystat`) opens a complete account overview:

- Progression: level, EXP, rebirth EXP bonus, prestige, rebirth points and level/prestige/rebirth ranks.
- Economy: balance, lifetime money, Zentium, lifetime Zentium and money/Zentium ranks.
- Pickaxe: held pickaxe, specialization, total EXP and coin bonuses, Lucky, VeinMiner and permanent Haste.
- Armor: active set, pieces, EXP/coin bonuses, Haste and Lucky.
- Rebirth Forge: active cores, current core bonus, fragments and completed rebirths.
- Zentium Upgrades: every rank and its current bonus.
- Pet: equipped pet, level, stage, EXP and effective bonuses.
- Mastery and collection: stars, global bonus, mines, pickaxes, armor sets, pets, contracts, AFK time, playtime and ranks.

Java gets a chest GUI; Bedrock gets a single native form. The Rebirth Forge also shows the active core bonus, and `/level` displays the current cores and their bonus.

### 3.0.10 Admin Stat Wipes

`/mtwipe <player> <flags...>` or `/miningtycoon wipe <player> <flags...>` resets selected stats. The command requires `miningtycoon.wipe` or `miningtycoon.admin`, and always requires `--confirm` before changing data.

- `--exp`, `--level`, `--money`, `--zentium`
- `--prestige`, `--rebirth`, `--forge`, `--fragments`
- `--collection`, `--mines`, `--pickaxes`, `--armor`, `--pets`
- `--mastery`, `--contracts`, `--zshop`, `--afk`, `--playtime`
- `--economy` resets money and Zentium
- `--all` resets every supported stat
- `--preview` shows the selection without applying it

Offline players are supported. Vault money is reset through the economy provider; Zentium is reset with `zentium set <player> 0`. Playtime wipes also reset the PlayTimes plugin leaderboard and AFK entries to avoid negative placeholders. Physical Rebirth Fragments can only be removed while the player is online. Player settings (drop messages, level-up sound and staff mode) are preserved.

### 3.0.11 Native Bedrock Shop, Pets and Armor

Bedrock players now use native forms for the three remaining DeluxeMenus shops:

- Pickaxe shop: paginated list with item icon, price and purchase confirmation, including the Infinity Tier page.
- Pet shop: paginated list with item icon, price and purchase confirmation.
- Armor shop: choose an armor set, then buy the chestplate, leggings or boots separately.
- The previous-pickaxe requirement is enforced for pickaxe upgrades, and the old pickaxe is removed on purchase.
- Item IDs and prices are read from the existing DeluxeMenus files, so the Java chest GUI remains the source of truth.
- `/shop`, `/mtshop`, `/mtpets`, `/armor` and `/mtarmor` open the native forms for Bedrock players.
- `/miningtycoon reload` reloads the Bedrock shop catalogue.

### 3.1 Levels and rewards

- Maximum level: `settings.max-level` (live: 2100; defaults to 2100).
- EXP requirement: polynomial curve `settings.level-curve.base + coefficient * level^exponent` (live: 100 + 60 * level^2).
- Item flat EXP bonuses are compressed by `settings.item-exp-compression` (live: exponent 0.45, multiplier 60) so one endgame item cannot skip the curve.
- Player data has a `data-version`; existing exponential-curve data is migrated once and oversized legacy EXP is reset.
- Mine blocks award base EXP/coins plus pickaxe, pet and armor bonuses.
- Lucky Miner, GodPick, global boosts and rebirth multipliers are applied in `BlockBreakListener`.
- Creative-mode rewards are disabled by default (`settings.rewards-in-creative: false`).
- Rewards only apply in `settings.world-name` (default `mining_tycoon`).

### 3.2 Pickaxes, armor and pets

Item definitions live in:

- `plugins/MiningTycoon/items/pickaxes.yml`
- `plugins/MiningTycoon/items/armor.yml`
- `plugins/MiningTycoon/items/pets.yml`

Every loaded item receives persistent data:

- `miningtycoon:item_type` = `pickaxe`, `armor` or `pet`
- `miningtycoon:item_id` = config key

New items are identified by this persistent data. Items created before 2.1.0 are stamped on player join using the legacy material + custom-model-data (pickaxes/armor) or display name + skull texture (pets) checks. This prevents renamed heads or custom-model-data collisions from granting another item's bonuses.

Enchant-like upgrades are stored in lore for backward compatibility: Tempo, VeinMiner and GodPick. `/miningtycoon enchant add|remove ...` is available to admins.

### 3.3 Prestige/rebirth

- Five portals are defined under `prestige.portals`.
- Each portal has a coordinate box, a level requirement and a `rebirth_N` type.
- Entering a portal opens the prestige GUI (Java) or the Bedrock prestige form.
- `/prestige confirm` works while standing inside a portal and is also used by the DeluxeMenus confirmation menu.
- A rebirth resets level to 1, EXP to 0, and the Vault balance to 0 when `reset-level: true`.
- Permanent EXP bonuses are cumulative (`0.06`, `0.08`, `0.10`, `0.12`, `0.14` in the default config).
- Rewards support diamonds, Zentium and rebirth points.

### 3.4 Fast travel

- `/fasttp` opens the 54-slot paginated Java GUI or the Bedrock form.
- `/fasttp zone <1-40>` teleports directly after checking the zone level requirement.
- `/fasttp set <zone>` and `/fasttp config <zone> <material> <money> <exp>` are admin operations.
- Locations are stored in `fasttp_locations.yml` and survive restarts.

### 3.5 AFK and community generators

- AFK rewards use `afk.rewards.exp-per-tick` and `afk.rewards.money-per-tick`.
- Zone detection and teleport run every tick; reward calculations are flushed once per second with the same per-tick rates.
- AFK time is stored both in player data and `afk_data.yml`; the manager saves asynchronously every 60 seconds and synchronously on shutdown.
- Community generator zones are configured under `community-generator`; rewards support money, EXP, Zentium, commands and global boosts.
- Generator cooldowns are per player and per zone, reduced by the Tempo enchant.

### 3.6 Global boosts

- Types: `exp`, `coins`, `both`.
- EXP boosts use the configured min/max multiplier and duration, with a rare super-boost.
- Coin boosts use `boosts.coins.multiplier`.
- A shared boss bar shows the remaining time.
- Boost items are consumed from the actual main-hand stack (one item per activation).

---

## 4. Commands

### Player commands

| Command | Description |
|---|---|
| `/level` | Level, EXP, progress bar |
| `/prestige` | Prestige information; Bedrock players get the native form |
| `/prestige confirm` | Confirm a rebirth while inside a portal |
| `/prestige cancel` | Clear a pending prestige confirmation |
| `/fasttp` | Fast-travel GUI/form |
| `/fasttp zone <1-40>` | Direct mine teleport |
| `/afk` | AFK zone command |
| `/droptoggle` | Toggle drop messages |
| `/levelsound` | Toggle level-up sound |
| `/booststatus` | Global boost status |
| `/multiplier` | Your EXP multiplier |
| `/mode` | Staff/player reward mode |
| `/index` | Command list |
| `/lobby` | Return to the lobby through the proxy channel |
| `/menu` | Main menu (DeluxeMenus on Java, native form on Bedrock, native chest menu as fallback) |
| `/collection` (`/cl`) | Collection log for mines, pickaxes, armor sets and pets |
| `/leaderboard` (`/lb`) | All leaderboards: levels, prestige, rebirth, AFK, playtime, money, balance, current Zentium. Java GUI with paginated player heads; Bedrock category form. |
| `/mastery` (`/mm`) | Per-mine mastery tiers, stars and the global bonus. Java GUI and Bedrock form. |
| `/contracts` (`/daily`, `/dc`) | Three daily contracts, claimable rewards and a completion bonus. Java GUI and Bedrock form. |
| `/petlevels` (`/petlvl`, `/petprogress`) | Pet levels, evolution stages and effective bonuses. Java GUI and Bedrock form. |
| Armor sets | Two or three matching pieces grant EXP, coin, Haste or Lucky bonuses. Shown in armor lore and the Collection Log. |
| `/specialize` (`/spec`, `/pickaxespec`) | Choose Fortune or Velocity for the held pickaxe. Java GUI and Bedrock form. |
| `/zshop` (`/zentiumshop`) | Spend Zentium on permanent mining upgrades. Java GUI and Bedrock form. |
| `/reforge` (`/rebirthforge`) | Craft the Ascendant Pickaxe and Rebirth Cores from Rebirth Fragments. Java GUI and Bedrock form. |
| `/mystats` (`/mystat`) | Complete account, equipment, forge, pet, mastery and activity overview. Java GUI and Bedrock form. |
| `/mtwipe <player> <flags...>` | Granular admin stat reset. Requires `--confirm`. |

### Admin commands

| Command | Permission |
|---|---|
| `/admin` | `miningtycoon.admin` |
| `/giveitem <id> <player>` | `miningtycoon.admin` |
| `/givearmor <id> <player>` | `miningtycoon.admin` |
| `/givepet <id> <player>` | `miningtycoon.admin` |
| `/givemenu <player>` | `miningtycoon.admin` |
| `/leveladmin <set/reset> <player> [level]` | `miningtycoon.level.admin` |
| `/prestigeadmin <set/reset> <player> [prestige]` | `miningtycoon.prestige.admin` |
| `/multiplieradmin <see/set/reset> <player> [multiplier]` | `miningtycoon.multiplier.admin` |
| `/permconfig <add/remove/check> <player> <permission>` | `miningtycoon.permhandle` |
| `/miningtycoon reload` | `miningtycoon.admin` |
| `/miningtycoon save` | `miningtycoon.admin` |
| `/miningtycoon version` | `miningtycoon.admin` |
| `/miningtycoon form` | `miningtycoon.admin` (opens the Bedrock form for the sender) |
| `/miningtycoon bedrock` | `miningtycoon.admin` (Floodgate detection status) |
| `/miningtycoon validate` | `miningtycoon.admin` (items, shops, mines, portals, data versions) |
| `/mtwipe <player> <flags...>` | `miningtycoon.wipe` or `miningtycoon.admin` |
| `/miningtycoon wipe <player> <flags...>` | `miningtycoon.admin` |
| `/miningtycoon top <level/prestige/afk/rebirth/money/balance/zentium/zentium_balance>` | `miningtycoon.admin` |
| `/miningtycoon enchant <add/remove> ...` | `miningtycoon.admin` |

---

## 5. Permissions

| Permission | Default | Description |
|---|---|---|
| `miningtycoon.menu` | true | Open `/menu` |
| `miningtycoon.admin` | op | Admin commands and GUI |
| `miningtycoon.level.admin` | op | Level admin |
| `miningtycoon.prestige.admin` | op | Prestige admin |
| `miningtycoon.multiplier.admin` | op | Multiplier admin |
| `miningtycoon.permhandle` | op | Permission handling command |
| `antiblock.bypass` | op | Bypass mining-world block protection |

---

## 6. Configuration

Key `settings` entries:

```yaml
settings:
  world-name: "mining_tycoon"
  max-level: 2100
  level-up-multiplier: 1.06
  auto-save-minutes: 5
  rewards-in-creative: false
  language: "en"          # en, fr, or auto (client locale)
  spawn-location: { x: -36.5, y: 124, z: 16.5 }
```

Bedrock:

```yaml
bedrock:
  enabled: true
  use-forms: true
  zones-per-page: 8
```

Economy:

```yaml
economy:
  use-commands: true
  command: "give give %player% %amount%"   # fallback only; Vault is preferred
  currency-symbol: "⛁"
```

Performance settings:

```yaml
settings:
  worldguard-cache-ms: 5000
  leaderboard-cache-seconds: 5
```

AFK and zones:

```yaml
afk:
  enabled: true
  location: { x: 9, y: 125, z: 19 }
  rewards: { exp-per-tick: 1, money-per-tick: 1 }
afk-settings:
  idle-threshold: 300
zones:
  push-delay: 100
  max-pushes: 3
  requirements:
    2: 10
    # ... up to 40
```

`database` is reserved:

```yaml
database:
  type: "yaml"   # only YAML is implemented in 3.4.1
```

Language files are copied to `plugins/MiningTycoon/lang/en.yml` and `fr.yml` on first start. They can be edited and are reloaded on restart (not by `/miningtycoon reload`).

---

## 7. Bedrock support

- Floodgate is a soft dependency; the plugin still enables without it.
- Bedrock players are detected with `FloodgateApi#isFloodgatePlayer` and fall back to the Floodgate UUID prefix if the API is unavailable.
- Bedrock players receive colour-coded, icon-based native forms for:
  - main menu categories (Progression, Mines & Shop, Services)
  - stats
  - fast travel (paginated, per-mine block icons, locked mines shown)
  - prestige information and confirmation
  - settings (drop messages/level-up sound)
  - leaderboard
  - help
  - pickaxe shop, pet shop and armor shop (paginated, prices and purchase confirmation)
- Shop, pets and armor buttons open native Bedrock forms; Java keeps the DeluxeMenus chest GUIs.
- Java players keep DeluxeMenus when installed; if DeluxeMenus is absent, `/menu` uses the built-in native chest menu.
- Forms use English or French text based on `settings.language`; clients can still use the chest GUI fallback.
- See `BEDROCK_REPORT.md` for the compatibility matrix and manual test checklist.

---

## 8. Data, performance and operations

- Player data: `plugins/MiningTycoon/playerdata/{uuid}.yml`.
- AFK leaderboard data: `plugins/MiningTycoon/afk_data.yml`.
- Mine teleport locations: `plugins/MiningTycoon/fasttp_locations.yml`.
- Item definitions: `plugins/MiningTycoon/items/*.yml`.
- Autosave: every `settings.auto-save-minutes`, plus quit and shutdown saves.
- The level task iterates only online players.
- AFK zone detection and teleport run every tick. Reward calculations are flushed once per second; each player gets one inventory scan, one economy call and one title per flush.
- WorldGuard region lookups are cached per block for `settings.worldguard-cache-ms` (default 5000 ms). Use 0 to disable the cache.
- Leaderboard snapshots are cached for `settings.leaderboard-cache-seconds` (default 5 s). Java GUIs, Bedrock forms, My Stats ranks and PlaceholderAPI top placeholders share the same snapshots.
- AFK leaderboard sorting is cached for 5 s, and `getPlayerRank` reuses the same sorted snapshot.
- Player movement queries the from/to WorldGuard regions once per event and cleans per-player push state on quit.
- `LevelCheckTask` updates the vanilla EXP bar; `AFKCheckTask` checks idle time.
- PlaceholderAPI expansion: `%miningtycoon_*%`.

### Backup recommendations

Back up before upgrades:

```bash
tar czf miningtycoon-backup.tgz \
  -C /path/to/server/plugins MiningTycoon MiningTycoon-*.jar DeluxeMenus
```

---

## 9. Compatibility

| Component | Tested |
|---|---|
| Paper 1.21.11 | Startup, commands, reload, Floodgate forms class loading |
| Paper 26.1.2 | Plugin startup only; Floodgate 2.2.5 itself failed to boot on 26.1.2 |
| Java 21 | Compile target |
| Java 25 | Test/deploy runtime |
| Vault | Hooked successfully on the live Mining server |
| WorldGuard 7.0.13 | Live server |
| Floodgate 2.2.5 | Live server and local test |
| DeluxeMenus 1.14.1 | Live server |
| PlaceholderAPI 2.11.7 | Live server |

Known limitations:

- The item editor is still YAML-based; the admin GUI can list/delete/give but not create items.
- `database.mysql` is not implemented.
- The Bedrock shop/pets/armor pages are native forms backed by the DeluxeMenus prices.
- WorldGuard legacy fallback zone coordinates in `PlayerMoveListener` are only a rough safety net.
- Legacy packets/chat listeners are avoided, but third-party plugins can still conflict.
- The live economy uses Vault; command-based economy is a fallback and has no take/set support.

---

## 10. Developer API

```java
MiningTycoon plugin = MiningTycoon.getInstance();

plugin.getPlayerDataManager().getPlayerData(player);
plugin.getItemManager().getPickaxe("diamond_pickaxe");
plugin.getEconomyManager().giveMoney(player, 100);
plugin.getBoostManager().isBoostActive();
plugin.getPrestigePortalManager().getPortalAtLocation(location);
plugin.getBedrockSupport().isBedrock(player);
plugin.getBedrockSupport().openMainMenu(player);
```

Useful placeholders:

```
%miningtycoon_level_current%
%miningtycoon_level_display%
%miningtycoon_exp_current%
%miningtycoon_exp_needed%
%miningtycoon_exp_display%
%miningtycoon_exp_progress%
%miningtycoon_exp_percent%
%miningtycoon_prestige_current%
%miningtycoon_prestige_display%
%miningtycoon_rebirth_points%
%miningtycoon_exp_multiplier%
%miningtycoon_afk_time%
%miningtycoon_afk_rank%
%miningtycoon_level_top_1% ... _10%
%miningtycoon_prestige_top_1% ... _10%
%miningtycoon_rebirth_top_1% ... _10%
```

---

## 11. Build and release

```bash
mvn clean package
```

The shaded JAR is `target/MiningTycoon-3.1.0.jar`. Floodgate/Cumulus are `provided` and must not be shaded; Floodgate supplies the Cumulus classes at runtime.

Release artifacts for this deployment are in `/home/xpaladiumyx/miningtycoon-3.4.1-deploy-20261210/`.
