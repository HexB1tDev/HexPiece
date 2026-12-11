# HexPiece: handoff at 5.7.2 (the full review, step 1 finished; 5.7.0: one power system, and the owner's list after 5.6.9) (read it whole, then CLAUDE.md's rules again)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf` (5.6.6 to 5.7.2).

**THE OWNER MAY BE EDITING WITH ANOTHER CLAUDE ACCOUNT (2026-12-10). IT HAPPENED (2026-12-11 00:25):** another session pushed its
own 5.7.1 (the full review's step 1) while this one was building the same step; this one rebuilt its extras on top as 5.7.2. FIRST take
the newest branch by its last commit (`git fetch --all; git branch -a --sort=-committerdate`) and its newest handoff, and `git fetch`
again before every push. Their work comes first: never redo or overwrite it.

Push to the branch your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=6"`.

Read with this file: docs/handoff/owner-requests-5.6.9.md (the owner's list after 5.6.9, verbatim), next-ai-5.6.9.md (the rule:
RENDERS FIRST, JUDGED UP CLOSE; the full review's step 1), next-ai-5.6.7.md, next-ai-5.6.6.md (the full review's first findings).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** **Every standing rule of next-ai-5.5.3.md and next-ai-5.6.9.md stands.**

## THE ORDER, FROM HERE

1. Check that 5.7.2's runs ("Build HexPiece" and "Release HexPiece") are green. If not, fix that first. (5.7.0's Build failed only
   at "Publish JAR as a pre-release" on a GitHub HTTP 500 after the build and every suite passed; its failed job was re-run.)
