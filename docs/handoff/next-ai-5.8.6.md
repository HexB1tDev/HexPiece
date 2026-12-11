# HexPiece: handoff at 5.8.6 (the Spring Spring fruit's springs, the Wheel Wheel fruit's wheels, no leg animation on the lesser fruits) (read next-ai-5.8.5.md, next-ai-5.8.4.md, next-ai-5.8.3.md, next-ai-5.8.2.md, next-ai-5.8.1.md, next-ai-5.8.0.md, next-ai-5.7.9.md, next-ai-5.7.8.md, next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.8.6)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** 5.7.1 and 5.7.3 are
session A's; 5.7.2, 5.7.4 to 5.7.9 and 5.8.0 to 5.8.6 are session B's. `git fetch` before every push, read the newest handoff
before starting an item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. **THE OWNER SENT FIVE NEW REQUESTS after 5.8.5: docs/handoff/owner-requests-5.8.6.md, VERBATIM,
with their files under input/ (the Bakotsu's model and clips, Pyrrhax reworked, the labelled roars, the bosses' themes, the SandWorm
fruit). THE ORDER, FROM HERE: section 2 below.**

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.8.4 | the new Itsumade, its beam of pure fire through everything, Ice and Magma Rare (session B) | Build and Release green |
| 5.8.5 | the Itsumade's fruit-mode ribbon; every form in third person with an aim reticle (session B) | check |
| 5.8.6 | the springs and wheels, the lesser fruits' own clips (session B) | pushed with this handoff: check |

## 1. What 5.8.6 made

