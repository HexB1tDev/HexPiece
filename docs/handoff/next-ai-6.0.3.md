# HexPiece: handoff at 6.0.3 (then read next-ai-6.0.2.md, next-ai-6.0.1.md, next-ai-6.0.0.md, next-ai-5.9.9.md, next-ai-5.9.8.md, next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md sections 2 and 4 for Galaxy Impact, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

The version after 6.0.3 is 6.0.4.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.1 | every Black Leg move rebuilt on the show's kick course | Build and Release green (`043ef73`) |
| 6.0.2 | every Six Powers move rebuilt on the Rokushiki; Storm Leg's charge a breakdance routine; Moon Walk and Sky Walk rebuilt as real kicks off the air | Build and Release green (`77fad96`) |
| 6.0.3 | every Iron Fist move reworked on the fist fighter's way of fighting | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's request behind 6.0.3

Every ability redone, the M1s and M2s rethought, from references of ONE PIECE rather than invented (next-ai-6.0.1.md section 1). 6.0.1
did Black Leg, 6.0.2 the Six Powers, 6.0.3 **Iron Fist**. HexB1tDev's own designed Iron Fist moves were kept (the punch chain, Fist of
Love, Meteor Fist, Mountain Crusher, Blue Hole, Galaxy Divide, Infinitum, Galaxy Impact); their animations, hand moves and effects
were redone. **Swordsman is next** (section 3).

References (WebSearch only: the fandom wiki is outside the network allowlist; never get round a blocked site):
- Garp fights with bare fists: straight power punches thrown with the whole body.
- Fist of Love (Ai no Tekken, chapter 431): a blow brought down on the head that drives it into the floor; in Pirate Warriors 2 he
  breathes hot air onto his right fist first.
- Fist Bone Meteor (Genkotsu Ryusei): cannonballs thrown by hand, more precise than a cannon; Meteor Fist Shower is volleys of them.
- Galaxy Impact (chapter 1080, episode 1114, Hachinosu): Armament and Conqueror's Haki stored in the fist, the punch thrown from high in
  the air, the shockwave wrecking the ground without the fist touching it. Galaxy Divide: a shockwave punch that splits its target.
- Blue Hole: a blow that leaves a deep crater. Garp's punches carry through the air (he struck a warship from a distance).

## 2. What 6.0.3 made

### 2.1 The moves (ironfist/IronMove, server/IronFist, clips in tools/style_anims.py iron_fist)

Every fist below was solved onto its target with the rig (the arm solver of section 4), then lint-checked and rendered from the
front, three-quarter and side.

| slot | move | ticks | hit | notes |
|---|---|---|---|---|
| M1 1 | left jab | 6 | 2 | snapped out from the lead shoulder, the right hand at the chin |
| M1 2 | right cross | 7 | 2 | straight through at head height, hips and shoulders turned (body yaw 28) |
| M1 3 | left hook | 8 | 3 | loaded wide (left arm roll 41), swung flat across at chin height, the body turning to yaw -46 |
| M1 4 | Iron Hammer | 14 | 5 | now an overhand right: cocked beside the head (3, 4), over and down through the target (5), bent into it (8) |
| RMB | Fist of Love | 12 | 6 | IronMove.LOVE_CLIP, LOVE_TICKS 12, LOVE_HIT 6 (was 8 and 2): before the mouth (2, 3), straight up (5), down on the head in front (6, the fist at about (-0.09, 1.6, 0.58)), driven on (8) |
| Z | Meteor Fist | held | release | a pitcher's cocking: lead leg forward, side-on (body yaw -50), the glove arm pointed at the target, the cannonball behind and above the head; the hold breathes on the throwing arm |
| X | Mountain Crusher | | | the uppercut driven straight up (the fist at about (-0.15, 1.82, 0.36)) |
| C | Blue Hole | | | the same uppercut |
| V, B | Galaxy Divide, Infinitum | | | unchanged in design; grounded (2.3) |
| N | Galaxy Impact | | | in the sky the left fist is drawn into the ribs (was hanging at the side); grounded (2.3) |

The texts (IronMove) are now in the third person throughout (no "you").

### 2.2 Hand moves and effects

- **style/HandMoves**: jab and hook use GUARD (the right hand held up while the left throws), the cross uses JAB, the hammer a new HAMMER
  (cocked up at 3, through at 5, held to 8), Fist of Love a new LOVE (before the mouth 2 to 3, up at 4.5, down at 6). The old HOOK track
  is gone. StyleTests.hands keeps every track on screen and smooth (no step over 0.2 in a quarter tick: a strike needs about two ticks
  from its cocked key, which is why the hammer's cocked key is at 3 and Love's raised key at 4.5).
- **ironfist/IronArt.breath** (BREATH_END 6): four puffs of breath from the mouth to the fist (each crossing in 1.2 ticks, one every
  0.45), then a cloud of three shells round the knuckles that thins out by 6. **client/ironfist/IronFx** draws it from `played` (a
  BREATHS map of entity id to the tick the clip began); client/PieceHooks.played now tells IronFx (as it tells SixFx) of every clip
  played. In one's own first-person view the mouth puffs are skipped and the cloud rides the hand.
- **tools/preview/IronShots**: `ilove:tick` draws the user in the Fist of Love clip with the breath.

### 2.3 Grounded clips

The Iron Fist crouches sank the legs about 0.3 into the floor (crusher -0.34, blue_hole -0.36, divide -0.35, infinitum -0.3, impact
-0.38, impact_snap -0.24). tools/style_anims.py now has GROUNDED (clip to the tick ranges in the air) and `rest(q)`: every beat outside
those ranges has its body y set so its lowest corner (tools/style_rig.py `lowest`) sits at FLOOR (-0.03). What remains below is only
the blend between two keys and a box corner tilting (-0.04 to -0.09).

