# HexPiece: handoff at 6.0.0 (then read next-ai-5.9.9.md, next-ai-5.9.8.md, next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md sections 2 and 4 for Galaxy Impact, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

The version after 6.0.0 is 6.0.1.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.9.8 | Six Powers: Moon Walk as a passive, Storm Leg charged by a breakdance, Spotted Finger Pistol, hand moves | Release green, Build: check (`530b399`) |
| 5.9.9 | Black Leg: Diable Jambe on N, fire moves, kicks leaving fire, smoother strings, hand moves | pushed `9446fe4`: check Build and Release |
| 6.0.0 | the view kept steady (no zoom from the moves' slowness and speed), Black Leg's Sky Walk, Diable Jambe lit with a turn, the fire on the bent knee, the air's streaks in 3D | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's corrections carried over

- Storm Leg's blade flies belly first (next-ai-5.9.8.md section 1).
- The camera "sometimes zooms too far out or too close in" (next-ai-5.9.4.md section 2): see section 2 below.

## 2. What 6.0.0 made

- **The view kept steady (ViewCalm, client/ViewCalmClient)**: the game widens and narrows the field of view with the body's speed, and
  the moves give Slowness (stuns at III, guards at II, held charges, up to V) and Speed (Supa's spurt at IV, Kiro and Shari at II and
  III): the view zoomed hard in and out through every fight. Forge's ComputeFovModifierEvent (added to stubs/ and to
  verify/api-allowlist.txt with its 1.20.1 source lines) is handled at HIGH priority: unless an item is in use (a bow, a crossbow), the
  movement factor is held between 1.0 and the sprint's 1.15 scaled by the FOV Effects setting (ViewCalm.modifier, tested in
  StyleTests.viewCalm). The spyglass returns before the event and is untouched; the moves' own ViewportEvent.ComputeFov kicks (Sky Road,
  Galaxy Impact, ClashFx, GunAim) run later on the final angle and still play. No move changes the third-person camera's distance
  (searched: no Camera.move anywhere); the camera type switches (BodyLock, WormFx, SwordCamera, GalaxyFx, GunAim) are cutscenes and aims.
- **Diable Jambe lit with a turn**: BlackLeg.toggle plays IGNITE_CLIP style_black_leg_ignite (16 ticks: a turn on the standing foot with
  the right leg swung out wide, then the burning leg drawn up bent before the body) unless a move is running; written by
  tools/style_anims.py (45 clips now, with the Sky Walk strides), hand move BALANCE, StyleTests checks the file and the hand.
- **The fire follows the bent knee (client/blackleg/LegFx.foot)**: bendy-lib (a required client mod) bends a limb's box about its middle
  in its own renderer, so the ModelPart's matrix alone gives a straight leg. The layer reads the right leg's bend from playerAnimator
  (`AnimationApplier.getBend("rightLeg")`, as client/haki/RyouHands reads the arms') and places the foot with ArmBend.bent, now general
  for any limb (`top` 0 for a leg's 0..12 box, -2 for an arm's). StyleTests checks the knee stays put, a square bend lifts the foot to
  the knee's height, and the lift equals StyleRig.limb's own bend (the first-person path), so both views agree.
- **Black Leg: Sky Walk (blackleg/SkyWalk, a passive)**: the jump pressed again in the air takes a stride off it, SkyWalk.STEPS (5)
  before landing, in or out of combat mode. It shares Moon Walk's machinery: client/sixpowers/SixFx.input moves one's own body
  (SkyWalk.kick, which goes through the general Geppo.kick(vx, vy, vz, wx, wz, push, keep, most, up); Sky Walk rises less and pushes
  harder than Moon Walk), sends C2SStyleAction GEPPO_KEY + step, and StyleServer.ironInput routes a Black Leg code at or past GEPPO_KEY
  to SixPowers.stride (counted against SkyWalk.STEPS, the fall forgiven). The fx is SixPowers.GEPPO with a.x 1 (Sky Walk) and b.y 1 when
  the leg burns: the client then draws LegFire.stride (a ring of fire punched out under the sole, a flash, seven flames thrown down and
  out; blue with Armament Haki) instead of SixArt.geppo's ring of air. Clips style_black_leg_skywalk and _l (legs and body only, like
  Moon Walk's: no hand move, the arms stay the player's own). Preview: `|bstride:age[:h]` (LegShots, drawn 2 blocks up). StyleTests and
  DragonTests (three strides in a row under 16000 quads) cover it. Black Leg's style description now names the strides.
- **The air's streaks in 3D (client/fx/AirFx)**: the streaks off the Six Powers' blows and off the hardened-air bullet's hit are
  AirFx.Streak records drawn in AirFx's own pass with FireMesh.streak (DRAG 0.8 a tick, at most 96), where they were PieceFx particles.
  The Six Powers' M1s were already 3D (StyleVfx, AirFx rings); the Air Blade's end puffs and the heavy blows' ground dust stay particles
  (debris, allowed).
- **Ground-tracer audit**: MochiV2.scorchWhirl is a ring of fire round the point a blow lands (a disc at the impact, drawn wherever it
  lands, in the air too), and StyleArt.wave is a ring of shock spreading from a ground slam: neither runs along the floor as a trail,
  both kept.

## 3. NEXT

1. **Black Leg, still open**: better moves overall (the request in next-ai-5.9.4.md section 2).
2. **The camera**: watch for any other camera complaint now that the zoom is held. Audited for 6.0.0: the moves' own FOV kicks are
   mild (Sky Road at most 10% wider with speed, Galaxy Impact's leap +14 degrees and its punch +5/+10 for a moment); the original
   jar's camera (com/hexhaki/mixin/CameraMixin, CinematicController) moves the camera only in its named cinematics: galaxy_charge and
   galaxy_impact (the original Galaxy Fist) and the thragg_* ones (Haki Grip) went with those moves in 3.5.9, the King's Grip position is
   redirected to client/dragon/DragonCamera (PiecePatch), and supreme_conqueror is a short close-up (-14 degrees at most).
3. **Questions still waiting on HexB1tDev** (next-ai-5.9.4.md section 2.3; the salvage chest's timer first) and the sound generator
   (next-ai-5.9.7.md section 3.6).
4. **Request-quoting comments**: 6.0.0 rewrote them as neutral design notes in Beds, Decks, Dockyard, FleetServer, SeaShips,
   ShipDetail, ShipLook, lesser/LimbArt, and every file this round touched (AbilityHud, UoFx, StyleInput, StyleServer, FightingStyle,
   FirstPersonLegs, StyleFx, AirFx, Powers, StyleCombat, StyleTests, tools/style_anims.py, tools/preview/UiPreview). About 2,900 such
   lines remain over some 750 files (`grep -rn -i "the owner" src patch tools build.py`): the other fleet files, patch/PiecePatch,
   build.py, src/test HudTests and DragonTests among them. Keep rewriting them as files are touched.
5. **The fleet**: keep testing crews and pets on every hull. Also check Moon Walk and Sky Walk on a ship's deck: a step is taken only
   when the body is not on the ground (`m_20096_`), so a deck must count as ground there (the deck solver's landing goes through the
   game's own move) or a jump on deck would spend a step.

## 4. The tools

As next-ai-5.9.9.md section 4. The ignition clip: `python3 tools/anim_preview.py out.png
src/main/resources/assets/hexhaki/player_animation/style_black_leg_ignite.json --frames 8 --views three,side`.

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
