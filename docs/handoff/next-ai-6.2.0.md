# HexPiece: handoff at 6.2.0 (then read next-ai-6.1.9.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 6 below) and POINT ONE (section 7 below) are repeated in every handoff and every next prompt.**

The version after 6.2.0 is 6.2.1.

**WORK WHILE A BUILD RUNS** (HexB1tDev: "YOU ARE NOT GOING TO SIT THERE IDLE WAITING FOR A BUILD ... CONTINUE WORK WHILE IT LOADS"): a
full build takes about 20 minutes and GitHub's Build run about 40. Never wait idle: work on the next version in a separate git
worktree while the build runs in the main tree, and never edit the main tree's sources while its build runs. Push the next version
only once the last one's Build run is green (a new push cancels a run in progress).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.1.5 | the Phoenix: an elytra-like flight | Build and Release green (`7d80a49`) |
| 6.1.6 | the Ice fruit reworked whole | Build and Release green (`907bc54`) |
| 6.1.7 | the Gura Gura no Mi made flashier, new sounds | Build and Release green (`cd15cd6`) |
| 6.1.8 | the String fruit's Overheat reworked | Build and Release green (`31a68dd`) |
| 6.1.9 | the wildlife, first ten | Build and Release green (`8735b73`) |
| 6.2.0 | the giant bears and island animals | pushed with this handoff: check Build and Release |
| 6.2.1 | the giant fish | READY: docs/handoff/wild-6.2.1.patch (section 3) |
| 6.2.2 | Six Powers: Storm Leg spun in the air, its blade in Yoru's shape | READY: docs/handoff/six-6.2.2.patch (section 5a) |

## 1. HexB1tDev's requests, in HexB1tDev's order (do every one; skip none)

HexB1tDev's latest order (6.2.0's session): "you'll start working on the reworks i gave you, we are kind of on a tight schedule so
you'll have to speed things up from now on. after that come the fruits. First: Ushi Ushi / NEW Neko Neko No Mi (Legendary)".

1. **Done**: the fruit reworks (6.1.1 to 6.1.8), the bosses' guard (6.1.2), the first wildlife (6.1.9), the giant bears and island
   animals (6.2.0).
2. **Ship what is ready**: 6.2.1 the giant fish (docs/handoff/wild-6.2.1.patch), 6.2.2 Six Powers (docs/handoff/six-6.2.2.patch,
   section 5a). Each needs its full build and its push in turn.
3. **THE REWORKS, next and fast**:
   - **The Will questionnaire expansion** (docs/handoff/will-questionnaire-spec.md, word for word): more Wills with palettes from the
     canonical Conqueror's Haki, Protector, Strength and King kept, the mandatory Will of Control taking the old Itsumade-only palette
     (vivid blue into teal-green) as it is, EVERY fruit-dependent override of the Haki colour removed (no yokai fruit sets or resets the
     Will), a weighted questionnaire whose answers do not give the colour away, a Ryou palette for every Will, every Will
     mechanically equal, serialized ids kept, players who only had the yokai colour asked the questions.
   - **THE WILL OF BATTLE** (docs/handoff/will-of-battle-spec.md, word for word): the PvP, combat-fluidity, Haki-balancing and
     clashing overhaul, in its stages 1 to 8 (audit; Left Alt secondary preset with input ownership; PvP damage pipeline; crowd-control
     diminishing returns; unified clashes; the Battle of Wills timing contest; moveset balancing; tests, balance report, checklist).
