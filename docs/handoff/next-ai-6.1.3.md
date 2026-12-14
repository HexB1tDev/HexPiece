# HexPiece: handoff at 6.1.3 (then read next-ai-6.1.2.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 5 below) and POINT ONE (section 6 below) are repeated in every handoff and every next prompt.**

The version after 6.1.3 is 6.1.4.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.1.1 | the SandWorm rebuilt as an ambush predator | Build and Release green (`c3a7812`) |
| 6.1.2 | the bosses' guard: no move moves, holds, freezes, grabs, slows or stuns a boss | pushed (`cd73f12`): check Build and Release |
| 6.1.3 | the Bakotsu rebuilt around speed (the second yokai fruit) | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's requests

1. **The yokai fruits, reimagined** (in progress): the SandWorm (6.1.1) and the Bakotsu (6.1.3) done; **the Itsumade next (6.1.4)**:
   docs/handoff/yokai-plan.md holds its plan (flight first, every move answering at once, no ground tracers, cooldowns in Gura's range,
   the Gorosei's beam the best-looking beam in the mod).
2. **The bosses are never moved, held or stunned by a move** (a standing rule; the guard is 6.1.2's, next-ai-6.1.2.md section 2.1):
   a new move that holds a body asks `BossGuard.immovable` at its door, or BossTests.guard fails.
3. **After, and only after, the yokai fruits are judged fun and ready to play**: the Phoenix, the Ice fruit (the Ice Saber replaced;
   Aokiji against Garp), the Gura Gura no Mi (mirror-like air cracks, Z held still, new heavy sounds) and the String fruit (Overheat,
   a fiery release with a ball of strings at the palm), as next-ai-6.1.1.md section 1 item 3 says.
4. **NEW ANIMALS** (HexB1tDev, 6.1.3's session; to do ONLY after every fruit rework above, HexB1tDev's order: "fruits first, animals
   next, dont you dare skip all the reworks"). Two packs, committed unaltered in 6.1.3 as input/animals/
   HexPiece_Wildlife.zip (SHA-256 448b74168057afdb6287350c0111d1c49835389444fb7b97104742d4a741fd52) and input/animals/HexPiece_Giants.zip (SHA-256 63654b403f6173e153891d3e42f2863383cbc34ae756f8fcecc2ef78865b13d3) (HexPiece_Wildlife.zip: 10 Blockbench models and a field guide; HexPiece_Giants.zip: 31 Blockbench models and a field guide;
   each .bbmodel embeds its texture and clips). 41 creatures: ocean, reefs and coastal waters 13 (passive: Cobalt Bluefin, Cloudback
   Manta, Starwake Whale Shark, Ribboncrest Oarfish, Sunwheel Mola, Midnight Coelacanth; defensive: Old Reef Grouper, Azure Sailfish,
   Crownfin Lionfish; hostile: Riptide Shark, Breakwater Hammerhead, Lanternjaw Angler, Honeycomb Moray); rivers, lakes and wetlands 7
   (passive: Gilded Arowana, Festival Giant Koi; defensive: Ironridge Sturgeon, Siltking Catfish, Lotus River Hippo; hostile:
   Rivergate Alligator Gar, Mangrove Crown Crocodile); land 21 (passive: Crownwood Elk, Bamboo Valley Panda, Duskcap Tapir, Longbrush
   Anteater, Copperplate Pangolin, Canopy Island Tortoise, Redleaf Giant Red Panda; defensive: Ironhorn Bull, Mossback Boar, Cragback
   Ram, Honeypeak Grizzly, Floe Walker Polar Bear, Crescent Chest Moon Bear, Basalt Horn Rhino, Amber Tusk Mammoth, Cinder Plains
   Bison, Reedcrown Moose; hostile: Frostfang Direwolf, Sunmane Lion, Emberback Cave Bear, Laughing Dune Hyena). The field guides give
   each one's length (the giants up to 54 blocks), temperament, habitat and clips. HexB1tDev: they spawn in every biome, the default
   ones and Terrablender's / Biomes O' Plenty's alike (habitat by biome tags, never by biome names); the spawns balanced so they never
   swarm a server or cause lag (a small world-wide cap per kind, only near active players, placed out of sight as server/Arrivals
   does, culled when no one is near). Sounds for each animal made with the sound-effect generator from carefully written prompts
   (next-ai-6.0.5.md section 3's method; never name the service in anything published). The generator's key is saved on the
   "HexPiece" cloud environment for api.elevenlabs.io (header xi-api-key; it is scoped: account calls answer 401, sound generation is
   what it is for); this session was moved onto that environment.

## 2. What 6.1.3 made (the Bakotsu)

Reference: Warrior God of Science and Defence Ethanbaron V. Nusjuro: a skeletal horse of incredible speed who dashes past and cuts,
freezing what he cuts; freezing air slashes.

- **Every ground tracer out**: Frozen Impact's fan of crystals (now CHILL, a blast of frost from the fist along the look, in the air),
  Glacial Rupture (replaced by Glacial Slash), Death's Gallop's hoofprints and trail, Absolute Zero's ice along the ground it swept
  (only a star of ice where it strikes), Phantom Rush's soul fire along the floor, Hell's Stomp's and Underworld Pulse's long fissures
  and rows of crystals (a crater ringed with ice where the hooves strike, the shock wall and a dome of shock).
- **Dash-and-freeze** (BakoMoves.cut): Phantom Rush (V) freezes everyone it passes through (RUSH_HOLD 40) and CUT_AFTER (6) ticks after it
  ends the cut lands on each (CUT, the blow, the ice broken by HieFreeze.smash); Death's Gallop's trample does the same
  (TRAMPLE_HOLD 40, TRAMPLE_CUT 10).
- **Glacial Slash** (B, clip bako_slash, hand move SWEEP_LATE, energy 30): thrown on SLASH_AT (6) along the full look, SLASH_SPEED 2.4
  blocks a tick, SLASH_RANGE 34, radius 3.4, 12 damage, frozen 50 ticks; it breaks on the first wall in a frost burst with the
  Conqueror's lightning out of it.
- **Death's Gallop on the air**: GALLOP carries GALLOP_CLIMB (0.55); client/bakotsu/BakoFx.gallop climbs or dives with the look and runs
  level on the air when the look is level. No fall damage in the form (BakoServer.fall).
- **Quicker**: the form's clips entered past their openings (BakoServer.clip(player, clip, from); ZERO_ENTER 8, GALLOP_ENTER 16,
  STOMP_ENTER 20, SLAM_ENTER 10), Underworld Pulse gathering in 8 ticks (bako_pulse 26 ticks). Cooldowns (ticks): Impact 100, Rush 100,
  Slash 140, Pulse 320, Zero 200, Gallop 120, Stomp 240, Underworld 600.
- **The effects** (bakotsu/BakoArt, drawn by client/bakotsu/BakoMoveFx):
  - `slash`: a crescent lying across its flight along the full look (`dx, dy, dz`), belly leading, rolled about the flight; a solid
    blade (the white keen edge a chain of FireMesh.tube, the ice body swelling over and under it to a pale lilac trailing edge), frost
    ribbons over each face, crystals off its back edge, thin soul fire wisps, frost off both tips. No round mist puffs (they drew as
    faceted bubbles).
  - `cut`: a curved white-hot slash across the body from shoulder to hip drawn in two ticks, crossed blades of ice-blue light, a soft
    flash, two rings of shock round the dash's line, the ice flung on as shards.
  - `chill`: a soft flash and a ring at the fist, five rings of frost racing out along the look and opening with the cone, a cone of
    shards flying to the reach and dropping, soul fire off the fist, streaks of frozen air.
  - `bite`: two rings of shock thrown round the jaws, wider than the skull; `slam`: ice bursting up on both sides of the body and a
    bigger shock wall. Both now read from the rider's place behind the horse.
- **tools/preview/BakoShots** (chained after WormShots in FxPreview): `bslash:age[:pitch[:roll]]`, `bcut:age[:side]`,
  `bchill:age[:pitch]`. **tools/preview/BakoPreview**: the form from the game's own camera (section 4).
- **BakoTests.moves**: the kinds unique in 602..639, no PRINT, TRAIL, ERUPT, BLOOM, FAN or CRACK, every *_ENTER before its strike and
  within a second of the key, the bite within 0.6 s, the slash's reach flown in under a second, every cooldown in range, the slash,
  cut and chill drawn.
- Rendered and judged: the slash from behind, the side and below, thrown level, up and down; the cut both dash ways; the chill from
  behind and the side; the form's bite, slam, Absolute Zero (beam and blast), Hell's Stomp, Frozen Underworld and the gallop's cut from
  the game camera; bako_slash and bako_pulse with anim_preview (no head or leg keyed).

## 3. NEXT

1. **Check 6.1.2's and 6.1.3's Build and Release runs** ended green; fix first if not.
2. **The Itsumade (6.1.4)** on docs/handoff/yokai-plan.md's plan. Its code: itsumade/ (ItsuForm, ItsuArt, ItsuFlames, ItsuSash,
   ItsuOmen, ItsuView), server/ItsuServer (the form and its flight: creative flight at FLY_SPEED 0.06), ItsuMoves (the form's moves),
   ItsuSaint (the human's), ItsuKit (the texts), ItsuPassive, ItsuGates; client/itsumade/ItsuFx and ItsuSaintFx. Make a preview of its
   form from its game camera like tools/preview/BakoPreview first, then judge every move there.
3. Only after the yokai fruits are judged fun and ready: section 1, item 3 (the Phoenix, the Ice fruit, the Gura Gura no Mi, the String
   fruit), every one of them, one version each.
4. Then, and only then, the new animals (section 1, item 4).
5. Whatever HexB1tDev says of the Bakotsu, the guard and the SandWorm.
6. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3). Request-quoting comments: rewrite as files are touched.

## 4. The tools

As in next-ai-6.1.2.md. The Bakotsu's form: `javac -cp build/classes:build/stubs:build/base.jar -sourcepath tools/preview -d prev
tools/preview/BakoPreview.java`, then `java -cp prev:build/classes:build/stubs:build/base.jar BakoPreview
src/main/resources/assets/hexhaki/bakotsu/bakotsu.sry src/main/resources/assets/hexhaki/textures/piece/bakotsu/bakotsu.png out.png
[--size=WxH] [--look=PITCH] shot ...`, a shot `move:tick[:yaw:pitch:dist[:tx:ty:tz]]` (no camera: the game's third person), moves
bite, slam, zero, gallop, stomp, underworld, walk, sprint, or any clip by name. The human's effects: FxPreview with a `g:` camera,
e.g. `g:0:0:0:0:0:200:18:9:0:1.6:6|bslash:2` (the figure at the origin facing +z; yaw 200 is behind it).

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
