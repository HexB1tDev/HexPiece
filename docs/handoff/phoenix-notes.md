# HexPiece: notes for the Tori Tori no Mi, Model: Phoenix rebuild (on 6.3.0, f6043db5)

The old phoenix is gone and the fruit is rebuilt on HexB1tDev's new GeckoLib phoenix (input/marco_v3/Marco-HexPiece.zip, kept unaltered)
with HexB1tDev's new move list. Fruit.TORI, its name, rank (Mythical), icon and lore stay. Nothing here was tested in game.

## 1. What was built

**The pack.** tools/phoenix_pack.py packs the pack's geo, clips and texture as they came under `assets/hexpiece/` (the pack's own ids)
and its optional full-bright mask as `assets/hexpiece/textures/entity/marco_phoenix_glowmask.png`; pinned to SHA-256
`2c56c313...0d5c` (build.py `MARCO_PACK`, `EXPECTED_MARCO_SHA256`, `phoenix_assets()`), every clip the game plays checked present.

**The old phoenix deleted entirely.** input/phoenix, input/marco_phoenix.zip, input/marco_phoenix_v2; tools/phoenix_bake.py,
phoenix_full_bake.py, phoenix_arms_texture.py, phoenix_flight_frames.py, the old phoenix_anims.py, preview/PhoenixPreview.java; the .sry
models and atlases; phoenix/* (PhoenixForm, Eye, Blast, Strike, MoveArt, Look, Clips, Fire, Flight), client/phoenix/* (old Fx, MoveFx,
Breath, FlightClient, WingsClient, HeadAhead), the old server kit/moves/server; its 12 player clips; its DragonTests sections (phoenix,
phoenixEyes, phoenixMoves, talonLeg, armWings), its BossTests/BattleTests doors, HandMoves tracks, C2SDragon's flamethrower, FruitKeyN's
"jump twice to fly". build.py `check_old_phoenix()` fails if any old class, tool, asset path, clip or move name comes back (jar, src/main,
tools) or the old inputs reappear.

**Forms (server/PhoenixServer, phoenix/PhoenixRules).** Z tapped: the half form (SEMI_IN 10 ticks, SEMI); again: back (SEMI_OUT 10).
Z held 12 ticks: the full phoenix (FULL_IN 24 ticks, FULL), from the human or the half form, only once the Awakening is unlocked
(FruitMove "Awakening: Full Phoenix", key "[Z] hold": ProgressConfig gives it ten points over every key). A tap in the full form: back to
the human (FULL_OUT 16). Flight is the game's creative flight given back as it was (FlightBack); the half form's flight is forced on
every tick on the server and kept on the client (`PhoenixFx.keepAloft`: lifted off the ground, never stands); the full phoenix may land
and walk (its ground_idle/walk clips). Sea, death, leaving, dimension change, sleep, mount end it; a crash mark gives the flight back.
The hitbox stays the player's in both forms. Server/Transformed.zoan uses `PhoenixServer.out`; client CombatMode.zoan/FormView use
`PhoenixFx.selfOut()` (true in the half form too): style tab locked and third person in both forms.

**The full phoenix drawn (client/phoenix/PhoenixRenderer, PhoenixFx).** The Kaku pattern: GeoObjectRenderer posed by hand from
phoenix/PhoenixRig (pure: bones, ShipClips clips, matrices, points), FULL_SCALE 0.55 (about 6 blocks wingspan). Loops by speed and
height: ground_idle/walk (walk on anim/Gait), hover/slow_flight/fast_flight/glide in the air at their own pace (never sped by the body);
the clips' 27 px root lift taken back out so the body is at the player's middle; leans into climbs and dives. Move clips over them
(S2CUoFx CLIP: once, loop or hold). The glow mask is drawn as a second pass (RenderType entityTranslucent, full light). Camera 9 blocks
back along the look; hands hidden.

**The half form drawn.** The same model, only the wings and tails (PhoenixRig.SEMI_ROOTS: 12 wing bones, 19 tail bones), SEMI_SCALE 0.45
(about 4.5 blocks wingspan, tails about 2 blocks), drawn in the player's own body frame (ClientKit.renderBody, so it leans with the
body), the wings' roots at the shoulder blades, the tails moved to the lower back (PhoenixRules.SEMI_TAIL_SHIFT); the root and torso held
still; the flight loops beat the wings. Torso cubes hidden with GeoBone.setHidden(true) + setChildrenHidden(false) (new stub method +
allowlist line, GeckoLib 1.20.1 GeoBone.java:209); neck and legs hidden with their subtrees. The player's arms stay. Its own flight
clips (phoenix_semi_hover/fly/fast/glide) on a layer at 870 (under the moves' 900, so Majestic Kick shows), the head tipped back up by
the body's lean (PhoenixFlight.LookAhead).

**Moves (server/PhoenixMoves; S2CUoFx 400 to 414).** Damage within the budgets (Mythical, top of each band):

| Form | Key | Move | Numbers |
|---|---|---|---|
| Human | X | Phoenix Bullets | 16 bullets from tick 4, 26 deg cone at random, 0.55 b/t (slow), 1.1 each, 8.0 cap per body, 3 s burn, cd 7 s |
| Human | C | Blue Flames | arm circle, vortex at tick 9, 15 blocks, radius 1.15-1.75 (hollow), drags along to its end 0.8 b/t, 1.4/5 ticks, 12.5 cap, cd 12 s |
| Half | X | Majestic Kick | lock on (24 blocks, "No target in range"), target locked (pinned, server/Pins), leg lit 12 t, dash 10 t, 15 dmg, hurled through blocks (ConquerorClash.hurl at 1.3x the clash speed), cd 15 s |
| Full | M1 | Flame Rush | 5 blocks in 5 ticks along the look, 3.0, 2 s burn, every 14 ticks, costs no energy |
| Full | X hold | Blue Tornado (name mine: the spec gives none) | 30-tick charge, then up to 5 s while held: radius 5, 10 tall, spirals bodies up, stun, 1.6/6 ticks, 20 cap, cd 20 s (2 s if let go early) |
| Full | C hold | Morning Sun | beak_open held, ball grows over 3 s (auto at 5 s); thrown along the look (1.6 b/t, 40 blocks), bursts 3.5-7.5 radius, 10-28 dmg by charge, lingering flames 6 s on the floor under the burst (1.0/10 t, 6 cap), cd 25 s |
| Full | V | Majestic Kick | rears on beating wings 16 t (wingbeat), talon lit, talon_kick through the dash, 22 dmg, thrown 1.9x, cd 17 s |

Passives (FruitMoves with key "passive"): Regeneration (20 s without a wound and not at full health: all health back, blue/yellow flames
on the body 2 s; once until the next wound); Flames of Restoration (a crewmate, CrewServer.mates, struck by any move but the kick is
mended 6% of its most health, at most every 10 ticks a user, never hurt or held). The third passive ("Passive: While") was cut off in
HexB1tDev's list and is left out. Every hold (carry, spin, lock, place) asks BossGuard.immovable at its door and CrowdControl
(BossTests.HOLDS and BattleTests doors list them). Conqueror's lightning: on hits (ItoMoves.lightning), out of Morning Sun's explosion and
the kick's burst (ConquerorAura.exploded), on the change of form. Ships: ShipStrikes in every striking path. Energy costs listed in
FruitEnergy. Sounds: the game's/HexPiece's own (OwnerSounds.TORI_*, UoSounds, FightSounds, IronSounds).

**Majestic Kick's cutscene (PhoenixFx.shot/angles/fov).** Third person only: eased in from the player's camera to a close-up on the leg
(the talon) from the front-side while it catches fire, pulled out behind and beside to follow the dash with the target in view, wide on
the target as it lands (FOV +18), eased back to the player's own camera within half a second after; about 2 seconds in all.

**Effects (phoenix/PhoenixArt, all FireMesh 3D geometry).** Black Leg's Diable Jambe fire (LegFire's tongues, skin and embers) in a
blue and yellow band palette (blue flames, pale-cyan rims, gold hearts): bullets, blow bursts, the hollow horizontal vortex (three strands
of fire ribbons and flames wound round an empty heart), the half form's leg as a talon of flame (Diable Jambe's leg plus four hooked
claws), the full form's lit talon, the kick's burst and shock rings, Flame Rush's blaze, the tornado (six ribbon bands climbing a funnel,
flames, rings, embers), its charge, Morning Sun's ball (LegFire tongues round a gold heart), its flight, its explosion (Blast Breath's
bomb in the phoenix's colours, no smoke), the lingering pool, the regeneration, the change of form, the mend. No black lines (the
darkest colour drawn is checked), no ground tracers (only the pool, where it burst).

**Player clips (tools/phoenix_anims.py) and first-person hands (style/HandMoves).** phoenix_bullets, phoenix_blue_flames (arms only),
phoenix_majestic (the kick keys the legs), the four half-form flight loops (legs keyed: the half form never walks); no clip keys the
head. HandMoves: PHOENIX_BULLETS, PHOENIX_FLAMES, PHOENIX_KICK (StyleTests.hands and PhoenixTests check them on screen and smooth).

## 2. Files
New: phoenix/PhoenixRig, PhoenixRules, PhoenixArt; client/phoenix/PhoenixRenderer, PhoenixFlight (all other client/phoenix and server
Phoenix* files rewritten); tools/phoenix_pack.py, phoenix_view.py, phoenix_anims.py (rewritten), preview/PhoenixDump.java,
preview/PhoenixShots.java; the 7 player clips; docs/handoff/phoenix-notes.md. Changed: build.py, server/Transformed, server/FruitEnergy,
network/C2SDragon, client/FruitKeyN, client/CombatMode (comment only after the rebase: 6.3.0 already locks the style in every fruit's form),
style/HandMoves, dragon/DragonModel (comment), stubs GeoBone, verify/api-allowlist.txt, tools/preview/FxPreview.java (dispatch);
tests PhoenixTests (rewritten), BossTests, BattleTests, HudTests, StyleTests, DragonTests.

## 3. Renders judged (in `<scratch>/phx/renders/`, `<scratch>` the session's scratch folder)
- `rest.png` (the pack's model, textured, four views), `full_hover.png` (beside a player for size, the strike points),
  `loops.png` (hover, fast flight, glide, walk; two views each), `clips/talon_kick.png`, `clips/charge.png`, `clips/beak_open.png`,
  `clips/wingbeat.png` (six moments, two views): the clips the moves use and their moments (talon at its blow at 0.84 s, the head up with
  the beak open at 0.7 s).
- `semi_hover.png`: the half form's wings and tails on a player figure (behind, side, three-quarter, front).
- `clip_moves.png`, `clip_flight.png`: the player clips (anim_preview, front and side).
- `fx/final.png` (bullets, the vortex from the side and down its axis, the talon leg, the kick, the tornado, the sun, the explosion, the
  pool), `fx/boom2.png`, `fx/misc.png` (rush, mend, half-form change, burst, regeneration), `fx/twister3.png` (gathering).
Fixed after judging: everything read gold (the rim band was gold: the palette reordered so flames are blue with gold hearts); the
vortex was scattered shards (ribbons of fire added along each strand); the tornado was a navy blob (ribbon bands, hotter colours);
the explosion's cloud went dark navy and huge (smaller, never darker than blue, thinning away); the claws were small sticks (bigger,
hooked); the pool was sparse (denser, taller tongues); budgets trimmed (vortex, tornado, sun).

## 4. Tests (compiled against the scratch base jar; python3 build.py not run)
- `javac -Xlint:all -Werror` over src/main (the build's flags): clean.
- PieceVerify over the whole compiled tree: every reference proven, server safety, 713 handlers each their own. srg-shapes and
  forge-patches checks (build.py's logic): clean. Notices on every source: clean.
- PhoenixTests 622 checks pass; BattleTests 163; StyleTests 7118; BossTests.guard (holds, call sites, effects, stacks) 285.
- Not runnable here (need the built jar or baked assets): the rest of BossTests (boss packs), HudTests (stops at the seafood table,
  after its phoenix rank check passes), DragonTests, UshiTests, LucciTests, FleetTests (its seaCombatSites source check is satisfied:
  PhoenixMoves calls ShipStrikes).

## 5. Risks for the lead (in-game behaviour no render can show)
- The half form's GeckoLib bone hiding relies on setHidden + setChildrenHidden on bones shared by every stand-in; both are reset on every
  draw. If GeckoLib caches differently than the 1.20.1 source read, the half form could show the bird's torso.
- The half form's leg of flame (Majestic Kick) is drawn inside renderBody in view space (the leg's matrix applied, debugQuads with an
  identity matrix). If the entity pass's pose is not view space in game, the fire would be misplaced: check it first.
- The kick's cutscene camera and FOV are judged by their math only; the dash moves a flying player by velocity (as Thunder Bagua does).
- keepAloft re-enables the half form's flying on the client each tick it lands and lifts it; the server forces the same.
- The glow mask uses entityTranslucent at full light (no new render-type reference); shaders may want eyes instead.
- Interpretation to confirm with HexB1tDev: the kick is the "grab" (never takes or heals a crewmate); Blue Flames and the tornado mend
  crewmates instead of dragging them. Morning Sun's ball is thrown where aimed and bursts there. The tornado's name is mine.
- The full phoenix keeps the player's hitbox (as the old one did): the bird is drawn far bigger than what can be hit.

## 6. What remains
- The cut-off third passive, once HexB1tDev sends the rest of its line.
- In-game check of the items in section 5; tune FULL_SCALE/SEMI_SCALE and the tail shift by eye in game if wanted.
