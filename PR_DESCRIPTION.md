# MiningTycoon 3.3.0 — release prep

## Summary

This PR turns the 2.0.6-experimental state into a 3.3.0 release candidate. It fixes data-loss/progression bugs, adds optional Floodgate Bedrock forms, hardens custom-item identity, scopes rewards to the mining world, and updates the documentation. It also adds a complete My Stats view for Java and Bedrock, plus batched AFK rewards, WorldGuard and leaderboard caches for 100+ players, and a granular `/mtwipe` admin command.

## What changed

### Bedrock
- Optional Floodgate detection with native Cumulus forms for the main menu, stats, fast travel, prestige confirmation, settings, leaderboards and help.
- 3.1.0: colour-coded category forms (Progression, Mines & Shop, Services), vanilla item/block icons on every button, per-mine icons, and automatic `lang-version` upgrades.
- English/French form files copied to `plugins/MiningTycoon/lang/`.
- Native Java chest-menu fallback when DeluxeMenus is missing.
- `/miningtycoon form` and `/miningtycoon bedrock` diagnostics.
- Shop/pets/armor remain DeluxeMenus chest GUIs (translated by Geyser); documented as a follow-up.

### Data safety
- Atomic player YAML writes with unknown-key preservation.
- 5-minute autosave, async AFK-data save, quit/shutdown save, corrupt-file quarantine.
- Level task only iterates online players.
- Admin level/prestige/multiplier changes save immediately.

### Bug fixes
- `/prestige confirm` now executes the rebirth.
- Boost items are consumed from the actual main-hand stack.
- Custom items use persistent IDs plus material/skull-texture validation, preventing renamed-item/CMD collisions.
- Menu item uses a new ID outside the pickaxe range; legacy items still work.
- Mining rewards/protection, AFK, region time and portals are scoped to `settings.world-name`.
- Creative-mode rewards disabled by default.
- Action bars use the legacy serializer instead of literal `§` components.
- Legacy `PlayerChatEvent` replaced by `AsyncChatEvent`.
- Starter-item retry tasks are bounded.

### Config/docs
- New keys: `settings.auto-save-minutes`, `settings.rewards-in-creative`, `settings.language`, `bedrock.*`.
- `/miningtycoon reload` reloads FastTP locations and the AFK threshold.
- README, plugin docs, changelog, audit, Bedrock report and release checklist updated.

## Testing

- `mvn clean package` — pass (Java 25, Paper 1.21.11 API).
- Local Paper 1.21.11 + Floodgate 2.2.5 startup — pass; `Floodgate Bedrock forms enabled.`
- Live Mining server startup — pass; no MiningTycoon exception.
- RCON: `/miningtycoon version`, `/bedrock`, `/reload`, `/top level`, `/form` — pass.
- `/miningtycoon save` — pass.
- Real Java/Bedrock player flows, phone/console/Windows form rendering and TPS measurement — **not tested**; see `RELEASE_CHECKLIST.md`.

## Risks

- Floodgate 2.2.5 itself does not boot on Paper 26.1.2; pin Paper 1.21.11 for now.
- Shop/pets/armor are not native Bedrock forms yet.
- Five rebirth portals are not tracked as one-time clears.
- AFK reward task still runs every tick; profile before 100+ players.
- `database.mysql` remains reserved/unimplemented.

## Rollback

The previous JAR and plugin folder/config/items/DeluxeMenus are backed up in `/home/xpaladiumyx/miningtycoon-3.3.0-deploy-20261209/backup/`. See `RELEASE_CHECKLIST.md` for the exact restore commands.

## Branch

`release-prep` only. Do not merge to `main` until the manual checklist is signed off.
