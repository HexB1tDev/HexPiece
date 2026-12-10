# HexPiece: handoff at 5.6.2 (the owner's legendary bosses: the Kraken and Pyrrhax the Crimson Tyrant), then the new Phoenix model (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.6.2). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file: docs/handoff/next-ai-5.6.1.md and the handoffs it names (whole), docs/handoff/owner-requests-5.4.8.md (whole: the
owner's 2026-12-10 requests at its end), docs/handoff/owner-requests-progression.md and docs/handoff/progression-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** **Every standing rule of next-ai-5.5.3.md stands.** THE OWNER ON SPEED (2026-12-10):
push a version as soon as its full local build passes.

**A LESSON (2026-12-10): JUDGE THE WHOLE RENDER.** I sent the owner a dragon render and called it right after checking only the
fire socket's dot; its wings were slats and its horns floated, even with no clip at all (its geo as GeckoLib's math lays it). Why the
owner's first packs came out so is NOT proven: drawing them with the bones' and cubes' turns in X, Y, Z order instead (tools/boss_view.py
--order=xyz) did not set them right either. The owner then sent "GeckoLib Rotation Fix" packs
(input/kraken/HexPiece_-_Kraken_-_GeckoLib_Rotation_Fix.zip, input/dragon/HexPiece_-_Red_Dragon_-_GeckoLib_Rotation_Fix.zip), which come
out whole (judged: the dragon's wings folded along its back at idle and spread whole in flight, its horns swept back; the Kraken's
mantle, eyes, beak and eight arms) and which build.py packs. The first packs stay in input/ unused.

**THE ORDER, FROM HERE:**
1. Check 5.6.2's runs are green (if not, fix that first).
2. **The new Phoenix model** (input/phoenix/Marco_-_Phoenix_Rebuilt.blend, zstd-compressed Blender: tools/blend_read.py): the full form
   only, the same animations, look and transformation; the half form untouched. Check its rotations as the lesson above says.
3. The Progression list's phase 7 (the one /hp: keep /hp board, /hp event, /hp kraken, /hp dragon) and 8 (the sea weakness only fully
   under water), then the full review.
4. The roars: when the owner sends their sound files, put them in sounds.json's piece.kraken.roar and piece.dragon.roar (now empty).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.6.0 | Progression phases 2 to 5 | green |
| 5.6.1 | Progression phase 6: the timed world events | green |
| 5.6.2 | The legendary bosses | this push: check |

## 1. What 5.6.2 made (release notes 5.6.2)

- **boss/BossPose** (a model's clips laid on its bones by name and time, faded in from the clip before, the dragon's coded wing slap),
  **boss/BossRules** (every number: health 1,700 a tentacle, 6,000 the Kraken and Pyrrhax, times toughness by players near up to 4;
  REAL_MOST 1000 kept under Minecraft's 1,024 cap and every blow divided by scale(); slam reach and hull shares; the breath's cone; the
  chest; the rarity and REST), **boss/BossSounds** (the roars empty in sounds.json, the rest Minecraft's own).
- **npc/LegendBoss** (the common body: synced clip, its start, the one before, the slap; health(); quiet() while its intro plays;
  boneAt/boneNow for where a strike lands; hurtBy for the payout; no drowning, fire, falls or stuns), **npc/KrakenTentacle** (emerge,
  idle, slam: the tip's arm_07 at IMPACT 1.15 s, at most two slamming at once; cannon fire x3; repelled), **npc/Kraken** (dive held while
  hidden, tentacles risen one by one, all eight down: surface with the intro, beak_lunge at 1.0 s, all_arm_slam at 1.5 s, roars;
  defeat), **npc/RedDragon** (ground: walk, bite at 0.75 s, fire_breath 1.1 to 3.0 s, wing slap, leap away; air: circles and pours fire;
  glide down; intro when first met).
- **server/BossServer** (rare spawns per player every 2 min: the Kraken at open sea clear of islands, the dragon on an island's ground;
  never two of a kind; /hp kraken, /hp dragon; intro and shake to players near; fallen(): the mythical chest (FloatingCrate, rank 4,
  the scroll TreasureServer.draw rank 4), KILL "boss:kraken|dragon" and xp "legend" to everyone who hurt it, REST).
- **network/S2CBossIntro** (69), **S2CBossShake** (70); PROTOCOL 57. **client/boss**: BossModel, BossRenderer (with the dragon's
  FlameJet at its fire socket), BossFx (the intro overlay and the camera turned to the boss, shakes, the bars). **ui/BossIntroView**,
  **ui/BossBarView**.
- Quests lt_kraken, lt_dragon (titles Kraken Slayer, Dragonslayer). PieceEntities KRAKEN, KRAKEN_TENTACLE, RED_DRAGON. build.py
  BOSS_PACKS / boss_assets().
- Tests: BossTests (1,228 checks: every clip, each strike where the body is, the numbers, the intro's timing, the wiring).
- Renders (judged, SENT): docs/images/bosses-5.6.2.png (models) and docs/images/boss-intro-5.6.2.png (the intro and the bars).

## 1b. 5.6.3 (release notes 5.6.3)

- The owner: "the fire from the dragon is a place holder, we're using our own (from the dragon fruit)". Pyrrhax's breath is drawn by
  client/dragon/UoFx with the dragon fruit's own UoFire.breath, aimed by UoFx.BossAim from its fire socket along its head (from the air,
  poured down), its puffs from npc/RedDragon.breath(partial) ({ticks on, ticks since it stopped, air}). The pack's red_dragon_flame
  (client/boss/FlameJet) is gone from the code and the jar (build.py BOSS_PACKS).

## 1b2. 5.6.4

5.6.2 and 5.6.3 never published: npc/RedDragon's flight read Heightmap.Types.MOTION_BLOCKING (unproven; PieceVerify refused it).
5.6.4 reads MOTION_BLOCKING_NO_LEAVES (proven) and carries both (release notes 5.6.4).

## 1c. THE NEW PHOENIX, IN PROGRESS (not in any jar yet)

The owner's file: input/phoenix/Marco_-_Phoenix_Rebuilt.blend (zstd; 8 meshes coloured by a vertex "Pigment" with emission, no UVs,
no textures; a 20-bone rig "POSE • Marco": Root, Torso, Neck, Head, Jaw, Crest, Tail.00-03, Wing/Wing.Mid/Wing.Tip .L/.R, Leg/Talon
.L/.R; NO animation). The owner: replace the FULL form with it, the same animations, look and transformation; the HALF form untouched.

