# HexPiece: handoff at 5.9.7 (then read next-ai-5.9.6.md, next-ai-5.9.5.md sections 2 and 4 for Galaxy Impact, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.9.5 | Galaxy Impact rebuilt: a cutscene, a ten-arrow mini-game, the galaxy overhead (next-ai-5.9.5.md) | Build and Release green (`1dcbbb2`) |
| 5.9.6 | chests: a countdown over each, pulled in by a click into the hand, opened only from the hand | pushed `ef12b3f`: check Build and Release |
| 5.9.7 | Iron Fist: the four-blow punch chain, Galaxy Divide as a beam, Galaxy Impact's opening in the third person, no black impact lines | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's corrections this version (they are rules now, in CLAUDE.md under POINT ONE)

- **No black manga impact lines, ever**: "I hate, and I've never been a fan of these lines you keep putting like in every move. The black
  lines, like to demonstrate the impact, look bad." IronArt.impactLines is gone; IronArt.INK became EMBER (0xFF7A6A); the Mochi fruit's
  pinkBurst splinters and storm streaks are DEEP pink, and Oblivion's 16 black rays are gone (the solid black MochiArt.INK cones stayed:
  they are shapes, not impact lines). A hit reads through light, rings of shock, sparks and debris.
- **No ground tracers**: "I don't want any ground tracers. Anything that like goes along the floor like a trail ... the moves are usually
  sometimes going to be fired in midair." Nothing is drawn along the floor as a trail, seam or row. Still to audit against this rule:
  the Mochi fruit's scorchWhirl ground arcs and any other move that lays effects along the ground (Galaxy Impact's leap ring and dust
  are a burst round the launch point, not a trail).
- **Galaxy Divide** "is pretty much a punch forward that is a beam, and upon impact, it divides things in the middle. It's not a wave of
  air." Done (section 2).
- **Galaxy Impact's first-person opening** "looks horrible ... the fist is barely ... you can barely see it" (the arm filled the view,
  the hand move pulled it to the eye, the FOV narrowed, dust puffs sat in front). The whole cutscene is now in the third person
  (section 2). Galaxy Impact itself: "it's perfect. I love the move."

## 2. What 5.9.7 made

