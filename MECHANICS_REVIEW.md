# MiningTycoon — Full Mechanics Review

**Version reviewed:** 2.1.1 (live Mining server), with a 2.1.3 P0-2 status note.  
**Scope:** progression, mines/zones, gear, economy, rebirth, AFK, community generators, boosts, Bedrock UI, data and performance.

> **Status 2.1.3:** the first P0-2 pass is live: polynomial level curve + compressed flat EXP item bonuses + one-time data migration. The old 1.057 curve table below is the historical diagnosis, not the current settings. Money bonuses/shop prices are unchanged and remain a P1 economy task.

---

## 1. The core loop today

```
Mine block → instant coins + EXP → buy pickaxe/armor/pets
      ↑                                      ↓
      └──────────── unlock zones ←── level up ──────┐
                                                     ↓
                                               rebirth portal
                                                     ↓
                                        reset level/coins, keep gear
                                        permanent EXP multiplier + rewards
```

The loop is clear and the content volume is already high:
- 5 zones, 40 mines
- 34 pickaxes
- 105 armor pieces (35 sets of 3)
- 37 pets
- 5 rebirth portals
- AFK zone, 5 community generators, global boosts

The problem is not “not enough content”. It is that **most of the current content is not reachable**, and the reward curve makes the rest trivial.

---

## 2. Critical finding — the level curve is effectively capped around 500

Current live settings:

- `settings.max-level: 2100`
- `settings.level-up-multiplier: 1.057`
- Best live pickaxe: `+120,000,000 EXP` per block
- Best live armor: `+1,600,000 EXP` per piece
- Best live pet: `+1,200,000 EXP`
- Approximate best-case per block: **126,000,000 EXP** (before boosts/VeinMiner)

Required cumulative EXP and blocks with that gear:

| Level | Cumulative EXP | Blocks at 126M/block | Time at 1 block/s |
|---:|---:|---:|---:|
| 100 | 4.2e5 | < 1 | instant |
| 200 | 1.1e8 | 1 | instant |
| 300 | 2.8e10 | 220 | ~4 min |
| 400 | 7.1e12 | 56,000 | ~15 h |
| 500 | 1.8e15 | 14.3M | ~165 days |
| 550 | 2.9e16 | 230M | ~7 years |
| 600 | 4.6e17 | 3.7B | ~116 years |
| 900 | 7.7e24 | 6.1e16 | effectively infinite |
| 1260 | 3.6e33 | 2.8e25 | effectively infinite |
| 2100 | 6.0e53 | 4.8e45 | effectively infinite |

Even with VeinMiner (up to 26 nearby blocks) and a 3× boost, the wall sits around **level 500–550**. Zones 19–40 (levels 510–2100), rebirths 3–5 (900/1260/2100) and most of the “endgame” shops are effectively **dead content**.

**Root cause:** flat gear bonuses grow much faster than the level requirement curve. A top pickaxe gives 7,400× the base EXP of the final mine. The curve is exponential in level, but rewards are mostly flat.

### Recommended fixes (choose one)

1. **Keep 500 as the real cap** and move the remaining 1,600 levels to a separate “account level” or seasonal track. Lowest risk.
2. **Rebalance the curve:** use a piecewise multiplier (for example 1.03 early, 1.015 mid, 1.01 late) and target ~100–200 hours for level 2100.
3. **Rebalance gear bonuses:** convert flat `expBonus`/`moneyBonus` into capped multipliers (for example pickaxe ×1.0–×3.0, armor ×1.0–×1.5, pet ×1.0–×1.5) and let base mine rewards scale by zone.
4. **Hybrid:** keep flat bonuses for low levels but cap effective gear bonus at `baseReward × N` per zone. This preserves item values without a full item rewrite.

Do not add 5 new zones before fixing this; they would be unreachable.

---

## 3. Critical finding — rebirth 1 can be farmed infinitely on live

Live 2.1.1 has **no per-portal completion tracking**. `PrestigeManager.performPrestige` only checks:
- the player is inside the portal,
- the level requirement.

A player can:
1. Enter rebirth 1 at level 140.
2. Rebirth (level 1, keep gear, +6% EXP).
3. Mine one block with high gear (level 140 requires only 3.9M cumulative EXP; a top pickaxe gives 126M).
4. Re-enter rebirth 1 and repeat.

This gives **infinite prestige points and EXP multipliers** with no cooldown or one-time lock. It also inflates area-gate prestige requirements.

