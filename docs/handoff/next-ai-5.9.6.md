# HexPiece: handoff at 5.9.6 (read next-ai-5.9.5.md's sections 2 and 4 for Galaxy Impact, next-ai-5.9.4.md, then next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.9.3 | the lesser fruits' moves in 3D, the Kuku fruit's random dishes, the eye clip | Build and Release green |
| 5.9.4 | chests of provisions: opened from the hand anywhere, still on the ground, five minutes to claim | Build and Release green (`efb9beb`) |
| 5.9.5 | Galaxy Impact rebuilt: a cutscene, a ten-arrow mini-game, the galaxy overhead (next-ai-5.9.5.md) | pushed `1dcbbb2`: check Build and Release |
| 5.9.6 | chests: a countdown over each, pulled in by a click into the hand, opened only from the hand | pushed with this handoff: check Build and Release |

## 1. What 5.9.6 made (the crates, HexB1tDev's correction of 5.9.4)

HexB1tDev asked for a Minecraft countdown over every chest that spawns, 5:00 down to 0:00 and gone at 0; a right-click on a chest in
the world (at sea) must not open it but pull it in as the hook does and put it in the hand; it opens only with a right-click while held.

- **fleet/FloatingCrate**: a synced `LEFT` (ticks left; the server sets it every whole second, at spawn and after a load) and `left()`.
  A click with anything but the crate spear calls `reelTo(player)` (the spear's own reel: REEL_SPEED 0.7 a tick, caught at CATCH 1.6),
  never opens it; `open` is gone. `caught` puts the chest in the main hand when it is empty (`m_21008_`), otherwise the inventory, or at
  the feet. The spear still spears a chest within reach and hooks one from afar.
- **fleet/ChestArt**: `countdown(ticks)` (m:ss rounded up) and `countdownColour(ticks)` (white, yellow from LAST_MINUTE 1200, red from
  LAST_SECONDS 200), pure so the tests can call them (FloatingCrate's static synced fields cannot load outside the game).
- **client/fleet/CrateRenderer**: Minecraft's own name tag (`EntityRenderer.m_7649_`, already allowlisted) over the chest with the
  coloured countdown, none while it is pulled in.
- **fleet/ShipCrateItem**: unchanged: a right-click in hand opens the CrateBox anywhere (5.9.4).
- **FleetTests.crates**: the click pulls it in and never opens it; into the empty hand; the countdown's text and colours; every second
  from 5:00 to 0:00 shown once; the server's sync; the renderer's tag.
- **Rendered**: `python3 tools/crate_preview.py OUT.png --countdown=TAGS.png` (new): chests afloat with their tags as Minecraft places
  them (half a block over the 0.875 box, 0.025 a font pixel).

## 2. What 5.9.5 made (Galaxy Impact)

HexB1tDev's requests: a cutscene (first person looking at the fist, then third person, a very high jump ("It has to be really high":
70 blocks), the galaxy forming, then a mini-game of ten random arrows where WASD also counts; the faster, the sooner the punch; a miss
fires at once, far weaker and smaller; a perfect run plays a full, beautiful cinematic). Then: "The galaxy is meant to be above the
player", and on a render of the old pose: "The fist is not even like up into the sky on the fireball. Like it's just bugged into the
player's face." Both are fixed: the galaxy opens 9 blocks over the feet and the right fist is thrust straight up into it.

- **ironfist/IronMove**: the beats (LOOK 22, JUMP 30, TOP 50, HEIGHT 70, EASE 2.2, KEYS_FROM 66, KEYS 10, KEY_WINDOW 30, KEYS_MOST,
  GATHER 12, SNAP 3, FALL 6, HANG 46 / HANG_BROKEN 24, DOWN 26, DOME 50, DOME_TICKS 30, CRATER 13, DEPTH 6.5, SCATTER 600) and the pure
  functions impactPower, impactDome, impactWindup, impactHang, impactAfter, impactDomeTicks, impactDamage, impactRise, impactDescent,
  impactCharge, impactLanding. The rise's first tick stays under the server's movement check (about 7.5 blocks a tick).
- **ironfist/GalaxyKeys** (pure key run), **ui/GalaxyKeysView** (the HUD row of gems), **ironfist/GalaxyArt** (the galaxy, the
  siphon into the fist, the pulse rings, the force and burst, the bloom across the ground; `Beat` carries t, release, windup, punch,
  power, charge, sinceHit).
  - **Translucent FireMesh layers must never overlap** (debugQuads: depth tested and written, quads sorted by their middle): layered
    ribbons cut hard-edged wedges into each other. Each arm is one pre-blended strip (violet haze, body, dust lane, spine composited per
    column with `over()`), and the arms tile the disc halfway to their neighbours (NEXT/INNER/OUTER). Keep it that way.
  - The bloom (the galaxy on the ground under the dome) is drawn light (no heart, lanes or stars) to stay within the sky budget.
