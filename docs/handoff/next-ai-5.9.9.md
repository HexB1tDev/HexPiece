# HexPiece: handoff at 5.9.9 (then read next-ai-5.9.8.md, next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md sections 2 and 4 for Galaxy Impact, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

**The next version after 5.9.9 is 6.0.0** (x.9.9 is followed by (x+1).0.0: tools/next_version.py).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.9.7 | Iron Fist: the four-blow punch chain, Galaxy Divide as a beam, Galaxy Impact's opening in the third person | Build and Release green (`3bb04e3`) |
| 5.9.8 | Six Powers: Moon Walk as a passive, Storm Leg charged by a breakdance, Spotted Finger Pistol, first-person hand moves | pushed `530b399`: check Build and Release |
| 5.9.9 | Black Leg: Diable Jambe on N, fire moves, kicks leaving fire, smoother strings, hand moves; the marines' Storm Leg | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's corrections carried over

- Storm Leg's blade flies belly first (next-ai-5.9.8.md section 1). The marines' blade (client/StyleFx.shot routes SP_BLADE to
  SixFx.thrown) is now the same crescent.

## 2. What 5.9.9 made

- **Diable Jambe (server/BlackLeg)**: in combat mode with Black Leg as the style, N (client/StyleInput sends IronFist.N_KEY 32 for
  Black Leg as for Iron Fist; StyleServer.ironInput routes it to BlackLeg.toggle) lights the right leg and puts it out (GAP 10 ticks
  between presses). Lit: S2CUoFx LEG 700 (bx 1 lit, by 1 blue), piece.itsu.ignite and piece.uo.flame_start; put out: LEG with bx 0 and
  piece.magu.sizzle. Every BEAT 40 ticks while it burns, LEG again with ticks 1 (a reminder: clients that come near later see it already
  alight) and on any change of Armament Haki (blue follows it); a crackle (piece.uo.flame_loop) every CRACKLE 20 ticks. Water, combat mode
  off, another style, death or the powers taken away (Powers, StyleServer.combat) put it out. With Armament Haki on it burns blue (Ifrit
  Jambe).
- **Burning blows (server/StyleCombat.land)**: a Black Leg move's blows from a burning leg deal x DAMAGE 1.3 and call BlackLeg.scorch for
  every body struck: set alight BURN 4 seconds, S2CUoFx SCORCH 701 at the body's middle along the kick, a sizzle, and the Conqueror's
  lightning (ItoMoves.lightning) with the Conqueror's Haki and Ryou on.
- **The art (blackleg/LegFire, pure)**:
  - leg: a red-hot tube from knee to foot, TONGUES 10 banded puffs licking up off the shin (CYCLE 7 ticks each), streaming back along
    the foot's motion when swung, a flame round the foot and rising embers; IFRIT palette for blue. power() eases it in and out over
    CATCH 6 ticks.
  - scorch: a white-hot flash, six flames bursting out round the blow and flung on along the kick, a ring of shock and sparks
    (SCORCH_LIFE 10).
  - swipe: the fire a burning kick leaves along the path the foot swept: a hot ribbon and flames left to rise and cool (SWIPE_LIFE 9,
    SWEEP 1.6). LegFire.arc gives each move's arc round the hip {radius, tilt, from, to, hip height}: upright for the snap kick, the axe
    kick, the heel drop and Anti-Manner, flat for the hooks, the sweep and the roundhouse, a full circle for blows thrown all round, a
    random tilt for each blow of Premier Hachis. StyleTests.blackLeg proves no arc comes within 0.15 of the floor (no ground tracers).
