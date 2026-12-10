# Changelog

## 3.4.1 - Cleanup of hidden shop pages

- Removed the orphan `armor5` (Transcendent/Divine) and `pets3` (Mythic/Divine) DeluxeMenus pages from the live server.
- Removed the next-page buttons from `armor4.yml` and `pets2.yml`.
- The Bedrock pickaxe form now reads `shop2.yml` as well, so the Infinity Tier pickaxes are available on Bedrock.
- DeluxeMenus now loads 14 menus instead of 16.
- Removed the 18 orphan armor pieces and 6 orphan pets that only existed for those hidden pages, returning the live content to 29 armor sets and 31 pets.

## 3.4.0 - Native Bedrock shop, pets and armor

- Added native Bedrock forms for the pickaxe shop, pet shop and armor shop.
- The forms read item IDs and prices from the existing DeluxeMenus files, so the Java chest GUI and Bedrock forms stay in sync.
- Pickaxes, pets and armor are paginated with item icons, prices and a purchase confirmation modal.
- Armor is grouped by set: choose a set, then buy the chestplate, leggings or boots individually.
- Pickaxe upgrades keep the existing previous-pickaxe requirement and remove the old pickaxe on purchase.
- `/shop`, `/mtshop`, `/mtpets`, `/armor` and `/mtarmor` are redirected to the native forms for Bedrock players.
- `/miningtycoon reload` reloads the Bedrock shop catalogue.
- Added `/home/xpaladiumyx/worldedit/schematics/` zone 3 island schematics: gilded blackstone, blackstone, glowstone, quartz block, ancient debris and crying obsidian.

## 3.3.1 - Playtime wipe fix

- Playtime wipes now also reset the PlayTimes plugin's `leaderboard` and `afktime` entries for the player.
- The in-memory PlayTimes AFK tracker is cleared as well, preventing its next quit calculation from going negative.
- Vanilla `PLAY_ONE_MINUTE` is still reset for online players.
- If PlayTimes uses a database, the command reports that its database entry must be reset manually.

## 3.3.0 - Granular player stat wipes

- Added `/mtwipe <player> <flags...>` and `/miningtycoon wipe <player> <flags...>`.
- Supports targeted resets for EXP, level, money, Zentium, prestige, rebirth, Rebirth Forge, fragments, collection, mines, pickaxes, armor, pets, mastery, contracts, Zentium upgrades, AFK time and playtime.
- `--all` resets every supported stat, `--economy` resets money and Zentium, and `--preview` shows the selection without applying it.
- The command requires `--confirm` before changing data.
- Offline players are supported. Vault balances are reset for online and offline players; Zentium uses `zentium set <player> 0`.
- Player settings such as drop messages, level-up sound and staff mode are preserved.
- Physical Rebirth Fragments are removed only while the player is online.

## 3.2.1 - AFK zone teleport timing

- AFK zone detection and teleport run every tick again, so players are sent to the top immediately.
- EXP, coin, AFK-time and title updates stay batched once per second to keep the P1-8 performance gains.
- The reward amount still matches the previous per-tick rates.

## 3.2.0 - P1-8 performance

- AFK rewards now run in one 20-tick batch per second instead of every tick.
- Per-tick EXP and coin rates are preserved; each player gets one inventory scan, one economy call and one title per second.
- AFK data saves are coalesced so a 100-player quit wave queues one snapshot write instead of 100.
- Player data is written asynchronously on quit; reconnects reuse the in-memory object so a queued quit save cannot overwrite newer progress.
- WorldGuard region lookups are cached per block for 5 seconds and invalidated on reload.
- Player movement queries the from/to regions once per event and cleans per-player push state on quit.
- Leaderboard snapshots are cached for 5 seconds and shared by Java GUIs, Bedrock forms, My Stats and PlaceholderAPI top placeholders.
- AFK leaderboard sorting is cached and `getPlayerRank` reuses the same snapshot.
- Added `settings.worldguard-cache-ms` and `settings.leaderboard-cache-seconds`.
- Local load test: 100 bots idle at 19.9 TPS and ~10 ms MSPT; 100 bots in the AFK zone at 20.0 TPS and ~14 ms MSPT.

## 3.1.0 - My Stats and Rebirth Core visibility