Found: client/phoenix/PhoenixFx keeps ONE model and shape (assets/hexhaki/phoenix/marco.sry) for both the full bird (draw) and the half
form's arm-wings (armWings, humanTail). So the plan:
1. tools/phoenix_full_bake.py (WRITTEN, NOT RUN YET; needs `pip install bpy zstandard`, Python 3.13): bakes the new file into
   assets/hexhaki/phoenix/marco_full.sry + textures/piece/phoenix/marco_full.png (a white atlas: each vertex's own colour is its look),
   its bones under the old rig's names PhoenixForm drives (root, body, neck, neck_reach (a joint), head, jaw, crest, tail_root, tail.1-3,
   wing_inner, wing_elbow (joint), wing_outer, wing_hand (joint), wing_tip, leg, talon), its meshes into parts named as PhoenixForm
   classifies them ("Marco |", "Bill | beak", "Eye |", "Insignia |", "Wing L/R |", "Mane |", "Tail |", "Leg L/R |", "Embers |"), scaled
   to the old bird's wingspan, and the OLD file's take "Marco | soaring wingbeat" retargeted (each mapped bone turned in the world as its
   old counterpart).
2. client/phoenix/PhoenixFx: a second model + shape (fullModel/fullShape, marco_full.sry, its own texture) for draw(); armWings and the
   half form keep marco.sry. PhoenixForm: the beak opens by turning the new "jaw" bone when the model has one (split() finds no
   "Bill |" mouth line in the new file: it returns no jaw, safely); check Shape's other old-only parts (toes, tail fan, links: none in
   the new file) degrade safely.
3. Judge with tools/preview/PhoenixPreview.java (java -cp ... PhoenixPreview <sry> <png> <out/> --size=480x360 state:seconds:yaw:pitch:dist
   ...; states rest, soar, hover, fly, glide, dive, human, form, unform), against the owner's look (Blender renders of the file's own
   cameras: Cycles, a script like tools/phoenix_full_bake.py's open_blend then bpy.ops.render.render), every state, until right.

## 2. Defects I named and left

- Only the owner can see the bosses in game. The tentacles and the Kraken never move from where they rose; the dragon walks straight at
  its foe (it takes off when it cannot get closer).
- The roars are silent until the owner's files come.
- next-ai-5.6.1.md section 2 and before stand.

## 3. NEXT: the new Phoenix model (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions 44 to 49 (next-ai-5.5.3.md), 50 and 51
(next-ai-5.5.4.md), 52 to 54 (next-ai-5.5.5.md, repeated here), and:
55. (5.5.7) The attributes' strengths (Vitality +2 health a point; the most each gives: Endurance half the damage, Combat double,
    Fruit +80%, Visual +25% dodge, Conqueror's +60% range and +80% stun) and the XP curve (6,500 to level 25, 5.7 million to 350).
    Stronger, weaker? Default: as is (all in config/hexpiece-progression.json).
56. (5.5.7) N needs 40 Fruit points (the owner named Z X C V B and the Awakening only). Default: 40.
57. (5.5.8) Quest rewards pay emeralds as the money (the mod's shops take emeralds). Berries instead? Default: emeralds.
58. (5.5.9) New players have no Haki until the level-25 chain is done (the Progression list), though 5.5.2 put Haki on at the welcome
    screen. Keep the quests' rule? Default: yes. And the chains' stages (fighters, officers, captains, sea beasts, Shanks): harder,
    easier? Default: as is.
52. (5.5.5) A crew is one side only (pirates with pirates, Marines with Marines). Mixed crews? Default: one side.
53. (5.5.5) Crewmates can never hurt one another, nor each other's ships, and the Conqueror's Haki passes them by (no sparring). A
    sparring switch? Default: as is.
54. (5.5.5) Crews are run from a fourth page of the log (P). The owner's Progression list makes P two tabs (Masteries, Quests): the crew
    page moves to a third tab there, or to the ship's hammer? Default: a third tab.
