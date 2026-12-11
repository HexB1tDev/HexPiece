# HexPiece: handoff at 5.8.4 (the owner's new Itsumade, its beam of pure fire through everything, Ice and Magma Rare) (read next-ai-5.8.3.md, next-ai-5.8.2.md, next-ai-5.8.1.md, next-ai-5.8.0.md, next-ai-5.7.9.md, next-ai-5.7.8.md, next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.8.4)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** 5.7.1 and 5.7.3 are
session A's; 5.7.2, 5.7.4 to 5.7.9 and 5.8.0 to 5.8.4 are session B's. `git fetch` before every push, read the newest handoff
before starting an item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. **THE ORDER, FROM HERE: section 2 below** (the owner's newest list, docs/handoff/owner-requests-5.8.3.md,
comes before the fleet's sixth part).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.8.2 | THE FLEET in multiplayer, fourth part (session B) | Build and Release green |
| 5.8.3 | THE FLEET in multiplayer, fifth part (session B) | check |
| 5.8.4 | the new Itsumade, its beam, Ice and Magma Rare (session B) | pushed with this handoff: check |

## 1. What 5.8.4 made (the owner's list after 5.8.3: docs/handoff/owner-requests-5.8.3.md, section 1)

### The owner's new Itsumade model (itsumade/ItsuForm rewritten for its rig)

- **Source:** input/itsumade_v5/Itsumade_Blockbench_Lite.bbmodel (the owner's), read by tools/itsu_lite_view.py (it also renders
  it as Blockbench shows it) and baked by `python3 tools/itsumade_lite_bake.py` into assets/hexhaki/itsumade/itsumade.sry and
  textures/piece/itsumade/itsumade.png: 12 parts, 13,269 faces, 48 bones, 5 clips. The model faces -Z, +X is the creature's right,
  bones ending in _L sit at -X; drawn at ItsuForm.SCALE 1.8.
- **Rig:** root, chest, neck_01/02, head, jaw, mane_L/R, tail_01..08, wing_arm/forearm/hand/tip_L/R, thigh/hock/foot/toes_L/R,
  digit1..4_base/tip_L/R. **Parts:** Beak, eyes and face; Left/Right leg and talons; Left/Right wing; Neck, torso and serpent tail
  (with fire); Throat cloud and flames (with fire); Copper mane; Jaw and tongue; Black flame arch. **Clips:** walk, bite,
  flight_slow, flight_fast, roar.
- **The black flame arch is the owner's mesh, kept as they made it** (the owner: "honestly forget the ribbon in the transformed state,
  mine looks good enough"): shaded in its own colours (the old RIBBON recolouring is gone from client/itsumade/ItsuFx.emit and
  tools/preview/ItsuPreview), grown with the form about its middle (ribbonGrown, archMid). ItsuForm's old arch, fire-bone and fold
  machinery are empty or no-ops (archBones, fireBone, fireRoot, fireTip, fireHot empty; fold, fit, flames do nothing).
- **ItsuForm.moments()** measures from the owner's clips:
  - the walk's stance: planted below lowest + 0.55 of the foot's range;
  - `strideBlocks`, which ItsuFx's foot-locked walk now uses (about 3.06 blocks; STRIDE 3.0 is only the fallback);
  - standAt, about 0.5 s;
  - the wing-level moment, levelAt 0.708;
  - the roar's widest jaw;
  - the bite's snap, biteSnap 0.66 s.
