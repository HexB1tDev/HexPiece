# HexPiece: handoff at 6.0.2 (then read next-ai-6.0.1.md, next-ai-6.0.0.md, next-ai-5.9.9.md, next-ai-5.9.8.md, next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md sections 2 and 4 for Galaxy Impact, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

The version after 6.0.2 is 6.0.3.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.0 | the view kept steady, Sky Walk, Diable Jambe lit with a turn, the fire on the bent knee | Build and Release green (`9640767`) |
| 6.0.1 | every Black Leg move rebuilt on the show's kick course | Build and Release green (`043ef73`) |
| 6.0.2 | every Six Powers move rebuilt on the Rokushiki; Storm Leg's charge a breakdance routine | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's requests behind 6.0.2

- Every ability redone, the M1s and M2s rethought, from references of ONE PIECE rather than invented (next-ai-6.0.1.md section 1).
  6.0.1 did Black Leg; 6.0.2 does **Six Powers**. **Iron Fist is next** (section 3).
- While 6.0.2 was being made, HexB1tDev added: "the breakdance needs more sequences not just spinning on the head". The old charge was
  one spin upside down on one straight arm, and on this rig a body upside down on a straight arm always has its head at the hand's
  height, so it read as a head spin. 6.0.2 replaced it with a routine of several breaking moves (section 2.2).

References (WebSearch only: the fandom wiki is outside the network allowlist and fetching it through a mirror was refused as
unauthorised; never get round a blocked site): the CP9's Rokushiki. Shigan is a finger driven into the body like a bullet; the agents
fight with the other hand behind the back. Rankyaku is a kick so fast that the air it cuts flies on as a blade; Kaku's Rankyaku "Amane
Dachi" is thrown spinning on one hand. Soru kicks the ground many times in an instant. Tobu Shigan "Bachi" flicks bullets of air off the
fingers. Shigan "Madara" is a flurry of finger pistols at many spots. Tekkai hardens the body; Kami-e makes it as light as paper so blows
blow it aside; Rokuogan is both fists pressed against the target and the force released at once.

## 2. What 6.0.2 made

### 2.1 The moves (style/StyleMove, clips in tools/style_anims.py six_powers)

