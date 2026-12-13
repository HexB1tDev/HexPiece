Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf.

Start:
- Fetch first. Another session may be working too: take the newest branch by its last commit (git branch -a --sort=-committerdate).
- Read that branch's newest handoff before anything. Today that is docs/handoff/next-ai-6.0.3.md; then read next-ai-6.0.2.md,
  next-ai-6.0.1.md, next-ai-6.0.0.md, next-ai-5.9.9.md, next-ai-5.9.8.md, next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md,
  next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists (next-ai-5.7.2.md is the full one).
- Follow CLAUDE.md to the letter. Answer HexB1tDev in English.

Where things stand:
- 5.8.7 to 6.0.2 are pushed, each with its release notes; their Build and Release runs are green. 6.0.1 rebuilt every Black Leg move
  on ONE PIECE's kick course; 6.0.2 every Six Powers move on the Rokushiki, Storm Leg's charge as a breaker's routine on the floor, and
  Moon Walk and Sky Walk as real kicks off the air (a real lift, the arms driven, a float held until the feet land).
- 6.0.3 is pushed with its release notes and handoff: check that its Build and Release runs ended green; if not, fix that first.
  6.0.3 reworked every Iron Fist move (next-ai-6.0.3.md section 2): the chain a boxer's left jab, right cross, left hook and an
  overhand-right Iron Hammer; Fist of Love the fist breathed on, raised and brought down on the head, with a breath effect; Meteor
  Fist a pitcher's wind-up; the uppercuts driven straight up; every grounded Iron Fist beat resting on the floor.
- The version after 6.0.3 is 6.0.4.

HexB1tDev's standing request: every fighting style redone, M1s and M2s rethought, from web references of ONE PIECE, never invented,
done with care. Black Leg, Six Powers and Iron Fist are done. The Swordsman is NOT part of it and is not to be touched (HexB1tDev: "The
sword is fine ... It was just all the other styles, not the swords"). For any later move work: use WebSearch for references (the fandom wiki is blocked by the network allowlist; never get round a blocked site). Solve
every blow onto its target with the rig (an arm solver over tools/style_rig.py, next-ai-6.0.3.md section 4), rest every pose that
touches the floor on it with tools/style_rig.py (grounded, or style_anims' GROUNDED and rest), render from several sides with
anim_preview and with StylePreview and FxPreview, judge, then ship one version per push. Diable Jambe's fire mode stays as it is. A
breakdance or any floor move: several real moves, never one spin, and the head never on the floor. Any move done in the air is a
whole-body effort: key the arms (every clip keys every part, so an unkeyed arm is held flat at the side), and never let the body drop
back into a standing pose in mid-air. Every first-person hand track must stay on screen and smooth (StyleTests.hands).

HexB1tDev's rules (CLAUDE.md, under POINT ONE): no black manga impact lines on any move; no ground tracers (nothing drawn along the
floor as a trail: moves are often thrown in midair); cutscenes stay in the third person. Storm Leg's blade flies belly first
(next-ai-5.9.8.md section 1): judge any change to it through the game's third-person camera behind the player. The camera must stay easy
to control.

NEXT (next-ai-6.0.3.md section 3):
1. The Swordsman stays as it is; touch nothing under sword/ unless HexB1tDev asks.
2. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2.3, the salvage chest's timer first), and the sound generator
   question (next-ai-5.9.7.md section 3.6).
3. Keep rewriting the request-quoting comments as neutral design notes as files are touched.
4. The fleet: keep testing crews and pets on every hull. Never let a body stand in her planks or float on her.

THE CREDIT RULE (CLAUDE.md; repeat it in every handoff and next prompt):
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
