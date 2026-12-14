# HexPiece: handoff at 6.1.1 (then read next-ai-6.1.0.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 5 below) and POINT ONE (section 6 below) are repeated in every handoff and every next prompt.**

The version after 6.1.1 is 6.1.2.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.9 | the crew's official ship; who may build, sail, man the guns and sleep aboard; ships held still while their owner is away | Build and Release green (`fdfb196`) |
| 6.1.0 | the Grand Line Wardrobe: 48 new outfits | Build and Release green (`24e16ba`) |
| 6.1.1 | the SandWorm rebuilt as an ambush predator (the first of the three yokai fruits) | pushed with this handoff: check Build and Release |
| 6.1.2 | the Bakotsu, half done | parked: docs/handoff/bakotsu-6.1.2-wip.patch (section 2.9) |

### 0.1 6.1.0's runs

6.1.0 (`24e16ba`): Build 49292188550 and Release 49292188459 both ended green.

## 1. HexB1tDev's requests

1. **The yokai fruits, reimagined** (IN PROGRESS). HexB1tDev: all the yokai fruits have to be drastically reimagined (abilities,
   playability, looks): today they are very unfun to use, look bad and no one wants to use them; as Mythical fruits they should be
   insanely fun to use. The plan, the audit and the references: **docs/handoff/yokai-plan.md**. One fruit a version: 6.1.1 the Sand
   Worm (done), 6.1.2 the Bakotsu (half done, parked: section 2.9), 6.1.3 the Itsumade.
2. **The bosses are never moved, held or stunned by a move** (NEW, a standing rule from now on). HexB1tDev: grab moves, stuns, the
   Conqueror's Haki and anything that pushes or moves a body must not affect the bosses: the Kraken (npc/Kraken and its
   npc/KrakenTentacle), the dragon (npc/RedDragon) and the sea beasts (beast/, server/SeaBeastServer). They still take damage. To do:
   one guard every move goes through (for example a `Bosses.immovable(entity)` check: `instanceof LegendBoss` or a sea beast) used
   wherever a move sets a body's motion (`m_20256_`, `m_20334_`, `m_5997_`, knockback), freezes it (HieFreeze.freeze), locks it
   (S2CLock), grabs or carries it (WormBelly's swallow already refuses bosses and giants; ItoMoves, the Nika classes, MochiMoves, the
   styles' grabs), slows it to a standstill, or stuns it (ConquerorAura, the Conqueror's Haki knockout, ConquerorClash, the daze); a
   test that walks every such call site, so a new move cannot forget it. Do this before the Bakotsu ships (its moves freeze and throw).