- **client/ironfist/GalaxyFx** (new, the cutscene): phases from S2CUoFx kind IronFist.IMPACT (1 begun, 4 a key hit, 3 the run's end,
  2 the punch, 0 cut short); C2SStyleAction codes GALAXY 48 (+hits, final) and GALAXY_HIT 64 (+hits, progress). The InputEvent.Key
  subscriber plays the keys; the shots: first person, the crouch, the leap from the ground, BELOW (60 degrees, 9 out, 7 under the feet,
  looking 3.5 up), KEYS (behind, 10 out, 3.5 under, looking 3 up), GATHER (55 degrees, 5.2 out, level, looking 1.6 up), the force
  followed down, the wide dome shot, back to the player's camera. Shot turns: 0 in front, 90 the player's right, 180 behind.
  client/ironfist/IronFx hands IMPACT to it and calls ride/tick/draw/clear.
- **server/IronFist**: the Galaxy Impact section (GALAXY/GALAXY_HIT, impact, galaxy, impactThrow, impactPunch straight down,
  impactBlast scaled by power); forget() cuts a running impact (fx phase 0, slow falling 200 ticks if airborne).
- **The clips (tools/style_anims.py)**: style_brawler_impact (400: the look, the crouch, the leap fist first, the reach), _impact_punch
  (88: the fist drawn back as the galaxy pours in, the dive punch straight down, the landing) and _impact_snap (57). style/HandMoves:
  GALAXY_LOOK for the look, DOWN for the punches.
  - **StyleRig's body pitch is positive = leaning BACK** (StyleRig.place), negative = forward; limb pitch keeps Minecraft's sense (arms
    -180 straight up; legs + backward). Body roll + lifts the right shoulder. Minecraft arms are short: a straight-up arm only reaches
    the head's top, so the reach leans the body away from the arm (roll 13) and rolls the arm out (-26) to stand the fist clear of the
    head. The fist's place in game comes from the clip itself (client/FirstPersonLight.fist, StyleRig.limb 0.95 along the arm).
- **Tests**: HudTests.galaxyImpact (rise/descent smooth, power, dome, windup, charge, the keys, the byte codes), DragonTests.ironArt
  (the scene, force, burst and bloom budgets).
- **Rendered and judged**: the forming galaxy, the keys shot, the gather, the punch and the force, the broken run, the bloom and dome,
  the keys HUD (GalaxyKeysPreview), the hand track (HandPreview), the poses from every side (`ipose`).

## 3. NEXT

1. **THE STYLE REWORK (resume it now)**, version by version (the full request is in next-ai-5.9.4.md section 2):
   - **Iron Fist**: the M1 combo (more detail, satisfying hits, the new 3D effects on every hit) and **Galaxy Divide** (flashier with
     far fewer particles). Galaxy Impact is done (5.9.5).
   - **Six Powers**: Geppo as a passive multi-jump in the air (as fluid as the spider movement); Rankyaku charged by breakdancing
     (wider the longer, bigger with Haki, cuts and repairs); better particles, M1s and Haki versions.
   - **Black Leg**: a fire toggle key that turns the moves into fire moves; far better leg fire; fluent combos.
   - **The camera**: moves (the fruits' too) keep the camera easy to control.
   - "careful with the camera and the effects ... these styles come before the fruits ... the face of our work": render every pose
     from several sides and every shot through the game's own camera numbers before calling it done.
2. **Questions still waiting on HexB1tDev** (next-ai-5.9.4.md section 2.3; the salvage chest's timer first).
3. **Request-quoting comments**: the fleet files (Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail, ShipLook),
   lesser/LimbArt, patch/PiecePatch and src/test HudTests still quote requests; rewrite them as files are touched.
4. **The fleet**: keep testing crews and pets on every hull.

## 4. The tools

As next-ai-5.9.3.md section 3, plus:
- tools/preview/IronShots: `igal:form[:spin]`, `iscene:t[:release[:hits[:sinceHit]]]` (the user at the top, the fist taken from the
  clip), `ibloom:age`, `ipose:tick:clip` (a clip alone on the ground with a small glow on the fist).
- A shot of GalaxyFx in the preview's terms: yaw = -turn, target y = top + lookUp, pitch = atan2(up - lookUp, out) (negative below),
  distance = hypot(out, up - lookUp).
- tools/preview/GalaxyKeysPreview out-dir (the HUD's states), HandPreview out.png --to 30 style_brawler_impact.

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
- **Versions**: x.y.9 is followed by x.(y+1).0, one version per push.
- **Pushes**: a push is done only when GitHub's Build (and Release) runs end green. Run the full `python3 build.py` before every push.
- **Renders**: render and judge every visual change; never claim anything was tested in game.
- **Imu and Leopard**: gone for good.
- **Client-only code**: only in `client` packages.
- **Owner's files**: never altered in place.
- **Usage**: at 99% of the weekly usage, stop and write the handoff and the next prompt, and paste the whole prompt in the chat.
