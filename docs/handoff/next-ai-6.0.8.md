# HexPiece: handoff at 6.0.8 (then read next-ai-6.0.7.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 5 below) and POINT ONE (section 6 below) are repeated in every handoff and every next prompt.**

The version after 6.0.8 is 6.0.9.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.6 | hit weight, new impacts and reworked animations for Black Leg, the Six Powers and Iron Fist | Build and Release green (`da4a7b9`) |
| 6.0.7 | no NPC appears out of nowhere; island events cast from the people already there; the sea only while sailing | Build and Release green (`eea6943`) |
| 6.0.8 | slower ships; whirlpools; lightning on ships in thunderstorms; the view aboard rolled by the weather | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's request behind 6.0.8

Right after the 6.0.7 request, HexB1tDev asked for:
- whirlpools as sea events, more weather-related: big, dangerous, forming not under the ship but well in front of it so the player has
  time to react; a ship that goes in is spun in circles, out of control, and takes damage; getting out must be possible but hard, "a
  proper whirlpool";
- more aggressive thunderstorms: lightning that can damage the ship, and the ship shaking more while sailing;
- the ship's top speed too high: one press of W (one sail) used to be the right top speed, so that is now the top speed.

## 2. What 6.0.8 made

### 2.1 Slower ships (fleet/ShipMotion)

- SAIL_SPEED {-0.04, 0, 0.08, 0.10, 0.12} (was {-0.06, 0, 0.12, 0.24, 0.36}): every sail now makes what one sail used to (2.4 blocks
  a second, working rig). ACCEL 0.0018 (was 0.0025), DECEL 0.003 (was 0.004), TURN_SPEED 0.12 (her full turn at full sail).
- Sailing.FULL 0.12 (the sailing sound's loudness and pitch), ShipPose's sway by half and all of her full sail's speed,
  Activity.UNDER_WAY 0.04 (was 0.05). SeaShips.CRUISE stays one sail (1.7 blocks a second), SeaBattle two.
- The shipyard's handling text follows SAIL_SPEED by itself ("2.4 blocks/s" for the working rig, FleetTests pins it).

### 2.2 Whirlpools

- **fleet/WhirlRules** (pure): RADIUS 30, EYE 4; FORM 200, LIFE 3600, FADE 240 ticks; AHEAD 84 ± 8, SIDE 14; DEPTH 6; TRY_EVERY 1200,
  chance 0.05 / 0.12 (rain) / 0.3 (thunder); APART 160. Forces grow from rim to eye by depth^1.6: SWIRL 0.04 to 0.28, PULL 0.02 to 0.2
  blocks a tick, SPIN 0.25 to 2.6 degrees a tick; WRENCH 0.002 to 0.03 of the hull a second. `push(...)` gives {dx, dz, dyaw}.
- **fleet/Whirlpool** (entity, `hexhaki:whirlpool`, MISC, tracking 12 chunks, never saved): synced AGE (every second; clients count on
  between), TURN (+1/-1), SEED. Its server tick calls Whirlpools.drown and plays FleetSounds.WHIRLPOOL every 50 ticks (Minecraft's
  whirlpool and rain sounds pitched down, sounds.json `piece.fleet.whirlpool`).
- **server/Whirlpools**: `form` (PlayerTickEvent, once a minute per ship, only `Activity.sailing`, never a natural ship) places one
  with WhirlRules.ahead along her way, where `open` finds the sea loaded, at sea level and DEPTH deep at 17 points across its reach, and
  no other within APART. `carry` (from FleetShip's server tick, after `motion.advance`, before the aground check) adds the push to
  `next`, and once a second wrings her hull (`damage(maxHealth * wrench(f) * strength, null, loud every third second)`; immortal ships
  take none) and sends S2CBossShake to everyone aboard. `across` makes FleetShip.clearAhead refuse a heading into a whirlpool (one
  already in it may always head out). `drown` pulls swimmers and floating things round, in and down (every other tick, `f_19864_`).
- **fleet/WhirlArt** (pure mesh, client/fleet/WhirlpoolRenderer draws it in debugQuads, darkened by `m_104805_` sky light): a basin of
  34 + 4 rings by 72 segments rising from a dark eye to a churning ridge (RIDGE 1.1 at 0.88 of its reach) and sloping under the sea
  past it; five foam-arm crests as 3D ribbons whose flanks take the basin's colour; 56 foam flecks. **Every quad is opaque**: the game
  draws the water after entity quads and tests it against their depth, so a see-through quad over the sea shows the sea floor through
  it (the first drafts had dark specks for that reason). Its edge dips UNDER (0.35) below the surface so the water covers it.
- **tools/preview/WhirlPreview.java** renders it off-game the same way (sorted, depth-written quads, then a translucent sea). Judged:
  close, far, from a deck inside it, forming, and at night.
- **FleetTests.whirlpools**: smooth strength; always ahead and never under the ship; the weather order; push directions; and a sail-out
  table with ShipMotion and a starter's rig: straight in escapes up to depth 0.3 (WhirlRules.ESCAPE), across up to 0.5, heading out up
  to 0.7; deeper heading in, or near the eye, she is drawn to the eye; furled, she is drawn in. Also opaque mesh, edge under, face over.

### 2.3 Thunderstorms at sea

- **fleet/StormRules** (pure): EVERY 20 ticks a roll of BOLT 0.08 (a bolt about every 12.5 s) per ship a player is actively sailing in
  thunder; HIT 0.28 of them strike her deck for HIT_HULL 0.04 of her hull and a HIT_SHAKE 3.2-degree throw; the rest come down NEAR 12
  to FAR 40 blocks off with a shake by distance. About 5% of the hull a minute in a long storm (FleetTests.storms bounds it).
- **server/SeaStorms**: Minecraft's own LightningBolt (made through ForgeRegistries.ENTITY_TYPES `minecraft:lightning_bolt`,
  `m_20874_` setVisualOnly, so no fire and no one struck; its flash and thunder are the client's own). New proofs: the LightningBolt
  stub, its two allowlist lines, `m_20874_ (Z)V` in srg-shapes.txt, its Forge patch scanned in forge-patches.txt.
- **client/fleet/SeaSway**: aboard a ship, the view rolls and pitches (StormRules.roll/pitch) with eased weather (0 fair, 0.5 rain, 1
  thunder), her way, and how deep in a whirlpool she is. The ship's frame never moves for it.

## 3. NEXT

1. Whatever HexB1tDev says of the whirlpools, storms and slower ships. The knobs: WhirlRules (size, chances, forces, ESCAPE; rerun
   FleetTests.whirlpools' table after any change), StormRules (BOLT, HIT, HIT_HULL, the rolls), ShipMotion.SAIL_SPEED.
2. Possible follow-ups if asked: a whirlpool on the chart (fleet/Chart), a warning line when one forms ahead, rain-swept spray on the
   deck in storms (3D, opaque or over the deck only: see section 2.2 on see-through quads over water).
3. Whatever HexB1tDev says of 6.0.7's quieter world (next-ai-6.0.7.md section 2.4 holds its knobs).
4. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3).
5. Request-quoting comments: rewrite as files are touched.

## 4. The tools

As in next-ai-6.0.6.md, plus tools/preview/WhirlPreview.java (section 2.2).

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
