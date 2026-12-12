# HexPiece: handoff at 5.9.5 (read next-ai-5.9.4.md, then next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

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
| 5.9.5 | Galaxy Impact rebuilt: a cutscene, a ten-arrow mini-game, the galaxy overhead | pushed with this handoff: check Build and Release |

## 1. NEXT: the crates (HexB1tDev's correction of 5.9.4; do this before anything else)

HexB1tDev, after 5.9.4: "when Galaxy Impact is finished, you're gonna pause the style rework, and you're just gonna check the crates
real quick, because it's not doing what I said. It should have like a Minecraft countdown, like with the text and all, like above each
crate that spawns, and like a timer counting down from 5 minutes to 0, and when 0 hits, they disappear. ... It was like you get the
crate when you right click them. Like you get the crate on your hand, just like before. But you could right click again with it on
your hand to open it, not literally right click and open it in the water. ... Right clicking it with your hand on the sea will get you
the same effect as the hook, basically. So you're gonna pull it towards you and give it to you on your hand, but you still gotta right
click with it on your hand to open it. That is a must."

So, as 5.9.6:
1. **A floating countdown** above every chest lying in the world (fleet/FloatingCrate): Minecraft-style name-tag text, "5:00" counting
   down to "0:00" from its remaining LIFE (6000 ticks), and the chest gone at 0 (the puff and TreasureServer.lost already happen at
   expiry). Draw it client-side in client/fleet/CrateRenderer as a name tag (the entity's remaining life must reach the client: a
   synced data value or the age the client already knows; check what FloatingCrate syncs). Render it with tools/preview and judge it.
2. **A right-click on a chest in the world no longer opens it.** It reels it in exactly as the crate spear's hook does (the spear's
   pull toward the player, then into the hand/inventory). Revert 5.9.4's "opens where it lies" in FloatingCrate's interact; reuse the
   spear's reel code path (find it from the crate spear item) so a bare-hand click and the hook feel the same.
3. **Opening stays from the hand only**: ShipCrateItem's right-click in hand opens the CrateBox (5.9.4), anywhere, as now.
4. Update FleetTests.crates (no open on world click; the reel; the countdown text from LIFE), the crate quests' wording if needed
   ("Claim"), and the release notes.

Then **resume the style rework** (section 3).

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

## 3. Still to do after the crates

1. **THE STYLE REWORK (paused for the crates)**, version by version (the full request is in next-ai-5.9.4.md section 2):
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