- Added `/mystats` for Java and Bedrock with progression, economy, pickaxe, armor, forge, Zentium, pet, mastery, collection, contracts, AFK, playtime and rank details.
- Added My Stats buttons to the Java menu, native fallback menu and Bedrock main menu.
- Rebirth Forge now shows the active Rebirth Core bonus.
- Crafting a Rebirth Core confirms the new total and active EXP/coin bonus.
- `/level` now shows Rebirth Cores, their active bonus and owned fragments.

## 3.0.2 - Java menu Zentium Shop label

- Removed bold from the Java menu Zentium Shop item.
- Changed its color from white to light purple.

## 3.0.1 - Rebirth Forge validation

- Validation no longer warns about the crafted-only Ascendant Pickaxe.
- No gameplay or data changes.

## 3.0.0 - Rebirth fragments and forge

- Rebirth portals no longer give diamond items.
- Rebirths now grant 3, 6, 12, 20 and 35 Rebirth Fragments.
- Veterans receive fragments retroactively for already completed rebirths.
- Added the Rebirth Forge with `/reforge`.
- Ascendant Pickaxe recipe: 1 Omniscient Pickaxe, 30 fragments and 1,000,000,000 coins.
- Rebirth Core recipe: 8 fragments and 250,000,000 coins, up to 5 cores.
- Each Rebirth Core grants +2% EXP and coins.
- Added the new Ascendant Pickaxe endgame tier.
- Rebirth rewards no longer create a diamond item for Zentium rewards.
- Java GUI, Bedrock form and menu buttons added.

## 2.9.2 - Zentium Shop layout polish

- Removed bold from the Java Zentium Shop title and changed it to light purple.
- Shifted the four Java upgrade items one slot left for proper centering.
- Shortened Java upgrade lore and Bedrock button labels to prevent overflow.
- Added a compact effect legend to the Bedrock Zentium Shop.

## 2.9.1 - Zentium purchase persistence

- Zentium upgrade purchases now save player data immediately.
- Prevents losing a paid rank if the server stops before the next autosave.

## 2.9.0 - Zentium sink (P1-7)

- Added the Zentium Shop with four permanent account upgrades.
- Fortune Core: +5% coins per rank, up to 10 ranks.
- Wisdom Core: +5% EXP per rank, up to 10 ranks.
- Lucky Core: +1% Lucky Drop chance per rank, up to 10 ranks.
- Vein Core: +2% VeinMiner chance per rank, up to 5 ranks.
- Upgrade costs increase with each rank and are paid in Zentium.
- Upgrades are saved under `zentium-upgrades` in player data.
- Bonuses add to armor set, pickaxe specialization and other mining bonuses.
- Added the Java Zentium Shop GUI, Bedrock form, `/zshop` command and menu buttons.

## 2.8.4 - Bedrock category colors and icons

- Every Bedrock category now has a distinct color and icon.
- Fixed duplicate Progression, Pet Levels, Pickaxe Workshop and Mine Mastery colors.
- Leaderboard categories use unique colors and icons, including separate AFK and Playtime icons.
- Collection categories use distinct icons for mines, pickaxes, armor and pets.
- The pickaxe selector uses the real pickaxe material icon.
- Settings toggles use distinct colors.
- Language version bumped to 4 to refresh packaged labels.

## 2.8.3 - Bedrock workshop icon fix

- Replaced the invalid Change pickaxe icon with the diamond pickaxe texture.

## 2.8.2 - Pickaxe Workshop selection

- Fixed the workshop asking for a pickaxe in hand when opened from the menu.
- If no pickaxe is held, the workshop lists pickaxes from the player inventory.
- One pickaxe opens automatically; multiple pickaxes show a selection screen.
- Java GUI and Bedrock form both support the selector.
- Specializations are applied to the selected pickaxe slot, not to the item in hand.

## 2.8.1 - Additive enchant synergies

- Fortune now adds +1 effective Lucky Miner tier instead of a flat lucky chance.
- Armor set and Fortune percentage bonuses now stack additively.
- Velocity upgrades existing Haste procs by +1 level and +50% duration.
- Velocity only grants permanent Haste when the pickaxe has no Haste enchant.
- Velocity gives a 10% base VeinMiner chance without the enchant, or +15% with it.
- Armor set Haste and Velocity permanent Haste now add together.
- Pickaxe Haste procs now add on top of permanent Haste sources.
- Fixed Lucky Miner IV and V chances to 65% and 80%.
- Renamed the menu to Pickaxe Workshop and added the current enchant summary.
- Pets keep their additive flat bonuses; future pet effects use the same additive bonus manager.

