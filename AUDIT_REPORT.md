# MiningTycoon 2.1.0 — Audit Report

**Scope:** repository `XPaladiumyX/MiningTycoon` (branch `release-prep`), live Mining Tycoon Paper server (Paper 1.21.11, Java 25), and a local Paper 1.21.11 test server with Floodgate 2.2.5.

**Method:** full source read (64 Java files, ~9.6k lines), server/plugin/config/log inspection, Maven build, local startup, command tests via RCON, and live deployment. TPS/MSPT could not be measured because the live Mining server has RCON disabled and no console-input channel was available; this is marked as untested, not as pass.

**Verdict:** significantly safer and more complete than the starting 2.0.5/2.0.6-experimental state, but still a **release candidate**, not a flawless 10/10 product. Critical data-loss and progression bugs were fixed. Remaining risks are listed at the end.

---

## 1. Code quality and architecture — 6.5/10

| Sev | File / line | Finding | Status |
|---|---|---|---|
| High | `commands/MenuCommand.java:27-44` | `/menu` hard-depended on DeluxeMenus and failed silently if absent. | Fixed: DeluxeMenus → native `NativeMenuGUI` fallback, Bedrock form first. |
| Medium | `gui/AdminGUINew.java:20-24, 404-418` | 773-line GUI class with a static plugin field and a broad `title.startsWith("§8§l")` click filter. | Remaining: works, but should be split and matched by exact title/inventory holder. |
| Medium | `managers/WorldGuardManager.java:84-145` | `regionExists` and `getAllRegionNames` probe arbitrary coordinates (0,64,0 and a fake grid); they do not reliably answer their names. | Remaining: unused dead code; remove or reimplement with WorldGuard region managers. |
| Medium | `managers/AFKManager.java:166-190` | AFK zone bounds are duplicated inline in `isPlayerAfk`/`isPlayerInAfkZone` instead of using `afk.location`. | Remaining: behavior matches the current world, but is not configurable. |
| Low | `utils/Lang.java` | Only new form/command strings are localized; legacy command/UI strings remain hardcoded and mixed FR/EN. | Partial: `lang/en.yml` + `lang/fr.yml` added; full i18n remains. |
| Low | `utils/ItemBuilder.java:70-140` | Uses `setOwnerProfile` with HeadDatabase IDs; logs one warning per missing HDB head. | Remaining: noisy on servers without HeadDatabase; live server has HDB. |
| Low | `DataStorage.java:225-250` | Uses two records (`PendingWrite`, `PlayerSnapshot`) to keep snapshots immutable; good, but adds boilerplate. | Accepted. |

---

## 2. Bugs and exploits — 7.5/10

