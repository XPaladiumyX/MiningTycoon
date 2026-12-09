# MiningTycoon — Bonus Feature Proposals (2.2+)

**Status:** proposals only. Nothing in this file is implemented in 2.1.0.

## Selection (2026-12-09)

- **2.2 priority:** retention bundle + J2 (Bedrock onboarding) + J3 (Bedrock quick actions).
- **Deferred to 2.3:** J1 (native shop/pets/armor forms) and K1 (in-game item editor).
- **Monetization:** none.
- **2.1.0:** controlled release; manual Java/Bedrock checklist still required.
- **Verified:** mining already auto-converts blocks to coins (no ore items to sell), so B1 is largely inherent. Rebirth completion tracking and the admin player-management screen were missing; they were added on `feature/retention-2.2` (not deployed to 2.1.0).

Legend: **S** = 1–3 days, **M** = 4–8 days, **L** = 2+ weeks (one developer, including tests).

## A. Progression

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| A1 | Rebirth completion tracking | (a) One-time clear per portal; (b) repeatable with escalating cost; (c) account-wide milestones | **(a)** | Pros: stops portal farming, gives clear goals. Cons: less repeatable content, needs migration for existing prestige counts. | M |
| A2 | Prestige talent tree | (a) 3 branches (mining/fortune/speed); (b) linear talent unlocks; (c) random talent cards | **(a)** | Pros: build variety and retention. Cons: balance work, new GUI/form. | L |
| A3 | Daily/weekly contracts | (a) 3 daily + 1 weekly; (b) weekly only; (c) rotating community goals | **(a)** | Pros: strong login loop. Cons: needs a contract engine and anti-AFK validation. | M |
| A4 | Zone mastery | (a) per-zone kill/mine counters; (b) mastery levels with rewards; (c) both | **(c)** | Pros: rewards exploring all 40 mines. Cons: data volume and UI. | M |
| A5 | Account-wide milestones | (a) total blocks/levels/prestige; (b) seasonal milestones; (c) both | **(a)** | Pros: long-term goals. Cons: can encourage botting; add validation. | S |

## B. Economy

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| B1 | Autosell | (a) toggle in menu/form; (b) autosell only selected ores; (c) autosell with tax | **(a)** | Pros: less inventory friction, especially on Bedrock. Cons: reduces shop visits and manual selling. | S |
| B2 | Dynamic market | (a) supply/demand per ore; (b) daily rotating prices; (c) fixed tax only | **(b)** | Pros: simple sink/source control. Cons: confusing without a price UI. | M |
| B3 | Coin sinks | (a) pickaxe repair/transmog; (b) mine teleport fees; (c) both | **(a)** | Pros: cosmetics + sink. Cons: cosmetic-only if not balanced. | S |
| B4 | Bank/investment | (a) daily interest with cap; (b) risk/reward mining bonds; (c) savings vault | **(a)** | Pros: sink and retention. Cons: inflation if uncapped. | M |
| B5 | Prestige shop | (a) permanent boosts; (b) cosmetic pickaxe trails; (c) both | **(c)** | Pros: gives rebirth points a use. Cons: pay-to-win risk if boosts are strong. | M |

## C. Mines and events

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| C1 | Random ore events | (a) one mine gets 2x ore for 10 min; (b) random block mutations; (c) both | **(a)** | Pros: movement between mines. Cons: needs announcements and region checks. | S |
| C2 | Deep cave expeditions | (a) timed instanced mine; (b) shared world event; (c) solo/team modes | **(a)** | Pros: high-intensity content. Cons: instance/reset logic. | L |
| C3 | Mine bosses | (a) block boss with phases; (b) NPC boss; (c) both | **(a)** | Pros: fits mining theme. Cons: AI/combat balance. | L |
| C4 | Personal mine | (a) rented private mine; (b) guild mine; (c) both | **(a)** | Pros: sink and status. Cons: world/region management. | L |
| C5 | Treasure maps | (a) random dig spots; (b) clue chain; (c) both | **(a)** | Pros: cheap variety. Cons: can be datamined; rotate coordinates. | S |

## D. Pickaxes and enchants

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| D1 | Enchant fusion | (a) combine two same-tier enchants; (b) sacrifice pickaxe for a random enchant; (c) both | **(a)** | Pros: uses duplicate gear. Cons: needs clear UI and anti-loss confirmation. | M |
| D2 | Awakening/ascension | (a) +1..+5 levels with success chance; (b) guaranteed grind; (c) both | **(b)** | Pros: predictable, less frustrating. Cons: less excitement. | M |
| D3 | Armor set bonuses | (a) full-set bonus; (b) 2/4-piece bonuses; (c) both | **(b)** | Pros: mix-and-match depth. Cons: balance matrix. | M |
| D4 | Cursed pickaxes | (a) high risk/high reward; (b) temporary curse; (c) both | **(a)** | Pros: interesting choices. Cons: can feel unfair; needs clear warnings. | S |
| D5 | Pickaxe skins/trails | (a) cosmetic skins; (b) particle trails; (c) both | **(c)** | Pros: monetization/cosmetic sink. Cons: resource pack or particle work. | M |