## 2.8.0 - Pickaxe specializations (P1-6)

- Added Fortune and Velocity pickaxe specializations.
- Fortune grants +10% EXP, +30% coins and +10% Lucky Drop chance.
- Velocity keeps Haste I active while held and adds +15% VeinMiner chance.
- Velocity grants VeinMiner I when the pickaxe has no VeinMiner enchant.
- Specialization is stored on the pickaxe, so trade and auction storage keep it.
- Added `/specialize` (`/spec`, `/pickaxespec`) with a Java GUI and Bedrock form.
- Added menu buttons and pickaxe lore for the active specialization.
- Specializations can be switched freely.

## 2.7.0 - Armor set bonuses (P1-5)

- Added 2-piece and 3-piece bonuses for every configured armor set.
- Sets rotate through Fortune (EXP), Greed (coins), Haste and Lucky roles.
- Haste sets keep Haste I or II active while the matching pieces are worn.
- Lucky sets add to the Lucky Drop chance.
- Set bonuses apply to mining, VeinMiner blocks and AFK rewards where relevant.
- Armor lore and the Collection Log show set bonuses and equipped piece count.
- Bonuses are based on equipped pieces, so trading armor keeps its value.
- Synced the 35 live armor sets into the packaged default armor file.

## 2.6.1 - Trade compatibility refresh

- Refreshes pickaxe and armor item identity and lore after inventory changes and trades.
- Confirms pickaxes and armor already derive their bonuses from the item itself, so stats follow trades and auction storage.
- No changes to pet progression.

## 2.6.0 - Tradeable pet progression

- Pet level, EXP and evolution are now stored on the pet item instead of player data.
- Trading or auctioning a pet transfers its level, EXP and effective bonuses to the new owner.
- Each pet copy now has independent progression.
- Existing player-bound pet levels are migrated to owned pet items on join.
- Pet Levels GUI and Bedrock form now list each owned pet item instead of one entry per species.
- The collection log keeps species discovery and points players to `/petlevels`.

## 2.5.1 - Pet progression polish

- Pet item lore refreshes after inventory changes, so moved or purchased pets show current level and bonus.
- Evolution messages now show the new total pet bonus percentage.
- Fixed the max-level EXP display in the Java pet menu.

## 2.5.0 - Pet levels and evolution (P1-4)

- Equipped pets now gain EXP from every ore block mined.
- Pets have 50 levels, with EXP requirements that grow per level.
- Four evolution stages at levels 10, 25 and 50.
- Each level and evolution increases the pet EXP and coin bonus.
- Added a Pet Levels GUI and Bedrock form with level, stage, EXP, bonus and pagination.
- Pet levels, evolution and EXP display in the collection log and pet item lore.
- Pet level-ups use action bar feedback; evolutions and max level use chat messages.
- Progress is stored under `pets.levels` and `pets.experience` in player data.
- Added `/petlevels` (`/petlvl`, `/petprogress`) and menu buttons on Java and Bedrock.

## 2.4.2 - Daily Contract scaling

- Contract targets keep scaling with level instead of capping at level 500.
- EXP rewards remain a percentage of the current level requirement.
- Coin rewards now scale with level and player wealth, balance or lifetime earnings, with a cap.
- Daily bonus coins scale with the three stored contract rewards.
- New scaling applies to contracts generated from the next daily reset.

## 2.4.1 - Daily Contracts polish

- Bedrock contract form now shows the Mine Specialist target mine.
- Clicking an already claimed Java contract no longer shows the incomplete message.
- Added a configuration note for daily contract scaling.

## 2.4.0 - Daily Contracts (P1-3)

- Added three daily contracts per player: Ore Rush, Mine Specialist and Mine Tour.
- Targets scale with level and the player's unlocked mines.
- Contract rewards scale with level and the current level requirement.
- Claim each contract for EXP and coins, then claim all three for a daily bonus.
- Java gets a daily-contract chest GUI, Bedrock gets a native form.
- Contracts reset at midnight in the configured timezone.
- Progress and claimed state are stored in player data under `contracts`.
- Added `/contracts` (`/daily`, `/dc`), menu buttons and join notifications.

