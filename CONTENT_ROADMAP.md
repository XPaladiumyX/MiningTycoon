# MiningTycoon — Long-Term Content Roadmap

**Current live content (2.1.1):** 5 zones, 40 mines, max level 2100, 5 rebirth portals, 34 pickaxes, 105 armor pieces (35 sets), 37 pets.

The goal is not “more of the same” but a longer progression with clear milestones, collection goals and reasons to return. No monetization is assumed.

---

## 1. Recommended target: 2.3 “Expansion I”

A single large content update that doubles the world without changing the core loop.

| Content | Now | Target 2.3 | Notes |
|---|---:|---:|---|
| Zones | 5 | 10 | 5 new zones after the current Nether/End/Royal tiers |
| Mines | 40 | 80–100 | 8–10 mines per new zone |
| Max level | 2100 | 3500 | New curve after level 2100 |
| Rebirth portals | 5 | 8 | Three new rebirths with new multipliers |
| Pickaxes | 34 | 50 | One progression line per new zone + 2 specializations |
| Armor sets | 35 | 50 | 15 new 3-piece sets, zone-themed |
| Pets | 37 | 60 | 23 new pets, including 5 “evolution” pets |
| Collection log | none | full | Blocks, pets, armor, pickaxes, mines |
| Daily contracts | none | 3/day | Mining/level/rebirth objectives |

### New zone themes

| Zone | Theme | Level band | New resource / hazard |
|---|---|---|---|
| 6 | Deep Dark / Sculk | 2100–2450 | Sculk, echo shards, darkness pockets |
| 7 | Amethyst / Crystal | 2450–2800 | Amethyst clusters, crystal geodes |
| 8 | Copper / Storm | 2800–3100 | Lightning rods, oxidized copper, storm events |
| 9 | Frozen / Ancient | 3100–3350 | Ice, packed ice, ancient debris variants |
| 10 | Celestial / Endgame | 3350–3500 | Custom end-game blocks, prestige-only mine |

Each zone should have:
- its own mine palette and 8–10 fast-travel points;
- one armor set, one pet family, one pickaxe line;
- one WorldGuard region and one rebirth portal;
- a unique ambient effect (sound/particles) and a short lore book.

---

## 2. Pets: 37 → 60

### New pet families

| Family | Count | Role |
|---|---:|---|
| Sculk pets | 5 | EXP while mining in deep zones |
| Crystal pets | 5 | Fortune/lucky-drop chance |
| Storm pets | 4 | Speed/haste after teleport |
| Frozen pets | 4 | Coin bonus and fall damage reduction |
| Celestial pets | 5 | Endgame multipliers and cosmetic aura |

### New pet systems
- **Pet levels:** feed duplicates or pet food to raise a pet from 1 to 10; bonus scales gradually.
- **Pet evolution:** 5 pets evolve at level 10 into a visually different head and a second bonus.
- **Pet collection:** account-wide log; collecting all pets in a family grants a small permanent bonus.
- **Pet cosmetics:** optional particle aura, no stat impact.

Balance rule: a level-10 pet should be roughly equal to the next tier’s level-1 pet, not stronger than a rebirth reward.

---

## 3. Armor: 35 → 50 sets

- 15 new 3-piece sets, one per new zone plus 5 sidegrades.
- **Set bonuses:** 2-piece and 3-piece effects (for example +5% EXP and +3% coins; 3-piece adds a small utility effect).
- **Reforging:** spend coins/Zentium to reroll one bonus line, with a cap to avoid infinite power creep.
- **Armor collection log:** collect a full set to unlock a cosmetic trim.
- Avoid a strict linear “next set is always better”; offer 2–3 sidegrades per tier so players choose.

Example new sets:
- Sculk Sense (EXP in deep zones)
- Crystal Guard (lucky drops)
- Stormrunner (movement/haste)
- Frozen Bulwark (coin + fall protection)
- Celestial Aegis (endgame all-round)

---

## 4. Pickaxes: 34 → 50

- One new pickaxe every 2–3 mines in each new zone.
- Two **specialization branches** at endgame:
  - **Fortune** (coins/lucky drops)
  - **Velocity** (haste/Tempo/VeinMiner)
- **Awakening:** +1 to +5 with guaranteed materials, not random failure.
- **Pickaxe mastery:** mine X blocks with a pickaxe to unlock a small passive; account-wide, not per-item.
- Keep the current Tempo/VeinMiner/GodPick lore upgrades for backward compatibility.