| Sev | File / line | Finding | Status |
|---|---|---|---|
| **Critical** | `commands/PrestigeCommand.java:21-50` | `/prestige confirm` only printed prestige information; the DeluxeMenus confirmation menu runs this command, so confirming could never execute the rebirth. | **Fixed:** confirm now validates the current portal and calls `executePrestige`; `cancel` clears pending UI state. |
| **Critical** | `listeners/BoostItemListener.java:23-55` | `event.getItem()` could be a copy; setting its amount to `amount-1` did not reliably consume the boost item, allowing repeated boosts. | **Fixed:** consumes one item from `player.getInventory().getItemInMainHand()` and ignores the offhand. |
| **Critical** | `managers/ItemManager.java:573-735` | Item identity was based only on custom-model-data (pickaxes/armor) or display name (pets). A renamed player head or a CMD collision could grant another item's bonuses. | **Fixed:** persistent `item_type`/`item_id` tags on load, legacy stamping on join, material checks for pickaxes/armor, and skull-texture checks for pets. |
| **Critical** | `data/DataStorage.java:50-250` | Player files were written directly and only on quit/shutdown; a crash lost all progress since login, and a crash during save could corrupt a file. | **Fixed:** atomic temp-file move, background autosave every 5 minutes, corrupt-file quarantine, shutdown flush. |
| High | `listeners/BlockBreakListener.java:35-62` | Mine rewards were processed in every world and creative-mode players could farm them. | **Fixed:** `isMiningWorld` guard and `settings.rewards-in-creative` (default false). |
| High | `listeners/BlockPlaceListener.java:24-70` | Non-mine block protection applied in every world; cancelled events could still emit a second “no permission” message. | **Fixed:** mining-world guard and `event.isCancelled()` early return. |
| High | `listeners/PortalListener.java:18-49` | Any portal use, in any world, teleported the player to a hardcoded Mining spawn (and could NPE if the world was missing). | **Fixed:** world guard, configured spawn, null-world check. |
| High | `listeners/AFKActivityListener.java:40-48` | Registered the legacy `PlayerChatEvent`, which SignedVelocity warned about and which is deprecated on modern Paper. | **Fixed:** `AsyncChatEvent` with a main-thread hop. |
| High | `utils/ActionBarUtil.java:51-53` | Built Adventure components with `Component.text()` containing `§` codes; clients could see literal section signs instead of colored text. | **Fixed:** `LegacyComponentSerializer.legacySection().deserialize`. `PrestigePortalListener` also uses the fixed helper. |
| High | `managers/AFKManager.java:29, 70-107` | AFK autosave ran every 150 seconds, synchronously, and mutated a shared `FileConfiguration` from the server thread. | **Fixed:** 60-second async snapshot writer with a save lock; sync save on shutdown. |
| High | `commands/PermissionCommand.java:66-76` | `/permconfig` could grant any permission, including `*`, to an online player. | **Fixed:** only `miningtycoon.*` and `antiblock.bypass` can be managed. |
| Medium | `commands/LevelAdminCommand.java:31-74` | Admin could set a level above the configured maximum and the EXP recalculation could loop for an absurd value; reset did not save immediately. | **Fixed:** max-level clamp, config multiplier, save on set/reset. |
| Medium | `gui/AdminGUINew.java:556-680` | Right-click in the item lists deletes item definitions without confirmation. | Remaining: admin-only, but dangerous. Add a confirmation modal/form. |
| Medium | `listeners/BlockBreakListener.java:215-292` | VeinMiner rewards do not apply Lucky Miner, GodPick, global boosts or the rebirth multiplier, and fake block changes are only sent to the breaker. | Remaining: design inconsistency, not a dupe. Document or unify the reward formula. |
| Medium | `listeners/PlayerJoinListener.java:96-149` | Starter-item retry task rescheduled itself forever when the inventory was full. | **Fixed:** maximum of three attempts. |
| Low | `managers/ItemManager.java:391-410` | `removeTempoEnchant` removes any lore line containing “Community Generator”, which could remove an unrelated line. | Remaining: cosmetic only. |
| Low | `listeners/BlockBreakListener.java:97, 196-213` | The main mined block is cancelled server-side and never explicitly sent as air; only vein blocks are faked. The client can briefly see the block return. | Remaining: visual polish. |

---

## 3. Performance — 6.5/10

| Sev | File / line | Finding | Status |
|---|---|---|---|
| High | `tasks/LevelCheckTask.java:23-42` | Iterated every preloaded offline `PlayerData` every second, calling `Bukkit.getPlayer` twice per entry. | **Fixed:** only online players are iterated. |
| High | `managers/AFKManager.java:70-107` | Synchronous full-file AFK save every 60–150s. | **Fixed:** async snapshot writer. |
| Medium | `tasks/AFKRewardTask.java:27-104` | Ran every tick and performed inventory lookups, Vault deposits and title sends per player in the zone. | **Fixed:** tick-level teleport, once-per-second reward flush with the same per-tick rates, one inventory scan, one economy call and one title per second. |
| Medium | `listeners/BlockBreakListener.java:274-301` | Every VeinMiner proc scans a 3×3×3 cube and calls `getBlockAt`/reward lookups; acceptable at current scale. | Remaining: batch/cache at high player counts. |
| Medium | `placeholders/MiningTycoonPlaceholders.java:155-330` | Each top placeholder sorted the full player map; a scoreboard requesting 10 placeholders sorted 10 times. | **Fixed:** 5-second cached leaderboard snapshots shared by GUIs, Bedrock forms, My Stats and placeholders. |
| Medium | `listeners/PlayerMoveListener.java` + `managers/WorldGuardManager.java` | WorldGuard regions were queried up to three times per block movement. | **Fixed:** per-block cache (5 s) plus one from/to query per movement event; cache is cleared on reload. |
| Medium | `managers/EconomyManager.java:139-151` | Command-based economy dispatches a console command per reward; Vault is preferred and live uses Vault. | Remaining: acceptable fallback, document. |
| Low | `gui/AdminGUINew.java:101-280` | Item lists rebuild inventories on every page/action. | Remaining: admin-only. |
| Info | Local 100-bot load test | 100 bots idle and 100 bots in the AFK zone. | Idle: 19.9 TPS, ~10 ms MSPT. AFK batch: 20.0 TPS, ~14 ms MSPT. Live measurement is still recommended. |