## 2.3.1 - Mine mastery unlock messages

- Added an English chat notification when a player unlocks a mine mastery tier.
- The message shows the mine name, the new tier, total stars and the current global bonus.
- Completing the final tier of a mine sends a dedicated mine mastered message.
- No data or gameplay changes.

## 2.3.0 - Mine Mastery (P1-2)

- Added per-mine block counters for all 40 mines.
- Five mastery tiers per mine: 50, 250, 1,000, 5,000 and 15,000 blocks.
- Each tier grants a mastery star; the total across all mines gives a small global EXP/coin bonus (0.1% per star, max +20%).
- Added `/mastery` (`/mm`) with a paginated Java GUI and Bedrock form.
- Added mastery progress, next threshold and global bonus displays.
- Mastery progress is persisted in `mastery.mines` and is saved by the normal autosave.
- Mining ores, including VeinMiner ores, contributes to mastery.

## 2.2.3 - Leaderboard back button fix

- Fixed the Java leaderboard Back button: type-view titles no longer bypass the click handler.
- No data or gameplay changes.

## 2.2.2 - Leaderboard layout and pages

- Java leaderboard entries are now centered in two rows of five, with realistic player heads.
- Added pagination (10 per page, top 50) to Java and Bedrock leaderboards.
- Removed the "Zentium Earned" category; the single "Zentium" leaderboard now uses the current balance.
- Shortened GUI titles so they fit on screen.
- Removed the extra dynamic text from head lore; each head shows only its value.
- Bedrock leaderboard entries use player-head images via mc-heads.net and page navigation.
- Added a Playtime leaderboard based on the vanilla play-one-minute statistic.

## 2.2.1 - Leaderboard and collection polish

- Fixed Bedrock item icons: `wood_pickaxe` for the starter pickaxe and `clock_item` for AFK time.
- Fixed the collection form showing raw `collection.*` language keys by bumping the packaged language version.
- Added `/leaderboard` (`/lb`) with eight categories on both Java and Bedrock.
- Java leaderboard browser now uses real player-head skins, rank colors and a clean category view.
- Collection UI is English and detects purchases through inventory click/close and held-item events.
- Armor set entries preserve leather colors; fixed the Eternal Warden leggings color.

## 2.2.0 - Collection Log (P1-1)

- Added a persistent collection log for 40 mines, 34 pickaxes, 35 armor sets (105 pieces) and 37 pets.
- Discoveries are stored per player in `collection.pickaxes`, `collection.armor`, `collection.pets` and `collection.mines`.
- Mines are discovered by mining them or using fast travel; equipment is scanned on join, on mining and when opening the log.
- Added `/collection` (`/cl`) with a Java chest GUI and a native Bedrock form.
- Added a Collection Log entry to the Java main menu and Bedrock progression form.
- Added `/leaderboard` (`/lb`) with all categories: levels, prestige, rebirth points, AFK time, money earned, balance, Zentium earned and Zentium balance.
- Added Java and Bedrock leaderboard browsers (top 10 per category).
- Collection and leaderboard UI text is English; collection detection now runs after shop clicks/inventory closes and on held-item changes.
- Armor set entries preserve leather colors; fixed the Eternal Warden leggings color.
- Added progress summaries and discovery sounds/action bars.
- Collection UI and messages are in English.
- Purchases and equipment changes are detected through inventory click/close and held-item events.
- Armor set entries use the correct leather color; the Eternal Warden leggings color was fixed to match the set.
- No stat bonuses attached yet; this is a collection/objective system.

## 2.1.5 - Validation and explicit data migrations

- Added `/miningtycoon validate`: checks item YAML, duplicate custom-model-data, DeluxeMenus giveitem/givearmor/givepet IDs, mines, FastTP, portals, settings and player-data versions.
- Validation also runs at startup and logs errors/warnings.
- Added explicit `PlayerData.CURRENT_DATA_VERSION` (3) and migration logging.
- Old player files are copied to `.yml.pre-vX.bak` before migration.
- Added data-version warnings for files that have not been saved yet.

## 2.1.4 - Stop the stone/VeinMiner XP exploit