3. **After, and ONLY after, the yokai fruits are judged fun and ready to play** (HexB1tDev's order; none of it starts before):
   - **The Phoenix (Tori Tori no Mi, Model: Phoenix)** reworked once more: the moves more fun; flying more fun and cooler, both
     transformed and half-transformed: less like creative flight, more like a fun elytra (momentum, dives that build speed, banking,
     climbs that trade it back), not taken too literally.
   - **The Ice fruit (Hie Hie no Mi)**: the moves more fun, better looking and more sought after. The Ice Saber (N) is removed
     entirely and replaced by another move. References: Aokiji, above all his fight with Garp (WebSearch; the fandom wiki is blocked).
   - **The Gura Gura no Mi**: flashier moves; better, more realistic cracks in the air (more like a shattered mirror, with a better
     fade out); its Z (Shima Yurashi, held) keeps the player still while it is held. Then new, flashier sounds for this fruit with
     reverb and heavy bass (made as next-ai-6.0.5.md section 3 says; the generator's key is on the environment).
   - **The String fruit (Ito Ito no Mi)**: a better X (Overheat, the heated string); a more violent release: a more fiery string and
     a ball of strings forming in front of the palm, with better effects.
   One version per push, each rendered and judged, under POINT ONE.

## 2. What 6.1.1 made (the Sand Worm)

- **server/WormBelly** (new): the swallow. `swallow(worm, at, bodies)` takes the nearest that fits (width 2, height 3.5, health 250 at
  most) into the worm: no gravity, teleported onto the worm's axis every tick (so neither pushes the other), invisible, blind, slowed,
  its target and path dropped, its attacks cancelled (LivingAttackEvent), every damage but the worm's cancelled and the walls'
  ("inWall") too, 3 damage every 10 ticks; at 60 ticks spat out of `WormMoves.mouth` (forward 1.6, up 0.5; over the worm if the maw is
  in a wall), 6 damage, a BLAST. `release(worm)` lets go at once (WormKit.cancel and removed call it). One body per worm.
- **server/WormKit**: X Abyssal Attraction, C Sandworm Fangs (`worm_fangs`, replaces Subterranean Rupture), V Abyss Teleport; in the
  form X Abyssal Devourer, C Sand Dive (`worm_dive`, replaces Subterranean Horror), V Cataclysmic Body Slam, B Abyssal Ambush
  (`worm_ambush`, new), LMB, RMB. FruitEnergy: 25, 25, 40, 40, 20, 45, 55.
- **server/WormServer**: `clip(player, clip, from)` starts a clip `from` ticks in (the client's CLIP message already took "ticks into
  it"); SPEED +0.02 (was -0.015), DIG 0.18 (under the ground 0.3, three times a player).
- **server/WormMoves** (rewritten keys and moves): every clip entered past its slow opening (BITE_FROM 6, LASH_FROM 6, DEVOUR_FROM 38,
  DIVE_FROM 10, SLAM_FROM 48, ERUPT_FROM 5); the timings and cooldowns in yokai-plan.md. `groundAt(player, range)` finds the ground
  under the crosshair (the form aims from WormForm.aimEye like BakoMoves.aimed). The Ambush is a dive with `pit` set: once under it
  teleports to the pit (or stays, if no room), sends PIT, pulls round and in for AMBUSH_PULL, then `erupt`. fx kinds: FANGS 644 and PIT
  645 replace CRACK and FRACTURE.
- **sandworm/WormArt**: `horn` (a five-sided curved fang, lit), `fangs` (the ring bursting out open, snapping shut on FANGS_SNAP, the
  flash, the shock wall, sand and stone), `pit` (a solid sand bowl, two whirlpools, the crimson throat, sand pouring in, stone drawn in),
  `mound` (where the worm swims: churned sand, four spines cutting through, a bow wave and spray; drawn each frame at the player by
  client/sandworm/WormMoveFx while the HORROR_TRAVEL clip plays, never left behind). `crack`, `fracture` and `leak` removed. The
  vortex's funnel bands, trails and debris and the blast's rings and sand are thicker and more opaque.
- **tools/worm_anims.py**: worm_attract retimed (42 ticks, the blast at 28), worm_fangs new (22 ticks, struck down on 6);
  worm_rupture.json deleted. style/HandMoves: worm_fangs on a FANGS track (up on 4, down on 6).
- **tools/preview/WormShots** (new, chained after KrakenShots in FxPreview): `wvortex:age[:form]`, `wblast`, `weruption`, `wwave`,
  `wfangs`, `wpit`, `wmound:time`, `wglow`.
- **WormTests**: the new reach, cooldowns, clip entries (each before its strike, the strike within 30 ticks of the key), the swallow's
  limits, the new clips; worm_rupture gone; the pace over a player's.
- Rendered and judged (FxPreview): the fangs open and snapping shut, the pit, the mound from the side and behind, the vortex (human and
  maw) and the blast before and after.
- **The form drawn for the rider's own view.** HexB1tDev rejected the first pass: the human vortex's black throat was as large as the
  player and sat beside them, and the transformed worm's moves had been changed in their numbers only. What was done after:
  - The vortex (WormArt.vortex): the human's throat is a palm-sized black heart (radius 0.07 to 0.18) in a small crimson glow, the funnel
    starting 0.3 ahead of the hand, drawn narrower than the pulled cone (0.55 of its spread) and no cloud left in front of the user's
    view; the maw's is wider (0.8), in bands of sand and dark earth, runs level from the jaws (client/sandworm/WormMoveFx clamps its
    pitch to -0.12..0.05: the pull is a flat cone), with crimson rings closing on the maw while it gathers.
  - WormForm.strike: the lunge bite rears the skull up 22 degrees while the bite clip gapes the maw and drives it 18 down onto
    BITE_AT; Abyssal Devourer's bite slams it 14 down. Layered over the owner's clips (they stay as baked).
  - New fx 650 SNAP (WormArt.snap: the jaws' flash, two crescents of teeth closing, a ring of shock racing out wider than the head so
    it shows from behind; the client draws it at the maw it drew), 651 LASH (WormArt.lash = sweep + flank), 652 GUST (the slam's
    sweep all round).
  - The tail lash reworked: tail_left winds the tail up on the left and whips it to the right (tail_right the other way; WormTests
    checks it on the model), so the hit and the sand go to that side: `WormMoves.lash` strikes the flank box from LASH_AHEAD 5 ahead to
    LASH_BACK 22 behind and LASH_OUT 11 out, thrown 1.3 that way. The old point 13 blocks behind could not be seen: the game camera sits
    over the tail and its view meets the ground about 16 blocks ahead of it. WormArt.flank throws three crescents of sand off that flank
    into the view; the body slam's sweep sends LASH and GUST too.
  - WormArt.mound rebuilt at the worm's scale (a ridge 7 blocks long, five black crown spines up to 4.8 tall cutting the sand like a
    fin, a bow wave, spray off both flanks, stones on the ridge). WormArt.eruption's solid geyser column replaced by a hollow crown of
    sand petals, so the worm rising out of its middle (horror_erupt 14 to 32) is never hidden.
- **tools/preview/WormPreview** (new): the SandWorm's form posed by WormForm.pose with the clips entered at the server's ticks, placed as
  WormFx places it, the maw carried by the skull, and each move's effects drawn where the server sends them. Its default camera is
  the game's third person (WormFx.camera): judge every form move from there first.

## 2.9 The Bakotsu, half done (parked)

Work stopped at HexB1tDev's word with the Bakotsu half reworked. All of it is in **docs/handoff/bakotsu-6.1.2-wip.patch** (made on
6.1.1's commit): apply it with `git apply docs/handoff/bakotsu-6.1.2-wip.patch` and carry on. It compiles. Its server side, clips and
texts are done; its effects are not.

Done in the patch:
- **The ground tracers are gone**:
  - Frozen Impact's fan of crystals is now CHILL, a blast of frost thrown from the fist along the look, in the air;
  - Glacial Rupture's row of eruptions is replaced by Glacial Slash (below);
  - Death's Gallop's hoofprints and their trail are gone (PRINT, TRAIL, printBlow);
  - Absolute Zero no longer plants ice along the ground it sweeps (BLOOM): only the beam's star of ice where it strikes;
  - Phantom Rush's soul fire along the floor is gone: its ghosts, a ring of shock at the start and speed streaks remain;
  - Hell's Stomp's and Underworld Pulse's long fissures and rings of crystals across the field are gone: a crater ringed with ice
    where the hooves struck, the shock wall and a dome of shock. The hoof slam has a crater, not cracks.
- **Nusjuro's dash-and-freeze** (BakoMoves.cut):
  - Phantom Rush (V) freezes everyone it passes through (RUSH_HOLD 40), and CUT_AFTER (6) ticks after it ends the cut lands on
    each: a CUT effect, the blow (CUT_DAMAGE 6) and the ice broken (HieFreeze.smash);
  - Death's Gallop's trample freezes (TRAMPLE_HOLD 40) and the cut lands TRAMPLE_CUT (10) ticks later.
- **Glacial Slash** (B as a human, clip bako_slash, hand move SWEEP_LATE, energy 30): a freezing crescent thrown on tick SLASH_AT
  (6) along the FULL look (up and down with it), SLASH_SPEED 2.4 blocks a tick, SLASH_RANGE 34, radius 3.4, 12 damage, frozen 50
  ticks. It breaks on the first wall in a frost burst with the Conqueror's lightning thrown out of it.
- **Death's Gallop runs on the air**: the GALLOP message carries GALLOP_CLIMB (0.55) in `by`, and client/bakotsu/BakoFx.gallop
  climbs or dives with the look and runs level on the air when the look is level. The form takes no fall damage
  (BakoServer.fall).
- **Quicker form clips**: BakoServer.clip(player, clip, from) enters Absolute Zero at 8, Death's Gallop at 16, Hell's Stomp at 20 and
  the hoof slam at 10 (BakoMoves.*_ENTER), so each strikes within about a second.
- **Underworld Pulse** gathers in 8 ticks (bako_pulse retimed to 26 ticks).
- **Cooldowns** (ticks): Impact 100, Rush 100, Slash 140, Pulse 320, Zero 200, Gallop 120, Stomp 240, Underworld 600.
- BakoKit's texts are rewritten to match. tools/bako_anims.py writes bako_slash; bako_rupture.json is removed. BakoTests lists
  bako_slash.

Still to do, in order:
1. **BakoArt.slash**: the patch carries the first draft (a crescent flying flat, the blade made of FireMesh.arc ribbons). Make it fly
   along the full look: the turning axis perpendicular to the flight, leaned by `roll`. Make the blade truly 3D: a chain of
   FireMesh.tube along the white edge, the ice ribbons stacked across its thickness, the crystals along its back edge, soul fire,
   frost mist. client/bakotsu/BakoMoveFx draws SLASH already (from its point along `a` at `bx` a tick); pass `ay` on once slash takes
   the full direction.
2. **BakoArt.cut and BakoArt.chill, and their cases in BakoMoveFx**. The server sends both, but nothing draws them yet:
   - cut: a white-hot slash across the body that draws itself in two ticks and fades, a flash, a ring of shock round the dash's line,
     ice shards flung along the dash; no black lines;
   - chill: a ring of shock at the fist, frost rings racing out along the look, a cone of frost shards and mist.
3. **Render the human from its own camera, and the form from the Bakotsu's game camera**: BakoFx.camera is the aim eye (feet + 11.9,
   4.5 ahead), then 22 back along the look. Do it as was done for the worm: make tools/preview/WormPreview able to load
   bakotsu.sry/png, BakoForm.pose and the Bakotsu's placement; check that every form move reads from behind and above the giant. Also
   render bako_slash and the retimed bako_pulse with tools/anim_preview.py. Judge, fix, render again.
