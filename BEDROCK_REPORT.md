# MiningTycoon 3.2.0 — Bedrock Report

## 1. Environment

| Component | Version / state |
|---|---|
| Mining backend | Paper 1.21.11-128 |
| Java | OpenJDK 25.0.3 |
| Floodgate (backend) | 2.2.5-SNAPSHOT (b125-a772911) |
| Geyser (proxy) | 2.12.2-b1326 on the Velocity proxy |
| Floodgate prefix | `*` |
| MiningTycoon | 3.2.0 |

The backend does not run Geyser-Spigot; Bedrock connections are accepted by the proxy Geyser and forwarded to the backend, where Floodgate provides the Bedrock identity.

## 2. Compatibility matrix

| Area | Java | Bedrock (Geyser/Floodgate) | Notes |
|---|---|---|---|
| Join / data loading | ✅ | ✅ expected | Floodgate UUIDs are valid Java UUIDs; `PlayerData` is keyed by UUID. |
| Mining blocks / rewards | ✅ | ✅ expected | Server-side reward calculation is client-independent. |
| Custom pickaxes/armor/pets | ✅ | ✅ | Items are normal Java items; PDC identity is client-independent. Resource-pack custom models are Geyser-dependent; the plugin does not require a pack for function. |
| Main menu | DeluxeMenus chest GUI | ✅ native form | `/menu` detects Floodgate players; colour-coded categories cover progression, mines/shop and services, with icons on every button. |
| Fast travel | 54-slot chest GUI | ✅ native form | Paginated, locked mines show the level requirement; direct `/fasttp zone` still works. |
| Prestige | chest GUI + `/prestige confirm` | ✅ native form + modal | Portal position is still required; the modal calls the same server-side execution path. |
| Stats / level | chat + action bar | ✅ native form | Action-bar legacy codes fixed for all clients. |
| My Stats | chest GUI | ✅ native form | Complete progression, economy, gear, forge, pet, mastery and rank overview. |
| Settings (drop messages/sound) | commands | ✅ native form | Toggles persist in player data. |
| Leaderboard | `/mt top` chat | ✅ native form | Uses the same cached/offline data; PAPI not required for the form. |
| Shop / pets / armor | DeluxeMenus chest GUI | ⚠️ chest GUI through Geyser | Not yet native forms. Geyser translates container UIs; DeluxeMenus left-click actions work, but layout is denser than a form. |
| Admin GUI | chest GUI | ⚠️ chest GUI through Geyser | Admin-only; no native form. |
| Anvil/sign/book input | n/a | n/a | The plugin does not use these. |
| Boss bar / titles / sounds | ✅ | ✅ expected | Paper/Adventure + Geyser mapping; not manually verified on a device. |
| Offhand | n/a | n/a | Boost items require main hand; menu item works in either hand. |
| Custom fonts/glyphs | Unicode symbols | ✅/⚠️ | Symbols like ✦/⛁ are client-font dependent; forms use plain text where possible. |
| Mining speed / movement | vanilla | client-dependent | No plugin movement assumptions except zone pushback. |

Legend: ✅ implemented/tested at the code/startup level; ⚠️ works but is not the preferred UI; ❌ not implemented.

## 3. What was implemented

1. **Floodgate detection**
   - `BedrockSupport.isBedrock(Player)` calls `FloodgateApi#isFloodgatePlayer`.
   - If the API is unavailable, it falls back to the Floodgate UUID prefix (`00000000-0000-0000-0009-...`).
   - Floodgate is a soft dependency; the plugin starts without it.

2. **Native Cumulus forms**
   - `BedrockFormService` builds `SimpleForm` and `ModalForm` screens.
   - The main menu is split into three colour-coded categories (Progression, Mines & Shop, Services).
   - Buttons use vanilla Bedrock texture paths as icons (`textures/items/...`, `textures/blocks/...`).
   - Form text uses `§` colour codes from `lang/en.yml` and `lang/fr.yml`.
   - Forms use the Cumulus API shipped inside Floodgate 2.2.5 (Cumulus 1.1.2). The plugin compiles against that version as `provided` and does **not** shade it.
   - A form response is handled on the server thread and scheduled one tick later before opening the next form.