---

## 5. Levels, mines and rebirths

### Level curve

Current levels 1–2100 remain unchanged. Add:
- 2100–2450: zone 6
- 2450–2800: zone 7
- 2800–3100: zone 8
- 3100–3350: zone 9
- 3350–3500: zone 10

Do **not** rescale old levels; it would invalidate existing progress.

### Rebirths

Add three portals:
- Rebirth 6 at level 2450 (+16% EXP)
- Rebirth 7 at level 3100 (+18% EXP)
- Rebirth 8 at level 3500 (+20% EXP)

Each new rebirth should:
- unlock a new mine tier;
- grant a unique cosmetic (aura/prefix);
- add a permanent account milestone.

### One-time completion
The 2.2 branch already adds `completedRebirths` and `prestige.one-time-portals`. Use it for the new portals so each tier is a clear milestone.

---

## 6. Content that makes progression last

| System | Why it helps | Effort |
|---|---|---|
| **Collection log** | Gives goals beyond level 3500; tracks blocks, pets, armor, pickaxes, mines. | M |
| **Daily contracts** | 3 rotating objectives (mine X, earn Y, complete a rebirth); 10–20 min sessions. | M |
| **Mine mastery** | Per-mine counters and small permanent bonuses; rewards playing all 80–100 mines. | M |
| **Seasonal leaderboards** | Monthly reset of level/coins/rebirth points; cosmetic rewards only. | M |
| **Prestige talents** | 3 small branches after each rebirth; build variety. | L |
| **Rebirth-only mines** | A mine tier only accessible after N rebirths; strong endgame goal. | M |
| **Achievements** | One-off goals (first 1M coins, 1000 blocks, all pets). | S |
| **Museum/NPC** | Shows collection progress and lore; social hub. | M |

Recommended order: collection log → daily contracts → mine mastery → seasonal leaderboard → talents.

---

## 7. Economy and pacing rules

- Every new zone should add a **coin sink** (teleport fee, reforging, pet food, mine pass), not only rewards.
- New rewards should be balanced against the current highest pickaxe/armor/pet, not against level 1.
- Keep AFK rewards modest; active mining should always be better.
- Cap daily contract rewards to avoid botting.
- No pay-to-win and no monetization; cosmetics only if requested later.
- Add a `content-version` field to player data before large migrations.

### Suggested pacing

| Phase | Levels | Content |
|---|---|---|
| Early | 1–500 | Zones 1–3, first pets/armor, first rebirth |
| Mid | 500–1200 | Zones 4–5, set bonuses, daily contracts |
| Late | 1200–2100 | Zones 4–5 endgame, rebirth 3–5, collection log |
| Expansion | 2100–3500 | Zones 6–10, rebirth 6–8, pet evolution, mastery |
| Seasonal | 3500+ | Seasonal leaderboards, talents, cosmetics, collection completion |

---

## 8. Implementation phases

### 2.2 — retention foundation (selected)
- Admin player management (done on `feature/retention-2.2`).
- Rebirth completion (done on `feature/retention-2.2`).
- Daily contracts, onboarding, config validator (next).
- Bedrock onboarding/quick actions (next).

### 2.3 — Expansion I
- Zones 6–10, 40–60 new mines, level cap 3500, rebirths 6–8.
- 23 pets, 15 armor sets, 16 pickaxes.
- Collection log, pet evolution, set bonuses.
- AP: large content pass; requires world/region work and balance testing.

### 2.4 — Endgame
- Prestige talents, seasonal leaderboards, rebirth-only mines.
- Achievements, museum/NPC, cosmetic rewards.
- AP: systems and UI work.

---

## 9. What not to add

- No extra currency without a sink.
- No random “+1 fail” upgrade that can destroy paid/earned gear.
- No pet/armor tier that makes all previous content useless.
- No stat inflation without new mines and sinks.
- No pay-to-win.

---

## 10. Recommended next content bundle

**“Expansion I — Deep, Crystal, Storm, Frozen, Celestial”**

1. 5 zones + 50 mines.
2. Level cap 3500.
3. 3 new rebirths.
4. 23 pets (including 5 evolutions).
5. 15 armor sets with 2/3-piece bonuses.
6. 16 pickaxes with two endgame specializations.
7. Collection log + daily contracts.

This roughly doubles playtime without changing the core mining loop and keeps the existing 2.1.1 world intact.
