Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf.

Start:
- Fetch first. Another session may be working too: take the newest branch by its last commit (git branch -a --sort=-committerdate).
- Read that branch's newest handoff before anything. Today that is docs/handoff/next-ai-5.9.2.md; then read next-ai-5.8.6.md and the
  handoffs it lists (next-ai-5.7.2.md is the full one).
- Follow CLAUDE.md to the letter. Answer HexB1tDev in English.

Where things stand:
- 5.8.7 to 5.9.2 are pushed, each with its release notes; their Build and Release runs are green. They brought:
  - Pyrrhax reworked, the labelled boss roars and looping boss themes, credits and legal pages;
  - the Bakotsu and the yokai's black bubble, then the Bakotsu reworked;
  - event ships and boss themes fixed;
  - the SandWorm;
  - pets and crews at home on the fleet's decks (fleet/DeckLead, DeckNav walks/toward/beside, FleetShip steer and fetchPets).
- The comment rewrite commit 85d8a30 went out with the handoff. Check that its Build run is green.

FIRST TASK: 5.9.3. It is PARKED, not pushed, in docs/handoff/5.9.3-lesser-bursts.patch (git apply it; it applies cleanly).
- What it adds:
  - lesser/LesserBursts: every lesser fruit's moves as 3D FireMesh geometry in the big fruits' style. 19 styles in one S2CUoFx kind,
    487, with the style in the message's id. Kiro, Bomu, Sube, Kuku, Bane, Shari, Beri and Fuku are all wired.
  - client/lesser/LesserFx keeps and draws the bursts. The user's own bursts in first person are clipped near the eye.
  - lesser/KukuMenu: HexB1tDev's newest request, verbatim: "Make sure also that the food devil fruit always gives random foods from
    both minecraft and our own mod". Food Conversion and Quick Feast give random dishes, Minecraft's or HexPiece's seafood at even
    odds; a feast always has both.
  - HudTests.bursts and HudTests.kukuMenu (HudTests passes with the patch: 102,544 checks).
  - FxPreview's |lb shot.
- To finish it (next-ai-5.9.2.md section 2):
  1. Render Kiro's crush at the real radius 4.5 and every first-person view, judge them, and tune.
  2. Run the full python3 build.py.
  3. Set VERSION 5.9.3 and write .github/release-notes-5.9.3.md.
  4. Commit, fetch, push, and see Build and Release end green.
- Then section 3 of the handoff: the questions waiting on HexB1tDev, the request-quoting comments left in the fleet files, and the
  fleet.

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
