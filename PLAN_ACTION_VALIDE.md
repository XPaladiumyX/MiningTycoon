# MiningTycoon — Plan d’action validé

**Date :** 9 décembre 2026  
**Statut :** validé par XPaladiumyX  
**Version live :** 3.4.1  
**Branche release :** `release-prep`  
**Branche 2.2 :** `feature/retention-2.2`

---

## 1. Résumé exécutif

Le jeu a déjà beaucoup de contenu : 5 zones, 40 mines, 35 pickaxes, 87 pièces d’armure (29 sets), 31 pets, 5 rebirths, AFK, générateurs communautaires et boosts.

Le problème n’est pas le volume, mais **l’accessibilité et la pertinence** :

1. la courbe de niveaux bloque la progression vers le niveau 500 ;
2. le rebirth 1 est farmable à l’infini sur le live ;
3. les bonus plats des items rendent l’armure et les pets négligeables ;
4. l’économie n’a pas de sinks récurrents ;
5. les zones 19–40 et les rebirths 3–5 sont quasiment inaccessibles.

**Décision validée :** corriger d’abord la progression et le rebirth, puis ajouter le contenu.

---

## 2. Décisions validées

| Sujet | Décision |
|---|---|
| Rebirth one-time | Oui, déployer la correction déjà codée |
| Niveau max | Garder 2100, mais rebalancer la courbe |
| Bonus d’items | Passer à des multiplicateurs plafonnés / bonus scalés |
| Monétisation | Aucune |
| Nouvelles zones | Après stabilisation de la courbe |
| Bedrock shop/pets/armor | Forms natives prévues en 2.3 |
| Contenu long terme | Collection, mastery, contrats, sets, pets, saisons |
| Ordre | P0 → P1 → P2 → P3 |

---

## 3. Diagnostic chiffré

### 3.1 Mur de progression

Configuration actuelle :
- `max-level: 2100`
- `level-up-multiplier: 1.057`
- meilleure pickaxe live : **+120 000 000 EXP/bloc**
- meilleure armure : +1,6 M/piece
- meilleur pet : +1,2 M
- total ~**126 M EXP/bloc**

| Niveau | EXP cumulée | Blocs à 126M/bloc | Temps à 1 bloc/s |
|---:|---:|---:|---:|
| 400 | 7,1e12 | 56 000 | ~15 h |
| 500 | 1,8e15 | 14,3 M | ~165 jours |
| 550 | 2,9e16 | 230 M | ~7 ans |
| 600 | 4,6e17 | 3,7 Md | ~116 ans |
| 900 | 7,7e24 | 6,1e16 | impossible |
| 1260 | 3,6e33 | 2,8e25 | impossible |
| 2100 | 6,0e53 | 4,8e45 | impossible |

Conclusion : sans rebalance, les zones 19–40 et les rebirths 3–5 sont du contenu mort.

### 3.2 Rebirth farm

Sur le live 2.1.1, le rebirth 1 n’a pas de verrou de complétion.

Un joueur peut :
1. rebirth au niveau 140 ;
2. remonter au niveau 140 en un bloc avec une bonne pickaxe ;
3. refaire le rebirth 1 ;
4. répéter pour un multiplicateur EXP et des points infinis.

La correction existe déjà sur `feature/retention-2.2` :
- `completedRebirths`
- migration depuis l’ancien compteur
- `prestige.one-time-portals: true`
- affichage `✔ completed`

### 3.3 Économie

- La pickaxe représente environ 95 % de la puissance.
- L’armure et les pets sont trop bon marché et vite négligés.
- Après la meilleure pickaxe, les coins ne servent plus à rien.
- Le Zentium n’a pas de sink.
- Les générateurs et l’AFK impriment de l’argent sans dépense récurrente.

---

## 4. Priorités

### P0 — À faire avant tout nouveau contenu

| ID | Tâche | Pourquoi | Critère d’acceptation | Effort |
|---|---|---|---|---|
| P0-1 | Déployer le rebirth one-time | Empêche le farm infini | Un portail ne peut être validé qu’une fois ; migration des joueurs existants | S |
| P0-2 | Rebalancer la courbe XP et les bonus d’items | Rendre 500–2100 jouable | Niveau 500 atteignable en temps raisonnable ; 2100 objectif long ; plus de contenu mort | L |
| P0-3 | Ajouter `/mt validate` | Éviter les IDs shop/items incohérents | Tous les `giveitem`/`givearmor`/`givepet` sont vérifiés au démarrage | S |
| P0-4 | Ajouter `data-version` | Sécuriser les migrations | Les fichiers joueurs ont une version et une migration explicite | S |

