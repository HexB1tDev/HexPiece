# HexPiece: handoff at 5.8.5 (the Itsumade's black flame ribbon in fruit mode; every transformation in third person, with an aim reticle) (read next-ai-5.8.4.md, next-ai-5.8.3.md, next-ai-5.8.2.md, next-ai-5.8.1.md, next-ai-5.8.0.md, next-ai-5.7.9.md, next-ai-5.7.8.md, next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.8.5)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** 5.7.1 and 5.7.3 are
session A's; 5.7.2, 5.7.4 to 5.7.9 and 5.8.0 to 5.8.5 are session B's. `git fetch` before every push, read the newest handoff
before starting an item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. **THE ORDER, FROM HERE: section 2 below** (the owner's list, docs/handoff/owner-requests-5.8.3.md,
comes before the fleet's sixth part).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.8.3 | THE FLEET in multiplayer, fifth part (session B) | check |
| 5.8.4 | the new Itsumade, its beam of pure fire through everything, Ice and Magma Rare (session B) | check |
| 5.8.5 | the Itsumade's fruit-mode ribbon; every form in third person with an aim reticle (session B) | pushed with this handoff: check |

## 1. What 5.8.5 made

### The Itsumade eater's black flame ribbon in fruit mode (itsumade/ItsuSash, client/itsumade/ItsuSashFx: new)

The owner: "While in fruit mode the player a black flame ribbon appears around the player exactly like gear 5 (nika fruit) but made of
flames and black. it slowly manifests when fruit mode is triggered and vanishes when switching to another mode." Then, of the first
render: "it has 1 extra ribbon for some reason, and it's too tall".

- **The path is Gear 5's own.** The original's devilfruit/data/GearCloudShape.build(presence, flow, driftX, driftY, driftZ) is pure
  and public; its GearCloudLayer draws it round a Gear 5 body. It gives two strands in the model's frame (x the body's left, y down,
  z its back):
  - **Strand 1 (141 samples): the boa and its great loop.** Its ends hang down the chest; it goes up over the shoulders and round in
    a loop behind the head.
  - **Strand 2 (57 samples): a smaller loop behind the head.** **It is NOT drawn:** that was the owner's "1 extra ribbon".
- **The loop is pressed down** (the owner's "too tall"). Samples above KNEE -0.25 (the model's y, a little over the shoulders) are
  brought down to PRESS 0.45 of their height over it, and drawn in by up to NARROW 0.18 at the top so the loop stays round. Its top
  now stands about 2.1 blocks over the feet (the head's top is 1.88); Gear 5's stands at 2.62.
- **Drawn as the Itsumade's black flames:** ItsuFlames.arch, the creature's arch fire (black smoke rolling along a band, a dark
  purple-red glow at its rims, tongues of black flame). It goes through every 4th sample (STEP) plus the last, at most MOST 64 points,
  at SCALE 0.36 × (0.45 + 0.55 × presence).
  - **New overload `ItsuFlames.arch(..., beyond)`:** the old 7-argument call keeps 0.12 (its curve drawn 12% past each end). The
    ribbon passes 0, because 12% of a long strand shot off as a spike.
- **Always the whole path at presence 1.** Gear 5's own unrolling (a smaller presence) left black clumps floating over the head. The
  flames instead catch along the path from the top of the loop down to its ends (ItsuFlames.arch's `grown`) and thicken as it comes.
- **It comes in over GROW 40 ticks and goes over FADE 14** (ItsuSash.step).
- **Who wears it (ItsuSashFx.wears):**
  - one who owns the Itsumade fruit with its powers on (FruitClient.active);
  - not in combat mode: one's own from CombatMode.on(), others' from the server's stance broadcast (new StanceLayer.combat(id));
  - not in the Itsumade's form (new ItsuFx.transformed(id): the creature keeps the owner's own arch);
  - alive, not a spectator, not asleep.
  - Not one's own in first person (it would arch over the eye). Within RANGE 64.
- **It moves like Gear 5's** (the original's RemoteGearStates rules):
  - The trail is a spring after the body's turn: `speed = (speed + wrap(body - trail) × 0.22) × 0.62`. It is drawn TRAIL 0.6 of the
    way back toward the trail.
  - The drift (ItsuSash.drift) is against the body's own move, DRIFT 2.6 per block a tick, at most 0.3, eased 0.18.
