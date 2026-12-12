Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf.

Start:
- Fetch first. Another session may be working too: take the newest branch by its last commit (git branch -a --sort=-committerdate).
- Read that branch's newest handoff before anything. Today that is docs/handoff/next-ai-5.9.7.md; then read next-ai-5.9.6.md,
  next-ai-5.9.5.md, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists
  (next-ai-5.7.2.md is the full one).
- Follow CLAUDE.md to the letter. Answer HexB1tDev in English.

Where things stand:
- 5.8.7 to 5.9.5 are pushed, each with its release notes; their Build and Release runs are green.
- 5.9.6 and 5.9.7 are pushed, each with its release notes and handoff. Check that their Build and Release runs ended green; if not,
  fix that first. 5.9.7 reworked Iron Fist (next-ai-5.9.7.md section 2): the left click is a four-blow chain (jab, straight, hook,
  the Iron Hammer) with 3D hits on the struck body; Galaxy Divide is a beam punched forward that splits what it hits, twenty blocks
  tall, and throws it apart; Galaxy Impact opens on a third-person close-up of the fist raised before the face (no first person); no
  move draws black impact lines. 5.9.6 put a countdown over every chest in the world and made a click pull it into the hand.

HexB1tDev's rules from 5.9.7 (CLAUDE.md, under POINT ONE): no black manga impact lines on any move; no ground tracers (nothing drawn
along the floor as a trail: moves are often thrown in midair); cutscenes stay in the third person.

NEXT (next-ai-5.9.7.md section 3):
1. Continue THE STYLE REWORK, version by version: Six Powers (Geppo as a passive multi-jump in the air, as fluid as the spider
   movement; Rankyaku charged by breakdancing while the key is held, wider the longer, bigger with Haki, cuts and repairs; better
   particles, M1s and Haki versions); Black Leg (a fire toggle key that turns the moves into fire moves, far better leg fire, fluent
   combos); the camera kept easy to control. The styles come before the fruits: be careful with every camera and effect, and render
   every pose from several sides (tools/preview/IronShots ipose) and every shot through the game's own camera numbers.
2. Audit the moves for ground tracers (the Mochi fruit's scorchWhirl ground arcs first).
3. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2.3, the salvage chest's timer first), and the sound generator
   question (next-ai-5.9.7.md section 3.6).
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
an explosion throws it out of the explosion. No black impact lines, no ground tracers, cutscenes in the third person.

Other rules:
- Render and judge every visual change; never claim in-game testing.
- One version per push (x.y.9 is followed by x.(y+1).0).
- A push is done only when GitHub's runs are green.
- Imu and Leopard are gone for good.
- At 99% of the weekly usage, or when HexB1tDev says stop: write the handoff and the next prompt, park unfinished work as a patch in
  docs/handoff/, commit, push, and paste the whole next prompt in the chat.
