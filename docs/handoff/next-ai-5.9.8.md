# HexPiece: handoff at 5.9.8 (then read next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md sections 2 and 4 for Galaxy Impact, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.9.6 | chests: a countdown over each, pulled in by a click into the hand, opened only from the hand | Build and Release green (`ef12b3f`) |
| 5.9.7 | Iron Fist: the four-blow punch chain, Galaxy Divide as a beam, Galaxy Impact's opening in the third person, no black impact lines | pushed `3bb04e3`: check Build and Release |
| 5.9.8 | Six Powers: Moon Walk as a passive, Storm Leg charged by a breakdance, Spotted Finger Pistol on C | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's corrections this version

- **Storm Leg's blade must fly belly first.** The first blade lay in the flight's plane and read as a swipe "on the side ... going
  like downwards instead of pointing the way the user's shooting it"; the second stood square to the flight with its tips curled up, and
  from behind it read as a smile ("It's facing down now. Like the bottom is meant to be facing forward"). The blade is now a crescent
  lying flat across its flight, its rounded belly leading and its tips swept back (Rankyaku.lead), leaned up by Rankyaku.PITCH 25
  degrees off the flight so the camera behind sees its face as an arch, launched from the sweeping foot's height (Rankyaku.LAUNCH 1.15,
  under the eye: seen from above, a flat crescent reads as an arch; seen from below it reads as a smile). Judge any later change to it
  through the game's third-person camera behind the player, in the first person, from above and from the front.

## 2. What 5.9.8 made