The fix is already implemented on `feature/retention-2.2`:
- `PlayerData.completedRebirths`
- migration from the legacy prestige counter
- `prestige.one-time-portals: true`
- `/prestige` shows completed portals

**Recommendation:** deploy this fix to live before any public progression push.

---

## 4. Economy and shop balance

Current shop progression is coherent in price, but the stat curve is not:

| Tier | Pickaxe price | Pickaxe EXP/block | Armor price (top) | Pet price (top) |
|---|---:|---:|---:|---:|
| Starter | 10 | 0 | 500 | 300 |
| Mid | 375k | 1,656 | ~20M | 5M |
| High | 120B | 115M | ~10M | 100M |
| End | 3T | 120M | ~10M | 100M |

Problems:
- **Pickaxe is the only stat that matters.** Top armor/pet together add ~6M, while the top pickaxe alone adds 120M.
- **Armor and pets are too cheap** relative to pickaxes; players buy them once and never think about them.
- **No recurring coin sink.** After top gear, coins have no use; community generators/AFK keep printing money.
- **Zentium has no real sink.** Area gates require 0 Zentium in the live config; rebirth rewards hand out Zentium with nowhere to spend it.
- **DeluxeMenus is a separate balance file.** Shop prices, requirements and `items/*.yml` stats can drift; today they match, but nothing validates it.

Recommended:
- Add **set bonuses** and **pet levels/evolution** so armor/pets are choices, not one-time stat sticks.
- Add **recurring sinks**: pickaxe reforging, armor rerolls, pet food, mine passes, cosmetic trails.
- Add a **Zentium shop** (cosmetics, pet food, reroll tokens) and make area gates or endgame services use Zentium.
- Add a **config validator** that compares shop `giveitem` IDs and item YAML IDs at startup.

---

## 5. Content volume vs. content relevance

| Content | Count | Current problem | Fix |
|---|---:|---|---|
| Pickaxes | 34 | Linear upgrades; everyone converges on the same best pickaxe | Specializations, mastery, skins |
| Armor sets | 35 | Only best stats matter; no set bonuses | 2/3-piece bonuses, sidegrades, reforging |
| Pets | 37 | Only best EXP/coin pet matters | Pet levels, evolution, collection log |
| Mines | 40 | Zones 19–40 unreachable | Rebalance curve first; then add mastery |
| Rebirths | 5 | Only 1–2 reachable; portal 1 farmable | One-time completion, talents, rebirth-only mines |
| Boosts | 3 | Fine, but additive to already-broken rewards | Keep, but rebalance base rewards |

The fastest way to make existing content relevant is **horizontal progression**, not more vertical tiers.

---

## 6. Mechanic-by-mechanic review

### 6.1 Mining and VeinMiner (7/10)
- Good: instant respawn, no inventory clutter, client-side fake break.
- Issues: flat gear bonuses dominate; VeinMiner rewards do not apply Lucky/GodPick/boost/rebirth multiplier consistently; main block is not faked for other players.
- Ideas: unify reward formula, add a per-player break cooldown if abused, show combo/streak feedback.

### 6.2 Zones and mines (6/10)
- Good: 40 mines, WorldGuard gates, fast travel.
- Issues: most zones unreachable; fallback zone coords only cover 3 zones; WorldGuard region query runs on every block move.
- Ideas: zone mastery (stars), per-zone completion rewards, cache WG regions per chunk, add a “recommended level” display in fast travel.

### 6.3 Pickaxes (6.5/10)
- Good: many tiers, Tempo/VeinMiner/GodPick.
- Issues: pure linear stat upgrades; top pickaxe trivializes early zones.
- Ideas: Fortune vs Velocity branches, awakening +1..+5 with guaranteed materials, pickaxe mastery per pickaxe, cosmetic skins/trails.

### 6.4 Armor (6/10)
- Good: 35 sets, 3 pieces, data-driven.
- Issues: no set bonuses; only the highest EXP/coin pieces matter; armor prices are low.
- Ideas: 2-piece/3-piece bonuses, sidegrades (EXP vs coins vs utility), reforging, collection log, cosmetic trims.

### 6.5 Pets (6.5/10)
- Good: 37 pets, HDB heads, passive bonuses.
- Issues: only the best pet matters; no progression; no collection.
- Ideas: pet levels 1–10, evolution at 10, family bonuses, pet food sink, pet skins/auras.

### 6.6 Rebirth (5/10)
- Good: 5 portals, permanent multipliers, rewards.
- Issues: portal 1 farm exploit; only 2 portals reachable; no one-time completion on live.
- Ideas: deploy one-time completion; add rebirth talents; add rebirth-only mines; show a rebirth badge/prefix.