The owner (owner-requests-5.8.3.md section 1's end): "Common fruits and uncommon need some love and improvement, the legs should not be
animated unless needed, the particles need love too, the wheel wheel fruit looks horrible and needs all moves redone and improved, the
spring spring fruit is not even turning the legs into springs."

### The springs and wheels (lesser/Limbs, lesser/LimbArt, client/lesser/LesserLimbs: new)

- **lesser/Limbs (pure): where the limbs go and how they move.**
  - The body's measures at the player's scale: hips HIP 0.704 over the soles and HIP_X 0.111 to the sides; shoulders SHOULDER 1.29
    up and SHOULDER_X 0.31 out.
  - **The spring legs are a damped spring** on their length (hip to sole): `speed = (speed + (target - length) × PULL 0.32) × KEEP 0.62`,
    held within COILED 0.42 and 1.6 × REST. The target is COILED while the body winds up, REST (= HIP) on the ground, STRETCHED 0.98 in
    the air. A landing takes `min(0.4, fall × LANDING 0.55)` off the speed: they squash and bounce back past rest.
  - drop(length, grounded): how far the body is let down onto them (on the ground also raised as they bounce past rest; in the air
    never raised).
  - roll(angle, distance, radius): a wheel turns as far round as it rolled. blur(perTick): spokes to a disc from 0.15 to 0.75 rad a tick.
  - Wheels: LEG_WHEEL 0.3, ARM_WHEEL 0.34, BALL_WHEEL 0.95; the leg wheels WHEEL_X 0.17 out (a hand's gap between them), WHEEL_WIDTH 0.14.
- **lesser/LimbArt (pure 3D art, FireMesh.Sink like every fruit's):**
  - coil (a helix tube of WIRE_SIDES 6 × PER_TURN 12 faces a turn, its ends closed);
  - cylinder and box;
  - springLeg (a collar, the coil, a plate, a boot with a sole and a steel toe cap);
  - springArm (the coil, ARM_TURNS_A_BLOCK 6, and a leather glove);
  - wheel (a treaded torus tyre, TREADS 18, a steel rim each side, 6 spokes, a blur disc, a hub with brass caps);
  - strut (a fork from the hip down to the axle's outside).
  - Every face lit from above (LimbArt.light: the world's light at the body, as SoruFx.light makes it).
- **client/lesser/LesserLimbs:**
  - **Messages** (handed on by LesserFx):
    - BaneKit.SPRINGS 485 (the legs springs for ticks; bx coil ticks; by flight ticks head first along ax, ay, az; bz 1: legs again
      SETTLE 12 ticks after landing; ticks 0: the flight cut short);
    - BaneKit.SPRING_ARM 486 (the right arm a spring along ax, ay, az, size blocks long, ticks);
    - ShariKit.WHEELS 484 (bx LEGS 0 / ARM 1 / BALL 2 for ticks; ticks 0 puts them away).
  - **Each client tick:** the spring pulled toward its target, a landing's squash, the wheels rolled by the body's move along its facing
    (the arm wheel whirls at 1.4 rad a tick).
  - **RenderPlayerEvent.Pre (LOW):**
    - **The ball:** the body is not drawn (the event cancelled), one great wheel drawn instead, growing over 3 ticks.
    - **Otherwise** the legs and pants (springs or wheels) or the right arm and sleeve (the punch, the strike) are hidden on the model.
      The crouch pose is cleared (as client/fx/StandUp does).
    - **The body is lowered** onto the springs (Limbs.drop). In the Spring Cannon's flight it is turned head first about its middle
      (0.9 up), along the flight's own yaw: by at most FLIGHT_LEAN 80° and never past the way's angle from straight up, tipped over
      FLIGHT_TIP 3 ticks.
    - Not while asleep, riding, swimming, gliding or a spectator.
  - **RenderPlayerEvent.Post (LOWEST):** the limbs drawn in the body's frame (already lowered and leaned as the body is), then
    everything undone in reverse.
  - **Known limit:** leg armour and boots are drawn by the armour layer, which this does not hide, as PhoenixFx's wings do not hide arm
    armour.
- **The old flat wheels** (LesserFx's Wheels, LesserArt.wheel, LesserArt.STEEL and RIM) are gone. LesserShots' wheel shot uses LimbArt's.

### The servers (server/BaneKit, server/ShariKit)

- **BaneKit:**
  - punch: the clip bane_punch; it sends SPRING_ARM (length to the foe or wall). The dust puffs along the line are gone; there is a
    puff where the fist lands.
  - jump: bane_coil, then bane_launch; SPRINGS(COIL + SPRINGS_MOST 100, coil COIL, until landed).
  - hopper: SPRINGS(HOPPER_TICKS + 12); bane_hop on each bound.
  - cannon: bane_coil, then bane_cannon at the launch; SPRINGS(COIL + 100, coil, flight CANNON_TICKS along the look, until landed). A
    foe or a wall sends SPRINGS ticks 0 (the body rights itself).
- **ShariKit:**
  - wheels(player, mode, ticks);
  - drive: shari_drive, LEGS, grit behind each wheel;
  - strike: shari_strike, ARM 11 ticks, grit and CRIT sparks where it grinds;
  - charge: shari_drive, BALL; at a foe or a wall BALL 0 and sparks.

### The lesser fruits' own clips (tools/lesser_anims.py: new)

- **9 clips, keyed like every fruit's** (tools/gura_anims.write_parts: the arms and the upper body only; never a leg, never the head):
  bane_punch, bane_coil, bane_launch, bane_hop, bane_cannon, shari_drive (160 ticks, swaying), shari_strike, beri_scatter (BeriKit's
  scatter; was observation_dodge_back) and bomu_propel (BomuKit's propulsion; was gear5_rocket).
- **style/HandMoves:** a first-person hand move for each.
- **Sube's kick keeps light_dash_kick** (it is a kick: the leg is needed).
- Renders (tools/anim_preview.py) judged and sent to the owner, with the springs and wheels on a player (FxPreview `lspring`, `lwheel`,
  `lwball`).

### Particles

- **Kiro's press:** LARGE_SMOKE and CRIT over the rings.
- **Sube's slide:** a SPLASH slick behind.
- **Bomu's shot:** more SMALL_FLAME and a CRIT spark on its fuse.
- **Kuku's cooking:** SMALL_FLAME at the hands.
- **A deeper pass is still open:** 3D effects for the other lesser fruits like the big fruits' (POINT ONE).

### Tests

HudTests.limbs (new):
- **the spring:** coils within 0.02; a landing squashes it more than 0.12; it bounces past rest and settles within 0.01;
- **drop, roll and blur;**
- **the art's bounds:** a spring leg from the ground to the hip, more than 200 faces; a wheel within its tyre;
- **the lesser kinds** each their own within 480 to 499;
- **every Lesser.animate clip of the eight lesser kits** exists and keys no leg (but light_dash_kick).

## 2. Still to do: THE ORDER, FROM HERE (docs/handoff/owner-requests-5.8.6.md, VERBATIM there)

1. **The labelled roars and the bosses' themes** (requests 3 and 4).
   - input/sounds/labeled/New_Labeled_Sounds.zip: ItsumadeRoar, KrakenRoar, PyrrhaxRoar#1 and #2, Bakotsu#1.
   - input/boss_themes/Themes_bosses.zip: Pyyrhax_theme 60 s and Kraken_Theme 180 s, each to loop while its boss lives.
   - All are MP3: make OGG with ffmpeg the way tools/owner_sounds.py does, never altering the owner's files.
   - A theme must stop when its boss dies or despawns, be heard by the players near it, not stack, and fade out.
2. **Pyrrhax reworked** (request 2): input/pyrrhax_rework/HexPiece_-_Pyrrhax_Rework.zip (GeckoLib geo, animations and texture). It
   replaces the current Pyrrhax model. Its behaviour:
   - it looks at near players;
   - it always spawns flying and crash-lands by the player with a roar (a cutscene), even when summoned by the command;
   - it bites;
   - it flies off to gain distance, then shoots slow, dodgeable fireballs or breathes fire;
   - it slams its front paws for an earthquake that shakes the players' cameras hard.
3. **The bubble transformation** for the Itsumade and the Bakotsu (a black bubble forms round the player, covers them, bursts, and
   they are the creature; third person). **Then the Bakotsu itself** (request 1):
   - its model and every move's clip are in input/bakotsu/Bakotsu_-_Dread_Moves.bbmodel (and Steady_Gallop);
   - its spec is owner-requests-5.8.3.md section 2;
   - its ribbon in human form like the Itsumade's;
   - its form added to client/FormView.
4. **SandWorm** (request 5): a Mythical Zoan.
   - Its model is input/sandworm/Ju_Peter_-_Sandworm_Ground_Motion.bbmodel and its 2D icon input/sandworm/2dmodel.zip.
   - It transforms by the bubble, and its full form is slower than every other.
5. **THE FLEET in multiplayer, sixth part** (next-ai-5.8.3.md section 2): pets aboard, mobs between two ships side by side.
6. **Ask the owner** whether the Itsumade's wing texture glitch is gone (5.8.4).
7. **The lesser fruits' deeper effects pass** (section 1, Particles).

## 3. The tools this work made

- **tools/lesser_anims.py:** the 9 lesser clips (`python3 tools/lesser_anims.py`).
- **tools/preview/FxPreview:**
  - `|lspring:length[:armLength]`: the spring legs at a length, and the spring arm;
  - `|lwheel:spin:blur[:1]`: the leg wheels, or the arm wheel;
  - `|lwball:spin:blur`: the ball.
  - Each uses the `without(skin, legs, rightArm)` skin filter: the player with those parts left out, as the game hides them.

## 4. THE STANDING RULE (copied into every handoff)

Every weapon comes with a category, made with its category's animations:
- Katana: as the katanas are now.
- Saber: more aggressive; Gryphon.
- Mace, renamed Kanabo: right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach, ragdolling hits, slow
  to cock, fast swing.
- Yoru: Yoru alone, the strongest blade ever.
- Gun: one-handed, badass pose, one bullet a shot, reload into the barrel. Haki gives black faster bullets through up to 10 blocks.
  Relaxed lowered poses, spun on the hand, a running animation. The Marine Longarm is two-handed with its own clips.

Napoleon's blade is a Kanabo, coated with Haki like every blade, always slow, never dropped and never stored. POINT ONE and THE SOUND
RULE: next-ai-5.3.9.md sections 4 to 7. ONE OF EACH DEVIL FRUIT PER WORLD (treasure/FruitLedger).
