# HexPiece: handoff at 5.5.7 (the owner's Progression list, phase 1: levels, attributes, the Masteries page, the health bar), then phase 2 (the quests) (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.7). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.5.6.md, next-ai-5.5.5.md, next-ai-5.5.4.md, next-ai-5.5.3.md and next-ai-5.5.2.md (whole: their rules and
  questions stand),
  next-ai-5.5.1.md, next-ai-5.5.0.md, next-ai-5.4.9.md.
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions), **docs/handoff/owner-requests-progression.md (the owner's list now
  being built) and docs/handoff/progression-plan.md (its phases, in order)**.
- Before any ship work: next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **Every standing rule of next-ai-5.5.3.md
stands** (the owner's words, the Efficiency Protocol, the renders rule, the weekly usage, the wake-ups, first person cancelled, no old
worlds, one Fruit card and one Style card).

**THE ORDER, FROM HERE:**
1. Check 5.5.7's runs are green (if not, fix that first).
2. **The owner's Progression list, phase 2 onward** (docs/handoff/progression-plan.md: phase 2 the quest framework and the Quests tab,
   3 daily quests, 4 the progression quests that gate each Haki, 5 faction, island and long-term quests, 6 timed world events, 7 the
   one /hp, 8 the sea weakness only fully under water). Ask the waiting questions once along the way, carry on with the defaults.
3. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.5 | crews | check |
| 5.5.6 | the ships' lights at night: half the pieces, cut once | check |
| 5.5.7 | Progression phase 1: levels, attributes, the Masteries page, the health bar | this push: check |

## 1. What 5.5.7 made (release notes 5.5.7)

