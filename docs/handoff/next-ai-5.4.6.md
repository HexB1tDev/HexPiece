# HexPiece: handoff at 5.4.6 (the giant sea beasts), then COOKING IN THE WORLD LIVING (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. Fetch it first: it is the newest. Push to the branch your session
names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.

Read with this file: docs/handoff/next-ai-5.4.5.md (whole) and docs/handoff/next-ai-5.4.4.md (whole: its reading list, the wake-ups,
the personality, its sections 3 COOKING and 3b VILLAGE 2.0, its rules in section 7).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS:** as next-ai-5.4.4.md says (list_triggers first, then send_later 305 minutes, human_schedule, "HexPiece wake-up (every
5h05)", the same message). This session's next one: 2026-12-08 03:27 UTC.

**FIRST PERSON IS CANCELLED.**

**THE ORDER, FROM HERE** (the owner, 2026-12-07):
1. Check 5.4.6's runs are green (if not, fix that first).
2. **COOKING IN THE WORLD LIVING: NEXT** (next-ai-5.4.4.md section 3).
3. **VILLAGE 2.0** (next-ai-5.4.4.md section 3b, the sources found so far in it).
4. Then the Navy combat, the ships' lag, the hull collection, crews, the waiting questions (section 6), and finally the full review, as
   next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.4.4 | treasure maps, the buried chest, one of each fruit per world | green (after an srg-shapes fix) |
| 5.4.5 | the homies talk back, Block Homies with no Napoleon | green |
| 5.4.6 | the giant sea beasts: the new Lord of the Coast, the Sea Cow, the Sea Lion, the Sea Zebra | this push: check |

## 1. What 5.4.6 made

The owner, verbatim (2026-12-07): "Delete entirely the old Lord of the coast and add this one" (Lord_of_the_Coast_Lite.zip), then
"heres a bunch of new sea beasts" (HexPiece_Giant_Sea_Beasts.zip). Both zips are in input/seabeasts/ as they came; the pack's Lord
(34.7 blocks, the later one) is the one used, the Lite stays in input/ unused (question 30).

**The old Lord is deleted entirely:**
- lord/ (6 classes), npc/LordOfTheCoast, npc/LordPart, server/LordServer, client/npc/LordRenderer;
- tools/lord_bake.py, lord_view.py, lord_preview.py, lord_swim_preview.py, tools/preview/LordDump.java and LordSwimDump.java;
- assets/hexhaki/lord/ (lord.bin, lord_anims.bin), textures/piece/lord/, input/lordofthecoast/, LordTests.
- build.py `check_old_lord` fails if any of their names (LordOfTheCoast, LordPart, LordServer, LordRenderer, LordRules, LordPose,
  LordAnims, LordModel, LordLook, LordTrail, hexhaki/lord/, piece/lord/, lord_anims) comes back in the jar.
- Every hook that asked the old Lord asks the new beasts: PieceSounds, NpcBarks, SeaTalkServer, ConquerorStare, ConquerorRelease,
  HakiFalls, PieceCommands, SwordTests' sound check.

**The new beasts** (package `beast/`, pure and tested; `npc/SeaBeast*`, `server/SeaBeastServer`, `client/npc/SeaBeast*`):
- **beast/BeastKind**: LORD (entity id kept: `hexhaki:lordofthecoast`), SEA_COW, SEA_LION, SEA_ZEBRA. Each its length (the pack's
  Integration.txt), health, bite, special move and its contact, jaw contacts, surfacing time, spook mastery, depth, speeds, how many at
  once, its waterline (judged in renders: the Lord 3.8, the others 3.4) and its world box.
- **The pack's files are packed as they are** under assets/hexpiece/ (geo, animations, textures/entity) by build.py `beast_assets`,
  which requires the 13 shared clips of each beast.