**Choix recommandé pour P0-2 :**
- courbe par paliers (early plus rapide, late plus lent) ;
- bonus d’items convertis en multiplicateurs plafonnés ;
- ou bonus plats scalés par zone avec un plafond `baseReward × N` ;
- objectif : niveau 500 en ~30–50 h, niveau 2100 en ~250–400 h avec le stuff endgame.

### P1 — Rendre le contenu existant pertinent (2.2)

| ID | Tâche | Pourquoi | Effort |
|---|---|---|---|
| P1-1 | Collection log | Donner un objectif aux 40 mines, 37 pets, 35 sets, 34 pickaxes | M |
| P1-2 | Mine mastery | Faire jouer toutes les mines, pas seulement la meilleure | M |
| P1-3 | Contrats quotidiens | Boucle de connexion de 10–20 min | M |
| P1-4 | Niveaux de pets + évolution | Les pets deviennent une progression, pas un statique | M |
| P1-5 | Bonus de set d’armure 2/3 pièces | Les 35 sets deviennent des choix | M |
| P1-6 | Spécialisation pickaxe (Fortune/Velocity) | Plusieurs builds au lieu d’une seule meilleure pickaxe | M |
| P1-7 | Sink Zentium | Donner une utilité à la monnaie premium | S |
| P1-8 | Perfs : AFK batch, cache WG, cache leaderboard | Tenir 100+ joueurs | M |

### P2 — Extension de contenu (2.3)

| ID | Contenu | Détail |
|---|---|---|
| P2-1 | 5 nouvelles zones | Deep Dark, Crystal, Storm, Frozen, Celestial |
| P2-2 | 40–60 nouvelles mines | 8–10 mines par zone |
| P2-3 | 3 nouveaux rebirths | Niveaux 6–8, multiplicateurs + cosmétiques |
| P2-4 | 20+ pets | Familles par zone, évolutions |
| P2-5 | 15 sets d’armure | Bonus 2/3 pièces |
| P2-6 | 15 pickaxes | Branches endgame |
| P2-7 | Classements saisonniers | Reset mensuel, récompenses cosmétiques |
| P2-8 | Événements | Météore, double-ore, boss de mine |
| P2-9 | Teams/guilds | Mines de groupe, progression sociale |

### P3 — Endgame et polish

| ID | Tâche |
|---|---|
| P3-1 | Arbre de talents de prestige |
| P3-2 | Battle pass gratuit (sans monétisation) |
| P3-3 | Trading / auction house avec anti-dupe |
| P3-4 | Cosmétiques : trails, auras de pets, préfixes |
| P3-5 | Éditeur d’items admin + audit log |
| P3-6 | Forms Bedrock natives shop/pets/armor |
| P3-7 | Onboarding mobile et actions rapides |

---

## 5. Objectif de progression recommandé

| Palier | Objectif de temps | Objectif de contenu |
|---|---:|---|
| Niveau 100 | 15–30 min | Zones 1–3 |
| Niveau 300 | 2–4 h | Zones 4–6 |
| Niveau 500 | 30–50 h | Zones 7–10, rebirths 1–2 |
| Niveau 1000 | 100–160 h | Zones 11–20, rebirths 3–4 |
| Niveau 1500 | 200–280 h | Zones 21–30 |
| Niveau 2100 | 300–450 h | Zones 31–40, rebirth 5 |

Ces chiffres sont des cibles de design ; ils seront affinés avec une simulation avant modification.

---

## 6. Ordre d’exécution

1. **Déployer P0-1** : rebirth one-time sur le live.
2. **Simuler et rebalancer P0-2** : courbe + bonus d’items.
3. **Ajouter P0-3/P0-4** : validateur et data-version.
4. **Développer P1** : collection, mastery, contrats, pets, sets, spécialisations.
5. **Tester 2.2** en conditions réelles.
6. **Développer P2** : 5 zones, mines, rebirths, pets/armures/pickaxes.
7. **P3** : endgame, social, cosmétiques, admin, Bedrock natif.

---

## 7. Déjà fait