---

## 4. Data and persistence — 8.5/10

| Sev | File / line | Finding | Status |
|---|---|---|---|
| **Critical** | `data/DataStorage.java:50-250` | No atomic write, no autosave, no corrupt-file handling. | **Fixed** as above. |
| High | `data/DataStorage.java:57-64` | `saveAllData` wrote every preloaded offline player synchronously on reload/shutdown. | Partial: shutdown still writes synchronously by design; autosave is async. Profiling recommended. |
| Medium | `config.yml:655-666` | `database.mysql` is documented but not implemented. | Remaining: marked reserved in docs; remove or implement in a later release. |
| Medium | `data/PlayerData.java` | Player names are not stored; offline leaderboard names come from AFK data or `OfflinePlayer#getName`. | Remaining: store last-known name in player data. |
| Medium | `data/DataStorage.java:137-156` | Preloads every player file into memory for leaderboards; memory grows with player count. | Remaining: acceptable at current 8 files; add lazy/cached top lists at scale. |
| Low | `playerdata/*.yml` | No schema/version field. | Remaining: add `data-version` before future migrations. |

**Verified:** local test server wrote `config.yml`, `items/*.yml`, `fasttp_locations.yml`, `afk_data.yml` and `lang/*.yml`; `/miningtycoon save` succeeded; shutdown save logged “Saved all player data”.

---

## 5. Game design and balance — 7/10

| Sev | Finding | Status |
|---|---|---|
| Medium | Five rebirths are not tracked per player; a player can repeat the same portal after re-leveling instead of being limited to one clear per rebirth tier. | Remaining: add `completed_rebirths` to `PlayerData` if the design requires one-time clears. |
| Medium | Community generator rewards and AFK rewards are passive income sources; with high multipliers this can inflate the economy faster than shop sinks. | Remaining: monitor economy after launch; add sinks if needed. |
| Medium | Shop prices/rewards live in external DeluxeMenus YAML, so the plugin cannot validate progression or detect a mispriced item. | Remaining: review DeluxeMenus shop files separately. |
| Low | Max level was historically 500 (existing player data has level 500); the live config now allows 2100. Existing level-500 players are not migrated or capped. | Remaining: intentional progression extension, but communicate it. |
| Low | Prestige rewards give diamonds + Zentium + points; `zentium` reward also gives a diamond item in `PrestigeManager.giveReward`. | Remaining: verify intended; currently looks like a double material reward. |
| Low | AFK zone coordinates are fixed (x 8–11, z 18–21, y 100–125, trigger y=108) and not derived from `afk.location`. | Remaining: make bounds configurable. |

---

## 6. UX/UI — 7.5/10

| Sev | Finding | Status |
|---|---|---|
| High | Bedrock players had no native UI and depended entirely on chest GUIs. | **Fixed:** native Cumulus forms for main menu, stats, fast travel, prestige, settings, leaderboard, help. |
| High | `/menu` failed silently without DeluxeMenus. | **Fixed:** native Java chest menu fallback. |
| Medium | Messages are a mix of hardcoded English/French with inconsistent color codes; only new form strings are in `lang/`. | Partial: bilingual files added for new UI; full message catalogue remains. |
| Medium | No onboarding/tutorial quest; new players get a starter pickaxe and menu item but no guided first steps. | Remaining: a short join book/form is recommended. |
| Medium | Bedrock shop/pets/armor pages are still DeluxeMenus chest GUIs; Geyser translates them, but layout/shift-click quirks remain. | Remaining: native forms for those pages are a large follow-up. |
| Low | Admin GUI item creation says “coming soon”; item management remains YAML-based. | Remaining: document clearly (done) or implement an editor. |
| Low | `/prestige` prints a long text block on Java; the Bedrock form is cleaner. | Accepted; could make a Java GUI. |