- **progress/Attribute** (the eight, by ordinal: never reorder), **progress/ProgressRules** (pure: toNext = base + linear l + square l^2,
  total, points = level - 1 (never from quests), gain (rolls over, stops at maxLevel), each attribute's effect as most (1 - e^(-p/scale)),
  effect() lines, SOUND "piece.level_up" (sounds.json: minecraft:entity.player.levelup)), **progress/ProgressConfig** (every number;
  read(MiniJson) clamps and ignores unknowns, write() the file; keys Z0 X5 C10 V20 B30 N40 M50, awakening 50 (a move named "Awaken..."),
  moves per fruit and name; xp per deed), **progress/Mine** (the client's copy), **progress/FruitUnlocks** (PiecePatch trampolines the
  original's FruitData.unlocked to it: Fruit points against ProgressConfig.fruitPoints; op mode opens all; a creature keeps its mastery).
- **server/ProgressServer**: the player's Progress tag (Level, Xp, Spent[8], Foods), award (level-ups told with the chime, sync),
  spend (C2SProgress), setLevel, respec, apply (MAX_HEALTH, KNOCKBACK_RESISTANCE and LUCK modifiers by fixed UUIDs, again on login,
  respawn and a new dimension), hurt (LivingHurtEvent LOW: dealt x fruit (FruitData.active) or combat (x armament when coated); taken x
  (1 - endurance) x (1 - guard when coated)), tick (Armament's durability: part of each tick's spent Haki energy given back while coated),
  died (kill XP: health x per_health x factor, a sea beast fixed, capped; a player's same victim not again for 10 minutes; never a
  crewmate), sunk (FleetShip.damage; never one's own or one's crew's ship; another player's once in 10 minutes), repaired
  (FleetServer.repair, with Expertise's speed (Mending.ready with a speed) and yield), treasure (BuriedChest), robbery (RobberyServer),
  smelted/crafted (edible: XP, more for a food never made; the Foods list kept for the cooking quests), fished (ItemFishedEvent). The
  config is read from config/hexpiece-progression.json (the game's working folder) as the first player logs in (ensure), again after
  the server stops; sent to each client as they log in (syncAll).
- Visual in ObservationServer (chance + dodge, capped 95%; catching(); sense range + senseRange), Conqueror's in ConquerorRelease
  (range(player) on apply's and forceMax's radius; the Release's stun x conquerorStun) and ConquerorGust (range, push x pressure, its
  stun x conquerorStun per body), Expertise on ships' stoves (Stove.speed, FleetShip.cookSpeed from her captain each second).
- **network/S2CProgress** (64: level, xp, spent, the config's text or "") and **C2SProgress** (65); PROTOCOL 53.
- **ui/MasteriesView** (the log's first page, "Masteries", in place of the overview: LogbookView.OVERVIEW kept as its index; Data carries
  progress): level, XP bar, free points, the eight rows with + (Shift: five), the picked one's detail (now and one more, +1 +5, Fruit's
  key ladder with the fruit page's moves), nothing picked: the old overview's lines (glance). client/LogbookScreen: attr:/plus:/spend:,
  up and down. client/LogbookData.progress(); the fruit page and the HUD's locks by Fruit points ("Fruit 10").
- **ui/HealthBarView + client/HealthBar**: VanillaGuiOverlay.PLAYER_HEALTH cancelled in RenderGuiOverlayEvent.Pre, the left column's
  height noted there (ForgeGui.leftHeight) and raised a row; the bar drawn by HexPiece's own overlay ("hexpiece_health", above all) at
  that place: 81 x 9 (a gold level chip as wide as its digits, red/green/black, absorption band, the numbers in the game's font, a flash
  on a blow, a pulse at a quarter); client/soru/SoulBar seated on it. Not drawn in creative, spectator or with F1.
- /hp level, xp, respec (operators).
- Proofs: PlayerList.m_11314_ (5.5.5), Attributes.f_22286_ LUCK, Screen.m_96638_ hasShiftDown,
  VanillaGuiOverlay.PLAYER_HEALTH, ForgeGui.leftHeight, PlayerEvent$ItemSmeltedEvent(getSmelting), ItemFishedEvent.
- Tests: ProgressTests (levels, effects, config, keys, the page's boxes at four sizes, the bar's bounds, the wiring).
- Renders (judged, SENT): docs/images/masteries-5.5.7.png (the Fruit attribute picked, nothing picked, the health bar's states).

## 2. Defects I named and left

- Only the owner can see it in game: the health bar's place with armour and the soul bar, the level-up chime, the config file.
- Damage is classed as fruit or combat by whether the player's fruit powers are on (FruitData.active), not by the move: a style move
  with the fruit's powers on counts as fruit.
- The Expertise cooking speed works on the ship's own stoves (their captain's); a vanilla furnace has no owner to read.
- Ryou's own strength rides Armament's multiplier only through the coat's flag (armamentOn).
- next-ai-5.5.6.md section 2 and before stand.

## 3. NEXT: phase 2, the quests (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions 44 to 49 (next-ai-5.5.3.md), 50 and 51
(next-ai-5.5.4.md), 52 to 54 (next-ai-5.5.5.md, repeated here), and:
55. (5.5.7) The attributes' strengths (Vitality +2 health a point; the most each gives: Endurance half the damage, Combat double,
    Fruit +80%, Visual +25% dodge, Conqueror's +60% range and +80% stun) and the XP curve (6,500 to level 25, 5.7 million to 350).
    Stronger, weaker? Default: as is (all in config/hexpiece-progression.json).
56. (5.5.7) N needs 40 Fruit points (the owner named Z X C V B and the Awakening only). Default: 40.
52. (5.5.5) A crew is one side only (pirates with pirates, Marines with Marines). Mixed crews? Default: one side.
53. (5.5.5) Crewmates can never hurt one another, nor each other's ships, and the Conqueror's Haki passes them by (no sparring). A
    sparring switch? Default: as is.
54. (5.5.5) Crews are run from a fourth page of the log (P). The owner's Progression list makes P two tabs (Masteries, Quests): the crew
    page moves to a third tab there, or to the ship's hammer? Default: a third tab.