- 2.1.1 live : forms Bedrock catégorisées, icônes, couleurs.
- Boutons Shop/Pets/Armor corrigés via `dm open`.
- Icônes deepslate/barrier/compass/dyes corrigées.
- Sauvegardes atomiques + autosave.
- Identité PDC des items custom.
- `/prestige confirm`.
- Permissions admin allowlist.
- 2.1.2 live : rebirth one-time + migration `completedRebirths`.
- 2.1.3 live : courbe XP polynomiale + compression des bonus EXP d’items.
- 2.1.4 live : blocs de remplissage sans bonus + fatigue de zone + anti-farm pierre/VeinMiner.
- 2.1.5 live : `/miningtycoon validate`, validation au démarrage, data-version explicite et backups pré-migration.
- 2.2.0 live : Collection Log (mines, pickaxes, sets d’armure, pets).
- 2.2.1 live : leaderboards toutes catégories Java/Bedrock, icônes Bedrock corrigées, collection anglaise.
- 2.2.2 live : pages leaderboard, têtes joueurs Java, Zentium actuel, playtime, titres courts.
- 2.2.3 live : correction du bouton Back des leaderboards Java.
- 2.3.0 live : Mine Mastery, 5 paliers par mine, bonus global, GUI et formulaire Bedrock.
- 2.3.1 live : message de chat anglais à chaque palier de mastery débloqué.
- 2.4.0 live : contrats quotidiens, 3 objectifs par jour, récompenses EXP et coins, bonus journalier.
- 2.4.1 live : polish des contrats quotidiens Java et Bedrock.
- 2.4.2 live : mise à l’échelle des objectifs et récompenses des contrats avec la progression et la richesse.
- 2.5.0 live : niveaux de pets, 4 stades d’évolution, bonus croissants, GUI et formulaire Bedrock.
- 2.5.1 live : polish des pets, lore dynamique et messages d’évolution enrichis.
- 2.6.0 live : progression des pets stockée sur l’item pour le trade et l’auction house, migration des anciens niveaux.
- 2.6.1 live : vérification et rafraîchissement trade des pioches et armures.
- 2.7.0 live : bonus de sets d’armure 2 et 3 pièces, rôles Fortune, Greed, Haste et Lucky.
- 2.8.0 live : spécialisations de pioche Fortune et Velocity, stockées sur l’item.
- 2.8.1 live : synergies additives avec les enchants, Lucky Miner IV/V corrigé, atelier de pioche.
- 2.8.2 live : sélecteur de pioche dans l’atelier, plus besoin de tenir la pioche en main.
- 2.8.3 live : icône Bedrock du bouton Change pickaxe corrigée.
- 2.8.4 live : couleurs et icônes uniques pour les catégories Bedrock.
- 2.9.0 live : boutique Zentium avec améliorations permanentes.
- 2.9.1 live : sauvegarde immédiate des achats Zentium.
- 2.9.2 live : polish du GUI Zentium Shop, titre et textes ajustés.
- 3.0.0 live : fragments de renaissance, Rebirth Forge, Ascendant Pickaxe et Rebirth Cores.
- 3.0.1 live : validation du nouvel item crafté.
- 3.0.2 live : libellé Java du menu Zentium Shop corrigé.
- 3.1.0 live : My Stats Java et Bedrock, bonus des Rebirth Cores visibles.
- 3.2.0 live : P1-8 perfs, AFK batch, cache WorldGuard et cache leaderboards.
- 3.2.1 live : TP de la zone AFK à chaque tick, récompenses toujours groupées par seconde.
- 3.3.0 live : commande de wipe granulaire des stats joueur.
- 3.3.1 live : correction du wipe playtime et des données PlayTimes.
- 3.4.0 live : forms Bedrock natives shop, pets et armor.
- 3.4.1 live : nettoyage des pages cachées armor5/pets3 et Infinity Tier dans le form Bedrock.
- `feature/retention-2.2` : admin player management (pas encore live).

---

## 8. Checklist de validation

- [x] P0-1 rebirth one-time déployé et testé
- [x] P0-2 première passe déployée (2.1.3), à valider en jeu
- [x] P0-3 validateur opérationnel (`/mt validate` + démarrage)
- [x] P0-4 data-version et migration explicite en place
- [x] P1-1 collection log
- [x] P1-2 mine mastery
- [x] P1-3 contrats quotidiens
- [x] P1-4 pets niveaux/évolution
- [x] P1-5 bonus de sets
- [x] P1-6 spécialisations pickaxe
- [x] P1-7 sink Zentium
- [x] P1-8 perfs validées (100 bots locaux, TPS 20)
- [ ] P2 extension 5 zones
- [x] P3-6 forms Bedrock shop/pets/armor
- [ ] P3 endgame

---

## 9. Fichiers de référence

- `MECHANICS_REVIEW.md` — analyse complète
- `CONTENT_ROADMAP.md` — roadmap de contenu
- `AUDIT_REPORT.md` — audit technique
- `BEDROCK_REPORT.md` — compatibilité Bedrock
- `RELEASE_CHECKLIST.md` — checklist de release
- `FEATURE_PROPOSALS.md` — 32 idées bonus

---

**Validé par :** XPaladiumyX  
**Prochaine action immédiate :** valider en jeu le ressenti de la courbe 2.1.3, puis ajuster coefficient/compression si besoin.
