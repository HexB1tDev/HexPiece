# HexPiece: handoff at 6.1.4 (then read next-ai-6.1.3.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 6 below) and POINT ONE (section 7 below) are repeated in every handoff and every next prompt.**

The version after 6.1.4 is 6.1.5.

**WORK WHILE A BUILD RUNS** (HexB1tDev: "YOU ARE NOT GOING TO SIT THERE IDLE WAITING FOR A BUILD ... CONTINUE WORK WHILE IT LOADS"): a
full build takes about 20 minutes and GitHub's Build run about 40. Never wait idle: work on the next version in a separate git
worktree (`git worktree add <scratch>/x HEAD`, apply what is pending there) while the build runs in the main tree, and never edit the
main tree's sources while its build runs (the build compiles the tests last: an edit in between breaks it). The Build workflow cancels
a run still in progress when the branch is pushed again: push the next version only once the last one's Build run is green.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.1.2 | the bosses' guard | Build and Release green (`cd73f12`) |
| 6.1.3 | the Bakotsu rebuilt around speed | Build and Release green (`e01443a`) |
| 6.1.4 | the Itsumade: a sky predator's flight, taps that fire, no ground fire, shorter cooldowns | pushed with this handoff: check Build and Release |
| 6.1.5 | the Phoenix's elytra-like flight, shorter cooldowns | READY, parked: docs/handoff/phoenix-6.1.5.patch (section 3) |
| 6.1.6 | the Ice fruit, reworked properly | STARTED, parked: docs/handoff/ice-6.1.6-wip.patch (section 4) |

## 1. HexB1tDev's requests, in HexB1tDev's order (do every one; skip none)

1. **The fruit reworks, all of them, one version each** (HexB1tDev: "fruits first, animals next, dont you dare skip all the reworks"):
   the Itsumade (6.1.4, done), the Phoenix (6.1.5, ready), the Ice fruit (6.1.6, started), the Gura Gura no Mi, the String fruit (as
   next-ai-6.1.1.md section 1 item 3 says).