| slot | move | ticks | hit tick: weight | notes |
|---|---|---|---|---|
| M1 1 | Finger Pistol (right) | 8 | 3: light | the left hand behind the back; the finger at chest height (-0.06, 1.29, 0.72) |
| M1 2 | Finger Pistol (left) | 8 | 3: light | the right behind the back |
| M1 3 | Storm Leg | 12 | 6: medium | the leg whipped flat across the chest right to left (foot about 1.13 high); a small blade flies on (SixFx.small) |
| M1 4 | Flying Finger Pistol: Plectrum | 14 | 7: finisher, throws | new (was the palm). Three bullets in a fan (StyleServer.BACHI_FAN 9, 0, -9 degrees, BACHI_SCALE 0.75); plain air without Armament Haki (AirServer.shoot's `plain`, AirFx draws WaterMesh.AIR), Haki-coated with it |
| heavy | Shave | 10 | 6: heavy, stuns 10, pushes | a running crouch with the legs in a blur (1 to 4), the Finger Pistol at 6 |
| Z (A) | Storm Leg charged | held | release: blade at Rankyaku.KICK | server/SixPowers; the routine in 2.2 |
| X (B) | Iron Body | 40 | guard | wide low stance, fists clenched, a slow flex at 9, 17, 25, 33 |
| C | Spotted Finger Pistol | 28 | 8 jabs and a last one | jabs alternate hands at the chest, stomach and shoulder (1.26, 1.02, 1.41 high) |
| V | Paper Art | 40 | dodge | hands behind the back; sways, arches, sways, folds, the feet planted |
| B | Six King Gun | 24 | 14: finisher, quake | fists gathered at the hips, brought together in front at about 1.08, let go at 14 |

The NPCs' Storm Leg (SP_BLADE, clip `style_six_powers_blade`) is the release's sweep thrown from standing, its blade at 7. Moon Walk
is rebuilt with Black Leg's Sky Walk (section 2.3).

- **First-person hand moves (style/HandMoves)**: SHIGAN, BEHIND (a small draw back to the hip), STORM, BACHI, SHAVE, IRON (flexing with the
  clip), PAPER (swaying with the clip), KING, SWEEP_LEG; LOW for the charge. Every track stays on screen (StyleTests.hands).
- **Effects**: AirFx now starts each Six Powers blow's air at the fingertip or the foot that struck, found on the clip with the rig
  (AirFx.tip: StyleShow.strikes, StylePoser.sample, StyleRig.limb). A straight blow pushes two rings along its line, a round one a ring
  round the body. Shave and the Shoulder Charge kick up dust once, where the dash starts: StyleFx no longer drops dust every tick of a
  dash (that was a row of dust along the floor, a ground tracer).
- **Generator**: tools/style_anims.py packs long clips into pieces in StylePoses (POSE_PIECE): one method's code may not pass 64 KB. A
  beat may carry a fourth item, its own easing for some channels (the routine's turn wrapped by a constant beat while the rest moves on).

### 2.2 Storm Leg's breakdance (the charge clip `style_six_powers_rankyaku_charge`, 204 ticks)

- **The routine**: down onto the hands (3 to 5), footwork kick-outs (5 to 23: crouched on one hand and foot, the other leg shot out
  along the floor, sides in turn every 3 ticks, turning 12 degrees a tick), flares (27 to 62: leant back on both straight arms, legs in a
  wide V, 40 a tick, rocking), backspin (66 to 92: on the back, knees hugged, opened out in the middle, 48 a tick), up through the crouch
  (96 to 98), the hand glide (102 to 138: flat on the bent right arm, the left hand pushing, 36 a tick), footwork (142 to 160), flares to
  the end. Between two moves the poses blend over 3 to 5 ticks, the turn's speed with them, the chin kept tucked.
- **tools/style_rig.py**: the rig in Python, the same sums as style/StyleRig (checked against PoseEval). `grounded(pose, anchor, spot)`
  sets the body's x, y, z so its lowest corner (every box: torso, head, both halves of each limb) rests on the floor and the anchor
  (hips, back or right hand: BD_ANCHOR) stands over the spot. Every tick of the routine goes through it (`breakdance_pose`).
- **The poses** (BD_GATHER, BD_KICK, BD_FLARE, BD_BACK, BD_BACK_OPEN, BD_GLIDE) were found by a small search over their angles that put
  the chosen contacts (hands, feet) on the floor and kept the rest clear. On this rig straight arms cannot hold the hips high with the
  torso upright, so the flare leans back far (pitch 75).
- **No body roll in the routine**: the rig rolls the body about the world's forward line after its yaw, so a roll tips a turned body the
  wrong way. Tilts come from the pitch and the limbs only.
- **The turn wraps**: PlayerAnimator fades by lerping the raw values, so a turn grown to thousands of degrees would spin back wildly in
  the release's 2-tick fade. The yaw is wrapped into -180..180 with a constant beat each time it passes half a turn (StyleTests checks
  it stays within half a turn).
- **The release** (`style_six_powers_rankyaku`) starts from BD_GATHER (low on the hands), springs up and sweeps the leg as before.
- **The wind** (SixArt.charge, new `legs` argument): the crescents of air are whipped round at the height the legs sweep at that tick
  of the clip (SixFx samples the clip with StylePoser and StyleRig), between SixArt.WIND_LEAST 0.5 and WIND_MOST 1.3, so it never runs
  along the floor.
- **Checks**: every tick from 5 rests on the floor (limbs no lower than -0.02, the head at least 0.06 above the floor); StyleTests
  holds the clip to the floor and to half a turn.

### 2.3 Moon Walk and Sky Walk rebuilt (both styles' air steps)

HexB1tDev, on the in-game result (two screenshots of a player in mid-air from behind, arms hanging, legs straight): "the hands keep
behind the backs ... all of a sudden when you start jumping, they just go flat on the sides, and the upwards jump is just so small ...
It should feel like you're actually kicking the air ... It just feels like a double jump, a poorly made double jump ... a flying stick".
Why it looked so: write() keys every part of a clip, so the old 7-tick clips (legs and body only) held the arms at 0, flat at the
sides; before a kick the combat stance (hands behind the back) showed in the air; after 7 ticks the body dropped back into standing.

- **Physics**: Geppo.UP 0.86 (about 4.5 blocks; it was 0.64, 2.7), FADE 0.03; SkyWalk.UP 0.74 (about 3.6), FADE 0.03, PUSH 0.5,
  PUSH_SPRINT 0.7, KEEP 0.65, FLAT_MOST 1.2. Sky Walk still rises less and drives harder than Moon Walk (StyleTests).
- **Clips** (tools/style_anims.py `air_step`, used by black_leg and six_powers): gathered at 0, the stamp at 2 (outexpo), its
  follow-through at 4, settled into the float at 9 (Geppo.KICK), then the float breathing between two poses every 10 ticks to 100
  (Geppo.FLOAT, AIR_HOLD). Moon Walk: knee up and arms swung down and back, then the leg straight down, the other knee up and both arms
  thrown up in a V over the head; the float has the arms spread. Sky Walk: a sprinter's stride, the arm on the stamping side driven
  forward to chin height (kept off the face), the other back; the float carries the run. `_l` is the whole pose mirrored.
- **The float ends on landing** (client/sixpowers/SixFx `played`, `land`, FLOATING): client/PieceHooks.played tells SixFx of every
  clip any player is told to play. While a player's last clip is an air step's, SixFx ends it with `HakiAnimations.playRemote(id,
  "__clear__", 3)` the tick they are on the ground, in water, riding or on a ladder (3 ticks after the kick at the earliest). Any other
  clip (a move thrown in mid-air) replaces the air clip and is never cut. The same for one's own body and for everyone else in view.
- **First person**: FirstPersonLegs.clip(name, tick, longest): the legs are drawn through the whole float and ended with it
  (FirstPersonLegs.ended). HandMoves MOON, SKY, SKY_L: the right hand swung with the arms, kept on screen.
- **The fall** (server/SixPowers.tick): after the air steps the fall distance is reduced by up to Geppo.CUSHION (5 blocks, what the
  first kick lifts) since the last kick, so no kick hurts on its way down; a longer fall still does. Done on the existing fallDistance
  field, no new Forge API.
- **Checks** (StyleTests.airSteps): the lifts (over 4 and over 3.2 blocks), the cushion, the clips' length, both arms over 1.8 at
  Moon Walk's stamp with one foot well under the other, Sky Walk's arms opposite and the stamping foot back, the float's arms out.
  Renders: anim_preview of both clips (front, three-quarter, side) and FxPreview `sgeppo` (the user now shown in the whole clip).

## 3. NEXT

1. **Iron Fist from references, as Black Leg and Six Powers were.** Keep HexB1tDev's own designed moves (Galaxy Impact, Galaxy Divide,
   Blue Hole, Infinitum, Mountain Crusher, Meteor Fist, Fist of Love, the punch chain) and redo their animations and effects with care
   from references of Garp's fighting (WebSearch: "Garp Galaxy Impact", "Fist of Love", "Garp Meteor"). Solve every blow onto its target
   on the rig, ground every pose that touches the floor with tools/style_rig.py (`grounded`), render with anim_preview from several sides
   and with StylePreview and FxPreview, judge, ship as 6.0.3.