4. The bosses' guard (section 1, item 2) before shipping: the Bakotsu now freezes and throws everything it touches.
5. Tests: BakoTests for the new kinds (unique, in 600..639), the *_ENTER values (before each strike), SLASH reaching its range in
   under a second, no kind left for PRINT, ERUPT, BLOOM or FAN.
6. Release notes `.github/release-notes-6.1.2.md`, build.py VERSION "6.1.2", a handoff, the full build, then push and check the runs.

## 3. NEXT

1. **Check 6.1.1's Build and Release runs** ended green; fix first if not.
2. **The bosses' guard** (section 1, item 2): nothing a move does moves, holds, freezes, grabs or stuns the Kraken, the dragon or the
   sea beasts; damage only. A test that walks every call site.
3. **Finish the Bakotsu (6.1.2)** from docs/handoff/bakotsu-6.1.2-wip.patch (section 2.9, its "still to do" list), then **the Itsumade
   (6.1.3)** on docs/handoff/yokai-plan.md's lines. Render and judge every move from the game's own camera; one version per push.
4. **Only after the yokai fruits are judged fun and ready**: the Phoenix, the Ice fruit (the Ice Saber replaced; Aokiji against Garp),
   the Gura Gura no Mi (mirror-like air cracks, Z held still, new heavy sounds) and the String fruit (Overheat, a fiery release with
   a ball of strings at the palm), as section 1, item 3 says.