## E. Prestige

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| E1 | Rebirth talents | (a) 3 choices per rebirth; (b) one permanent perk per rebirth; (c) both | **(b)** | Pros: simpler than a full tree. Cons: less build variety. | M |
| E2 | Rebirth-only mines | (a) one new mine per rebirth; (b) scaling rebirth dimension; (c) both | **(a)** | Pros: clear reward. Cons: world/region setup. | M |
| E3 | Seasonal prestige leaderboard | (a) monthly reset; (b) quarterly; (c) permanent | **(a)** | Pros: recurring competition. Cons: needs season data archive. | M |

## F. Quests and events

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| F1 | NPC questline | (a) 10-step tutorial; (b) daily NPC quests; (c) both | **(a)** | Pros: onboarding. Cons: Citizens dependency and dialogue UI. | M |
| F2 | Weekly world boss | (a) mining golem; (b) ore dragon; (c) both | **(a)** | Pros: community event. Cons: combat and loot balance. | L |
| F3 | Mining rush | (a) 15-min double rewards; (b) block-breaking race; (c) both | **(a)** | Pros: cheap event. Cons: economy burst; cap rewards. | S |
| F4 | Community goal | (a) server-wide block goal; (b) per-zone goal; (c) both | **(a)** | Pros: social retention. Cons: needs progress display. | S |

## G. Social and teams

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| G1 | Teams/guilds | (a) 10-player teams; (b) guild levels/perks; (c) both | **(a)** | Pros: retention and social play. Cons: storage, invites, moderation. | L |
| G2 | Team mines | (a) shared private mine; (b) team boss; (c) both | **(a)** | Pros: reasons to team. Cons: instance/region work. | L |
| G3 | Trading | (a) direct trade GUI; (b) auction house; (c) both | **(b)** | Pros: player economy. Cons: dupes/scams and moderation. | L |

## H. Cosmetics

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| H1 | Pet skins | (a) alternate textures; (b) particles; (c) both | **(a)** | Pros: cosmetic monetization. Cons: HeadDatabase/resource pack dependency. | M |
| H2 | Pickaxe trails | (a) particle on break; (b) swing trail; (c) both | **(a)** | Pros: visible prestige. Cons: particle lag; limit effects. | S |
| H3 | Chat prefixes | (a) level prefix; (b) prestige prefix; (c) both | **(b)** | Pros: status. Cons: chat plugin integration. | S |

## I. Monetization

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| I1 | Cosmetic crates | (a) keys from playtime; (b) paid keys; (c) both | **(a)** | Pros: no pay-to-win. Cons: needs crate UI and rewards. | M |
| I2 | VIP mine pass | (a) cosmetic + QoL only; (b) extra mine slot; (c) both | **(a)** | Pros: avoids P2W. Cons: lower revenue. | M |
| I3 | Supporter pet | (a) cosmetic pet; (b) small QoL bonus; (c) both | **(a)** | Pros: safe monetization. Cons: must not outclass earned pets. | S |

## J. Bedrock UX

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| J1 | Native shop/pets/armor forms | (a) all three; (b) shop only; (c) pets/armor only | **(a)** | Pros: fully native Bedrock UX. Cons: must mirror DeluxeMenus pricing/requirements. | L |
| J2 | Mobile onboarding | (a) first-join form; (b) guided quest; (c) both | **(a)** | Pros: low effort, high clarity. Cons: not a full tutorial. | S |
| J3 | Bedrock quick actions | (a) autosell toggle; (b) quick teleport; (c) both | **(a)** | Pros: mobile-friendly. Cons: inventory/UI edge cases. | S |

## K. Admin and quality of life

| ID | Idea | Concrete options | Recommendation | Pros / cons | Effort |
|---|---|---|---|---|---|
| K1 | In-game item editor | (a) pickaxe/armor/pet editor; (b) full stat editor; (c) both | **(a)** | Pros: removes YAML friction. Cons: large GUI/form work and validation. | L |
| K2 | Admin audit log | (a) file log; (b) database log; (c) both | **(a)** | Pros: accountability. Cons: log rotation. | S |
| K3 | Config validator | (a) startup report; (b) `/mt validate`; (c) both | **(c)** | Pros: catches typos before launch. Cons: maintenance. | S |
| K4 | Leaderboard cache | (a) 5-second cache; (b) 30-second cache; (c) both types | **(a)** | Pros: less main-thread sorting. Cons: slightly stale data. | S |

---

## Recommended next-version bundles

1. **Retention bundle (recommended):** A1 + A3 + B1 + F1 + K3.
2. **Economy bundle:** B1 + B2 + B4 + B5 + I1.
3. **Bedrock bundle:** J1 + J2 + J3 + K1.
4. **Endgame bundle:** A2 + E1 + E2 + C2.

Use the question forms in the release message to choose one bundle and up to three individual features.