2. Anything the owner reports on 5.7.0 to 5.7.2.
3. **THE FULL REVIEW, the rest** (step 1 is DONE in 5.7.1 and 5.7.2, section 1 below; next-ai-5.6.6.md section 3 for the plan):
   - Looked at and left as they are: the mod's own packets all go to one player or to those tracking an entity (network/PieceNetwork);
     the loops over every player (WorldEvents.sync every 5 s, a small packet each, CrewServer's invite list on a menu) are cheap;
     every server tick handler with an entity search is gated (every 10 to 200 ticks, or a player's own clock). The HUD's layout is
     cached while its input stands and HudArt's sprites draw without allocating.
   - Still to do: Dockyard's Legacy is NOT old-world code (Dockyard.showroom furnishes the shipyard's pictures and the tests from it):
     keep it. Look for dead code left by 5.7.0 (mastery training that OnePower overwrites every tick, the Style and Haki pages'
     packets), the client frame cost of the fruits' effects (ItsuFx.emit, PhoenixFx.emit, PikaFx.draw allocate per call), and the
     static tables keyed by entities (all checked: per-frame pairs, cleared).
4. The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.6.8 | Pyrrhax back on the owner's clips | published (green) |
| 5.6.9 | The Kraken kept whole | published (green) |
| 5.7.0 | One power system; the owner's 13-item list after 5.6.9; cannonballs hurt bosses; Pyrrhax's bite lunge; the Phoenix's eyes on the model | published (Release green; Build's pre-release step re-run after GitHub's HTTP 500) |
| 5.7.1 | The full review, step 1 (another session's push: the logout tables, the merit and Fishman Karate code) | its own runs |
| 5.7.2 | The full review, step 1 finished (Decks, the ships' old-save code) | pushed with this handoff: check |

## 1. What 5.7.1 (another session) and 5.7.2 made: the full review, step 1 (nothing visible)

- **5.7.2, fleet/Decks.unloaded (LevelEvent.Unload, both sides):** an unloaded level's ships' list is dropped. Before, a client level's list
  (and through it the whole old ClientLevel) could be held for good after every dimension change or world left. stubs' LevelEvent
  gained Unload (already proven in verify/hexghoul-allowlist.txt).
- **5.7.1 (the other session):** BossServer.LOOKED, IslandEventServer.LAST and StyleServer.HELPED let a player go (HakiGates.TOLD no longer exists).
- **No old worlds:** 5.7.1: ProfileServer.migrate (4.5.1 merit to honor) with PieceRules.honorFromMerit and StyleTests' merit
  check, the 3.5.7 Fishman Karate reset; 5.7.2: FleetShip.regrid (5.2.4, ships saved before their grid) and FleetShip.migrate (5.1.5 bunks) removed.
  ShipBoard's doc no longer speaks of ships doubled before 5.4.9 (its nearest-ship search stays: a creative player may own several).
- docs/handoff/review-step1-5.6.9.py: applied by 5.7.1, deleted by 5.7.2.

## 1-5.7.0. What 5.7.0 made (the owner's list after 5.6.9: docs/handoff/owner-requests-5.6.9.md)

### 1a. ONE POWER SYSTEM (items 2, 4, 5, 10)

- **server/OnePower:** the original mod's own masteries (each Haki's 0 to 1000, the fruit's, Gear's) are no longer trained. Every tick
  they are set from the attributes: `ProgressRules.mastery(attribute, points)` (a point a mastery up to 1000; Visual ten a point, its
  cap 100), and 0 while that Haki's quest gate (`HakiGates.open(player, QuestBook.X)`) is shut. So the Conqueror's points decide its
  clashes (ConquerorClash reads HakiData.mastery CONQUEROR into ConquerorClashRules' weights).
- **Each Haki opens only by its quests** (Armament, then Ryou; Observation, then its advanced form; Conqueror's, then its advanced
  form). The old mastery gates (240/240, 850/850 ...) are gone (server/HakiGates, patch/PiecePatch).
- **A locked Haki takes no points** (`ProgressRules.lock`; C2SProgress refuses them) and shows in chains with a padlock and the quest
  that opens it (client MasteriesView).
- **Level cap 5000; every attribute caps at 5000 but Visual at 100** (1% dodge a point) (progress/ProgressConfig, ProgressRules).
- **`/hp stats <0–5000>`** (server PieceCommands); `/hp haki` and `/hp haki set` removed.
- **The P menu:** no Style page, no Haki page. Tabs: Masteries, Quests, Devil Fruit, Crew (client LogbookView, MenuSwap). Spend
  buttons +1 +10 +100 +1000 Max; on the seals Shift ×10, Ctrl ×100, both ×1000 (LogbookScreen).

### 1b. The rest of the list

- **Item 1, the Kraken's bars:** one tentacle bar at a time, the risen tentacle's (client BossBarView).
- **Item 6, HUD cards:** AbilityHudView SCALE 0.45; the Fruit card never names the fruit.
- **Item 7:** plain Armament (no Ryou) and Observation draw no lightning (client/haki/RyouFx, client/sword/HakiDraw,
  ObservationServer). The Conqueror's 3D lightning stays.
- **Item 8, Pyrrhax:** see 1c.
- **Item 9, Marines' guns:** client/npc/SeaFighterRenderer's GunInHand layer: lowered while walking, shouldered when firing,
  GunLayer.flash on the shot. Render: tools/marine_gun.py (SENT).
- **Item 11:** pressing R redraws the HUD at once (AbilityHud's stylePreset).
- **Item 12:** no action-bar messages anywhere (89 calls in 46 files moved to chat or dropped).
- **Item 13:** the Conqueror's Haki never pushes, stuns or knocks down a LegendBoss or its tentacles (ConquerorRelease, HakiFalls).
- **Cannonballs hurt the bosses (the owner, later):** boss/BossRules.cannonDamage: 3 balls a first-phase tentacle
  (TENTACLE_BALLS), the Kraken's body 0.04 of its health a ball (BODY_BALL), the other bosses 0.06 (BEAST_BALL), within CANNON_REACH
  2.5 of the burst (fleet/FleetShot.burst calls LegendBoss.cannon; the shot's own explosion damage is refused so it never counts twice).

### 1c. Pyrrhax comes down and bites (item 8)

The owner: "it comes down, lowers its head and bites the player, not flying over and over; intimidating".

- **boss/BossMotion.lunge (the bite):** the clip alone closes the jaws 4.7 blocks up, over the player's head. In "red_dragon:bite" the
  chest, three neck bones, head and root blend toward the deepest x each reaches in ANY of the owner's clips (LUNGE_DEEPEST), the root
  sinks to LUNGE_SINK, and each leg is planted by a two-joint IK (front legs bend at leg_1 and leg_2; hind legs at leg_1 and leg_3 with
  the knee held: the hind knee would have left its range). `lungeAt(t)` eases in at 0.45 s, out from 1.0 s, at LUNGE_DEPTH 0.65:
  the jaws close about 2.6 blocks up and their box never goes under the ground.
- **BossTests prove it:** jaw height at BITE_AT in (1.5, 3.0); no jaw or head box corner below 0; rears back first (jaw above 7 at
  0.5 s); the feet move < 0.02; every bone's x within the min/max of all the owner's clips (±0.05°).
- **npc/RedDragon:** takes off only when the foe is far (> BREATH_LENGTH + 10), it is stuck, the foe is on the sea out of reach, or now
  and then (BossRules.TAKE_OFF 0.04) after GROUNDED 400 ticks on the ground. Flights FLY_TIME 150; each ends with `dive()`: it glides
  down (DIVE_SPEED 0.95, at most DIVE_TIME 90 ticks) to dry ground `biteAhead()` in front of the foe, lands with a quake, wings, often a
  roar, and bites at once. Under its neck: a wing slap (0.65) or a leap back, then the bite.
- Renders: docs/images/pyrrhax-bite-5.7.0.png (the owner's clip alone beside the lunge at 0.6, 0.75 and 1.0 s) and
  docs/images/pyrrhax-bite-5.7.0-close.png (SENT; the owner, asleep: "Just assume yes if everything is in order and nothing looks off").

### 1d. The Phoenix's eyes, on the model (item 3)

- **phoenix/PhoenixEye** (pure, replaces PhoenixEyes): finds the owner's eye pieces by colour in the eye part AND the bill part (the
  inner corner is baked into "Bill | beak"), repaints them (molten gold back to front, an orange ring, a black pupil, a dark line) and
  reshapes them each frame: a scowl toward the beak, and a blink that squeezes the lid about the eye's middle line into a dark line.
  The eye pieces are lifted LIFT 0.008 outward so the head never pokes through.
- **phoenix/PhoenixForm:** Shape.eye (the rig), Motion.blink; skin() reshapes the eye parts before skinning them.
- **client/phoenix/PhoenixFx:** the 5.6.7 painted overlay is gone; the eye is drawn as a part of the model.
- **DragonTests.phoenixEyes:** found in both parts, cached, none of the owner's drowsy colours left, open > 0.8× the owner's
  thickness, shut < 0.35×, both sides alike, rare blinks, no overlay left.
- Renders: docs/images/phoenix-eyes-5.7.0.png (the 5.6.7 overlay, the owner's eye, then 5.7.0 open, half, shut and in flight) (SENT).

## 2. Defects I named and left

- Only the owner can test any of it in game.
- Pyrrhax's new behaviour (rarer take-offs, the dive landing, the slap under its neck) is proven only by its rules, never seen in game.
- The lunge is HexPiece's blend of the owner's own extreme poses; an owner's low-bite clip would still be better (question 64).

## 3. Questions

62 to 64: next-ai-5.6.9.md section 3 (64 is half answered by the lunge: ask whether the owner wants a clip of their own).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE, THE SOUND RULE, the waiting questions and the rules are in next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them. Copy them into the next handoff. Then questions 44 to 61 (next-ai-5.5.3.md, 5.5.4, 5.5.5,
5.6.4 section 4, 5.6.5 and 5.6.6), and 62 to 64.

THE STANDING RULE (copied, as every handoff must). Every weapon comes with a category, made with its category's animations:
- Katana: as the katanas are now.
- Saber: more aggressive; Gryphon.
- Mace, renamed Kanabo: right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach, ragdolling hits, slow
  to cock, fast swing.
- Yoru: Yoru alone, the strongest blade ever.
- Gun: one-handed, badass pose, one bullet a shot, reload into the barrel. Haki gives black faster bullets through up to 10 blocks.
  Relaxed lowered poses, spun on the hand, a running animation. The Marine Longarm is two-handed with its own clips.

Napoleon's blade is a Kanabo, coated with Haki like every blade, and always slow. Napoleon is never dropped and never stored.

ONE OF EACH DEVIL FRUIT PER WORLD: treasure/FruitLedger and server/TreasureServer (and /hp fruit give). Never add a way to get a fruit
around it.