5. Whatever HexB1tDev says of the new SandWorm. The knobs are WormMoves' constants and WormBelly's HELD, GRIND, SPIT and size limits.
6. Whatever HexB1tDev says of 6.1.0's outfits, of 6.0.9's crew ships and of 6.0.8's sea.
7. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3).
8. Request-quoting comments: rewrite as files are touched.

## 4. The tools

As in next-ai-6.1.0.md, and for the yokai fruits' effects: FxPreview with the shots of WormShots (render as next-ai-6.1.0.md and the
earlier handoffs say; `DragonPreview.java` and `FxPreview.java` compiled with `-sourcepath tools/preview`).

The SandWorm's form: `javac -cp build/classes:build/stubs:build/base.jar -sourcepath tools/preview -d prev tools/preview/WormPreview.java`,
then `java -cp prev:build/classes:build/stubs:build/base.jar WormPreview src/main/resources/assets/hexhaki/sandworm/sandworm.sry
src/main/resources/assets/hexhaki/textures/piece/sandworm/sandworm.png out.png [--size=WxH] [--look=PITCH] shot ...`, a shot
`move:tick[:yaw:pitch:dist[:tx:ty:tz]]` (no camera: the game's own third person), moves idle, slither, bite, lashl, lashr, devour, dive,
breach, slam, ambush, or any clip by its name; several shots tile into one sheet, four to a row.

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
