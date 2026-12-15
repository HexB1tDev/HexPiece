# HexPiece: handoff at 6.1.6 (then read next-ai-6.1.5.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 6 below) and POINT ONE (section 7 below) are repeated in every handoff and every next prompt.**

The version after 6.1.6 is 6.1.7.

**WORK WHILE A BUILD RUNS** (HexB1tDev: "YOU ARE NOT GOING TO SIT THERE IDLE WAITING FOR A BUILD ... CONTINUE WORK WHILE IT LOADS"): a
full build takes about 20 minutes and GitHub's Build run about 40. Never wait idle: work on the next version in a separate git
worktree (`git worktree add <scratch>/x HEAD`, apply what is pending there) while the build runs in the main tree, and never edit the
main tree's sources while its build runs (the build compiles the tests last: an edit in between breaks it). The Build workflow cancels
a run still in progress when the branch is pushed again: push the next version only once the last one's Build run is green.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.1.4 | the Itsumade: a sky predator's flight, taps that fire, no ground fire | Build and Release green (`07ff2cd`) |
| 6.1.5 | the Phoenix: an elytra-like flight, shorter cooldowns | Build and Release green (`7d80a49`) |
| 6.1.6 | the Ice fruit, the whole kit reworked | pushed with this handoff: check Build and Release |
| 6.1.7 | the Gura Gura no Mi made flashier, new sounds | READY, parked: docs/handoff/gura-6.1.7.patch (section 3) |
| 6.1.8 | the String fruit's Overheat reworked | READY, parked: docs/handoff/ito-6.1.8.patch (section 4) |
| 6.1.9 | the new animals, first pack | STARTED: docs/handoff/animals-plan.md, docs/handoff/animals/ |

## 1. HexB1tDev's requests, in HexB1tDev's order (do every one; skip none)

1. **The fruit reworks, one version each** (HexB1tDev: "fruits first, animals next, dont you dare skip all the reworks"): Itsumade
   (6.1.4), Phoenix (6.1.5), Ice (6.1.6) shipped; Gura (6.1.7) and String (6.1.8) ready to ship, each from its patch.
2. **The new animals** (docs/handoff/animals-plan.md: 41 creatures, every biome by tags, balanced spawns, generated sounds): 6.1.9 the
   framework and the Wildlife pack, 6.2.0 the giant bears and island animals, 6.2.1 the giant fish.
3. **Six Powers**: the break dance an inverted spin in the air, faster while held; the air slash in Yoru's shape, horizontal and made of
   air (next-ai-6.1.4.md section 1 item 3, the reference docs/handoff/six-powers-spin-ref.png).
4. **LAST: the Ushi Ushi no Mi, Model: Giraffe (Kaku)** (section 5 holds HexB1tDev's full spec, word for word).
5. The standing rules: the bosses' guard (BossGuard), no ground tracers, POINT ONE, renders judged from the game's own camera.

## 2. What 6.1.6 made (the Ice fruit)

HexB1tDev: "Ice Road and Ice Age are equally as bad if not more so, the moves should be better, proper freezing wind particles, the ice
should melt after a bit (return blocks to the original), ice road should be a held move, etc etc SO MANY POSSIBILITIES". The whole kit:
- **The Ice Saber is gone**; **the Ice Glove (N)** in its place (Kuzan's ice-sheathed fist against Garp at Hachinosu): the gauntlet
  forms on the right fist, the blow at GLOVE_AT 6 freezes the one in front solid, a cone of freezing shock frosts and throws everyone in
  it, the gauntlet bursting into shards (HieArt.glove, gloveHit; hie_glove clip; HandMoves GLOVE, the drive spread over ticks 4 to 6 so
  the first-person fist never jumps: StyleTests.hands).
- **Ice Road (B) held**: skated along the look on real ice laid under the skates (server/Scars, back to the original blocks after
  GROUND_BACK 160 ticks), freezing wind round the skater; let go or a foe met and the iced fist is driven in. No road shot along the floor.
- **Ice Age (V)**: a wall of freezing wind rolling out (HieArt.ageWind) over ground that melts back after 160 ticks.
- **Partisan, Ice Ball, Pheasant Beak**: larger cut-crystal spears with barbs and a rime collar, formed every 3 ticks (was 5); the Ice
  Ball gathers in 7 ticks with wind spiralling into the hands, a larger spiked orb, faster (ORB_SPEED 2.2); Pheasant Beak faster
  (2.0); every thrown ice in a wake of freezing wind (HieArt.trail: streaks winding round its path, slivers shed, mist, a ring).
- Cooldowns: Ice Time 120, Ice Ball 160, Pheasant 140, Ice Age 200, Ice Road 140, Ice Glove 120. HieTests (33), release notes.

## 3. The Gura Gura no Mi (6.1.7), READY: docs/handoff/gura-6.1.7.patch

Made on 6.1.6's Ice content before the Partisan polish (b2619285): `git apply -3 docs/handoff/gura-6.1.7.patch` on 6.1.6, build.py
VERSION "6.1.7", the full build, handoff, push once 6.1.6's Build is green. What it does (release notes in the patch):
- Shima Yurashi holds its user still (GuraMoves.shakeTick, GuraFx.steady).
- Shattered-mirror cracks (GuraArt.panes) and a burst opening every crack (a white-hot heart, the bubble rupturing, rings, flung glass).
- **The Splitter (B)** replaces the Ground Splitter (a rift along the floor, a ground tracer): both fists chopped down, an upright blade
  of shattered air flown along the look (GuraMoves.split/Split, SPLIT 73, SPLIT_END 74; GuraArt.splitter: a jagged edge of light, a
  wake of irregular glass triangles with white edges, rings, shards); it splits everyone it passes to their own side and bursts into a
  crater where it meets the ground or a wall. The ultimate keeps its Rift fissures. gura_split clip rewritten (arms and body only).
- Kaishin no longer tears a row of craters along the floor: one crater where its shock meets the ground or a wall.
- New sounds (sounds/piece/quake, HexPiece's own, credited in CREDITS.md and quake/SOURCES.txt) with HexB1tDev's own quake recordings
  kept playing under them as a deep layer (GuraSounds.DEEP*, GuraMoves.sound, GuraFx's loops; tools/owner_sounds.py has the events;
  never run owner_sounds.py's make step: it rewrites every owner clip). SwordTests accepts piece/quake as own sounds.
- GuraTests (new, 27 checks), DragonTests' rift line, GuraShots gsplit.

## 4. The String fruit (6.1.8), READY: docs/handoff/ito-6.1.8.patch

Made on the Gura's content (823099eb): apply after the Gura patch, VERSION "6.1.8". Overheat (X): held, a ball of red-hot string winds
in front of the palm (loops of burning string at every tilt, strings spooling in, a banded heart, flames and embers; ItoArt.knot); let
go, the ball tears open (ItoArt.muzzle: a flash, a ring of fire, strings lashing out; smaller and without flames right by the eye) and
the rope burns along its length (flame tongues, a full flame, embers); the release kicks its user back (HEAT_KICK 0.45), quakes the
ground and throws the Conqueror's lightning out of the palm; HEAT_FULL 30, cooldown 80 + 60 x charge. The Ito's phone budget
(DragonTests.itoStrings, 16000 quads) holds: peak 15962 (a flame puff costs about 130 quads, 430 right by the eye: keep them few).
ItoTests (new), ItoShots "iheat" (FxPreview's own "ibeam" is the Itsumade's), release notes.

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