- **Placed exactly as PlayerRenderer places the model:** translate(0,-1.501,0), scale 0.9375, flip(-1,-1,1), then the swim shift
  (0,-1,0.3) when visually swimming, then the swim or glide pitch (ItsuSashFx.pitch: setupRotations' own formulas), then
  YP(180 - yaw). Crouching lowers it 0.125 (getRenderOffset).
- **DragonTests.itsuSash (new):**
  - finite and under 7000 quads at every presence, clock and pitch (standing, gliding -90, swimming -130);
  - nothing drawn once gone;
  - comes in within 30 to 60 ticks and goes quicker;
  - its top 2.0 to 2.45 blocks high and behind the face;
  - turns with the body;
  - streams back when running and away from a sideways move.
- **Preview:** tools/preview/FxPreview shot `|isash:presence:flow[:clip[:tick[:dx:dy:dz[:lean:swim]]]]` (a body posed by a clip, as
  NikaShots' nsmoke). Renders sent to the owner: the first try (two strands, tall) and the fixed one (front, side, back).

### Every transformation in third person (client/FormView: new)

The owner: "ALL FRUITS transformed force the player into third person, and the camera adapts to it, it also aids the player when
aiming certain moves that require precision like beams, blasts, etc."

- **FormView.transformed():** one's own dragon (DragonClient.selfOut), phoenix (PhoenixFx.selfOut), Itsumade (ItsuFx.selfOut) or Gear 5
  (GearClientState.hasFruit && gearFive). These are every form the mod has. **Bakotsu's form must be added here when it comes.**
- **Each client tick (END, LOW priority) while transformed:** FIRST_PERSON becomes THIRD_PERSON_BACK, and the view it came from is
  remembered. The tick ends before the frame is drawn, so F5 cannot show first person even for a frame. Third person from the front is
  left alone.
- **When the form ends,** the remembered view comes back, if the camera is still third person from behind.
- **Not while BodyLock.stunned()** (the owner's ragdoll is first person); the form's view comes back as they get up.
- **PhoenixFx's own out/back forcing is removed;** FormView does it for every form.
- **The camera itself** stays each form's own (client/dragon/DragonCamera: pulled back to see the whole creature).

### The aim reticle (client/FormAim: new)

- **Why:** in a form the camera sits far behind and over the creature, but every move still leaves along one's own look from the eye,
  so the screen's middle is not where a beam lands. The game also draws no crosshair in third person.
- **Each frame (AFTER_PARTICLES),** in THIRD_PERSON_BACK while transformed:
  - it finds the first block (ClipContext COLLIDER) or living body (its box grown 0.3) on the look within RANGE 100;
  - it puts that point on the screen through RenderSystem.getProjectionMatrix() × the event's pose;
  - it shows nothing if the point is behind the camera (Camera.getLookVector).
- **Drawn as a GUI overlay** (registerAboveAll "hexpiece_form_aim", the nested MOD-bus class FormAim.Overlay): four 1-pixel ticks from
  NEAR 3 to FAR 8 GUI pixels round a dot, each with a dark edge (0x90101010). It is off-white (0xFFF4F0E6), and red (0xFFFF5A4A) and
  tighter (2 to 6) over a body. The render was sent to the owner.

### Also

- **New compile stubs:** LivingEntity m_21256_ getFallFlyingTicks and m_20998_ getSwimAmount; Entity m_6067_ isVisuallySwimming.
- **verify/srg-shapes.txt regenerated:** it adds those and m_21255_; it drops three ids nothing references any more.
- **verify/api-allowlist.txt:** those three proven (PieceVerify refused them before; the first full build stopped there).
- **ItsuFx.effects' doc** no longer says the beam is "wrapped in rolling black flames".

## 2. Still to do: THE ORDER, FROM HERE

1. **Common and uncommon fruits** (the owner: "the legs should not be animated unless needed, the particles need love too, the wheel
   wheel fruit looks horrible and needs all moves redone and improved, the spring spring fruit is not even turning the legs into
   springs"). Renders of each, before and after, to the owner.
2. **Bakotsu, a new Zoan Mythical fruit** (docs/handoff/owner-requests-5.8.3.md section 2, every value there).
   - Now only the untransformed set and its effects:
     - Z: Awakening, as far as the transformation can go without the model;
     - X: the Itsumade's Abyss Teleport, reused;
     - C: Frozen Impact;
     - V: Phantom Rush;
     - B: Glacial Rupture;
     - N: Underworld Pulse.
   - **The icon:** the owner's input/bakotsu/bakotsu_icon_2d.png (1254 × 1254). Bring it down to the fruits' item texture size the way
     the other fruit icons are made, never altering the owner's file.
   - **One of each fruit per world** (treasure/FruitLedger): register it the way the Itsumade is.
   - **The transformed set waits** for the owner's model and animations ("Im still making the model and animations"). When it comes,
     add its form to client/FormView.transformed().
3. **THE FLEET in multiplayer, sixth part** (next-ai-5.8.3.md section 2): pets aboard, and mobs between two ships side by side.
4. Anything the owner reports; the roars when the owner's files come.
   - **Ask the owner** whether the Itsumade's wing texture glitch ("its overlapping and glitching within eachother") is gone in 5.8.4.

## 3. The tools this work made

- **tools/preview/FxPreview `|isash`:** the ribbon round a posed body (see section 1). It needs the dragon model from
  build/dragon-cache, as every FxPreview shot does.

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