2. **Questions still waiting on HexB1tDev** (next-ai-5.9.4.md section 2.3; the salvage chest's timer first) and the sound generator
   (next-ai-5.9.7.md section 3.6).
3. **Request-quoting comments**: more remain (`grep -rn -i "the owner" src patch tools build.py`); rewrite them as files are touched.
4. **The fleet**: keep testing crews and pets on every hull; check Moon Walk and Sky Walk on a deck (next-ai-6.0.0.md section 3.5).

## 4. The tools

As next-ai-6.0.1.md section 4, plus:
- **tools/style_rig.py**: `end(pose, part)`, `limb`, `head`, `torso`, `corners`, `lowest`, `grounded(pose, anchor, spot)` on the pose
  dicts the generators write. Use it for any pose that lies, crouches or stands on its hands.
- **A pose search** (not committed; easy to rebuild): vary a pose's angles at random within ranges, keep a change if it lowers the sum of
  the squared heights of the contacts (the lowest corner of each contact limb's lower half) after `grounded`, shrink the steps every 200
  tries. A few thousand tries find a pose.
- **Previews**: SixShots `scharge:time:charge[:h]` now draws the routine's clip with its wind at the legs' height.
- **A window of a long clip**: cut the keyframes between two ticks into their own JSON (ticks shifted to 0) and render that with
  anim_preview, so each move of the routine is seen up close.

## 5. THE CREDIT RULE (CLAUDE.md; repeated in every handoff and every next prompt)

HexPiece is HexB1tDev's mod, and everything published reads that way:
- **Voice**: release notes, README, LEGAL.md, CREDITS.md, commit messages, mods.toml and in-game text are written as HexB1tDev, the
  author, publishing them.
  - Strictly professional, about the mod in the third person ("HexPiece now ...").
  - Never addressing HexB1tDev, no notes about testing, no emoji.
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
- **Versions**: x.y.9 is followed by x.(y+1).0, one version per push.
- **Pushes**: a push is done only when GitHub's Build (and Release) runs end green. Run the full `python3 build.py` before every push.
  Build.yml cancels a running Build on the same branch when a new push lands: wait for the previous runs to finish before pushing.
- **Renders**: render and judge every visual change; never claim anything was tested in game.
- **Imu and Leopard**: gone for good.
- **Client-only code**: only in `client` packages.
- **Owner's files**: never altered in place.
- **Usage**: at 99% of the weekly usage, stop and write the handoff and the next prompt, and paste the whole prompt in the chat.
