Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf.

Start:
- Fetch first. Another session may be working too: take the newest branch by its last commit (git branch -a --sort=-committerdate).
- Read that branch's newest handoff before anything. Today that is docs/handoff/next-ai-5.9.8.md; then read next-ai-5.9.7.md,
  next-ai-5.9.6.md, next-ai-5.9.5.md, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists
  (next-ai-5.7.2.md is the full one).
- Follow CLAUDE.md to the letter. Answer HexB1tDev in English.

Where things stand:
- 5.8.7 to 5.9.6 are pushed, each with its release notes; their Build and Release runs are green.
- 5.9.7 and 5.9.8 are pushed, each with its release notes and handoff. Check that their Build and Release runs ended green; if not,
  fix that first. 5.9.7 reworked Iron Fist (the four-blow chain, Galaxy Divide as a beam, Galaxy Impact opened in the third person).
  5.9.8 reworked Six Powers (next-ai-5.9.8.md section 2): Moon Walk is a passive (jump pressed again in the air kicks off the air, six
  times before landing); Storm Leg (Z) is held for a breakdance that grows the blade, let go to throw it; the blade is a flat crescent
  flying belly first with its tips swept back, leaned up toward the thrower, that cuts bodies and blocks (the blocks grow back);
  Spotted Finger Pistol is on C.

HexB1tDev's rules (CLAUDE.md, under POINT ONE): no black manga impact lines on any move; no ground tracers (nothing drawn along the
floor as a trail: moves are often thrown in midair); cutscenes stay in the third person. Storm Leg's blade flies belly first
(next-ai-5.9.8.md section 1): judge any change to it through the game's third-person camera behind the player.

NEXT (next-ai-5.9.8.md section 3):
1. Six Powers, still open: the M1s and the other moves' effects in 3D, the marines' Storm Leg in the new blade, first-person hand moves
   for Spotted Finger Pistol and the charge.
2. Black Leg: a fire toggle key that turns the moves into fire moves, far better leg fire, fluent combos. Then the camera: moves keep
   it easy to control. The styles come before the fruits: be careful with every camera and effect, and render every pose from several
   sides and every shot through the game's own camera numbers.
3. Audit the moves for ground tracers (the Mochi fruit's scorchWhirl ground arcs first).
4. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2.3, the salvage chest's timer first), and the sound generator
   question (next-ai-5.9.7.md section 3.6).
5. Rewrite the request-quoting comments in the fleet files (Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail, ShipLook) and
   lesser/LimbArt as neutral design notes.
6. The fleet: keep testing crews and pets on every hull. Never let a body stand in her planks or float on her.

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
