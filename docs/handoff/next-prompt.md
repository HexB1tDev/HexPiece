Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf.

Start:
- Fetch first. Another session may be working too: take the newest branch by its last commit (git branch -a --sort=-committerdate).
- Read that branch's newest handoff before anything. Today that is docs/handoff/next-ai-5.9.5.md; then read next-ai-5.9.4.md,
  next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists (next-ai-5.7.2.md is the full one).
- Follow CLAUDE.md to the letter. Answer HexB1tDev in English.

Where things stand:
- 5.8.7 to 5.9.4 are pushed, each with its release notes; their Build and Release runs are green.
- 5.9.5 is pushed with its release notes and the 5.9.5 handoff. Check that its Build and Release runs ended green; if not, fix that
  first. 5.9.5 rebuilt Iron Fist's Galaxy Impact (next-ai-5.9.5.md section 2): a cutscene (the look at the fist in the first person,
  the crouch, a 70-block leap fist first, a galaxy opening over the player with the right fist thrust up into it), a mini-game of ten
  random arrows (arrow keys or WASD; the faster, the sooner the punch; a miss throws it at once, far weaker and smaller) and a perfect
  run's cinematic (the galaxy poured into the fist, a dive punch straight down, the force followed to the ground, a 50-block dome).

NEXT (next-ai-5.9.5.md sections 1 and 3):
1. THE CRATES, as 5.9.6, before anything else (HexB1tDev's correction of 5.9.4; the exact request is in next-ai-5.9.5.md section 1):
   - a Minecraft-style floating countdown above every chest lying in the world, 5:00 down to 0:00, the chest gone at 0;
   - a right-click on a chest in the world (at sea or anywhere) must NOT open it: it reels it in to the player and into the hand,
     exactly as the crate spear's hook does;
   - the chest opens only with a right-click while it is held in the hand (as 5.9.4 already does). "That is a must."
2. Then resume THE STYLE REWORK, version by version: Iron Fist's M1 combo and Galaxy Divide; Six Powers (Geppo as a passive
   multi-jump, Rankyaku charged by breakdancing, better particles, M1s and Haki versions); Black Leg (a fire toggle that turns the
   moves into fire moves, better leg fire, fluent combos); the camera kept easy to control. The styles come before the fruits: be
   careful with every camera and effect, and render every pose from several sides.
3. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2.3, the salvage chest's timer first).
4. Rewrite the request-quoting comments in the fleet files (Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail, ShipLook) and
   lesser/LimbArt as neutral design notes.
5. The fleet: keep testing crews and pets on every hull. Never let a body stand in her planks or float on her.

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
an explosion throws it out of the explosion.

Other rules:
- Render and judge every visual change; never claim in-game testing.
- One version per push (x.y.9 is followed by x.(y+1).0).
- A push is done only when GitHub's runs are green.
- Imu and Leopard are gone for good.
- At 99% of the weekly usage, or when HexB1tDev says stop: write the handoff and the next prompt, park unfinished work as a patch in
  docs/handoff/, commit, push, and paste the whole next prompt in the chat.