### 6.7 Economy (5.5/10)
- Good: Vault, shops, community generators, boosts.
- Issues: flat rewards inflate; no recurring sinks; Zentium unused; armor/pets underpriced.
- Ideas: recurring sinks, Zentium shop, dynamic taxes, bank/investment, prestige shop.

### 6.8 AFK and community generators (6/10)
- Good: passive income and group events.
- Issues: AFK task runs every tick; AFK zone hardcoded; generators are the main money source.
- Ideas: batch AFK rewards every 20 ticks, configurable AFK bounds, per-player generator cooldown UI, weekly generator leaderboard.

### 6.9 UI / Bedrock (8/10)
- Good: categorized Bedrock forms, icons, colours, native Java fallback.
- Issues: shop/pets/armor are chest GUIs via DeluxeMenus; native forms are a later project.
- Ideas: native shop/pets/armor forms, mobile onboarding, quick actions, loadouts.

### 6.10 Data / performance (7.5/10)
- Good: atomic saves, autosave, corrupt-file quarantine, PDC item identity.
- Issues: YAML-only, no schema version, no player names in data, `AFKRewardTask` every tick, leaderboard placeholders sort repeatedly, WG queries on every move.
- Ideas: add `data-version`, store last-known name, cache leaderboards for 5s, throttle WorldGuard queries, batch AFK rewards.

---

## 7. What I would add, in order

### P0 — fix before content
1. Deploy one-time rebirth completion (already on `feature/retention-2.2`).
2. Rebalance the level curve and/or gear bonuses so level 500–2100 is reachable.
3. Add a config validator for item/shop IDs, materials and portal worlds.
4. Add a `data-version` field before new migrations.

### P1 — make existing content meaningful (2.2)
5. **Daily contracts**: 3 rotating objectives (mine X, earn Y, complete a rebirth, use a generator).
6. **Mine mastery**: per-mine stars, small permanent bonuses, collection goal.
7. **Collection log**: blocks, pets, armor sets, pickaxes, mines.
8. **Pet levels/evolution**: feed duplicates/pet food, evolve at 10.
9. **Armor set bonuses**: 2-piece and 3-piece effects.
10. **Pickaxe mastery/specialization**: Fortune vs Velocity branches.
11. **Zentium shop and recurring sinks**.
12. **Leaderboard cache and WG query throttle**.

### P2 — content expansion (2.3)
13. 5 new zones (Deep Dark, Crystal, Storm, Frozen, Celestial).
14. 40–60 new mines with level bands that match the rebalanced curve.
15. 3 new rebirths (6–8) with unique cosmetics and rebirth-only mines.
16. 20+ new pets, 15 armor sets, 15 pickaxes.
17. Pet/armor set collection bonuses.
18. Seasonal leaderboards (monthly, cosmetic rewards).
19. Mining events: ore meteor, double-ore hour, world boss.
20. Teams/guilds and team mines (large, only after economy is stable).

### P3 — endgame and polish
21. Prestige talent tree (3 branches).
22. Seasonal battle pass (free track; no monetization).
23. Trading/auction house (only with strong anti-dupe checks).
24. Cosmetics: pickaxe trails, pet auras, chat prefixes.
25. Admin item editor and audit log.
26. Native Bedrock shop/pets/armor forms.
27. Mobile onboarding and quick actions.

---

## 8. Recommended target

**Do not add 5 new zones yet.** First:
1. Deploy one-time rebirth.
2. Rebalance the curve so level 500 is reachable in a reasonable time and 2100 is a long-term goal, not an impossible number.
3. Convert gear bonuses to capped multipliers or scale them by zone.
4. Add collection/mastery/contracts so the existing 40 mines, 35 sets and 37 pets have a purpose.

Then release **Expansion I** with 5 new zones. That order protects the economy and avoids adding unreachable content.

---

## 9. Quick wins (low effort, high impact)

- Add `/mt validate` that checks every shop `giveitem`/`givearmor`/`givepet` ID against item YAML.
- Add a “Completed” marker to rebirth portals (already on 2.2 branch).
- Add a 5-second cache for leaderboard placeholders.
- Add a `zone`/`recommended level` line to the fast-travel form and GUI.
- Add a “next upgrade” hint in the shop (what to buy next).
- Add a collection count to `/level` and the Bedrock stats form.
- Add a weekly “top miner” hologram/leaderboard.
- Add a `settings.rewards-in-creative` docs note.
- Add a config option to disable AFK rewards during server events.
