# HexPiece: handoff at 6.2.6 (then read next-ai-6.2.4.md, next-ai-6.2.1.md, next-ai-6.2.0.md and the handoffs they list)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. Take the newest branch by its last commit and its newest handoff before
anything; `git fetch` before every push; never redo or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 6) and POINT ONE (section 7) are repeated in every handoff and every next prompt.**

The version after 6.2.6 is 6.2.7. One version per push; push the next only once the last one's Build run is green.

**AGENTS: TWO AT MOST** (HexB1tDev, after six parallel agents ran the usage out: "No, honestly, 2 agents max ... My fucking usage was
gone in a blink and we didn't get any work done"). Agents are allowed, never more than two at once; each in its own git worktree under
the scratchpad, the shared rules in docs/handoff/agent-rules.md, never the full build, never a push; the lead reviews, merges each as its
own version, builds and pushes in order. Resume a stopped agent (its context is kept) rather than starting a new one.

**WORK WHILE A BUILD RUNS** (HexB1tDev's order): never wait idle; build in a separate worktree (the builds of this session ran in
scratchpad worktrees b622, b624).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.2.2 | Six Powers' Storm Leg spun in the air | Build and Release green (`09d1661`) |
| 6.2.3 | seven Conqueror's wills, the Gates of Control, the yokai fruits removed | Build and Release green (`6ca720b`) |
| 6.2.4 | the Azure Dragon (HexB1tDev's remade model), one dragon, never under the ground | Build and Release green (`24229f8`) |
| 6.2.5 | the Will of Battle stages 1-4: the secondary preset (Left Alt), the PvP damage layer, crowd-control resistance | Build and Release green (`7d9de9c`) |
| 6.2.6 | the Will of Battle stages 5-6: one clash system, the Battle of Wills timing contest | Build and Release green (`4d7e98b`) |

**STOPPED at HexB1tDev's word ("stop, handoff and prompt now").** Unfinished work parked as patches (made on 6.2.6's commit
`4d7e98b`; `git apply -3` each, both apply cleanly):
- **docs/handoff/ushi-wip.patch: the Ushi Ushi no Mi (Kaku), about two thirds done.** In it: PiecePatch's "USHI" (appended after SORU),
  ushi/UshiRules (the spec's numbers), ushi/KakuRig (the model's rig and clips: tools/animals_bake.py bakes input/kaku's model, the
  "Side eye corner" cubes left out), ushi/UshiBodies, ushi/UshiArt (3D air blades, dust, rings), server/UshiKit, UshiMoves, UshiServer,
  client/ushi/KakuRenderer, UshiClient, UshiFx, the human clips (tools/ushi_anims.py: ushi_shigan, ushi_rankyaku, ushi_soru,
  ushi_one_two), HandMoves, FruitRanks (Uncommon), FruitLore, FruitEnergy, the icon and item model, lang, UshiTests. Left: finish the
  client effects and the hybrid's drawing over the player (it stopped there), compile, UshiTests, render and judge every move and the
  form from the game's camera, release notes, the full build. Its notes were not written yet: read the code against section 5's spec.
- **docs/handoff/neko-wip.patch: the NEW Neko Neko no Mi (Lucci, Legendary), started.** In it: input/neko_v2/FULL_NEKO_FILES.zip
  (HexB1tDev's files, unaltered; Moves.txt is the spec), PiecePatch's "NEKO", lucci/LucciForm (pure: the forms and their clips),
  tools/lucci_bake.py, tools/preview/LucciPreview, LucciShots. Left: everything else (the kit and every move of Moves.txt, the hybrid and
  awakened forms drawn, the idle ribbon, the awakened head ribbon of its own, check_leopard and CLAUDE.md's Leopard rule rewritten to ban
  only the old Leopard's remains, tests, renders, notes). When both are applied, PiecePatch.uoFruit's arrays take USHI then NEKO.

## 1. HexB1tDev's requests, in order (do every one; skip none)

1. Finish the parked Ushi Ushi no Mi (6.2.7) and the parked Neko Neko no Mi (6.2.8), each built and pushed in turn.
2. Then, by agents (two at most), each its own version (each in its own worktree; notes in docs/handoff/<task>-notes.md when done):
   - **The new phoenix** (input from /root/.claude/uploads/.../697ae30d-Marco-HexPiece.zip, a GeckoLib model, clips, texture, glow
     mask): "replace both the model and the semi form with this one, for the semi form use the wings of the form and the tails. (make
     sure they're big). Old Tori Tori No mi, fully deleted."
   - **The new clothing** (88411229-NewClothes-Resources.zip, the "grand_fleet" sets, steve and alex geo for chest, legs and feet):
     "Delete literally every single piece of clothing in the game, and add these ... make sure they adapt to the female chest area and
     to all our animations (fruit, style, sword, etc)".
   - **The Ushi Ushi no Mi (Kaku)** to the spec in section 5 (word for word).
   - **The NEW Neko Neko no Mi (Rob Lucci, Legendary)** from 6188df13-FULL_NEKO_FILES.zip (Moves.txt is the spec): HexB1tDev's new fruit;
     the Leopard of old stays gone (check_leopard is rewritten to ban only the old one's remains, CLAUDE.md's rule with it).
   - **THE WILL OF BATTLE** (docs/handoff/will-of-battle-spec.md, word for word): stages 1-4 (audit; the Left Alt secondary preset,
     started in docs/handoff/battle-stage2-wip.patch; the PvP damage layer; crowd-control resistance) and stages 5-6 (clashes; the
     Battle of Wills timing contest) by two agents; stages 7-8 (every fruit and style balanced, the balance report, the tests, the
     manual multiplayer checklist) after them.
3. The comprehensive integration review once all are in: compile, every suite, renders judged, every issue fixed.

## 2a. What 6.2.5 and 6.2.6 made (THE WILL OF BATTLE, stages 1 to 6)

- Read docs/handoff/will-of-battle-audit.md (the combat pipeline as it was, the duplicated multipliers, every hard-control site),
  docs/handoff/battle-core-notes.md (6.2.5) and docs/handoff/battle-clash-notes.md (6.2.6) first.
- 6.2.5: client/SecondaryPreset with the pure style/PresetKeys (Left Alt: PieceKeys.SECONDARY; per-key ownership from press to release;
  the original's fruit keys asked per button), C2SSecondary (72), StyleServer.secondary/reached, server/CombatActions with the pure
  style/ActionGate (a PiecePatch redirect sends FruitServer.action's FruitKit.action through it), pvp/PvpRules + server/PvpDamage (one PvP
  layer; PieceConfig [pvp]), pvp/CrowdRules + server/CrowdControl (100/65/35/10%, 6 s immunity, 5 s most; PieceConfig [crowdControl]),
  pvp/GuardRules (Iron Body's facing and perfect guard). PROTOCOL 60. The Gomu fruit keeps R alone.
- 6.2.6: clash/Attack, ClashStrength, ClashOutcome (1.15 / 1.75), ClashSweep (3D capsules, swept projectiles), ClashLedger, ClashMesh;
  server/Clashes rewritten, ClashFlights, ClashGuard; haki/BattleOfWills (six 20-tick passes; Perfect, Good, Missed; the server times
  each press, round trip capped at 300 ms); ui/ClashBarView; client/fx/ClashFx, ClashCamera (config/hexpiece-camera.properties). Wired at
  integration: ClashHooks.control through CrowdControl.hard, ClashHooks.conquerorInfused through PvpDamage.conquerorInfused, and the
  ladder refusing a protected loser's winner (CrowdControl.hard/allow ask ClashHooks.shielded). PROTOCOL 61.
- Open (stages 7 and 8, next after the agents' fruits): register the other fruits' projectiles and beams with server/ClashFlights (the
  clash notes list them); normalise the 21 move-level Haki damage variants (audit); an Observation dodge cap in PvP (section 21); the
  balance report of every fruit and style; the manual multiplayer checklist (a first one is in battle-clash-notes.md).
- For HexB1tDev to confirm: no hard control from a player lasts more than 5 s in PvP (it shortens the Conqueror's 30 s stun between
  players); the Gomu fruit keeps R alone.

## 2. What 6.2.2 to 6.2.4 made

- **6.2.2** (Six Powers): server/SixPowers.hold springs the fighter up and holds them in the air through Storm Leg's charge; the
  charge clip (tools/style_anims.py) is upside down, legs split and spun faster and faster, arms out to the sides (the arms overhead
  went through the head: the animation lint caught it); the blade is Yoru's outline laid flat in layers of air (sixpowers/SixArt.yoru).
- **6.2.3** (the wills): haki/ConquerorWill has seven player wills (GOOD, STRENGTH, KING, CONTROL, FREEDOM, FURY, AMBITION; ordinals
  0-5 kept, RETIRED at 4, new ones appended), haki/HakiColour CONTROL (the old yokai blue-to-teal, CONTROL_RIM/GLOW/FADE), FREEDOM,
  FURY, AMBITION; RyouColour TEAL_BLUE and WHITE_SILVER appended; haki/WillQuiz: 42 questions, 12 a sitting, 4 answers each, weights
  over the seven wills (random answers give each 13-16 percent; WillTests). No fruit decides a will (server/RyouServer, WillServer).
  server/WillGates: the old yokai gate teleport as the Will of Control's Gates of Control (key K: PieceKeys.WILL_GATES; haki/GateArt,
  client/haki/GateFx, client/GateScreen, ui/GateView recoloured). The Itsumade, the Bakotsu and the SandWorm deleted whole (code,
  assets, sounds, lang, tools, tests, docs images); build.py check_yokai bans their names in the jar.
- **6.2.4** (the dragon): tools/azure_bake.py bakes input/dragon/Azure_Dragon.bbmodel (Blockbench 5: groups in their own list; its
  clips read as keyed; a Blockbench 4 project's x and y are turned over: clip_signs) into the same DragonModel file the game reads
  (assets/hexhaki/dragon/seiryu.sry); clips idle (source_idle: the form ends on it and the way back starts from it), form, unform and the rest under their names; HEAD_HEIGHT 8; DragonColours and the
  random palettes deleted; HEAD_HEIGHT 11; DragonForm.lift lifts the whole dragon every frame by its lowest part box corner over the
  ground under it (client: the world's height map; tests and previews: flat ground). The old FBX dragon (kaido_dragon_form.zip,
  tools/dragon_mesh.py, tools/fbx_reader.py) deleted. NewDragon.zip (HexB1tDev's renders of each clip) kept in input/dragon/.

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
