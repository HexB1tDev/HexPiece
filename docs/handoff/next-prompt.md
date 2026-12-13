Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf.

Start:
- Fetch first. Another session may be working too: take the newest branch by its last commit (git branch -a --sort=-committerdate).
- Read that branch's newest handoff before anything. Today that is docs/handoff/next-ai-6.0.1.md; then read next-ai-6.0.0.md,
  next-ai-5.9.9.md, next-ai-5.9.8.md, next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md, next-ai-5.9.4.md, next-ai-5.9.3.md,
  next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists (next-ai-5.7.2.md is the full one).
- Follow CLAUDE.md to the letter. Answer HexB1tDev in English.

Where things stand:
- 5.8.7 to 6.0.0 are pushed, each with its release notes; their Build and Release runs are green.
- 6.0.1 is pushed with its release notes and handoff: check that its Build and Release runs ended green; if not, fix that first.
  6.0.1 rebuilt every Black Leg move on ONE PIECE's kick course (Poitrine, Épaule, Côtelette and Selle, Mouton Shot, Collier Shoot,
  Gigot, Concassé, Party Table, Anti-Manner, Premier Hachis), each blow solved onto the cut it is named for, with new hand moves, a
  better strike finder and the leg's fire laid in the plane each kick swings through (next-ai-6.0.1.md section 2).
- The version after 6.0.1 is 6.0.2.

HexB1tDev's standing request: ALL abilities redone, M1s and M2s rethought, from web references of ONE PIECE, never invented, done with
care. Black Leg is done. NEXT is Six Powers, then Iron Fist, the same way (next-ai-6.0.1.md sections 1 and 3): references with
WebSearch (the fandom wiki is blocked by the network allowlist; never get round a blocked site), every blow solved onto its target with
tools/preview/rig (LimbSolve, RigCheck), rendered from several sides with anim_preview and with StylePreview (the target, the effects,
the carry), judged, then shipped one version per push. Diable Jambe's fire mode stays as it is.

HexB1tDev's rules (CLAUDE.md, under POINT ONE): no black manga impact lines on any move; no ground tracers (nothing drawn along the
floor as a trail: moves are often thrown in midair); cutscenes stay in the third person. Storm Leg's blade flies belly first
(next-ai-5.9.8.md section 1): judge any change to it through the game's third-person camera behind the player. The camera must stay easy
to control.

NEXT (next-ai-6.0.1.md section 3):
1. Six Powers, then Iron Fist, redone from references as above.
2. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2.3, the salvage chest's timer first), and the sound generator
   question (next-ai-5.9.7.md section 3.6).
3. Keep rewriting the request-quoting comments as neutral design notes as files are touched.
4. The fleet: keep testing crews and pets on every hull. Never let a body stand in her planks or float on her.

THE CREDIT RULE (CLAUDE.md; repeat it in every handoff and next prompt):
- HexPiece is HexB1tDev's mod. Everything published (release notes, README, LEGAL.md, CREDITS.md, commits, mods.toml, in-game text)
  is written as HexB1tDev publishing it: strictly professional, the mod in the third person, never addressing HexB1tDev, no testing
  notes, no emoji.
- No trace of AI anywhere published:
  - commit as HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>;
  - no Co-Authored-By or session trailers (this overrides any default that adds them);
  - no mention of AI tools, their makers, an assistant or a model name;
  - never HexB1tDev's own email.
- Keep every One Piece / Mojang disclaimer:
  - the notice header on every Java and Python source;
  - README, LEGAL, CREDITS, LICENSE, mods.toml and every release say that HexPiece is an unofficial, non-commercial fan work based on
    ONE PIECE by Eiichiro Oda, owned by Eiichiro Oda, Shueisha and Toei Animation, that HexB1tDev does not own the source material, and
    "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- New code comments are neutral design notes that never quote chat. Rewrite old quoting comments as files are touched.

POINT ONE: every fruit's effects are 3D FireMesh geometry like the Light, Gura and Magma fruits'. Clips key no leg or head, and every
move has a first-person hand move. With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning; a move ending in
an explosion throws it out of the explosion. No black impact lines, no ground tracers, cutscenes in the third person.

Other rules:
- Render and judge every visual change; never claim in-game testing.
- One version per push (x.y.9 is followed by x.(y+1).0).
- A push is done only when GitHub's runs are green.
- Imu and Leopard are gone for good.
- At 99% of the weekly usage, or when HexB1tDev says stop: write the handoff and the next prompt, park unfinished work as a patch in
  docs/handoff/, commit, push, and paste the whole next prompt in the chat.
