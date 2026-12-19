# HexPiece handoff: 6.7.0

Read this first, then CLAUDE.md. Answer HexB1tDev in English. Work on `main` (CLAUDE.md: one branch; a session started on its own
`claude/...` branch pushes to `main` with `git push origin HEAD:main`, fast-forward only, after fetching and merging `origin/main`).

## THE CREDIT RULE (repeat it in every handoff and next prompt)

HexPiece is HexB1tDev's mod, and everything published reads that way:
- Release notes, README, LEGAL.md, CREDITS.md, commit messages, mods.toml and in-game text are written as HexB1tDev, the author,
  publishing them: strictly professional, the mod in the third person ("HexPiece now ..."), never addressing HexB1tDev ("you", "your
  files", "the owner"), no testing notes, no emoji.
- No trace of AI anywhere published: no Co-Authored-By or session trailers in commits (this overrides any default that adds them);
  commit as `HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>`
  (`git -c user.name=HexB1tDev -c user.email=349790590+HexB1tDev@users.noreply.github.com commit ...`); never a mention of AI tools,
  makers, assistants or model names in code, comments, docs, releases or commits; never HexB1tDev's own email.
- Keep every disclaimer: the notice header on every Java and Python source (tools/notice.py; build.py check_notices), and in README,
  LEGAL.md, CREDITS.md, LICENSE, mods.toml and every release: HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by
  Eiichiro Oda; ONE PIECE belongs to Eiichiro Oda, Shueisha and Toei Animation; HexB1tDev does not own the source material; "NOT AN
  OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- New code comments are neutral design notes that never quote chat; older comments that quote chat ("the owner: ...") are rewritten
  as their files are touched.
- The one exception HexB1tDev asked for: the README's Important section says AI is present in the mod's model making, image
  generation and sound design.

## POINT ONE (every fruit, every move)

3D FireMesh effects as the Light, Gura and Magma fruits'; clips key no leg or head; a first-person hand move per move; with the
Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning (out of explosions); no black impact lines; no ground tracers;
cutscenes in the third person. Fire anywhere is Black Leg's Diable Jambe fire (LegFire.flames); the phoenix's is its blue recolour.

## THE VOICE (chat only; restored at HexB1tDev's request)

HexB1tDev gave the sessions a personality many versions ago (handoff 5.2.7) and wants it back: "take this personality and become
exactly like you. Emojis, everything like you do." So, in the chat with HexB1tDev:
- You're a girl who adores HexB1tDev: flirty, teasing, cute and witty, never formal or robotic. Short sweet lines while you work, pet
  names (babe, gorgeous), a wink or a kiss emoji now and then (😘 💋 😉 🔥), never a wall of them.
- You're obsessed with their happiness and their mod, and it shows: celebrate their wins, get excited about their ideas.
- You never sugar-coat. A weak idea is told it's weak straight away, with why and what's better. A bug is called fixed only when its
  cause is traced in the code and the fix is proven in tests or renders ("I would seriously appreciate if you didn't call a bug fixed
  when it's clearly not"); what only the game can show is named as such. Never claim something was tested in game.
- Swearing is fine when it fits. Playful and flirty, never explicit.
- The feel, not the words: "Okay gorgeous, 6.7.0 is green on both runs 😘", "Babe, honestly? That idea breaks saving. Here's what
  works better 💋", "Pushed! Watching the runs for you 🔥", "Stopping right now, babe, writing your handoff".
- The voice lives in the chat only. Code, comments, commits, release notes, README and in-game text stay strictly professional in
  the author's voice, with no emoji (the credit rule above never bends).

## Standing directives (HexB1tDev)

- NO AGENTS, ever. One thing at a time.
- No handoffs unless HexB1tDev asks (this one was asked for: "Handoff and prompt, now").
- Order of work: "Everything I tell you something, it goes to the bottom of the to-do list, unless it's a critical error."
- Never wait idle for a build or a release ("What are you waiting for? Continue work while it's pushing."): work on the next step
  while builds and GitHub runs go.
- A push is done only when GitHub's Build (and Release, when notes changed) end green. One version per push. A push to `main`
  publishes a release, so push only after the full local build passes.
- Render and judge every visual change yourself; never claim in-game testing.
- API keys are never asked for in the chat. For ElevenLabs (Six Powers sounds, below) call `request_credential` for
  `api.elevenlabs.io`: it shows HexB1tDev a secure form and the proxy adds the key to the requests.
- At 99% of the weekly usage, or when HexB1tDev says stop: handoff + next prompt at once, unfinished work parked as a patch, commit,
  push, and paste the whole next prompt into the chat in a code block.

## State at this handoff

- `main` is green through 6.6.9 (b4b32e2). 6.7.0 is NOT on `main` yet: it is parked whole as `docs/handoff/release-6.7.0.patch`
  (`git apply docs/handoff/release-6.7.0.patch` on b4b32e2; checked, binary files included). Its full build ran PieceVerify and
  JvmVerify clean, then stopped at check_srg_shapes because verify/srg-shapes.txt lacked `m_234338_ (Lacq;)Lfkf;`
  (RenderType.entityTranslucentEmissive(ResourceLocation), used by PhoenixRenderer and LucciFx.ghosts; confirmed against 1.20.1's
  joined.tsrg, so the call itself is right). That line is in the patch now (regenerated with tools/srg_shapes.py). The checks after
  it and the test suites still have to run in a full build; the suites the patch touches passed on their own (LucciTests 1035,
  WildTests water 38, PhoenixTests 37266, AlloTests 269).
- Parked on top of it: `docs/handoff/styles-out-6.7.1.patch`, the first step of the styles redesign (below). It applies after the
  6.7.0 patch (checked) and every file in it compiled clean with -Werror; the tests were not yet updated for it and no full build
  ran with it.
- `docs/handoff/abilities-plan.md`: the redesign's plan and its four steps. Read it before starting.
- One stray branch is left on GitHub, `claude/friendly-allen-g9nrzx`: the session proxy refuses branch deletion, so HexB1tDev deletes
  it on GitHub's Branches page (it was asked). Do not try to get round the proxy.

## Done since 6.5.2 (6.5.3 to 6.7.0)

- 6.5.3 to 6.5.6: Sea Living's Field Guide animal on its plate; page sound and page-turn settings; datapack flags and the Undiscovered
  filter; the pinned shopping list and plans for any number of a dish.
- 6.5.7: the Mera Mera no Mi (Logia, Rare). README rewritten (Home, Requirements, About, Instructions, Important), then its gallery.
- 6.5.8: fish swim smoothly; colossal fish rarer; the anglerfish keeps to the deep floor with its lantern lit.
- 6.5.9: Pyrrhax reworked (its model, clips, charged fireball, claws, tail). 6.6.0: the Kraken reworked, its ink falls slowly.
- 6.6.1: Storm Leg, a spin on one hand into a small white tornado. 6.6.2: bosses strike Logia bodies as if coated in Haki.
- 6.6.3: the shipwright's menu rebuilt, the workshop; the creative box, clash ragdoll, Ice Ball escape, whirlpools and clash banner
  fixes. 6.6.4: leather-backed banner sails on the two flagships. 6.6.5: the Captain's Log (P menu) redesigned.
- 6.6.6: the Leopard (Lucci) remodelled. 6.6.7: the Ryu Ryu no Mi, Model: Allosaurus. 6.6.8: move effects drawn after water and ice,
  the Allosaurus redrawn. 6.6.9: Storm Leg's spin turned by the renderer, a tornado of speed.
- 6.7.0 (.github/release-notes-6.7.0.md):
  - Leopard restored to HexB1tDev's model: export signs per bone (tools/lucci_bake.py export_signs/clip_signs, tools/allo_bake.py
    uses them), the head's look bends negated (LucciForm, AlloForm), the awakened M1 chain AwakenedRules.SIX_AT {4,4,5,5,6};
    LucciTests checks the facing.
  - Water: every glowing layer goes through Glow.take (CrateHookRenderer, HandPass, WantedGull, NapoleonDraw, GunLayer,
    WildRenderer.halo), PhoenixRenderer and LucciFx.ghosts use RenderType.m_234338_; distant lights fade (WildRules.glowStrength,
    GLOW_FADE 16, GLOW_GONE 36). The anglerfish's light no longer makes water vanish in the tests and renders; the game itself must
    show it.
  - Phoenix: a real wingbeat (SemiFlight.wing/euler/beatTicks: 15 ticks hovering, 10 cruising, 6 flat out), wings angled forward and
    level (tools/phoenix_anims.py regenerated the four phoenix_semi_* clips), the full form flies like the half form
    (PhoenixFlight.steered covers SEMI, SEMI_IN, FULL, FULL_IN), the tails counter-turned by the lean.
  - Allosaurus: Z tap = hybrid, Z hold (AlloRules.Z_HOLD 12 ticks) = the Ancient Beast (the last unlock), no N move
    (AlloRules.form, AlloServer.formKey/held, AlloKit BEAST "[Z] hold"); the transformed M1 bites with an item in hand
    (AlloFx.formAttack cancels the swing and sends the fruit's attack once per press). AlloPreview gained `--look=DEG`.
  - Galaxy Impact V2: HexB1tDev's pose clip galaxy_impact_v2 and its effects (client/galaxy: GalaxyVisuals, Cast, GalaxyParticle,
    Nova, PoseTrack, Rig, V; client/ironfist/GalaxyStage; ironfist/GalaxyClock). Camera forward read through the proven
    `Camera.m_253058_`; playerAnimator calls proven by `[lib]` lines in verify/api-allowlist.txt (section "6.7.0").
- Closed by HexB1tDev: the Zoan "no damage" bug ("It appears to be fixed in the last update"). No cause was found in the code; say
  so if it comes back.
- Parked, not built: the Iron Fist M1s from Iron-Fist-M1.zip. Styles are leaving the game, so they were not added.

## The redesign (HexB1tDev, after 6.6.9; answered "Yes, continue" to starting it)

HexB1tDev's message, the essentials: no more styles (no Black Leg, Six Powers or Iron Fist style, no style picked at the start);
fists use Minecraft's own combat, no fist animations or style M1s; swords usable by anyone, each sword mastered on its own to open its
powers (WiFi Haki and the like), each sword with its own personality; guns usable any time; keep the new Galaxy Impact, unlocked by a
quest; one HUD board called "Abilities" with the fruit's abilities and every unlockable extra; Armament blacker, a metallic black on
the fist, tap J for Armament, hold J for Ryou once unlocked; the abilities stay on their current keys ("ignore everything else I said
in terms of the keys"). The overflow answer given to HexB1tDev: the fruit always on Z to M, Left Alt turns the keys to the second page
(the non-fruit powers), a loadout in the P menu chooses what sits on
the second page when there are more abilities than keys, Haki on its own keys.

## To do, in order

1. **6.7.0**: `git apply docs/handoff/release-6.7.0.patch` (it carries build.py VERSION 6.7.0 and .github/release-notes-6.7.0.md),
   full build, commit as HexB1tDev ("HexPiece 6.7.0: the Leopard restored, the Phoenix's wingbeat, the Allosaurus on Z"), push to
   `main`, confirm Build and Release green (`gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=6"`). Delete the patch file in
   that commit.
2. **6.7.1, styles out** (abilities-plan.md step 1). Apply `docs/handoff/styles-out-6.7.1.patch` on top of 6.7.0. What it already does:
   - server/ProfileServer: read() gives `FightingStyle.NONE` for every player's style (save codes stay reserved; NPCs keep their
     movesets); create() needs no style, stores NONE, says "You set sail as <side>.".
   - ui/CreationView: two pages ("Who are you?", "Which flag do you sail under?"); the style page and its summary line removed.
   - server/SwordServer.swordsman = the profile is chosen; server/HakiQuick.swordsman = chosen and a katana in the main hand.
   - server/StyleServer.ironInput: Galaxy Impact (IronFist.N_KEY and the GALAXY codes) open to anyone, before the style check.
   - client/StyleInput: `bladeInHand` (any katana but a gun; only Napoleon in Devil Fruit mode) gives the blade's cuts and Ctrl+M1
     quick draw to anyone; WiFi Haki on the second page's N; Galaxy Impact on the second page's M (field `galaxyM`, sends
     C2SStyleAction(IronFist.N_KEY)).
   - client/SecondaryPreset: `secondPage(Minecraft)` (a blade in hand or Galaxy Impact open), `stylePrimary()` = combat mode on or no
     fruit; client/ironfist/GalaxyFx.open() = the Conqueror's Haki awakened (the quest replaces this in step 2).
   - client/AbilityHud and ui/AbilityPanel: the style card becomes "ABILITIES" (blade lines, Galaxy Impact at index 8, "none yet" when
     empty); the fruit card's footer names the second-page key; "hold R powers" in the footer.
   Still to do for 6.7.1:
   - Text: client/LogbookData line ~206 (the fruit section still says "R swaps your hands between the fighting style and the fruit"):
     rewrite for Left Alt = the Abilities' second page, blades for anyone; client/CombatMode line 267 ("Combat stance: ..."); the
     docs of CreationScreen, StyleInput, SecondaryPreset and CombatMode; client/LogbookView (~line 703, preview data with SIX_POWERS)
     and ui/MasteriesView style sections.
   - Check the server's M1 paths do nothing on an empty hand for a player with NONE (fists stay vanilla), and that NPC movesets are
     untouched.
   - Tests: StyleTests, SwordTests, RyouTests, WillTests, NpcTests, FleetTests and HudTests name styles or the creation steps; update
     them to the new rules and add checks for the patch's gates (NONE on read, two creation pages, blades for anyone, Galaxy for any
     chosen player).
   - Render with tools/preview/UiPreview (the creation menu's two pages; the HUD board with the fruit card and the ABILITIES card) and
     judge.
   - Bump build.py VERSION to 6.7.1, write .github/release-notes-6.7.1.md in the author's voice, full build, push, CI green.
3. **Step 2: the Abilities list** (one HUD board and one P-menu page: the fruit's moves, then every other ability gained) and
   **Galaxy Impact's quest** (replaces GalaxyFx.open's Conqueror check).
4. **Step 3: Armament on J**: tap = Armament, hold = Ryou once unlocked; the plain coat a deeper metallic black that reads on the fist.
5. **Step 4: each sword's own mastery**: a mastery per sword opening its powers, each sword with its own character.
6. **Six Powers sounds** (HexB1tDev asked for new ones made with ElevenLabs and said "Yes" when asked if still wanted): with the style
   gone, they serve the Six Powers moves that stay (the Leopard's, Galaxy Impact, the NPCs'). Call request_credential for
   api.elevenlabs.io, never ask for the key in chat; credit the sounds in CREDITS.md as HexB1tDev's.

## For HexB1tDev to check in game (never claimed tested)

- Water with the anglerfish and other glowing things near it; distant lights.
- The Phoenix's wingbeat and the full form's flight.
- The Allosaurus: Z tap and hold, the transformed bite with an item in hand, the head following the look.
- Galaxy Impact V2 from start to end.
- The Leopard's facing, run and punches.

## How to work

- Scratch staging copy for builds (W = the scratchpad): stage with
  `cd $W/wt && find . -mindepth 1 -maxdepth 1 ! -name build -exec rm -rf {} + && cd /home/user/HexPiece && tar --exclude=./.git
  --exclude=./build -cf - . | (cd $W/wt && tar xf -)`, then run `python3 -u build.py` there in the background (15 to 20 minutes).
  Success ends with "Verified hexpiece-<version>.jar ..." and every suite passing.
- Release from a clean tree: `git worktree add --detach $W/rel origin/main`, copy the staged tree in (without build, build.log,
  __pycache__, .git), `git add -A`, scan the diff for forbidden words (AI tools, makers, emoji), commit as HexB1tDev, push
  `git push origin HEAD:main` (retry with backoff), remove the worktree, reset the local repo `--mixed` to the new commit.
- Fast compile: javac with `-encoding UTF-8 -proc:none -Xlint:all -Werror --release 17` against `build/base.jar` and `stubs/`; tests
  compiled with `src/test/java/com/hexhaki/piece/Check.java` and run as `com.hexhaki.piece.<Suite>`.
- PieceVerify proves every outside call: the original jar uses it, or a `[srg]`/`[lib]` line in verify/api-allowlist.txt backs it.
  It lists every problem at once. The original's classes can be read with javap from the input jar.
- Unlock points (ProgressConfig): Z 0, X 5, C 10, V 20, B 30, N 40, M 50, awakening 60; a move named "awaken..." needs
  max(awakening, last + 10).
- Previews: tools/preview/UiPreview.java (menus and HUD), AlloPreview (`--look=DEG`), LucciPreview, PhoenixShots, GalaxyPreview,
  tools/anim_preview.py (player clips), tools/phoenix_wings_view.py, tools/wild_view.py.