- **beast/BeastRig** parses the geo (bones, parents, pivots and cube bounds, baked into blocks) and solves a pose into 3x4 matrices with
  GeckoLib's own bone math. **beast/BeastPose** blends the clips (fleet/ShipClips parses them) the way the pack's notes say:
  - the locomotion loop (idle_underwater, swim, chase, weighted by pace);
  - surface, then surface_idle from frame 0 (the pack's "Surface ends at frame zero of surface_idle"), dive crossfaded out of it;
  - turn_left/turn_right layered by how hard it turns;
  - a full-body action (bite, lunge, breach, roar, horn_ram, head_toss) with priority, faded in 0.12 s and out 0.22 s;
  - the hurt flinch added on top; death held on its last frame.
- **beast/BeastBody** is the hit body: a box for every bone with cubes (jaw, flippers and legs left out), placed on the posed matrices
  each tick (npc/SeaBeastPart, Forge's multipart entities), so it is hit wherever it is drawn. Its mouth point (the jaw's teeth) is
  where a bite lands.
- **beast/BeastRules** holds the old Lord's rules, now every beast's, and the strike choice:
  - the bite when the jaws would close on the prey;
  - the breach at prey 1.5 blocks or more over the water within 0.45 of its length;
  - the lunge ahead within 0.4 of its length (the Sea Cow's horn ram or the Sea Zebra's head toss 45% of the time);
  - its turn radius, at least 0.3 of its length.
- **npc/SeaBeast** (a PathfinderMob and a GeoAnimatable):
  - the clip states are synced as game-time stamps (ACTION/ACTION_START, MODE/MODE_START, PACE), so the client poses it from its own
    clock;
  - the server lands every hit at the clip's contact time with the mouth's posed position (`land`): the horn ram throws along its
    heading, the head toss throws up;
  - scripts: RISING (lifted to the waterline over its surfacing), LYING (faces its prey, roars at 0.4 s if it roars, dives after),
    DIVING, BREACHING (lifted up to 5 blocks along a sine over the breach clip);
  - it swims under a ceiling (its back never shows unless it surfaces), pitches at most 20 degrees, and turns back at the shore;
  - death: the death clip, sinking slowly, gone when the clip is played and 30 ticks more.
- **server/SeaBeastServer**: the list of beasts about; at most `most` of each kind (the Lord one, the others two); the spawn near a
  player at sea (every 1200 ticks, chance 0.3, 96 to 160 blocks off, never within 220 of another beast about them, picked by weight);
  `immune` (nothing stuns them) and `awed` (a Conqueror's Haki at or over the kind's mastery spooks it); `/hexpiece spawn <kind>`.
- **client/npc/SeaBeastModel and SeaBeastRenderer**: GeckoLib's GeoObjectRenderer with the bones set by hand from the pose (as the
  fleet's FleetModel does); the red hurt flash through client/FormHurt.
- **Sounds**: piece.lord.* kept; piece.sea_cow.*, piece.sea_lion.*, piece.sea_zebra.* new (8 each, Minecraft's own: tools/vanilla_sounds.py
  BEASTS). **Never run tools/vanilla_sounds.py's main() whole: it reverts the Itsumade crack recordings in sounds.json.** Append new
  events with `vanilla_sounds.entry(...)` instead.
- **New proven name:** LivingEntity.m_6153_ (tickDeath) in verify/api-allowlist.txt and the stubs.
- **Tools:** tools/beast_view.py (draws a beast in any pose, textured, its hit boxes and mouth, the sea at --water) with
  tools/preview/BeastDump.java. `BEAST_COMPILED=1` skips the compile to draw several at once.
- **Tests:** BeastTests (kinds, rigs, every clip present and the right length, bodies, turns, strikes, the wiring).

**Judged in renders** (beast_view.py): the S-wave travelling back; the boxes running nose to tail; the mouth dot on the teeth; the bite
and the lunge closing the jaws at their contact; the breach rearing with the mouth open; the roars; the Zebra's head toss; the surface
rearing at 2.2 s; death belly-up and held; the waterline of each.

## 2. Defects I named and left

- Only the owner can see it in the game: how the beasts swim around ships (they are not told about ships: a hull in their way is a
  wall), and whether the breach reaches a player on a tall ship's deck.
- The beasts drop nothing (question 33).
- next-ai-5.4.4.md section 2 stands.

## 3. NEXT: COOKING IN THE WORLD LIVING

next-ai-5.4.4.md section 3, whole. The owner's 500 seafood textures are in input/food/Hex_Seafood_500_Named_Textures.zip. The Hex School
repository is not reachable from these sessions: ask the owner at the end to attach it if they want its cookbook copied exactly; until
then, build ours in the mod's own style.

## 4. THE STANDING RULE (copy into every handoff)

The owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every handoff". Every weapon comes
with a category, made with its category's animations:
- **Katana:** as the katanas are now.
- **Saber:** more aggressive than the katanas; idle and draw as they are (Gryphon).
- **Mace** (renamed Kanabo in 5.0.6): right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach,
  ragdolling hits, slow to cock, fast swing.
- **Yoru:** Yoru alone, the strongest blade ever.
- **Gun:** one-handed, badass pose, one bullet a shot, reload one bullet into the barrel, the owner's bullet model. Haki on: pure black,
  faster bullets through up to 10 blocks. Relaxed lowered poses, spun on the hand, a running animation. 4.9.4: a long gun (the Marine
  Longarm) is held in both hands with its own clips (gun/GunRules.Spec per gun).

Napoleon's blade is a KANABO (the owner's spec), coated with Haki like every blade (the owner: "blade gets also coated with haki,
remember that"). From 5.3.3, he is always slow ("because it's a big sword"), and he is never droppable or storable. From 5.3.7 his hits
show no picture: Minecraft's own damage only.

## 5. POINT ONE AND THE SOUND RULE (never drop them, pass them on)

**POINT ONE:**
- Every fruit is made in the style of the Light, Gura and Magma fruits: 3D meshes and clips without the head or unused limbs. (The
  first-person hand moves are suspended: the owner dropped first person.)
- With the Conqueror's Haki and Ryou on, every move of every fruit throws the Conqueror's lightning, out of its end explosion when it
  has one.
- There is ONE Haki lightning in the game, the Conqueror's release's: 3D tubes with needle tips. A bolt between two points is
  ConquerorStorm.between. Never add another lightning look.
- Fruit sounds are Minecraft's own, except explosions and Haki (CC0 from the web), and except the owner's recordings, which win
  wherever they fit.
- The Conqueror's Haki colour is the player's WILL's (CLAUDE.md).

**THE SOUND RULE:**
- One sound a moment, never two or more stacked (Haki sounds go through haki/LightningGate). (5.4.0: a blow on a hull is quiet; 5.4.2:
  her sails come in quietly when her helmsman falls, his fall is the moment's sound; 5.4.3: a sinking ship's chests splash quietly, a
  spear landing on a chest bites without a splash, a broken spear's break is the catch's sound.)
- The owner's recordings replace the old sounds wherever they fit, and the old layers are removed.
- Nothing too quiet: measure loudness.
- **A sound on a release must never sit in a tick 0**: the let-go's packet lands between ticks.

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

1 to 29 as next-ai-5.4.5.md section 6 lists them (8 answered). Then:
30. (5.4.5/5.4.6) The two Lord of the Coast zips: the Giant Sea Beasts pack's Lord (34.7 blocks, the later one) is the one used, not
    the Lite's. Right? Default: the pack's.
31. (5.4.6) Colour or size variants for the beasts? Default: none, the owner's models exactly.
32. (5.4.6) The Sea Cow (450 HP, bite 22), the Sea Lion (400, 24) and the Sea Zebra (350, 20) are set under the Lord (750, 30).
    Stronger, weaker? Default: as they are.
33. (5.4.6) Drops: sea king meat for the cooking expansion? Default: nothing yet.

## 7. The rules that matter most

next-ai-5.4.4.md section 7, all of it, plus:
- (5.4.4) After new Minecraft members or Forge-patched classes, run tools/srg_shapes.py and tools/forge_patches.py before pushing: the
  local build fails there too, but only after 10 minutes of assets; the checks after the jar can be rerun alone on the built jar.
- (5.4.5) A sneaking right click on a block reaches the server twice for the Soul-Soul fruit (the block event and the fruit's use
  button): a gesture on blocks must be refused by every other use of that click (SoruMoves.homieGesture).
- (5.4.6) The owner's GeckoLib packs are drawn with the bones set by hand from our own pure pose (beast/BeastPose, fleet/ShipClips),
  never GeckoLib's animation controllers: the server needs the same pose to land hits and place hit boxes.
- (5.4.6) Never run tools/vanilla_sounds.py's main() whole (it reverts the Itsumade crack recordings).