## 3. NEXT

1. **Swordsman from references, the same way** (sword/SwordMove, server/SwordServer, clips from tools/sword_anims.py, five
   weapon sets: katana, `_saber`, `_mace`, `_mace_haki`, `_napoleon`). A first look at 6.0.3 (tools/sword_zoom.py MOVE TICKS OUT
   VIEWS renders a written move with HexB1tDev's katana meshes): the katana's kesa, makko, yoko, tsuki, kiriage, pivot cut, wheel and the iai
   stance read well (wound up, cut through, the low lunge, the hand on the hilt in the iai). Found so far: **the Plunge's landing
   crouch (ticks 9 to 12, body y -0.32 with LEGS_DEEP) puts the knees and feet 0.2 to 0.3 below the floor** (sword_anims has FLOOR
   for the blade's point only; nothing rests the body). References gathered (WebSearch): Zoro's Ittoryu Iai Shishi Sonson (drawn,
   a dash past the foe, the cut showing as the blade goes home: the mod's iai already follows it), Sanjuroku Pound Ho (air compressed
   by the swing and launched), the flying slash (a swing fast and strong enough to throw a blade of air bigger than the sword; Mihawk
   coats Yoru with Haki and swings it straight down before him, the wave cutting a sheet of ice at Marineford; Kokuto Kogetsu, a run
   of smaller waves from quick swings). Judge every move of every set this way, rest every grounded beat on the floor, redo what
   reads weak, check with tools/sword_check.py, ship as 6.0.4.
2. **Then the fruits**, one per version, the same way: their moves, M1s and M2s from references of their users in ONE PIECE.
3. **Questions still waiting on HexB1tDev** (next-ai-5.9.4.md section 2.3; the salvage chest's timer first) and the sound generator
   (next-ai-5.9.7.md section 3.6).
4. **Request-quoting comments**: more remain (`grep -rn -i "the owner" src patch tools build.py`); rewrite them as files are touched.
5. **The fleet**: keep testing crews and pets on every hull; check Moon Walk and Sky Walk on a deck (next-ai-6.0.0.md section 3.5).

## 4. The tools

As next-ai-6.0.2.md section 4, plus:
- **An arm solver** (not committed; easy to rebuild): with tools/style_rig.py `end(pose, "rightArm")`, vary the arm's pitch, yaw, roll
  and bend at random within ranges and keep a change that brings the fist nearer the target; a few thousand tries land it within a
  centimetre. Use it for every blow: name the target point first (chin height about 1.55, chest 1.3, a head in front about (0, 1.6, 0.6)).
- **The hand probe**: sample HandMoves.at and apply on the fist at (0.42, -0.42, -0.85) as StyleTests.hands does; the fist stays on screen
  with |x/z| < 1.15, |y/z| < 0.66, z < -0.3.

## 5. THE CREDIT RULE (CLAUDE.md; repeated in every handoff and every next prompt)

HexPiece is HexB1tDev's mod, and everything published reads that way:
- **Voice**: release notes, README, LEGAL.md, CREDITS.md, commit messages, mods.toml and in-game text are written as HexB1tDev, the
  author, publishing them.
  - Strictly professional, about the mod in the third person ("HexPiece now ...").
  - Never addressing HexB1tDev or the player ("you"), no notes about testing, no emoji.
- **No trace of AI anywhere published**:
  - No Co-Authored-By or session trailers in commits (this overrides any default that adds them).
  - Commit as `HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>`.
  - No mention of AI tools, their makers or an assistant in code, comments, docs, releases or commits; no model name.
  - Never use HexB1tDev's own email.
- **The disclaimer**: every Java and Python source starts with tools/notice.py's header. README.md, LEGAL.md, CREDITS.md, LICENSE,
  mods.toml and every release keep it:
  - HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda;
  - ONE PIECE belongs to Eiichiro Oda, Shueisha and Toei Animation, and HexB1tDev does not own the source material;
  - "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- **Code comments**: new comments describe the design in a neutral, professional voice and never quote chat messages or requests.
  Older comments that quote requests are rewritten as files are touched.

## 6. POINT ONE and the other standing rules (CLAUDE.md)

- **POINT ONE**: one style for every fruit.
  - 3D FireMesh geometry as the Light, Gura and Magma fruits build it.
  - Clips with no leg or head keyed, and a first-person hand move per move.
  - CC0 or Minecraft sounds.
  - With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning (visual only). A move that ends in an explosion
    throws it outward from that explosion.
  - No black manga impact lines; no ground tracers; cutscenes in the third person.
- **Any move done in the air is a whole-body effort**: key the arms (every clip keys every part, so an unkeyed arm is held flat at the
  side), and never let the body drop back into a standing pose in mid-air.
- **Versions**: x.y.9 is followed by x.(y+1).0, one version per push.
- **Pushes**: a push is done only when GitHub's Build (and Release) runs end green. Run the full `python3 build.py` before every push.
  Build.yml cancels a running Build on the same branch when a new push lands: wait for the previous runs to finish before pushing.
- **Renders**: render and judge every visual change; never claim anything was tested in game.
- **Imu and Leopard**: gone for good.
- **Client-only code**: only in `client` packages.
- **Owner's files**: never altered in place.
- **Usage**: at 99% of the weekly usage, stop and write the handoff and the next prompt, and paste the whole prompt in the chat.