- **Moon Walk as a passive (sixpowers/Geppo, client/sixpowers/SixFx.input, server/SixPowers.geppo)**: with Six Powers as the style, a
  fresh press of jump in the air kicks off the air, STEPS 6 before landing, GAP 4 ticks apart, in or out of combat mode. The client
  moves the body (Geppo.kick: the rise UP 0.64 less FADE 0.025 a step, the movement keys' way pushed PUSH 0.3 / PUSH_SPRINT 0.46, the
  flat speed kept KEEP 0.55 and capped at FLAT_MOST 0.95), clears the fall, plays the clip (style_six_powers_geppo / _geppo_l,
  alternating legs, legs and body only; FirstPersonLegs.clip, now public, shows the legs in the first person), draws the ring and sends
  C2SStyleAction(SixPowers.GEPPO_KEY 96 + step). The server (StyleServer.ironInput routes the Six Powers' codes to SixPowers.input)
  counts the steps (reset on the ground, in water or mounted), allows a gap two ticks short of the client's, clears the fall, sends
  S2CUoFx GEPPO 680 to everyone (one's own is skipped: drawn already), the sound, and the Conqueror's lightning. Moon Walk yields to the
  Ito fruit's Sky Road (fruit keys on), Gear Fifth, Sky Road running, an elytra worn (ItemStack.canElytraFly: added to the stubs and to
  verify/api-allowlist.txt with Forge's IForgeItemStack line), creative flight, fall flying, climbing, water and screens.
- **Storm Leg charged (sixpowers/Rankyaku, server/SixPowers.hold / release / launch / Blade)**: StyleServer.press sends SP_BLADE to
  SixPowers.hold once its usual checks pass (combat mode, points, no other move running); client/StyleInput sends Z held and let go for
  Six Powers as for Iron Fist. Held: the breakdance clip (style_six_powers_rankyaku_charge, 204 ticks, a one-handed inverted spin) and
  S2CUoFx CHARGE 681 (bx 1); the body is held still on its spot (SixFx.input zeroes the keys); a spin sound every 8 ticks; at MOST 200
  ticks it goes by itself; knocked off the ground, mounted or dead it is cut short (forget, also from combat mode off and Powers). Let go:
  charge = Rankyaku.charge(held) (FULL 60, easing out), the release clip (style_six_powers_rankyaku, 16 ticks), and after KICK 4 the
  blade: S2CUoFx BLADE 682 from the feet + LAUNCH along the look, width Rankyaku.width (2.5 to 9, x1.5 with Armament), RANGE 36 at SPEED
  2.2 a tick. The server's Blade sweeps Rankyaku.body samples (leading edge, middle, trailing edge every 0.6 across, in the frame from
  Rankyaku.frame) through each tick's flight: blocks cut through IronFist.dig (grown back after Craters.REPAIR + REGROW 400), at most
  CUTS_LEAST 40 + CUTS_MORE 160 x charge before it is spent (BLADE_END 683); each body whose middle passes within the blade's face is cut
  once (Rankyaku.damage 8 to 22, x1.3 with Armament; a push along the flight; CUT 684; the Conqueror's lightning). Cooldown 60 to 180
  ticks by charge. In the air the leg is swept at once (charge 0).
  - Art (sixpowers/SixArt, drawn by SixFx after the particles): geppo (rings under the soles, a flash, streaks shed down), charge (arcs
    of wind spinning round the breakdance, more with the charge, a pulse at full), blade (the flat crescent of section 1: a white leading
    edge with a rim standing square to it, a body swelling behind it and thinning to a clear trailing edge, a wake, streaks from the tips
    and the body; steel-blue with Armament), cut (a white slash across the body along the span, a ring of torn air, a puff).
  - Marines that fight with Six Powers still throw the old Air Blade (npc/SeaFighter through StyleServer's shared path and
    client/StyleFx's AirFx.blade): moving them to the new blade is open.
- **Spotted Finger Pistol (StyleMove.SP_SPOTTED on C, where SP_MOON was)**: eight light finger pistols two ticks apart (4 to 18),
  hands alternating, and a finisher at 22 with the whole arm; cooldown 160, mastery 30; clip style_six_powers_spotted (28 ticks). The
  old style_six_powers_moon clip, StyleShow's Moon Walk case and StyleArt.step are gone.
- **Storm Leg's name**: SP_BLADE is shown as "Storm Leg" (it was "Air Blade").
- **First-person hand moves for every Six Powers move (style/HandMoves)**: finger_r JAB, finger_l TUCK (the right hand drawn to the
  chest), storm BALANCE, palm PALM, shave SHAVE, iron BRACE (trembling), paper LIMP, king KING, spotted SPOTTED (the right hand's jabs at
  4, 8, 12, 16 and the last at 22), rankyaku_charge LOW (braced low), rankyaku SWEEP_LEG (the arm swung for balance). StyleTests.hands
  holds them on screen and smooth; rendered with tools/preview/HandPreview.
- **Tests**: StyleTests.sixPowers (Geppo's numbers, the charge, the width, the frame square and leaning by PITCH, the belly first and
  tips swept back, the clips written, C and Z), DragonTests.sixArt (four kicks, a breakdance and four of the widest blades with their
  cuts at once under 6000 quads).
- **Rendered and judged**: the blade from the third-person camera at ages 0, 1, 3, 4 and 7, in the first person, from above, from the
  side, from the front at 3/4, with Armament Haki and at the least charge; the lean at 20, 30 and 40 degrees compared; the cut at ages
  1, 3, 6 and with Haki; the Spotted Finger Pistol clip from three sides; the release clip from three sides; Moon Walk's ring and the
  breakdance (earlier this version).

## 3. NEXT

1. **Six Powers, still open**: the M1s (Finger Pistol, Storm Leg Slice, Iron Palm) and the other moves' effects in 3D FireMesh (client/fx
   AirFx still draws particles in places); the marines' Storm Leg in the new blade.
2. **Black Leg**: a fire toggle key that turns the moves into fire moves; far better leg fire; fluent combos (the full request is in
   next-ai-5.9.4.md section 2).
3. **The camera**: moves (the fruits' too) keep the camera easy to control.
4. **Audit for ground tracers** (next-ai-5.9.7.md section 1; the Mochi fruit's scorchWhirl ground arcs first; StyleArt's ground wave).
5. **Questions still waiting on HexB1tDev** (next-ai-5.9.4.md section 2.3; the salvage chest's timer first) and the sound generator
   (next-ai-5.9.7.md section 3.6).
6. **Request-quoting comments**: the fleet files (Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail, ShipLook),
   lesser/LimbArt, patch/PiecePatch and src/test HudTests still quote requests; rewrite them as files are touched.
7. **The fleet**: keep testing crews and pets on every hull.

## 4. The tools

As next-ai-5.9.7.md section 4, plus tools/preview/SixShots: `sgeppo:age[:step[:h]]`, `scharge:time:charge[:h]`, `srel:tick`,
`sblade:age:charge[:h]` (the blade from LAUNCH along +z, the user in the release clip) and `scut:age[:h]`. The third-person camera behind
the player in the preview's terms: `e:180:12:4:0:1.62:0`; the first person: `e:180:5:0.01:0:1.62:0`.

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