2. **The new animals** (next-ai-6.1.3.md section 1 item 4: 41 creatures, input/animals/, every biome, balanced spawns, generated sounds).
3. **Six Powers** (HexB1tDev, 6.1.4's session): "the break dance should not be the weird kicks on the floor, the break dance should be
   spinning the legs in the air faster and faster as the key is held like the gif shows, and the air slash has to be the same as Yoru's
   but Horizontal and air-like (like its made of air)". The reference: docs/handoff/six-powers-spin-ref.png (frames of the GIF
   HexB1tDev sent: Kaku upside down in the air, legs spun like a propeller, faster and faster, blades of air thrown off, white speed
   blur). So: the break dance becomes an inverted spin in the air (the body upside down off the ground, legs scissored out and spun
   round the body's axis), held: faster the longer the key is held, throwing air blades round it; never on the floor, the head never
   on the floor. The air slash (Rankyaku's blade): the shape of Yoru's slash (the Swordsman's Yoru crescent: find it under sword/ and
   client/sword/, SlashMesh) laid horizontal, drawn as air (pale, translucent, wind streaks), not as a blade of steel. The Swordsman's
   own moves are still not to be touched.
4. **LAST: a new Uncommon fruit, the Ushi Ushi no Mi, Model: Giraffe (Kaku)** (section 5 holds HexB1tDev's full spec, word for word).
5. The standing rules: the bosses' guard (BossGuard), no ground tracers, POINT ONE, renders judged from the game's own camera.

## 2. What 6.1.4 made (the Itsumade)

- **itsumade/ItsuFlight** (pure) and **client/itsumade/ItsuFlightClient**: held forward, one's own Itsumade flies along a heading that
  swings toward the look (TURN 0.13 a tick), cruising at 0.8 blocks a tick, surging to 1.5 sprinting, gaining in a dive (DIVE 0.07 a
  tick at a straight dive) up to MOST 2.0, spending in a climb (CLIMB 0.045); let go and it coasts (COAST 0.86) into the game's hover.
  The client reads forward from MovementInputUpdateEvent and sets the motion at the client tick's end; it keeps its hands off for 12
  ticks when the motion strays from what it gave by more than PUSHED 0.6 (with the flight's own damping: 0.91 level, 0.6 upright), so
  a move that drives the body (Death's Plunge) is never fought; nothing while the beam charges or pours, on the ground or changing.
- **Calamity Sweep's black fire along the ground is gone** (ItsuMoves.groundFire, fires, GROUND_* and kind 471 retired; UoMoves no longer
  calls it; ItsuOmen.groundFire removed; DragonTests and ItsuPreview updated).
- **A tap fires** Calamity Sweep and the Yokai Blast at once at the least charge (Math.max(held, *_LEAST)); before, a quick press was lost.
- **Cooldowns** (ticks): Ill Omen Swarm 140, Death's Plunge 120, Calamity Sweep 160, Rebirth 600, Enormous Presence 300, Yokai Blast 140,
  Thy Death 400; Wind Gust 50 and Gorosei Stare 160 kept.
- **The beam stays ONLY FIRE** (HexB1tDev, 5.8.4): no black flames were added to it.
- Texts (ItsuKit): the form's flight, the taps, no ground fire, the Wind Gust no longer "a slow move".
- **ItsuTests** (new): the flight's curve (cruise within 2 s, surge, dive to MOST, climb, coast to hover, MOST at most 2, a quarter turn
  in 6 to 24 ticks), cooldowns in range, the taps, no ground fire, the texts, the client wired.

## 3. The Phoenix (6.1.5), READY: docs/handoff/phoenix-6.1.5.patch

Made on 6.1.4's content; `git apply -3 docs/handoff/phoenix-6.1.5.patch`, set build.py VERSION "6.1.5", build, write next-ai-6.1.5.md,
push once 6.1.4's Build is green.
- **phoenix/PhoenixFlight** (pure) and **client/phoenix/PhoenixWingsClient**: an elytra taken loosely, for the bird and (at HALF 0.75)
  the winged human: flapping (forward) to CRUISE 0.95, SURGE 1.65 sprinting, MOST 2.2 in a dive, TURN 0.22 (agile; the bird already
  banks into turns, PhoenixFx); let go and it GLIDEs on (0.985 kept a tick, a dive keeps it, a climb spends it), the sneak key an air
  BRAKE (0.84); under HANG 0.22 it hangs in the air as before. Hands off when a move drives the body, as the Itsumade's.
- Cooldowns (ticks): Fujiazami 100, Fire Tornado 160, Talon Slam 120, Hawk Rush 140, Inferno and the Brand 180, Bluebird and the Cannon
  160; the Flamethrower's kept.
- PhoenixKit's form text rewritten; `.github/release-notes-6.1.5.md`; **PhoenixTests** (new; 19 checks pass).

## 4. The Ice fruit (6.1.6), STARTED: docs/handoff/ice-6.1.6-wip.patch

Made on 6.1.5's content (apply the Phoenix patch first). HexB1tDev's words when told Ice Road and Ice Age would be left as they were:
"Ice Road and Ice Age are equally as bad if not more so, the moves should be better, proper freezing wind particles, the ice should melt
after a bit (return blocks to the original), ice road should be a held move, etc etc SO MANY POSSIBILITIES". So the whole kit is
reworked, not only the Saber. Done in the patch:
- **The Ice Saber is gone** (HieMoves.saber/saberOff/attack, its State fields, saberOut, the N key's saber, begin's saberOff; HieKit.SABER;
  the left click is the game's own punch again in HieFreeze.punch; FruitEnergy hie_saber; HandMoves' saber clips).
- **The Ice Glove (N)** in its place (Aokiji traded blows with Garp at Hachinosu with a fist sheathed in ice): HieMoves.glove: the
  gauntlet forms on the right fist (fx GLOVE_ON 135 for GLOVE_AT + 4 ticks), the blow at GLOVE_AT 6: the one in front within GLOVE_REACH
  4.6 takes GLOVE_DAMAGE 14 (an impact frame, S2CClash) and freezes solid GLOVE_HOLD 60; a cone of freezing shock GLOVE_BLAST 9 blocks,
  GLOVE_HALF 32 degrees each side, frosts (2) and throws everyone in it (GLOVE_SPLASH 7); GLOVE_HIT 137 (x, y, z the fist, a the look,
  size the cone) and GLOVE_OFF 136; the Conqueror's lightning out of the blow. Cooldown 120. HandMoves GLOVE track (the fist drawn back
  to tick 5, driven on 6).
- Cooldowns (ticks): Ice Time 120, Ice Ball 160, Pheasant Beak 140, Ice Age 200, Ice Road 140.
- **Still to do**, in order:
  1. client: HieFx takes GLOVE_ON / GLOVE_OFF in place of SABER_ON / SABER_OFF (the SABERS map becomes the gloves'), HieClient draws
     `HieArt.glove` in the hand through the arm's own pose (third person and first person, the grip frames LightArt.THIRD_PERSON_GRIP and
     FIRST_PERSON_GRIP, as the saber was), HieFx draws GLOVE_HIT with `HieArt.gloveHit` (in place of SLASH: the gauntlet bursting into
     shards along the look, rings of frost racing out in the cone, freezing wind streaks, a flash); HieArt.saber and slash removed;
     HiePoses' saber clips, tools/hie_anims.py's hie_saber_* replaced by `hie_glove` (the arm drawn back, then a straight heavy punch;
     arms only), the three hie_saber_*.json removed; tools/preview/HieShots' saber shot replaced; DragonTests, HudTests, SwordTests where
     they name the saber.
  2. **Ice Road (B) a held move**: held, the user skates forward along the look on ice that forms under the skates as they go and is
     real ice (packed ice where it stands, server/Scars, every block put back after a while); the road ahead is never drawn shooting
     out along the floor; let go (or a foe met) and the ice-coated fist is driven in. Freezing wind round the skater.
  3. **Ice Age (V) better**: the palm to the ground, a blast of freezing wind (proper particles: wind streaks, frost mist, ice crystals
     carried on it) rolling out in a wide cone that freezes what it reaches; the frozen ground real ice that melts back to the original
     blocks after a while (as the road's: server/Scars); jagged ridges where it is strong.
  4. **Freezing wind particles** on every move that throws cold (FireMesh streaks and rings in the ice's colours, HieArt), and the
     ice melting back everywhere (check every move that places blocks of ice goes through Scars with a time to go back).
  5. Look at every other move with the same eye (Partisan, Ice Time, Ice Ball, Pheasant Beak): quicker, better looking, more fun;
     render every move from several sides and judge; tests (a new HieTests: the Saber gone, the Glove, the held road, cooldowns, every
     placed ice going back); release notes 6.1.6.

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