- **Drawing it on every client (client/blackleg/LegFx)**: a RenderLayer on every player skin (Registration on the MOD bus, Dist.CLIENT)
  reads the right leg's knee (0.375) and foot (0.72) through the posed ModelPart (f_102813_.m_104299_) in the camera's view, only between
  the AFTER_SKY and AFTER_PARTICLES stages (so a shader's shadow pass or the inventory's player never overwrites it); after the particles
  the view matrix is inverted to bring the points back into the world, the foot's speed is taken from frame to frame, and LegFire.leg is
  drawn. In the first person (no legs drawn) the leg burns on the kick FirstPersonLegs draws (FirstPersonLegs.kicking, StyleRig.limb).
  client/StyleFx's stage 3 (a blow thrown) calls LegFx.swing; UoFx routes 700 to 719 to LegFx. The leg fire is straight from knee to
  foot: a bent knee (bendy-lib) is not followed.
- **The panel (client/AbilityHud, blackleg/Diable)**: while the leg burns every Black Leg move shows its fire move's name (Flanchet
  Shoot, Épaule Shoot, Jarret Sweep, Mouton Shot, Collier Strike, Flambage Shot, Bœuf Burst, Poêle à Frire: Spectre, Venaison Shoot;
  Premier Hachis keeps its own), the combo reads "Burning combo", and N's line reads "Diable Jambe" or "Put the fire out".
- **Smoother strings (style/StyleCombo.keepFrom, server/StyleServer)**: a string press is kept from the moment the blow lands (its first
  hit, or BUFFER before its cancel tick, whichever is sooner); a heavy blow or special pressed in that window is kept as
  State.queuedMove and thrown at the blow's cancel tick (a held move, Storm Leg, is not kept). For every style but Iron Fist (its own).
- **First-person hand moves for Black Leg (style/HandMoves)**: snap and sky KICK, hook and neck SWEEP_LEG, sweep, mutton, flame and hachis
  BALANCE, party and anti HANDS (the hand dropped to the ground and back).
- **Tests**: StyleTests.blackLeg (the message range, the damage, the names, the arcs off the floor), StyleTests.combo (kept presses),
  StyleTests.hands (the ten Black Leg clips), DragonTests.legFire (two burning fighters with swings and bursts under 16000 quads; put out
  and spent draw nothing).
- **Rendered and judged**: the leg alight in the stance and the snap kick, blue; the scorch at ages 1 to 8 and blue; the swings of the
  snap kick, hook, axe kick and roundhouse from behind-left and from the side, blue; the snap, hook and roundhouse in the first person;
  the panel lit and cold; the party and hook hand moves.

## 3. NEXT

1. **Black Leg, still open**: an ignition clip for N (a spin on the standing foot as the leg catches; today N only lights it); the
   bent knee followed by the fire; better moves overall (the request in next-ai-5.9.4.md section 2).
2. **Six Powers, still open**: the M1s (Finger Pistol, Storm Leg Slice, Iron Palm) and the other moves' effects in 3D FireMesh
   (client/fx AirFx still draws particles in places).
3. **The camera**: moves (the fruits' too) keep the camera easy to control.
4. **Audit for ground tracers** (next-ai-5.9.7.md section 1; the Mochi fruit's scorchWhirl ground arcs first; StyleArt's ground wave).
5. **Questions still waiting on HexB1tDev** (next-ai-5.9.4.md section 2.3; the salvage chest's timer first) and the sound generator
   (next-ai-5.9.7.md section 3.6).
6. **Request-quoting comments**: the fleet files (Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail, ShipLook),
   lesser/LimbArt, patch/PiecePatch and src/test HudTests still quote requests; rewrite them as files are touched.
7. **The fleet**: keep testing crews and pets on every hull.

## 4. The tools

As next-ai-5.9.8.md section 4, plus tools/preview/LegShots: `bleg:tick:clip[:power][:h]` (the user in a clip, the right leg alight),
`bscorch:age[:h]` (a burning blow's burst 1.6 ahead), `bswipe:tick:MOVE[:h]` (the user in MOVE's clip at tick, the leg alight and the
fire of its first blow's swing). The HUD: `UiPreview <dir> hud` writes "Black Leg, Diable Jambe lit" and "Black Leg, the leg cold".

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