- Default filler blocks (stone, deepslate, netherrack) now give only their base reward; pickaxe/armor/pet bonuses and VeinMiner no longer apply to them.
- VeinMiner only targets ore blocks, not filler stone.
- Added configurable `zones.overlevel-fatigue`: Mining Fatigue when mining ore in a zone far below the player's level.
- Holding left-click on stone is no longer a viable leveling method.

## 2.1.3 - Level curve and item EXP rebalance

- Replaced the exponential 1.057 level curve with a configurable polynomial curve (`settings.level-curve`).
- Level 500 is now a short/medium goal instead of a 165+ day grind; level 2100 remains a long-term goal.
- Existing players keep their current level; their next requirement is recalculated and oversized legacy EXP is reset once.
- Added a one-time `data-version` migration so returning players cannot jump to the level cap.
- Compressed flat item EXP bonuses (`settings.item-exp-compression`) so one endgame item cannot trivialize the whole curve.
- Item lore and DeluxeMenus shop lore now show the effective EXP value.
- Money bonuses and shop prices are unchanged in this pass.

## 2.1.2 - Rebirth completion

- Each rebirth portal can only be completed once per player (`prestige.one-time-portals: true`).
- Existing prestige counters are migrated to `completedRebirths` on first load (1/3/6/10/15 thresholds).
- `/prestige` now shows completed rebirths.
- Prevents farming rebirth 1 for infinite EXP multipliers and prestige points.

## 2.1.1 - Bedrock form polish

- Rebuilt the Bedrock main menu as colour-coded categories: Progression, Mines & Shop, Services.
- Added vanilla Bedrock item/block icons to every form button (stats, fast travel, shop, pets, armor, prestige, settings, help, lobby, visibility, close, back).
- Added per-mine block icons in the fast-travel form.
- Added `§` colour codes to the English/French form catalogues.
- Added `lang-version` upgrades so packaged forms replace old uncoloured language files on update.
- No gameplay or data changes; 2.1.0 saves remain compatible.

## 2.1.0 - Release candidate

### Bedrock / Floodgate
- Added optional Floodgate detection and native Cumulus forms: main menu, stats, fast travel, prestige confirmation, settings, leaderboards and help.
- Added English/French form language files under `lang/`.
- Added a native chest-menu fallback for Java servers without DeluxeMenus.
- Added `/miningtycoon form` and `/miningtycoon bedrock` diagnostics.
- Kept DeluxeMenus shop/pets/armor chest GUIs as the Bedrock fallback for those pages.

### Data safety and performance
- Player YAML writes are now atomic and preserve unknown keys.
- Added a 5-minute autosave (`settings.auto-save-minutes`), plus async AFK-data saves.
- Corrupt player files are quarantined instead of silently overwritten.
- Level checks only iterate online players.
- AFK auto-save interval corrected to 60 seconds.

### Bug fixes
- Fixed `/prestige confirm`, which previously displayed information instead of executing the rebirth.
- Fixed boost items not being consumed reliably from the main hand.
- Fixed legacy `§` action-bar text not rendering through Adventure components.
- Fixed custom item identification: persistent IDs plus material/skull-texture validation prevent renamed-item and custom-model-data collisions.
- Fixed the menu-item custom-model-data collision with the stone pickaxe (new ID, legacy accepted).
- Fixed world scoping for block rewards/protection, AFK, region time and portals.
- Fixed creative players farming mine rewards (`settings.rewards-in-creative`).
- Fixed the recursive starter-item retry task running forever when the inventory is full.
- Removed the legacy `PlayerChatEvent` listener that triggered SignedVelocity warnings; chat activity now uses `AsyncChatEvent` on the main thread.
- Fixed config defaults for max level and level multiplier.

### Configuration
- Added `settings.auto-save-minutes`, `settings.rewards-in-creative`, `settings.language`.
- Added `bedrock.enabled`, `bedrock.use-forms`, `bedrock.zones-per-page`.
- `/miningtycoon reload` now reloads FastTP locations and the AFK threshold.

### Documentation
- Rewrote README and plugin documentation for 2.1.0.
- Added `AUDIT_REPORT.md`, `BEDROCK_REPORT.md` and `RELEASE_CHECKLIST.md`.

## 2.0.6-EXPERIMENTAL1
- Previous experimental branch state: VeinMiner visual fixes, ProtocolLib removal and mine-regeneration work.

## 2.0.5
- Public documentation baseline.
