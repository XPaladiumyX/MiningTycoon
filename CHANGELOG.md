# Changelog

## 2.2.0-SNAPSHOT (unreleased)

- Added a functional admin player-management screen (levels, prestige, staff mode, teleport) instead of a dead “Click to manage player” entry.
- Added per-player rebirth completion tracking (`completedRebirths`) with migration from the legacy prestige counter.
- Added `prestige.one-time-portals` (default true): a portal can only be completed once per player.
- `/prestige` now marks completed rebirths.
- Selected for 2.2: retention bundle (contracts, onboarding, config validator) plus Bedrock onboarding/quick actions. Not implemented yet.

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