4. **Then the fruits**:
   - **The Ushi Ushi no Mi, Model: Giraffe (Kaku)** (section 5 holds HexB1tDev's full spec, word for word;
     docs/handoff/kaku-notes.md: the bake leaves out the model's "Side eye corner" cubes, which drew a third and fourth eye).
   - **The NEW Neko Neko no Mi (Legendary)**: HexB1tDev's files are in FULL_NEKO_FILES.zip (kept in input/neko/ once unpacked).
     CLAUDE.md's Leopard ban stands (build.py check_leopard): this is a new fruit of its own; nothing may be named "leopard".
5. The standing rules: the bosses' guard (BossGuard), no ground tracers, POINT ONE, renders judged from the game's own camera.

## 2. What 6.1.7 made (the Gura Gura no Mi)

As next-ai-6.1.6.md section 3 describes (Shima Yurashi holds its user still; shattered-mirror cracks; the Splitter, an upright blade of
shattered air flown along the look, in place of the Ground Splitter's rift along the floor; Kaishin cratering only where its shock meets
the ground or a wall; new sounds over HexB1tDev's own quake recordings as a deep layer; GuraTests). Changed while shipping it:
DragonTests.guraQuakes (every ground quake at once under 16000 quads, the phone budget) went over with the bursts and panes: the burst
now lasts GuraArt.BURST_LIFE 7 ticks (over before Shima Yurashi's held cracks stop growing), draws one heart shell and six shards; a
crack under GuraArt.PANE_LEAST 2 blocks (Shima Yurashi's fist cracks) draws no panes. Peak 15980.

## 3. The animals, READY in three patches (docs/handoff/animals-plan.md sections 2 and 3)

Made in a worktree on the String fruit's content (e968019b); apply each in turn on the version before it (`git apply --index -3`),
set VERSION, the full build, a handoff, push once the last Build is green:
- **6.1.9 (shipped; was wild-6.1.9.patch)**: the framework and the Wildlife pack (10): wild/ (WildKind, WildRules, WildBrain, WildAnimal, WildFish,
  WildClips, WildSounds), client/wild/ (WildPose, WildRenderer), PieceEntities WILD / WILD_FISH, PieceItems WILD_EGGS (in the food
  tab, "HexPiece Seafood", after the food: HexB1tDev, "wild life goes to the food tab"), PieceSounds, build.py wild_assets() (packs pinned), tools/animals_bake.py, tools/wild_data.py, sound_mix's
  voice and water kinds, 48 clips in sounds/piece/wild, CREDITS, stubs and verify lines (Mob.m_5545_, LevelAccessor.m_46791_,
  Difficulty, ForgeSpawnEggItem), WildTests, SwordTests.ownSounds "wild", release notes. docs/handoff/animals/ (the bake's first copy)
  went away with it (tools/animals_bake.py is the one). Shipping it, the build's -Werror stopped on a this-escape warning in
  WildAnimal's and WildFish's constructors (the brain kept from the start, as SeaBeast's parts): suppressed as SeaBeast does. The
  6.2.0 and 6.2.1 patches were made before that line: apply them with -3. PieceVerify then wanted WaterAnimal's own constructor
  proven (the class was, its constructor was not): verify/api-allowlist.txt has it now (joined.tsrg bsn "<init> (Lbfn;Lcmm;)V").
  And build.py check_archive_scope wanted the baked files allowed: NEW_PREFIXES has assets/hexhaki/{geo,animations,textures/entity}/wild/,
  and the spawn eggs' models (any *_spawn_egg.json under models/item) are allowed by name. And check_forge_patches wanted Forge's
  patches of Difficulty and WaterAnimal read: `python3 tools/forge_patches.py` (GitHub raw) rewrote verify/forge-patches.txt (both
  "none": Forge does not patch them). The 6.2.x patches add no new Minecraft class. SwordTests' "registered" list has
  WildSounds.events(); ArmorTests still counts five creative tabs (the eggs are in the food tab: HexB1tDev, mid-session, "wild life goes
  to the food tab"; WildTests checks it). Before a full build, every suite can be run at once against build/ (javac the tests into
  build/test-classes, then each *Tests main with build/test-classes:build/classes:build/base.jar:build/stubs:build/hexpiece-<v>.jar):
  it finds every failing suite in a minute instead of one per build.
- **6.2.0 (shipped; was wild-6.2.0.patch)**: the 17 giant bears and island animals; chained clips for the bears (rise+upright_swipe+lower); a land body
  with no death clip falls on its side; giants (2.4 blocks wide and more) spawn only where none of their species is near; 73 clips.
- **wild-6.2.1.patch**: the 14 giant fish (deep oceans only, weight 1, drawn unculled); 49 clips. Not done: parts for them (a blow on a
  54-block oarfish's tail does not land: its box is its middle), as npc/SeaBeastPart does for the sea beasts; a later polish.
Every pose was rendered and judged from the game's own pose code (scratch tools: animals_view.py, pose_view.py with a WildDump class;
docs/handoff/animals/animals_view.py.txt keeps the viewer). Sounds: generated with the sound-effect generator (the key on the
"HexPiece" environment for api.elevenlabs.io), mixed by tools/sound_mix.py (kinds voice, voice_loud, water, water_hit), judged on sheets;
never name the service in anything published.

## 4. What 6.1.8 made (the String fruit)

As next-ai-6.1.6.md section 4 describes (Overheat: a ball of red-hot string wound in front of the palm, torn open on release with a
burst of fire and lashing strings, the rope burning along its length, the release kicking its user back and quaking the ground; the Ito
phone budget held, peak 15962; ItoTests).

## 5a. Six Powers (6.2.2), READY: docs/handoff/six-6.2.2.patch

Made on the giant fish's content (6f9272ca); apply after the animals. Storm Leg (Z) held: server/SixPowers.hold springs the fighter up
(Rankyaku.SPRING 0.62) or catches it in the air, no longer cut short off the ground (only mounted, in water, dead), the fall forgiven;
its own client hangs the body in the air past Rankyaku.SPRING_TICKS 7, sinking at most Rankyaku.SINK 0.02 a tick (client/sixpowers/
SixFx.tick, so the server's packets never fight it). The clip style_six_powers_rankyaku_charge (tools/style_anims.py) is the inverted
spin: turned over by tick 6, upside down, the legs split, the body's turn from 16 to 66 degrees a tick, unwound within half a turn; the
release clip starts from that pose. SixArt.charge turns its wind with the legs (WIND_MOST 2.4), flings blades of air off them, draws the
legs' blur. The blade is SixArt.yoru: the Swordsman's Yoru wave's outline (SlashMesh.Frame.front/back/across, borrowed, unchanged) as two
halves back to back laid flat, drawn in light air layers (about 300 quads; SlashMesh.wave itself was 10,700: too many); SixFx draws it in
place of SixArt.blade. StyleMove.SP_BLADE's text; StyleTests (upside down all through, its turn within half a turn, it springs into
the air); DragonTests' Six Powers budget draws yoru; SixShots "syoru" and a lifted "scharge"; release notes. Rendered and judged (the
spin, the wind and flung blades, the blade from several sides). Its first-person hands are the old charge's: check them in StyleTests.

## 5. The Ushi Ushi no Mi, Model: Giraffe (Kaku): HexB1tDev's spec (LAST on the list)

Files (committed unaltered in 6.1.4): input/kaku/HexPiece_Kaku_Unarmed_Heavy_Combat.bbmodel (Blockbench 4.10, bedrock format, "HexPiece
Kaku: Shirtless & Unarmed", texture 1024 x 256; its clips: animation.kaku.idle, walk, run, look_around, raise_guard, guard_idle,
one_two_punch, rankyaku_kick, bigan_nose_pistol, neck_sweep, hit_recoil, axe_kick), input/kaku/logo.zip (giraffe_fruit_64x64.png, the
fruit's icon). HexB1tDev's words:

> New Uncommon Fruit. Name: Ushi Ushi no Mi. Rarity: Uncommon. Type: Zoan.
>
> Untransformed:
> - **Z, Transform / Untransform**: Toggle Kaku's giraffe hybrid. Use a short dust puff at the feet when changing form. On entering
>   hybrid, start `animation.kaku.idle`, `walk`, or `run` according to the player's movement.
> - **X, Shigan**: Reuse a single forward punch. Hit the first enemy within **3 blocks** directly ahead for a quick, low-knockback
>   strike. Show a small white impact ring where the fist connects. **4s cooldown.**
> - **C, Rankyaku**: Reuse a standing kick. As the leg extends, release one thin, pale-blue crescent that travels **10 blocks** in the
>   aimed direction and stops at solid blocks. **7s cooldown.**
> - **V, Soru**: Reuse the sprint pose and dash **8 blocks** in the player's horizontal movement direction, defaulting to forward. Stop
>   at walls. Leave two short dust trails at the starting position. **6s cooldown.**
> - **B, Heavy One-Two**: Reuse two player punches. The first is a short jab with minimal knockback so the target stays in reach. After
>   **5 ticks**, throw a heavier cross that pushes the target back **2 blocks**. Both punches have **3-block reach**. **8s cooldown.**
>
> Transformed:
> - **M1, Long-Reach Punches**: Alternate the two strikes from `animation.kaku.one_two_punch`. First click plays the jab through
>   **0.55s**, with contact at **0.51s**. A follow-up click continues into the cross, with contact at **0.90s** on the original
>   timeline. Give each punch **4.5-block reach** and a narrow forward hitbox. One click deals one hit. If the player stops after the
>   jab, blend back to idle.
> - **Z, Transform / Untransform**: Return to player form. Clear any queued hybrid punch or pending ability hit. Preserve remaining
>   cooldowns across the toggle.
> - **X, Bigan: Nose Pistol**: Play `animation.kaku.bigan_nose_pistol`. Kaku draws his head back and fires his square nose straight
>   ahead. At **0.70s**, strike the first target in a narrow **7-block line** for heavy damage and **2 blocks** of knockback. Place a
>   white pressure ring at the muzzle. **6s cooldown.**
> - **C, Giraffe Neck Sweep**: Play `animation.kaku.neck_sweep`. Kaku lowers his neck, winds up to one side, then swings his head
>   across his front. Sweep a **150° arc** with **6-block reach** from **0.72s to 1.10s**, advancing the hitbox with the head. Hit each
>   enemy once and knock it sideways in the swing direction. Add a short amber trail behind the muzzle. **9s cooldown.**
> - **V, Rankyaku: Sky Slicer**: Play `animation.kaku.rankyaku_kick`. At full leg extension, around **0.72s**, launch a **3-block-wide**
>   pale-blue air blade that travels **16 blocks**. It cuts through enemies once each and stops at terrain. The attack originates at
>   the kicking hoof. **10s cooldown.**
> - **B, Giraffe Axe Kick**: Play `animation.kaku.axe_kick`. Kaku raises one hoof high, then brings the heel down. At **0.99s**, deal
>   heavy damage in a **3-block radius** centered **2 blocks ahead** of him. Throw up a low ring of block dust and briefly stagger
>   enemies caught near the center. **13s cooldown.**

Notes for whoever builds it: the hybrid is a whole model (as the Bakotsu's and the SandWorm's: bake the .bbmodel with the yokai fruits'
bake into a .sry and its clips, pose it with a Form class, place it at the player as client/bakotsu/BakoFx does), the human moves on
player clips (Six Powers' own kicks and punches may be reused), every move with a first-person hand move, POINT ONE's style (3D FireMesh
effects), the Conqueror's lightning with Haki and Ryou, the bosses' guard, no ground tracers (the dust "trails" at Soru's start are two
short puffs where it started, never a line along the floor), the fruit's name, rarity, lore and icon (the logo) as the other Zoans'.

## 6. THE CREDIT RULE (unchanged; repeat it in every handoff and next prompt)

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

## 7. POINT ONE (unchanged; repeat it in every handoff and next prompt)

Every fruit's effects are 3D FireMesh geometry like the Light, Gura and Magma fruits'. Clips key no leg or head, and every move has a
first-person hand move. With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning; a move ending in an
explosion throws it out of the explosion. No black impact lines, no ground tracers, cutscenes in the third person. Sounds: CC0, the
game's own, or (since 6.0.5, HexB1tDev's decision) HexPiece's own made with the generator for the styles and the swords (and, for the
new animals, HexB1tDev's request; the key is saved on the "HexPiece" cloud environment for api.elevenlabs.io).
