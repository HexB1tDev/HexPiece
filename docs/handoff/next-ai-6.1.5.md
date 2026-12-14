# HexPiece: handoff at 6.1.5 (then read next-ai-6.1.4.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 6 below) and POINT ONE (section 7 below) are repeated in every handoff and every next prompt.**

The version after 6.1.5 is 6.1.6.

**WORK WHILE A BUILD RUNS** (HexB1tDev: "YOU ARE NOT GOING TO SIT THERE IDLE WAITING FOR A BUILD ... CONTINUE WORK WHILE IT LOADS"): a
full build takes about 20 minutes and GitHub's Build run about 40. Never wait idle: work on the next version in a separate git
worktree (`git worktree add <scratch>/x HEAD`, apply what is pending there) while the build runs in the main tree, and never edit the
main tree's sources while its build runs (the build compiles the tests last: an edit in between breaks it). The Build workflow cancels
a run still in progress when the branch is pushed again: push the next version only once the last one's Build run is green.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.1.3 | the Bakotsu rebuilt around speed | Build and Release green (`e01443a`) |
| 6.1.4 | the Itsumade: a sky predator's flight, taps that fire, no ground fire, shorter cooldowns | check Build and Release (`07ff2cd`) |
| 6.1.5 | the Phoenix: an elytra-like flight for the bird and the winged human, shorter cooldowns | pushed with this handoff: check Build and Release |
| 6.1.6 | the Ice fruit, the whole kit reworked | READY, parked: docs/handoff/ice-6.1.6.patch (section 3) |
| 6.1.7 | the Gura Gura no Mi | STARTED, parked: docs/handoff/gura-6.1.7-wip.patch (section 4) |

## 1. HexB1tDev's requests, in HexB1tDev's order (do every one; skip none)

1. **The fruit reworks, all of them, one version each** (HexB1tDev: "fruits first, animals next, dont you dare skip all the reworks"):
   the Itsumade (6.1.4, done), the Phoenix (6.1.5, done), the Ice fruit (6.1.6, ready), the Gura Gura no Mi (6.1.7, started), the
   String fruit (as next-ai-6.1.1.md section 1 item 3 says: a better X, Overheat, the heated string; a more violent release, a more
   fiery string and a ball of strings forming in front of the palm, with better effects).
2. **The new animals** (next-ai-6.1.3.md section 1 item 4: 41 creatures, input/animals/, every biome, balanced spawns, generated sounds).
3. **Six Powers**: the break dance an inverted spin in the air, faster while held; the air slash in Yoru's shape, horizontal and made of
   air (next-ai-6.1.4.md section 1 item 3, the reference docs/handoff/six-powers-spin-ref.png).