- **The punches (IronMove.PUNCH, server/IronFist.punch)**: a chain of four clips, style_brawler_m1_jab / _straight / _hook / _hammer
  (tools/style_anims.py; the old punch_l / punch_r clips are gone). IronMove: PUNCH_CLIPS, PUNCH_EVERY {6,7,8,14}, PUNCH_HITS (the
  clip's beat), PUNCH_REACHES, PUNCH_DAMAGE {4,4,5,7}, PUNCH_PUSH, PUNCH_LIFT, PUNCH_COATED, COMBO_KEEP 12; `nextPunch(last, since)`
  carries the chain or restarts it from the jab. The hammer adds Impact.quake and the Conqueror's lightning (ItoMoves.lightning).
  The blow is drawn on the struck body (`struck()`: the near side at chest height). style/HandMoves: JAB, GUARD (the straight), HOOK,
  HAMMER.
- **IronArt.blow**: BLOW_SIZE per step, a light flash (shells, gold rim), spikes, the hook's crescent arc, the hammer's rings plus a
  wide gold ring. client/ironfist/IronFx.Pop carries the step (-1: the plain pressure puff of a Blue Hole miss).
- **Galaxy Divide (IronMove.DIVIDE_*, IronFist.divide / divideBeam / divideSplit)**: the leap (CROUCH 6, LEAP 10), the punch at 20
  fires the beam from the fist along the look (toward an aimed body's middle), SPEED 8 a tick, LENGTH 40, to the first wall or the
  first foe on the line. On a hit, after the travel: the split (DIVIDE_SPLIT 30 ticks) upright at the impact, HEIGHT 20, cells cut
  along DEPTH 10 within GAP 2 (Scars.fewEffects(4): only a few block-break crumbs), repaired after Craters.REPAIR + 300; foes beside the
  cut hit for 26, thrown apart, stunned 30; ConquerorAura.bolts from the impact; debris; a quake.
  - Art: IronArt.divideBeam (tapered core and sheath, narrow at the fist so it never fills one's own view; drifting stars; racing rings;
    a spearhead while it flies) and IronArt.divideSplit (a flash; ONE split at the impact: a gold ray up and down and two white
    tapered edges parting; stars flung out; a ring of shock square to the beam). shockSheet, rim and seam are gone.
  - IronFx: records Beam and Split. tools/preview/IronShots `idivide:age[:far]`.
- **Galaxy Impact's opening (client/ironfist/GalaxyFx)**: `cinema()` holds THIRD_PERSON_BACK through the whole cutscene. `shot()`
  for t < IMPACT_LOOK is `look()`: a close-up OPEN_TURN 16 degrees to the body's left of straight in front, pushed in from OPEN_OUT 1.9
  by OPEN_PUSH 0.5, looking at a point between the fist and the face (OPEN_AIM 1.45 up, OPEN_SIDE 0.14 to the right, 0.15 forward);
  the crouch's shot is blended in from it over OPEN_BLEND 5 ticks (a pull back and down with the body). The FOV kick of the look and
  the tremor/dust at the feet are gone. The clip's look pose: right arm (-85, -15, 0, -70), the fist at (-0.30, 1.52, 0.33) beside and
  before the face, the head turned 30 to it, the left arm relaxed; trembles bend -70 - 6k. The HandMoves GALAXY_LOOK track stays
  (unused while filming).
  - tools/preview/IronShots `iopen:t` draws the opening at t (the clip, the glow, the sparks). The shot in the preview's terms:
    `e:16:-2:<1.9 - 0.5 * smooth(t / 22)>:-0.14:1.45:0.15`.
- **Tests**: HudTests.punchChain, DragonTests.ironArt (the blows' budget under 4000; divideBeam and divideSplit), StyleTests (the m1
  clips, the old punch clips absent, the hand tracks).
- **Rendered and judged**: the blows of each step, coated and not; the hammer without ink lines; the beam and the split from the
  side, behind and at angles; the opening's close-up at t 2, 8, 14, 21 and the pull back into the crouch at 22 to 27; the look pose
  from the front, both sides and above.

## 3. NEXT

1. **THE STYLE REWORK, continued** (the full request is in next-ai-5.9.4.md section 2):
   - **Six Powers**: Geppo as a passive multi-jump in the air (as fluid as the spider movement); Rankyaku charged by breakdancing while
     the key is held (wider the longer, bigger with Haki, cuts and repairs); better particles, M1s and Haki versions.
   - **Black Leg**: a fire toggle key that turns the moves into fire moves; far better leg fire; fluent combos.
   - **The camera**: moves (the fruits' too) keep the camera easy to control.
   - Keep to section 1's rules: no black impact lines, no ground tracers, no first-person cutscenes. Render every pose from several
     sides and every shot through the game's own camera numbers before calling it done.
2. **Audit for ground tracers** (section 1).
3. **Questions still waiting on HexB1tDev** (next-ai-5.9.4.md section 2.3; the salvage chest's timer first).
4. **Request-quoting comments**: the fleet files (Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail, ShipLook),
   lesser/LimbArt, patch/PiecePatch and src/test HudTests still quote requests; rewrite them as files are touched.
5. **The fleet**: keep testing crews and pets on every hull.
6. **Sound generation**: HexB1tDev asked whether an online sound-effect generator's API can be used. It can be reached only once its
   host is allowed in the environment and its key is given through the credential form; its output is not CC0 (POINT ONE wants CC0),
   and a free plan's licence asks for a credit naming the service, which the no-trace rule forbids. Wait for HexB1tDev's decision
   before using it.

## 4. The tools

As next-ai-5.9.6.md section 4, plus `im1:age:step[:c][:m]`, `idivide:age[:far]` and `iopen:t` in tools/preview/IronShots. The preview
classes compile into the folder FxPreview runs from first: a stale copy earlier on the classpath shadows a new one (a command that
draws "0 quads" is not reaching the new class).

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
