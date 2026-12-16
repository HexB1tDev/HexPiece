# HexPiece: rules for every agent (read before anything, then read CLAUDE.md in your worktree)

You work on HexPiece, HexB1tDev's Minecraft Forge 1.20.1 mod (a One Piece fan mod). Your git worktree is your own: never touch
/home/user/HexPiece (the main checkout) or any other worktree. Never push. Never open pull requests.

## The repository model
- `input/hexhaki-2.1.0.jar` is the original mod; `patch/PiecePatch.java` patches it with ASM; new code lives in
  `src/main/java/com/hexhaki/piece/`; compile-only API stubs in `stubs/`. Minecraft names are SRG (m_12345_, f_12345_).
- Every new Minecraft/Forge member a class references must be proven in `verify/api-allowlist.txt` (one line with [srg] or [forge]
  evidence, see the existing lines) and `verify/srg-shapes.txt` (sorted "m_X (obfdesc)" lines). The mappings to prove them:
  /tmp/claude-0/s/093592692837/scratchpad/maps/joined.tsrg (MCP's joined.tsrg; `lookup.py` beside it). Prefer members the code
  already uses (grep the source) over new ones.
- Client-only code lives in a `client` package; a class elsewhere must never name a client class outside a lambda; a client event
  subscriber is registered with `value = Dist.CLIENT`.
- Every Java and Python source starts with the notice header (`python3 tools/notice.py <file>` adds it).
- Tests: `src/test/java/com/hexhaki/piece/*Tests.java` (plain mains using `Check`). Add tests for what you build.

## Compiling fast (do NOT run `python3 build.py`: the lead runs the full builds; it takes 25 minutes and the machine is shared)
- A patched base jar and compiled stubs exist: /tmp/claude-0/s/093592692837/scratchpad/wc/base.jar and .../scratchpad/wc/stubs.
  If you change `stubs/`, compile your own copy of them.
- Compile your tree into your own scratch dir, e.g.
  `javac --release 17 -nowarn -encoding UTF-8 -d <yourdir>/classes -cp /tmp/claude-0/s/093592692837/scratchpad/wc/base.jar:/tmp/claude-0/s/093592692837/scratchpad/wc/stubs $(find src/main/java -name "*.java")`
  then the tests into <yourdir>/tests and run the suites you touched with
  `java -cp <yourdir>/tests:<yourdir>/classes:<base.jar>:<stubs> com.hexhaki.piece.<Suite>` from your worktree's root.
  NOTE: base.jar was patched by the CURRENT PiecePatch; if you add a fruit to the patched Fruit enum, the enum in base.jar does not
  have it: give your code a way to compile anyway (or patch a copy of base.jar yourself with `patch/PiecePatch.java`, see build.py
  `patch_base` for how the build does it).
- Previews: `tools/preview/*.java` (FxPreview, UiPreview, DragonPreview, StylePreview...), `tools/anim_preview.py`, `tools/anim.py`
  (lint), `tools/sry_view.py`. Compile previews into your own dir. Exclude tools/preview/PikaPreview.java (it does not compile).

## THE CREDIT RULE (absolute)
- HexPiece is HexB1tDev's mod. Everything published (release notes, README, LEGAL.md, CREDITS.md, commit messages, in-game text) is
  written as HexB1tDev publishing it: strictly professional, the mod in the third person ("HexPiece now ..."), never "you", no testing
  notes, no emoji.
- No trace of AI anywhere: no mention of AI tools, Claude, Anthropic, an assistant, agents or a model name in code, comments, docs,
  commits. Commit with `git -c user.name=HexB1tDev -c user.email=349790590+HexB1tDev@users.noreply.github.com commit ...` and NO
  Co-Authored-By or session trailers.
- Code comments are neutral design notes (what and why), never quotes of chat or requests.
- Keep every One Piece / Mojang disclaimer.

## POINT ONE and the owner's standing rules
- Every fruit's effects are 3D FireMesh geometry like the Light, Gura and Magma fruits' (see `dragon/FireMesh`, `gura/GuraArt`,
  `magu/MaguArt`); player clips key no leg or head for fruit moves; every move has a first-person hand move (`style/HandMoves`;
  StyleTests.hands keeps the hand on screen); sounds are HexPiece's own or CC0.
- With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning (visual only); a move ending in an explosion throws
  it out of the explosion.
- No black manga impact lines, no ground tracers (nothing drawn along the floor as a trail), cutscenes in the third person.
- BOSSES: grab moves, stuns, the Conqueror's Haki and anything that pushes, pulls, carries, freezes, holds or stuns a body never affect
  the bosses: every such call site goes through `boss/BossGuard.immovable(entity)`; BossTests walks the call sites (add yours).
- Judge your own renders: render every model, animation, effect and screen you make, look at the images, fix and render again until it
  is right. Never claim anything was tested in game.
- The Imu fruit, the Leopard of old and the yokai fruits (Itsumade, Bakotsu, SandWorm) stay deleted (build.py check_imu, check_leopard,
  check_yokai); a NEW Neko Neko no Mi (Rob Lucci, Legendary) is HexB1tDev's explicit new request.

## Combat standards (the Will of Battle rework is being built in parallel)
- New moves declare their damage in line with the ability budgets: an M1 2-3% of an equal opponent's health, a quick ability 5-8%, a
  signature 9-13%, a heavy charged 15-22%, an ultimate 22-30%; multi-hit moves budget their total, never per hit.
- Any hard crowd control (stun, freeze, grab, knockdown) goes through the existing helpers (grep `stun(`, `Knockdowns.knocked`,
  `ConquerorStun`) so the shared crowd-control resistance can find it, and through BossGuard.
- Cooldowns, recharges and energy as the existing fruit kits declare them (`FruitMove`, `FruitEnergy`).

## When you finish
- Commit your work in your worktree (one or more commits, HexB1tDev as author, no trailers). Do not change `VERSION` in build.py and
  do not write `.github/release-notes-*.md`; instead write `docs/handoff/<your-task>-notes.md`: what you built, file list, what you
  rendered and judged (with paths of the renders), what remains, any risk the lead must look at during integration, the test suites you
  ran and their results. Report the same in your final message, with your worktree path and commit hashes.