4. **LAST: a new Uncommon fruit, the Ushi Ushi no Mi, Model: Giraffe (Kaku)** (section 5 holds HexB1tDev's full spec, word for word).
5. The standing rules: the bosses' guard (BossGuard), no ground tracers, POINT ONE, renders judged from the game's own camera.

## 2. What 6.1.5 made (the Phoenix)

- **phoenix/PhoenixFlight** (pure) and **client/phoenix/PhoenixWingsClient**: an elytra taken loosely, for the bird and (at HALF 0.75)
  the winged human: flapping (forward) to CRUISE 0.95 blocks a tick, SURGE 1.65 sprinting, MOST 2.2 in a dive (DIVE 0.09), a climb
  spending it (CLIMB 0.06), TURN 0.22 (agile; the bird already banks into turns, PhoenixFx); let go and it GLIDEs on (0.985 kept a
  tick), the sneak key an air BRAKE (0.84); under HANG 0.22 it hangs in the air as before. Hands off when a move drives the body, as the
  Itsumade's (the same PUSHED test).
- Cooldowns (ticks): Fujiazami 100, Fire Tornado 160, Talon Slam 120, Hawk Rush 140, Inferno and the Brand 180, Bluebird and the Cannon
  160; the Flamethrower's kept.
- PhoenixKit's form text rewritten; `.github/release-notes-6.1.5.md`; **PhoenixTests** (new; 19 checks pass). Full build EXIT 0.

## 3. The Ice fruit (6.1.6), READY: docs/handoff/ice-6.1.6.patch

Made on 6.1.5's content: `git apply -3 docs/handoff/ice-6.1.6.patch`, then build.py VERSION "6.1.6", the full build, handoff, push once
6.1.5's Build is green. HexB1tDev's words: "Ice Road and Ice Age are equally as bad if not more so, the moves should be better, proper
freezing wind particles, the ice should melt after a bit (return blocks to the original), ice road should be a held move, etc etc SO
MANY POSSIBILITIES". What the patch does:
- **The Ice Saber is gone** (HieMoves, HieKit, HieFreeze.punch, FruitEnergy, HandMoves, HieArt.saber/slash, the hie_saber_* clips).
- **The Ice Glove (N)** in its place (Aokiji's ice-sheathed fist against Garp at Hachinosu): HieMoves.glove: the gauntlet forms on the
  right fist (GLOVE_ON 135), the blow at GLOVE_AT 6: the one in front within 4.6 takes 14 and freezes solid 60 ticks; a cone of freezing
  shock 9 blocks, 32 degrees each side, frosts and throws everyone in it; GLOVE_HIT 137 (HieArt.gloveHit: the gauntlet bursting into
  shards, frost rings racing out in the cone, freezing wind, a flash); the Conqueror's lightning out of the blow. Cooldown 120.
  HieClient draws HieArt.glove in the hand (third and first person grip frames); hie_glove clip (tools/hie_anims.py; arms only);
  HandMoves GLOVE track.
- **Ice Road (B) is held**: the user skates along the look at SKATE_SPEED 1.1 (client HieFx.skate, input held still), the ice forming
  under the skates as they go (HieMoves.skateTick: freezeColumn under the feet, real packed ice through server/Scars that melts back to
  the original blocks after GROUND_BACK 160 ticks, mobGriefing respected), freezing wind round the skater (HieArt.skate); let go, a foe
  met (SKATE_MEET 2.4) or SKATE_MOST 70 ticks and the ice-coated fist is driven in. The old road shooting out along the floor is gone.
- **Ice Age (V)**: a blast of freezing wind (HieArt.ageWind: wind streaks, frost mist, ice crystals carried on it) rolling out over the
  frozen ground; the ground real ice that melts back (Scars, 160 ticks: the 3.2.2 rule that the ice must not last long).
- Cooldowns (ticks): Ice Time 120, Ice Ball 160, Pheasant Beak 140, Ice Age 200, Ice Road 140, Ice Glove 120.
- tools/preview/HieShots (hglove, hglovehit, hskate, hagewind; rendered and judged), DragonTests, **HieTests** (new; 33 checks pass),
  `.github/release-notes-6.1.6.md`.
- Not yet looked at again: Partisan, Ice Time, Ice Ball, Pheasant Beak (quicker, better looking); do it in 6.1.6 if time allows or in
  a later polish version.

## 4. The Gura Gura no Mi (6.1.7), STARTED: docs/handoff/gura-6.1.7-wip.patch

Made on 6.1.6's content (apply the Ice patch first). HexB1tDev: "flashier moves; better, more realistic cracks in the air (like a
shattered mirror, with a better fade out); its Z (Shima Yurashi, held) keeps the player still while held. Then new flashier sounds for
it, with reverb and heavy bass." Done in the patch:
- **Shima Yurashi holds the user still**: GuraMoves.shakeTick zeroes the horizontal motion while held (falling kept), GuraFx.steady
  zeroes the input.
- **Shattered-mirror cracks**: GuraArt.panes, called in crack(): the air round each crack splits into glass cells in rings (PANE_RINGS),
  each tilted, flashing as it breaks, drifting out, falling and fading one by one (rendered and judged).
- **New sounds** (generated, HexPiece's own, 27 takes judged on sheets): src/main/resources/assets/hexhaki/sounds/piece/quake/ (boom,
  charge, crack, crumble, hit, quake, rumble, wave, whoosh); tools/fight_sounds.py re-points the piece.gura.* events there (its FOLDERS
  has "quake"; quake/SOURCES.txt credits them); tools/owner_sounds.py no longer writes the piece.gura lines; sound_mix.py has the kinds.
- **Still to do**: SwordTests (webSounds("gura", GuraSounds.EVENTS, 11) and owned(): accept the HexPiece-own folder piece/quake/ as the
  styles' own sounds are accepted, ownSounds("quake", ...)); CREDITS.md's own-sounds paragraph names assets/hexhaki/sounds/piece/quake
  (the Gura Gura no Mi's); the flashier moves (look at every Gura move from the game's camera: bigger, brighter shock, glass shards,
  air rings, the Conqueror's lightning out of every explosion); a GuraTests check (the Z holds still, the panes fade, the events play
  piece/quake); release notes 6.1.7; renders judged.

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