- **ItsuForm.posed()**, how each state is posed:
  - **Flight:** the stand, walk, slow, fast and glide takes are blended, and the right leg is mirrored for standing.
  - **Pouring a beam:** the body, neck and jaw are held at the slow clip's first frame, so the drawn beak is exactly where the
    server's mouthOffset starts the beam (they were 0.75 blocks apart).
  - **The bite:** its clip is remapped so the snap lands at BITE_SHUT 9/26 of the move, on the blow's tick.
  - **Body pitch:** PITCH_HOVER 0 (the owner's own slow clip already droops the tail; 10 more read as a sagging tail), PITCH_FAST
    -3, PITCH_GLIDE -4, PITCH_DIVE -48, PITCH_STALL 38, UPRIGHT 78.
  - **Wings and legs:** the wings turn for a dive and a flare. legs() strikes, carries and flares, and curls the digits.
  - **neck():** the look is shared over neck_01, neck_02 and head, aimed while charging or pouring (`bendAcross`: + is nose up;
    its sign was wrong and is fixed).
  - **The jaw** opens from the roar's widest.
  - **Then:** the tail swing, the hair, the growth, the floor and the tail kept clear of the ground.
- **Judged by renders in every state:** stand, walk, hover, fast, glide, dive, flare, land, bite, charge, pour, gust, takeoff, grab,
  carry, turn, climb, embers, sweep, rebirth, form, unform, glance (docs/handoff/itsu-v5-moves.png, sent to the owner). During this
  work the owner reported "something is wrong with the wing texture, its overlapping and glitching within eachother";
  docs/handoff/itsu-v5-wing-depth.png renders the wings from that work. Not yet confirmed in game: ask the owner whether it is gone.
- **DragonTests.itsumade, its head rewritten:** the rig whole; the 5 clips; strideBlocks within 2 to 4.5; the beak follows the look
  standing and hovering (looks -30, 0, 35); the bite's jaw wide before the snap and shut after. The arch-rigidity check now uses the
  "Black flame arch" part; ITSU_FACES 20000.

### The beam: brighter, more detailed, ONLY FIRE (itsumade/ItsuArt.beam)

The owner, of the first try's black flame tongues: "there should be no black dildos inthe beam bro its ONLY FIRE". **Nothing dark is
drawn in it.** It is used for the Itsumade's Calamity Sweep (client/itsumade/ItsuFx.beam) and the human Yokai Blast
(client/itsumade/ItsuSaintFx), both through ItsuFx.beamLine. Its layers:
- a white-hot core (two tubes, pulsing);
- a yellow sheath and an orange flame sheath;
- 6 glows along it;
- fire rolling along it: at most PUFFS 28 puffs, spaced out on a long beam and each at least big enough to touch the next;
- rings of heat racing out along it (RING_SPEED 2.4);
- white-gold streaks shooting past them (STREAK_SPEED 4.5);
- embers flung off it;
- where it goes into a wall or the ground, a molten ring, a glow and sparks;
- its sun and halo where it leaves.

**ItsuArt.crossings** (pure) finds where it goes into a wall. Every half block it tests the line's axis and four points round it at
0.75 of its width (the tunnel's wall once the server has torn the tunnel out). It marks each place the beam passes from air into
something solid: at most CROSSINGS 4, none in its first block, none where it starts already inside. ItsuFx.beamLine no longer cuts the
beam at the first block: it draws to the front and asks the client level (a block counts if it has a collision shape: grass and water
do not). It returns the first crossing, where the Yokai Blast throws its embers.

**DragonTests.itsuBeam (new):** finite and within ITSU_FACES + 12000 at every age, at widths 0.7 to 4 and lengths 2 to 100, from the
eye or not, with its rings. The real worst case is about 11,700 quads at 4 wide and 64 long (it was 17,200 before PUFFS and the glow
caps). It also proves the crossings:
- two walls each marked where the beam goes in;
- the same once the tunnel is bored through them;
- a beam poured from inside a wall marks only the next wall;
- a beam skimming over the ground marks nothing;
- never more than CROSSINGS.

Renders: docs/handoff/itsu-beam-before.png (the old beam) and docs/handoff/itsu-beam-5.8.4.png (the new one at its widths, a
100-block beam, two walls crossed; sent to the owner).

### Through everything, as Napoleon's Conquest of the Sea (server/Pierce, new)

The owner: "instead of explosing in the end it goes through blocks (like big mom's sword right click), it can damage ships and bosses
obviously".

- **Pierce.bore** tears a round tunnel along the line through Scars: nothing drops; protected and claimed blocks stay; the TERRAIN
  setting and mobGriefing are obeyed; already-torn blocks and air are skipped. Each block grows back `life - age + REPAIR` ticks
  later, which is REPAIR 80 ticks after the beam is gone.
- **Pierce.hurt** strikes every hull on the line (ShipStrikes.line). It hurts every foe whose own box, grown by the radius, the line
  crosses: a boss's great body is struck wherever the beam crosses it, not only through its middle. Each foe is also set alight and
  hit (Impact.hit).
- **The Calamity Sweep:** UoMoves.Beam has a `pierce` flag, which ItsuMoves.yokaiBeam sets. Its `pierced()` replaces the block clip
  and the end explosion (`last()` is skipped). It re-bores from the mouth when the beam has turned. It bores every 2 ticks (radius
  width × TUNNEL 0.5) and leaves the sweep's black ground fire where it first strikes, every SWEEP_FIRE_EVERY. That ground fire is the
  Itsumade's own, not part of the beam: if the owner wants it orange too, it is ItsuMoves.groundFire. It hurts every 4 ticks (radius
  width × 0.9, MEDIUM, 6 s alight) and quakes every 10 ticks.
- **The Yokai Blast (ItsuSaint.Blast.tick):** it bores every 2 ticks (radius max(0.8, width × 1.1)), throws the Conqueror's lightning
  at its first ground hit every 10 ticks (ConquerorAura.mixed: POINT ONE) and hurts every 4 ticks (LIGHT, 4 s alight). No explosion.
- **The move texts** (server/ItsuKit BLAST and YOKAI_BEAM) say "white-hot fire wrapped in roaring flames ... straight through
  everything in its way (the ground grows back), ships and bosses burnt wherever it crosses them".

### Ice and Magma are Rare

FruitRanks: HIE and MAGU are Rank.RARE (the owner: "Ice and Magma fruit demoted to Rare Rank."); Gura and Pika stay Legendary.
HudTests checks it.

## 2. Still to do: THE ORDER, FROM HERE

The owner's list after 5.8.3 (docs/handoff/owner-requests-5.8.3.md) comes first; the fleet's sixth part after it.

1. **The Itsumade's fruit mode: a black flame ribbon round the player like Gear 5's** (the owner: "While in fruit mode the player a
   black flame ribbon appears around the player exactly like gear 5 (nika fruit) but made of flames and black. it slowly manifests
   when fruit mode is triggered and vanishes when switching to another mode."). Find how the Nika fruit's Gear 5 cloud ring is
   drawn and follow it, made of black flames (FireMesh, in the Light/Gura/Magma style: POINT ONE), growing in over a second or two
   when the fruit mode (R) is chosen, fading when another mode is. Renders to the owner first.
2. **Every fruit transformation forces third person; the camera adapts and helps aim** (the owner: "ALL FRUITS transformed force the
   player into third person, and the camera adapts to it, it also aids the player when aiming certain moves that require precision
   like beams, blasts, etc."). client/dragon/DragonCamera and ItsuFx.camera already pull the camera back for the Itsumade and the
   dragons. Make it every form's rule, with an aiming aid (a reticle or the camera over the shoulder while charging a beam or blast).
3. **Common and uncommon fruits** (the owner: "the legs should not be animated unless needed, the particles need love too, the wheel
   wheel fruit looks horrible and needs all moves redone and improved, the spring spring fruit is not even turning the legs into
   springs"). Renders of each, before and after, to the owner.
4. **Bakotsu, a new Zoan Mythical fruit** (docs/handoff/owner-requests-5.8.3.md section 2, every value there). Now only the
   untransformed set and its effects (Z Awakening as far as the transformation can go without the model, X the Itsumade's Abyss
   Teleport reused, C Frozen Impact, V Phantom Rush, B Glacial Rupture, N Underworld Pulse) and the icon. The owner's icon is
   input/bakotsu/bakotsu_icon_2d.png (1254 x 1254); bring it down to the fruits' item texture size the way the other fruit icons
   are made, never altering the owner's file. One of each fruit per world (treasure/FruitLedger): register it the way the
   Itsumade is. The transformed set waits for the owner's model and animations ("Im still making the model and animations").
5. **THE FLEET in multiplayer, sixth part** (next-ai-5.8.3.md section 2): pets aboard, and mobs between two ships side by side.
6. Anything the owner reports; the roars when the owner's files come.

## 3. The tools this work made

- `tools/itsu_lite_view.py`: reads the owner's bbmodel and renders it as Blockbench shows it. `tools/itsumade_lite_bake.py` bakes it
  into the game's model.
- tools/preview/FxPreview: shot `e:yaw:pitch:dist:tx:ty:tz|ibeamx:age:reach:width:d1,d2` draws the beam with walls crossed at d1,
  d2 (`ibeam` without them). It needs the dragon model from build/dragon-cache (FxPreview's ground and scale come from it).
- tools/preview/ItsuPreview: shots `state:seconds:yaw:pitch:dist[:charge:raise:fwd]` and `clip/NAME:t:...` for the owner's clips.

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
