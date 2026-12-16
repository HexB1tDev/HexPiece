# THE WILL OF BATTLE: Stage 1, the combat audit

The baseline is commit 04f918c2 (6.2.4). This records how HexPiece's input, damage and crowd-control pipelines actually ran before the
Will of Battle (traced through the code, the original jar's bytecode and the patch), what was duplicated or in conflict, and what
Stages 2 to 4 changed. The clash pipeline (clash/*, server/Clashes, ClashBoard, ConquerorClash, haki/ConquerorClashRules) belongs to
Stages 5 and 6 and is only referred to here.

## 1. Input pipeline (before)

- Keys: the seven move keys `PieceKeys.SPECIAL_A/B, EXTRA_C/V/B, FRUIT_N/M` (Z X C V B N M), R (`HakiKeys.ARMAMENT`, the preset tap and
  the powers hold, client/CombatMode), J (`PieceKeys.ARMAMENT`), G, H, P. The original's fruit slots on Z X C V B (`HakiKeys.SLOT_6, MODE,
  SLOT_7, SLOT_8, STAR_GUN`) are hidden from Controls and follow the move key on the same letter (client/KeyLayout.twins).
- Preset: `CombatMode.on()` is the Style preset. A fighting style reads its keys in client/StyleInput only while it is on; a kit fruit's
  keys (the original's `FruitKeys.tick/interact` and `QuickKeys.press`, redirected by PiecePatch to `PieceHooks.fruitKeysActive`) only
  while it is off. The Gomu fruit's moves are the original's GearKeys in its server-side Devil Fruit mode.
- Server: `C2SCombat` sets `StyleServer.State.combat`; a style press, an Iron Fist hold and a sword input are refused without it;
  combat off forgets Iron Fist's, Six Powers' and Black Leg's holds, interrupts the move and stops the sword (`StyleServer.combat`).
  The original's `FruitServer.action` hands every fruit input (kind 0 key down, 1 key up, 2 M1, 3 M2 down, 4 M2 up) to the kit; it
  never looks at the style.
- Problems found: R tapped mid-charge made StyleInput stop reading the held key, which sent its release at once (a charge thrown early,
  never stuck); nothing stopped a style move and a fruit move from running in the same body at once, because each side only knew its own
  busy state (each kit's `busy(State, now)`, `StyleServer.busy`, `IronFist.busyUntil`, `SixPowers.busy`, the sword's state).

## 2. Damage pipeline (before)

A hit on a living body (`LivingEntity.hurt`), in Forge's order, with every handler that changes it:

| Stage | Handler (priority) | What it does |
|---|---|---|
| LivingAttackEvent | original `HakiEvents.danger` (HIGHEST), `FruitServer.attacked` (HIGH: fruit immunities, logia), `ObservationServer.attacked` (HIGH: the Visual Haki dodge), `GearEvents.dodge`, `CrewServer.attacked` (crewmates), `StyleServer.dodge` (Paper Art), `HieFreeze.freezeAttack`, `SoruMoves`, `HoroMoves.spirit`, `NoroSlow.blow`, `Gloom.miss`, `Finishers.attack`, `ConquerorClash.attacked` | cancel the hit |
| LivingHurtEvent HIGHEST | original `HakiEvents.hurt` | a coated attacker (any damage it causes, fruit beams and blasts included) adds `HakiRank.armamentDamage() + mastery/240` and, with Ryou (the original's ACoC flag), `3 + conquerorMastery/180`; a coated player target multiplies by `1 - HakiRank.armamentReduction()` |
| LivingHurtEvent NORMAL | `StyleServer.hurt` (Iron Body x0.2, from every direction), `Lesser.hurt` (Kiro, Sube, Bane, Bomu, Beri bodies), original `GearEvents.giganteStrength` (Gigante x2.2 dealt), `HieFreeze.freezeHurt`, `IslandEventServer.spare`, `WantedServer.wantedHurt` | the fruits' and styles' own |
| LivingHurtEvent LOW | `ProgressServer.hurt` | attacker: x `fruit(points)` (1 to 10) when `FruitData.active` (fruit owned and powers on), else x `combat(points)` (1 to 5) and, coated, x `armament(points)` (1 to 5); target: / `toughness(Vitality)` (1 to 10), x `1 - reduction(Endurance)` (to 0.4), coated x `1 - guard(Armament)` (to 0.6) |
| LivingHurtEvent LOWEST | `WorldEvents.hurt` | scoring only |
| (the game) | armour, enchantment protection, absorption | |
| LivingDamageEvent | original `absoluteObservationDamage` (HIGHEST), `GearEvents.damaged` (rubber body, Gigante x0.55 taken), `lethalLastStand` (LOWEST) | |

Damage sources: almost every HexPiece move hurts with `StyleCombat.of(player)` (the game's `playerAttack(player)`), style and fruit
alike (so a hit never said where it came from). Summons hurt as themselves (`mobAttack(homie)`); a ship's cannonball blows up as a plain
entity (no causing player); burning and chill have no causing entity at all.

### Duplicated and runaway multipliers found

1. **Armament offense, three times over.** The original's flat add (scaled by Armament mastery, which reads the ARMAMENT attribute
   since 5.7.0, server/OnePower), then `ProgressRules.armament` (x1 to x5 from the same points), then the moves' own Haki variants (21
   sites: IronFist x12 such as `ryou ? 26 : 20`, `armament(player) ? 8 : 6.5`; GunShots x2, GunRules.damage(gun, haki); ItoMoves x2
   (coated x1.25); PhoenixMoves (coated x1.25); MochiMoves; MaserServer; GuraUltimate; SwordServer; Rankyaku.damage(charge, haki)). A
   Ryou-coated Iron Fist blow with Combat and Armament at their caps could reach (26 + 19) x 5 x 5 = about 1,100 from a 20-damage move
   (the original's add at full mastery is about 10 for Armament and 8.6 more for its ACoC, which HexPiece calls Ryou).
2. **Armament defense, twice.** The original's `armamentReduction` and `ProgressRules.guard` from the same points.
3. **Combat progression, twice for style blows.** `PieceRules.masteryDamage` (x1 to x1.6 from the style mastery, which reads the COMBAT
   attribute) in `StyleCombat.land`, then `ProgressRules.combat` (x1 to x5).
4. **Fruit progression.** `ProgressRules.fruit` reaches x10 ("ridiculous at 5,000" by design, for PvE).
5. **A fruit eater's style blows count Fruit points, not Combat points**, and never get Armament's progression multiplier:
   `FruitData.active` is "owns a fruit with its powers on", whatever the preset. PvE still works this way (kept: changing it would change
   PvE damage); the PvP layer classifies each hit instead (below). For the lead to decide whether PvE should follow.
6. **Defensive stacking.** Toughness x10, Endurance 60%, Armament's guard 40% and the original's guard multiply to over 41 times at the
   caps, before armour (up to 80%) and Protection (up to 80% more): near-total immunity in PvP.
7. **Health.** Vitality's 1,000 extra health makes a veteran 51 times a newcomer's health, on top of all the above.
8. Conqueror's lightning on moves is visual only (POINT ONE): it gave no damage, and still gives none.

By the PvE numbers, a newcomer needs about 540 ordinary blows (6 damage) to fell a defensive veteran while the veteran needs under one:
an 810-times gap (BattleTests.matchups).

## 3. Hard-control sites (before)

Every site below already asked `BossGuard.immovable` (BossTests.HOLDS); none shared any resistance with the others.

| Site | Kind | Length |
|---|---|---|
| server/HakiFalls.knockDown (the original's knockDown trampolined here; ConquerorRelease, SwordServer maces and Napoleon, IronFist, MochiMoves, HoroMoves despair, UoMoves blown, BrokenBones, ConquerorClash) | rag-doll knock-down with input lock (S2CLock) and the original's forced stun tag | by ticks |
| server/ConquerorRelease.hold (release, full charge, GuraUltimate, ConquerorClash's loser) | slowness 10, weakness, knock-down | up to 600 ticks (30 s) by alignment |
| original `forceMaxConquerorStun` | the forced stun tag and its slows, then knockDown | the full stun |
| server/HieFreeze.freeze | frozen in ice | by ticks |
| server/MochiMoves.stick | glued in mochi | by ticks |
| server/Knockdowns.knocked (a finisher's rag doll, Blows.felt) | rag doll, stagger | fixed (Tumble) |
| server/GiantHold.grabbed (the original's Giant grab) | grab | until thrown |
| server/PhoenixMoves Hawk Rush seize | grab and carry | the move's |
| server/MochiMoves lasso (Yank) | pulled in | the pull's |
| server/ItoMoves.parasite | puppet | PARASITE_TICKS |
| server/ItoMoves awakening tentacles | lifted | ItoAwaken.LIFT |
| server/NikaPistol pin | pinned, then launched | NikaSkin.PIN |
| server/Clashes.stagger, ConquerorClash launch/hurl/wind | clash outcomes | Stages 5 and 6 |
| Not hard control (left alone): slowness IV "stuns" of style blows (StyleCombat.land, IronFist.hit, PhoenixMoves.stun), Noro's slow (a slow by HexB1tDev's rule, "never stunned"), HieFreeze.frost (a chill), knockback and launches (PikaMoves, RubberChaos, IronFist uppercut, ConquerorGust), the sword's iai hit-stop (S2CHold, a few ticks), WillGates.swallow (a passage), Finishers (an execution of a body already beaten) | | |

## 4. Guarding, parrying and Observation (before)

- Iron Body (Six Powers' X; StyleServer.hurt): x0.2 from every direction for its 40 ticks, the attacker thrown back; cooldown 240.
- Paper Art (StyleServer.dodge): cancels every hit with an attacker while it holds.
- The kits' bodies (Lesser.hurt, the logia immunities in FruitServer.attacked, GearEvents' rubber): identity defenses.
- No perfect parry existed (clashes are Stage 5).
- Observation (ObservationServer): held, it dodges each hit at `ProgressRules.dodge(Visual)` (1% a point, 100% at 100 points, Future
  Sight adds more), draining 0.35 Haki energy a tick while held, nothing per dodge. At 100 points every hit with an attacker is dodged
  while the energy lasts: effectively invulnerable. Section 21 (not in Stages 1 to 4): recommended for Stage 7/8, a PvP cap on the
  chance and a cost per dodge from the same energy (no second resource).

## 5. What Stages 2 to 4 changed

### Stage 2, hybrid combat
- `client/SecondaryPreset` over the pure `style/PresetKeys`: Left Alt (`PieceKeys.SECONDARY`, "Secondary preset (hold)" in Controls,
  rebindable to any key or mouse button, never reset by KeyLayout) turns the primary preset over while held. Each key is owned from press
  to release by the preset it reached; a key the style owns is drained from the original's fruit slot on its letter; the original's M1
  and M2 ask per button (an interaction's button noted at HIGHEST, forgotten at LOWEST); a screen, a lost window focus, a death or a
  disconnect let every key go. The server is told (`C2SSecondary`, id 72, protocol 60) while the style is reached through the modifier
  or a key it took that way is still held, one tick past its release so the release lands first; R's change away from the style waits
  the same way (client/CombatMode). `StyleServer.secondary` checks the style is the player's to reach (no new unchecked path).
- The Gomu fruit keeps R alone (its Devil Fruit mode is the original's server-side mode; reaching it per key would mean a mode switch per
  press). Players without a fruit have no secondary preset; nor in a Zoan form or with the powers off.
- The shared combat-action state: `server/CombatActions` over the pure `style/ActionGate`. PiecePatch routes the original's
  `FruitServer.action -> FruitKit.action` through `CombatActions.fruitAction`; every style press (`StyleServer.press`, `ironInput`,
  `SwordServer.input`) asks `CombatActions.styleMay`. A fruit move waits for the style's move to reach its transition point (its last
  blow plus 2/4/8/12 ticks by weight, never before its cancel point nor past its end) and for no style key to be held; a style move waits
  out a fruit press's 6-tick startup and any held fruit key (a hold older than 10 s no longer counts). Releases always pass. Nothing is
  reset by switching: cooldowns, energy and recovery stay per move.
- A sword charge whose release can no longer be thrown is given up instead of being left held (SwordServer.input).
- The ability panel shows the reached preset (AbilityHud: `SecondaryPreset.styleNow()`); cooldowns are per move, so they follow.

### Stage 3, PvP damage
- `pvp/PvpRules` (pure) and `server/PvpDamage` (server, LivingHurtEvent HIGH, LOWEST and LivingDamageEvent HIGH), with
  `ProgressServer.hurt` taking `PvpDamage.defend` for a PvP hit. Pipeline: 1 base (the original's add and guard undone exactly,
  `PvpRules.undoOriginal`; a style's mastery factor taken back out), 2 offensive progression (Combat points for style, sword and weapon
  hits, Fruit points for fruit hits and summons, one curve: `1 + 1.5 x returns(points/5000)`), 3 ONE Haki multiplier (120% Armament,
  135% Ryou, 150% Ryou with the Conqueror's infusion, each from half its bonus at no mastery to all of it at 1,000 points), 4 the PvP scale
  (1.0), 5 defenses (the identity defenses as before; toughness, Endurance and the guard as one divisor of at most 2.5; health with
  diminishing returns, `(health/20)^0.5`; armour never below 40% of what reaches it), 6 final.
- Attribution: the player who struck or shot; the owner of a String Knight, Astral Body, Block Homie or cannonball; the player whose hit
  left the target burning or chilled within 8 s (no offense, no Haki). Style, sword and weapon sources are marked
  (`StyleCombat.style`, `PvpDamage.style`): StyleServer, SwordServer (and HakiSlashes through it), GunShots, IronFist.hit (Six Powers'
  shots through it).
- Resolved once per damage instance (keyed by its event); bosses, NPCs and wildlife never enter it; PvE keeps every multiplier.
- All curves in `hexpiece-server.toml` [pvp].
- Measured (6-damage blow, BattleTests.matchups): beginner vs beginner 3.3 hits (as before); midgame mirror 9.5 hits (PvE 42); endgame
  mirror with Ryou 15.5 (PvE 108); veteran on a newcomer 1.3 hits, newcomer on a defensive veteran 52 hits (PvE 540): a 39-times gap
  where it was 810; offensive build on a tank 21.5 hits (PvE 243).

### Stage 4, crowd control
- `pvp/CrowdRules` (pure) and `server/CrowdControl`: one ladder per player, 100/65/35/10% then a 6-second immunity, back to 100% after
  6 s free of hard control, applications within 5 ticks of a step's start the same step (a release's ring and lightning together), a
  single PvP hard control at most 5 s (the Conqueror's 30-second stun in PvP). Fixed-length holds land whole only while the step is 50%
  or more. Only a player held by a player (or by a move whose maker is not passed) climbs it; mobs, NPCs, wildlife and bosses are never
  touched (BossGuard still refuses first). [crowdControl] in the server config.
- Doors: HakiFalls.knockDown (and the original's forced-stun tag clamped to the ladder's share), ConquerorRelease.hold, HieFreeze.freeze,
  MochiMoves.stick, Mochi's lasso, Knockdowns.knocked, GiantHold.grabbed, Hawk Rush's seize, Parasite, the awakening's lift, Dawn
  Pistol's pin.
- Guard: Iron Body against a player faces one way (`pvp/GuardRules`: 20% lands at the front, up to 70% behind) and its first 4 ticks are a
  perfect guard that turns a close frontal blow aside entirely, once per guard (never a blast, a beam from afar or a hit from behind);
  against mobs it is as before. No new key, no stamina.
