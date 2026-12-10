# MiningTycoon 3.4.0 — Release Checklist

**Date:** 2026-12-09  
**Branch:** `release-prep`  
**Target:** Paper 1.21.11, Java 21+ (built/tested on Java 25), Floodgate 2.2.5, Vault, WorldGuard, PlaceholderAPI, DeluxeMenus, HeadDatabase.

## Verdict

**CONDITIONAL GO for a controlled release** on the current Mining Tycoon server.  
**NO-GO for a full public marketing launch** until the player-flow and Bedrock device tests below are completed and TPS is measured under load.

The plugin builds, starts, reloads and saves on the live server. The remaining blockers are verification and polish, not a known crash.

---

## 1. Stability

- [x] `mvn clean package` succeeds.
- [x] JAR contains only plugin classes (no shaded Floodgate/Cumulus).
- [x] Plugin starts on Paper 1.21.11 + Java 25.
- [x] Plugin starts on Paper 1.21.11 + Floodgate 2.2.5.
- [x] Live Mining server starts with 3.4.0.
- [x] `/miningtycoon version`, `/bedrock`, `/reload`, `/top level` respond correctly.
- [x] Player data save command succeeds.
- [x] No MiningTycoon exception in the 3.4.0 startup logs.
- [ ] Join/mine/level-up/purchase/prestige with a real Java player.
- [ ] Join/mine/level-up/form/prestige with a real Bedrock phone/console/Windows player.
- [ ] Crash-recovery simulation (kill -9 during play, restart, verify last autosave).
- [ ] 24-hour soak test with normal player activity.

## 2. Performance

- [x] Level task only iterates online players.
- [x] Player data writes are atomic and off the main thread during autosave.
- [x] AFK data writes are asynchronous.
- [x] Local 100-bot test: idle 19.9 TPS / ~10 ms MSPT; AFK zone 20.0 TPS / ~14 ms MSPT.
- [x] `AFKRewardTask` teleports every tick and flushes rewards once per second with the same per-tick rates.
- [x] AFK saves coalesced during quit waves.
- [x] WorldGuard region cache (5 s) and one from/to query per movement event.
- [x] Leaderboard snapshots cached for 5 s and shared by GUIs, forms, My Stats and placeholders.
- [ ] Measure TPS/MSPT on the live server at 20, 50 and 100 players.
- [ ] Profile VeinMiner 3×3×3 scans under load.

## 3. Data and backups

- [x] Live plugin folder, config, items and DeluxeMenus backed up before deployment.
- [x] Backup path documented: `/home/xpaladiumyx/miningtycoon-3.4.0-deploy-20261210/backup/`.
- [x] Atomic player-data writes implemented.
- [x] Autosave every 5 minutes.
- [x] Quit and shutdown saves.
- [x] Corrupt player file quarantine.
- [ ] Test restore from the backup on a staging server.
- [ ] Verify a player file after a forced crash contains the last autosave.

## 4. Bedrock

- [x] Floodgate detection implemented.
- [x] Cumulus 1.1.2 binary compatibility verified by class loading.
- [x] Native forms for main menu, stats, fast travel, prestige, settings, leaderboard, help.
- [x] English/French form files generated.
- [x] `/miningtycoon form` and `/bedrock` diagnostics.
- [ ] Phone form navigation and modal confirm.
- [ ] Console form navigation and chest-GUI shop.
- [ ] Windows form layout and shop.
- [ ] DeluxeMenus shop/pets/armor purchase on Bedrock.
- [ ] Reconnect persistence after form interactions.

## 5. Gameplay and economy

- [ ] Starter pickaxe/menu item granted on a fresh player.
- [ ] Block rewards and action bar correct in all five zones.
- [ ] Locked-zone pushback and area gates.
- [ ] Fast travel to all 40 mines.
- [ ] Prestige portal entry, GUI/form confirm, reset and rewards.
- [ ] Rebirth multiplier applied to subsequent mining.
- [ ] AFK zone rewards and AFK leaderboard.
- [ ] Community generator cooldown and rewards.
- [ ] Boost item activation consumes exactly one item.
- [ ] Shop upgrade chain (pickaxe/armor/pet) works and removes the old item.
- [ ] No economy duplication from reconnect/offline edits.

## 6. Documentation

- [x] README rewritten for 3.4.0.
- [x] Plugin documentation rewritten for 3.4.0.
- [x] CHANGELOG added.
- [x] AUDIT_REPORT.md.
- [x] BEDROCK_REPORT.md.
- [x] RELEASE_CHECKLIST.md.
- [ ] Add a short public “what’s new” post and Discord announcement.
- [ ] Document the `database.mysql` block as reserved.
- [ ] Document that shop/pets/armor remain DeluxeMenus chest GUIs on Bedrock.

## 7. Deployment / rollback

**Deployment used:**

1. Back up `plugins/MiningTycoon`, `MiningTycoon-2.0.6-EXPERIMENTAL1.jar` and `plugins/DeluxeMenus`.
2. Stop the container with a 120-second timeout.
3. Move the old JAR to the backup folder.
4. Install `MiningTycoon-3.4.0.jar` with `pterodactyl:pterodactyl` ownership.
5. Merge new config keys (`auto-save-minutes`, `worldguard-cache-ms`, `leaderboard-cache-seconds`, `rewards-in-creative`, `language`, `bedrock`).
6. Start and verify the startup log.
7. Check `/miningtycoon version`, `/bedrock`, `/reload`, `/top level`.

**Rollback (if needed):**

```bash
V=6d4aad91-b0e5-4876-9788-6ccd0c178948
P=/var/lib/pterodactyl/volumes/$V
docker stop -t 120 $V
mv $P/plugins/MiningTycoon-3.4.0.jar /tmp/MiningTycoon-3.4.0.jar
install -o pterodactyl -g pterodactyl -m 644 \
  /home/xpaladiumyx/miningtycoon-3.4.0-deploy-20261210/backup/MiningTycoon-2.1.2.jar \
  $P/plugins/MiningTycoon-2.1.2.jar
# For a full config/items rollback, extract the 2.1.2 backup tarball:
# tar xzf /home/xpaladiumyx/miningtycoon-3.4.0-deploy-20261210/backup/miningtycoon-2.1.2-before-3.4.0.tgz -C $P/plugins
docker start $V
```

Player data files are not part of the JAR rollback; 3.4.0 only adds optional keys and does not remove existing ones. Restoring the old JAR is safe with the current player files.

## 8. Launch plan

1. **Private test (1–2 hours):** one Java and one Bedrock tester complete the manual checklist.
2. **Measure TPS** at 20/50/100 players with Spark; review `AFKRewardTask` if MSPT > 40.
3. **Freeze config:** stop editing `items/*.yml` and DeluxeMenus shop prices during the test window.
4. **Announce maintenance window** and restart into 3.4.0.
5. **Monitor 30 minutes:** errors, TPS, player feedback, shop purchases, prestige.
6. **Promote to public** only if the checklist has no open Critical/High items.

## 9. Sign-off

| Role | Name | Status |
|---|---|---|
| Release manager | Automated release-prep run | Conditional |
| Server owner | XPaladiumyX | Pending manual player/Bedrock tests |
| QA | — | Not assigned |
