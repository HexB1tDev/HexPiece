Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf.

Start:
- Fetch first. Another session may be working too: take the newest branch by its last commit (git branch -a --sort=-committerdate).
- Read that branch's newest handoff before anything. Today that is docs/handoff/next-ai-5.9.4.md; then read next-ai-5.9.3.md,
  next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists (next-ai-5.7.2.md is the full one).
- Follow CLAUDE.md to the letter. Answer HexB1tDev in English.

Where things stand:
- 5.8.7 to 5.9.2 are pushed, each with its release notes; their Build and Release runs are green.
- 5.9.3 is pushed: the lesser fruits' moves in 3D, the Kuku fruit's random dishes, the first-person eye clip (next-ai-5.9.3.md).
- 5.9.4 is pushed with its release notes and the 5.9.4 handoff. Check that the Build and Release runs of 5.9.3 and 5.9.4 ended green;
  if not, fix that first. 5.9.4 brought:
  - chests of provisions (fleet/ShipCrateItem) are never placed: a right-click opens one from the hand anywhere, at sea, aboard or
    ashore, as a chest's menu (fleet/CrateBox); what is not taken falls at the player's feet as it closes;
  - a chest lying in the world (fleet/FloatingCrate) opens where it lies with a click (the crate spear still catches it), rocks only
    afloat (ChestArt.sway) and is gone after five minutes unclaimed;
  - aboard, a chest in hand opens though her hull or an idle furniture square is looked at (FleetClient.chestHand).

NEXT (next-ai-5.9.4.md section 2):
1. THE STYLE REWORK, version by version, Iron Fist first (the full request is in next-ai-5.9.4.md section 2): every style but the
   swordsman's to the fruits' standard, with fewer particles and 3D effects. Iron Fist: the M1 combo, Galaxy Impact as in the show (a
   leap, a galaxy ring, the charge, a huge punch) and Galaxy Divide. Six Powers: Geppo as a passive multi-jump in the air, Rankyaku
   charged by breakdancing (wider the longer, bigger with Haki, cuts and repairs), better particles, M1s and Haki versions. Black Leg:
   a fire toggle that turns the moves into fire moves, better leg fire, fluent combos. The camera must stay easy to control.
2. The questions still waiting on HexB1tDev (listed there, the salvage chest's timer first; ask them in chat if HexB1tDev has not
   answered).
3. Rewrite the request-quoting comments in the fleet files (Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail, ShipLook) and
   lesser/LimbArt as neutral design notes.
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
an explosion throws it out of the explosion.

Other rules:
- Render and judge every visual change; never claim in-game testing.
- One version per push (x.y.9 is followed by x.(y+1).0).
- A push is done only when GitHub's runs are green.
- Imu and Leopard are gone for good.
- At 99% of the weekly usage, or when HexB1tDev says stop: write the handoff and the next prompt, park unfinished work as a patch in
  docs/handoff/, commit, push, and paste the whole next prompt in the chat.
