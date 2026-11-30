Continue HexPiece (repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf: fetch it first, it is the newest; push there; no pull
requests). Start the session on the owner's "HexPiece" cloud environment (it allows freesound.org for CC0 sounds).

Read CLAUDE.md, then docs/handoff/next-ai-4.4.8.md WHOLE (the newest handoff: the state after 4.4.8, the owner's words this session
verbatim, the plan). For detail, docs/handoff/next-ai-3.8.1.md sections 105-120 (the ships, the clash of two wills, the Lord, the Ryou
menu), 113 the owner's list verbatim, and older sections only when they are pointed to.

THE STANDING RULE (the owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every handoff"):
every weapon comes with a category, made with its category's animations: Katana (as the katanas are now), Saber (more aggressive than
the katanas; idle and draw as they are: Gryphon), Mace (right-handed, rests on the back like Yoru, slow draw, idle on the right
shoulder, reach, ragdolling hits, slow to cock, fast swing), Yoru (Yoru alone, the strongest blade ever), Gun (one-handed, badass pose,
one bullet a shot, reload one bullet into the barrel, the owner's bullet model, Haki on: pure black faster bullets through up to 10
blocks, relaxed lowered poses, spun on the hand, a running animation). Copy it into every handoff you write.

POINT ONE (the owner's, never drop it, pass it on): every fruit in the style of the Light, Gura and Magma fruits (3D meshes, clips without
the head or unused limbs, a first-person hand move per move); with the Conqueror's Haki and Ryou on every move of every fruit throws the
Conqueror's lightning, out of its end explosion when it has one; ONE Haki lightning in the game, the Conqueror's release's (3D tubes with
needle tips): a bolt between two points is ConquerorStorm.between (never wifi/strike strokes). Never add another lightning look,
never a ring the owner did not ask for. Fruit sounds are Minecraft's own (tools/vanilla_sounds.py), except explosions and Haki (CC0 from
the web). The Itsumade's Haki is its own: vivid electric blue fading into teal-green (haki/HakiColour.ITSU_*). The Conqueror's Haki
colour becomes the player's WILL's in 4.4.9 (the owner's newest word, next-ai-4.4.8.md section 3: Good red with a pure black core,
Strength purple core and pink glow, King gold core and yellow glow, the Itsumade's its own; decided by questions, never picked from a
list); update CLAUDE.md's colour rule with it when 4.4.9 ships.

Do next, in this order:
(1) 4.4.9, the Conqueror's will (next-ai-4.4.8.md section 3): FIRST `git apply docs/handoff/will-wip-4.4.9.patch` (the pure core,
tested: ConquerorWill, WillQuiz with 30 questions, the new Haki and Ryou colours, WillTests), then the rest as planned there:
server/WillServer (stored will, the Itsumade's while eaten, the questions again when the fruit is lost, open on unlocking), the colours
through RyouServer.color/aura, the questionnaire screen (render and judge every page), server/WillDeeds (Conqueror's mastery by each
will's deeds through HakiProgression.award), the clash lines by will, commands, CLAUDE.md. Release, green runs.
(2) 4.5.0, the Conqueror's release (G) dramatically more epic, the player held still, the lightning zig-zagging more, faster, raging
(section 4).
(3) Then the owner's word in game: write it verbatim into the handoff, fix, render, release. Never stop between steps.

If `git status` says the branch and origin diverged, check the local head is an ancestor of origin's and fast-forward. Building and
proving names: next-ai-4.4.8.md section 5 (the maps from GitHub raw into the scratchpad, tools/srg_prove.py, tools/srg_shapes.py,
verify/api-allowlist.txt). THE LEOPARD AND THE IMU FRUIT ARE GONE FOR GOOD (CLAUDE.md). The clothes stay parked
(docs/handoff/clothes-wip-3.9.7.patch).

The rules that matter most: answer in English and do exactly what the owner asks, nothing unasked (a look they did not mention stays
exactly as it is); write every new request verbatim into the handoff the moment it arrives; never claim in-game testing; render and
judge every animation, effect and menu yourself and NAME EVERY DEFECT you see before calling it done; never key the head or unused
limbs (every Conqueror clip the upper body only); versions roll over at 9 (4.4.9 next, then 4.5.0; never a skip); a push is done only
when GitHub's runs are green; at 98% weekly usage write the handoff and this prompt first, commit, push and stop without checking CI.
