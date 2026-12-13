# HexPiece: handoff at 6.0.6 (then read next-ai-6.0.5.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 5 below) and POINT ONE (section 6 below) are repeated in every handoff and every next prompt.**

The version after 6.0.6 is 6.0.7.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.4 | the three styles' hits placed where they are thrown; the salvage chest on the five-minute countdown | Build and Release green |
| 6.0.5 | new sounds for the three fighting styles and the Swordsman's blades | Build and Release green (`4d39b74`) |
| 6.0.6 | hit weight, new impacts and reworked animations for Black Leg, the Six Powers and Iron Fist | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's request behind 6.0.6

After 6.0.5, HexB1tDev was not happy with the three fighting styles. Asked what was wrong, HexB1tDev answered:
- what: the moves themselves (the M1s included);
- which: Black Leg, the Six Powers and Iron Fist, all three equally;
- why: the animations look bad, the hits have no weight, the effects look cheap;
- the sounds are fine: do not change them.

The Swordsman's moves and animations are still not to be touched.

## 2. What 6.0.6 made

### 2.1 Hit weight (style/BlowFeel, pure and tested in StyleTests.blowFeel)

- **Stepping in** (server/Blows.close, called by StyleServer a few ticks before each blow, and by IronFist's M1).
  - The clips' limbs reach about 0.7 to 0.8 blocks ahead at their hit ticks, while the styles' hit reach is 3.3 to 3.8 blocks, so
    blows used to land two blocks short of the body.
  - Now the user is pushed toward the nearest foe in the blow's arc over CLOSE_LEAD (3) ticks (BlowFeel.closing solves the velocity
    for the ground's or the air's drag). The gap closed is at least 0.2 and at most 2.4 blocks.
  - Blows.stop damps the user's horizontal speed on the hit tick.
  - Skipped for line hits, arcs of 180 degrees or more, DASH and LEAP moves.
- **Hit-stop on the striker** (client/ClipPace).
  - An IAnimation wrapped round the clip on the `haki_layer` ModifierLayer. It holds the clip for BlowFeel.pause ticks (LIGHT and
    MEDIUM 2, HEAVY 3, FINISHER 4), never more than LAG_MOST (5) behind, then plays half again as fast until it is back on time.
  - StyleVfx, FirstPersonHand and FirstPersonLegs subtract ClipPace.lag so trails and hands follow the held clip.
  - The IAnimation stub gained getFirstPersonMode and getFirstPersonConfiguration. They are cited in verify/api-allowlist.txt with
    ModifierLayer's getAnimation and setAnimation (lombok's getter and the setter, both on the erasure of T, IAnimation).
- **The struck body's flinch** (network/S2CBlow, id 71, PROTOCOL "58"; client/fx/BlowFx).
  - Sent by Blows.felt from StyleCombat.land, AirServer's bullets and IronFist.hit.
  - The body is leant back along the blow (BlowFeel.lean: 11, 17, 25, 30 degrees by weight), trembles through the hit-stop
    (BlowFeel.hold), then springs back. It is drawn in RenderLivingEvent.Pre and Post.
- **Finishers knock down** (Blows.felt to Knockdowns.knocked with a delay).
  - The original's Impact.hit holds the body for the hit-stop, then the rag doll of client/fx/Tumbles throws it.
  - This applies only to bodies at most 2.6 tall and 1.2 wide.
  - Tumbles now lands in a puff of dust (`thud`), where it used to splash water from the Fishman Karate days.
- **Iron Fist through the impact system.** IronFist.hit has a weight overload: Impact.hit with StyleCombat.spec, then Blows.felt.
  - M1: IronMove.PUNCH_WEIGHTS {LIGHT, MEDIUM, MEDIUM, FINISHER}.
  - HEAVY: Fist of Love, the shock wave, the aimed hole, the Blue Hole slam, infinitum's last blow and Galaxy Impact.
  - FINISHER: Galaxy Divide and the Ryou launch.
  - The barrage's pull keeps the old push.

### 2.2 Effects

- **style/StyleArt.impact** is rewritten. IMPACT_LIFE went from 7 to 10, and the size scales by weight. Its layers:
  - a flash (glow shell and core);
  - a rim-lit shock ball;
  - a shock ring across the blow;
  - a through-ring from size 0.95;
  - a cone of force streaks out of the far side;
  - sparks with drag and gravity;
  - grit shards on heavy blows.
- With the Haki look, every line is red and only the flash core is near-black: no black rays or rings, under the no-black-lines rule.
- **ironfist/IronArt.blow** now lays StyleArt.impact under its own pressure ring and rays.
  - The impact uses the SHOCK look, or the Haki look when coated.
  - Its size comes from BLOW_IMPACT {0.85, 1.0, 1.05, 1.6} per punch.
  - IronArt's own knuckle flash shells and coated sparks were removed (the impact draws both), and its rays cut to 4, or 6 on the
    Hammer. This keeps DragonTests.ironArt's budget: eight coated punches at once draw at most 3798 quads, under its 4000.
  - The impact's force streaks are now 7 + 5 × heavy and its sparks 8 + 7 × heavy. A size-1.0 impact peaks near 760 quads.