3. **Language**
   - `lang/en.yml` and `lang/fr.yml` are copied to `plugins/MiningTycoon/lang/` on first start.
   - `settings.language: en|fr|auto` selects the catalogue; `auto` follows the client locale for the form strings.

4. **Fallbacks**
   - If Floodgate is absent, Bedrock detection returns false and Java chest GUIs are used.
   - If DeluxeMenus is absent, `/menu` opens `NativeMenuGUI` (Java) instead of failing.
   - If a form send fails, the error is logged and the player remains in the normal command/chest UI path.

5. **Diagnostics**
   - `/miningtycoon bedrock` prints Floodgate presence and whether the sender is Bedrock.
   - `/miningtycoon form` opens the native main form for a Bedrock sender.

## 4. Test evidence

| Test | Result |
|---|---|
| Compile against Cumulus 1.1.2 + Floodgate API 2.2.5 | Pass |
| Local Paper 1.21.11 + Floodgate 2.2.5 startup | `Floodgate Bedrock forms enabled.` |
| Live Mining startup after deploy | `Floodgate Bedrock forms enabled.` |
| `/miningtycoon reload` / `bedrock` / `version` via RCON | Pass |
| Form send to a real Bedrock device | **Untested** — no device/client was available in this run |
| Phone / console / Windows UI layout | **Untested** — requires the checklist below |

No claim is made that the forms render correctly on a specific device until the manual checklist is completed.

## 5. Manual test checklist

### Phone (iOS/Android)

- [ ] Join through Geyser; verify the `*` prefix and that the player data loads.
- [ ] `/menu` opens the native form, not a chest GUI.
- [ ] Stats show level, EXP, prestige, rebirth points and multiplier.
- [ ] My Stats shows progression, economy, gear, forge cores, pets, mastery and ranks.
- [ ] Fast travel: page forward/back, locked mine shows “Locked - level N”, unlocked mine teleports.
- [ ] Prestige: walk into a portal; the form shows “Confirm prestige”; the modal executes and teleports to spawn.
- [ ] Settings toggles drop messages and level-up sound; reopen confirms the state.
- [ ] Leaderboard shows names/levels.
- [ ] Shop/Pets/Armor buttons open the DeluxeMenus chest GUI and purchases work.
- [ ] Mining a block updates the action bar and EXP bar.
- [ ] `/prestige confirm` works as a text command while inside a portal.
- [ ] Reconnect and verify data persisted (level, toggles, AFK time).

### Console (Xbox/PlayStation/Switch)

- [ ] `/menu` form navigation with controller only.
- [ ] Form button labels are readable at TV distance.
- [ ] Fast-travel pagination and locked-mine buttons do not trap the player.
- [ ] Modal confirm/cancel is reachable and cannot soft-lock.
- [ ] Shop/pets/armor chest GUI scrolling and left-click purchase work.
- [ ] No reliance on shift-click, drag, anvil or sign input.

### Windows (Bedrock)

- [ ] Same form navigation with mouse/keyboard.
- [ ] Form content wraps without clipping.
- [ ] `/menu` from the custom menu item works (left/right click).
- [ ] DeluxeMenus shop/pets/armor pages render and purchase correctly.
- [ ] `/fasttp zone <n>` and `/prestige confirm` work as text commands.

### Regression (Java)

- [ ] `/menu` still opens DeluxeMenus on Java.
- [ ] `/fasttp` still opens the 54-slot Java GUI.
- [ ] Prestige GUI and `/prestige confirm` still work.
- [ ] Action bars show colors, not literal `§` characters.
- [ ] Boost items are consumed once per activation.
- [ ] No `SignedVelocity` legacy-chat warning from MiningTycoon.

## 6. Known Bedrock limitations

- Shop, pets and armor are still DeluxeMenus chest GUIs, not native forms. They are playable through Geyser but are not as clean as the native forms.
- The admin item editor remains a Java chest GUI.
- Form strings are English/French only.
- Floodgate 2.2.5 does not boot on Paper 26.1.2 at the time of testing; pin Paper 1.21.11 until Floodgate publishes a compatible build.
- Custom resource-pack models are not required for gameplay, but Bedrock clients will not see Java-only custom model data unless a Bedrock-compatible pack is supplied.