---

## 7. Configurability and admin tools — 7/10

| Sev | Finding | Status |
|---|---|---|
| High | `/miningtycoon reload` did not reload FastTP locations or the AFK threshold. | **Fixed.** |
| Medium | No config validation for misspelled materials, empty item lists, bad portal worlds or negative multipliers. | Partial: `ItemManager`/`MineManager` skip invalid entries; add a startup validation report. |
| Medium | `database.mysql` is a dead config block. | Remaining: marked reserved. |
| Medium | No debug mode or structured audit log for admin item/level changes. | Remaining. |
| Low | Autosave interval changes require a restart because the task is scheduled at enable. | Remaining: reschedule on `/mt reload`. |
| Low | `PermissionCommand` attachments are temporary and vanish on quit; this is safe but may surprise admins expecting persistence. | Remaining: document or move to LuckPerms. |

---

## 8. Security and anti-cheat — 8/10

| Sev | Finding | Status |
|---|---|---|
| High | `/permconfig` arbitrary permission grant. | **Fixed** (allow-list). |
| High | Creative/world reward farming. | **Fixed.** |
| High | Renamed custom items could grant bonuses. | **Fixed** with PDC/texture validation. |
| Medium | Staff mode (`/mode`) is OP-only and skips rewards, but staff can still break real mine blocks and receive vanilla drops. | Remaining: cancel block break in staff mode for mine blocks. |
| Medium | Fake block changes are client-side; a modified client can still spam-break the same server block. Rewards are server-side and rate-limited only by click speed. | Remaining: add a per-player break cooldown if abuse is observed. |
| Medium | `EconomyManager` command fallback is config-controlled; an admin with config access can run arbitrary console commands anyway, so this is not a privilege escalation. | Accepted. |
| Low | The plugin uses `player.performCommand("shop")` etc.; these require the corresponding commands/permissions from other plugins. | Remaining: document external command dependencies. |

---

## 9. Compatibility — 7.5/10

| Sev | Finding | Status |
|---|---|---|
| High | Floodgate/Cumulus binary compatibility: the plugin must compile against Cumulus 1.1.2 because that is what Floodgate 2.2.5 ships. Cumulus 2 class names overlap but are not binary-compatible. | **Fixed:** `pom.xml` uses Cumulus 1.1.2 provided, no shading. Verified class load on Paper 1.21.11 + Floodgate 2.2.5. |
| Medium | Paper 26.1.2 startup was tested, but Floodgate 2.2.5 itself failed to boot on 26.1.2 (`ItemInput.createItemStack`). | Not a MiningTycoon bug; document version pinning. |
| Medium | ProtocolLib is still a compile dependency but no longer used by VeinMiner (the source says ProtocolLib was removed). | Remaining: remove the dependency if no code references it. |
| Low | `PlayerChatEvent` removal risk. | Fixed. |
| Low | DeluxeMenus menu files are external and versioned in the repo/server separately. | Remaining: include them in release artifacts. |

---

## 10. Release readiness — 7.5/10

| Area | Verdict |
|---|---|
| Build | Pass (`mvn package`, Java 25, Paper 1.21.11 API). |
| Startup | Pass on local Paper 1.21.11 + Floodgate and on live Mining server. |
| Commands | `/mt version`, `/mt bedrock`, `/mt reload`, `/mt top level`, `/mt form` (console rejection) tested via RCON. |
| Player flows | Not fully tested with a real Java/Bedrock client in this run. Login, mining, purchase, prestige and form interactions require manual testing. |
| Data | Atomic/autosave code reviewed and save command tested; crash-recovery not simulated. |
| Bedrock | Forms class-load verified; actual phone/console interaction untested. |
| Live deployment | 2.1.0 installed on Mining Tycoon with backup; startup clean. |
| Documentation | README, plugin docs, changelog, audit, Bedrock report and release checklist updated. |
| Main remaining blockers | Manual player-flow test, TPS measurement, native shop/pets forms, rebirth-completion tracking, admin delete confirmation. |

**Overall score: 7.5/10.** Suitable for a controlled release after the manual checklist in `RELEASE_CHECKLIST.md`; not yet a “no-risk” public launch.