- **Limb smears** (StyleShow) are longer: TRAIL went from 2.6 to 3.4 ticks and the reach past the limb end from 1.12 to 1.2.
  - A limb end below 0.3 blocks from the feet leaves no smear (LOW_FLOOR and LOW_FADE), so a foot swept low never draws along the
    floor.

### 2.3 Animations (tools/style_anims.py)

- **on_target** (ON_TARGET, HEAD_TURN 0.7, HEAD_TIP 0.6), applied to every beat of the three styles' clips:
  - the head turns back against the body's yaw, unless the beat sets the head's yaw or the body has turned more than 100 degrees;
  - the head tips against the body's pitch minus its bend, when the beat leaves the head level (within 3 degrees);
  - nothing changes when the body pitch is beyond 60 degrees (flips, handstands).
- **Épaule** is a real axe kick:
  - the foot is held at 1.52 blocks on the toes at tick 5;
  - it is chopped down through 1.21 at the blow (tick 6) and on to 0.44 at tick 7.
- **The Iron Hammer** has its legs planted. It is left out of FREE_LEGS and added to GROUNDED.
  - The weight rocks back as the fist is cocked, then a lunge is stepped in under the blow (body z -0.16 to -0.2).
- **The punches lean into the blow:**
  - Finger Pistol: bend 12;
  - Shave's finger: bend 14;
  - jab, cross and hook: bend 9, 15 and 11.
- Regenerated: every style clip JSON and client/npc/StylePoses.

### 2.4 What was judged

- Renders:
  - StylePreview `--close` (the dummy stood at BlowFeel.contact, flinching per BlowFeel.flinch) with `--view` 70, 95, 105, 120;
  - anim_preview's front, three and side views of the M1 clips;
  - FxPreview of Iron Fist's four punches, plain and coated.
- StyleTests passed (7133 checks). The full build passed.

## 3. NEXT

1. Whatever HexB1tDev says of 6.0.6's weight, impacts and motion.
2. If more is wanted on the animations, look first at:
   - Black Leg's hands: always behind the back, so the arms never move;
   - the short punch clips: 6 to 8 ticks with a one-tick wind-up, whose hit ticks are fixed by IronMove and StyleMove;
   - the Six Powers' upright stance.

   Keep every hit tick (StyleTests checks the clip has a keyframe there).
3. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3).
4. Request-quoting comments: rewrite as files are touched.
5. The fleet: keep testing crews and pets on every hull.

## 4. The tools

As in next-ai-6.0.5.md, plus:
- StylePreview has `--close` (the dummy at the blow's contact, with its flinch) and `--cell WxH`.
- A rig evaluator is easy to make from tools/style_rig.py: `end(spine(pose), "rightLeg")` gives a foot's place in blocks (x left,
  y up from the feet, z forward).

## 5. THE CREDIT RULE (unchanged; repeat it in every handoff and next prompt)

- HexPiece is HexB1tDev's mod. Everything published (release notes, README, LEGAL.md, CREDITS.md, commits, mods.toml, in-game text)
  is written as HexB1tDev publishing it: strictly professional, the mod in the third person, never addressing HexB1tDev or the
  player ("you"), no testing notes, no emoji.
- No trace of AI anywhere published:
  - commit as HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>;
  - no Co-Authored-By or session trailers (this overrides any default that adds them);
  - no mention of AI tools, their makers, an assistant or a model name;
  - never HexB1tDev's own email.
- Keep every One Piece / Mojang disclaimer:
  - the notice header on every Java and Python source;
  - README, LEGAL, CREDITS, LICENSE, mods.toml and every release say that HexPiece is an unofficial, non-commercial fan work based on
    ONE PIECE by Eiichiro Oda, owned by Eiichiro Oda, Shueisha and Toei Animation, that HexB1tDev does not own the source material,
    and "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- New code comments are neutral design notes that never quote chat. Rewrite old quoting comments as files are touched.

## 6. POINT ONE (unchanged; repeat it in every handoff and next prompt)

Every fruit's effects are 3D FireMesh geometry like the Light, Gura and Magma fruits'. Clips key no leg or head, and every move has a
first-person hand move. With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning; a move ending in an
explosion throws it out of the explosion. No black impact lines, no ground tracers, cutscenes in the third person. Sounds: CC0, the
game's own, or (since 6.0.5, HexB1tDev's decision) HexPiece's own made with the generator for the styles and the swords.
