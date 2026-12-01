Continue HexPiece (repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf: fetch it first, it is the newest; push there; no pull
requests). Start the session on the owner's "HexPiece" cloud environment (it allows freesound.org for CC0 sounds).

Read CLAUDE.md, then docs/handoff/next-ai-4.4.9.md WHOLE (the newest handoff: the state after 4.4.9, the owner's words this session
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
the web). The Conqueror's Haki colour is the player's WILL's (4.4.9; CLAUDE.md): Good red with a pure black core, Strength purple core
and pink glow, King gold core and yellow glow, decided by questions when it awakens, never picked from a list; the Itsumade's its own
(vivid electric blue fading into teal-green, haki/HakiColour.ITSU_*), and the questions again when that fruit is lost.

Do next, in this order:
(1) Check 4.7.1's GitHub runs ("Build HexPiece", "Release HexPiece"; pushed at the stop, never checked) and fix anything red; record
them in next-ai-4.4.9.md section 1's table.
(1b) FIRST BUILD: the owner's item 25 (next-ai-4.4.9.md section 2): the ROMANCE choices are gone from the NPC talk menu ("You can no
longer kiss NPCs"). Nobody removed them on purpose; the code is in npc/SeaTalk.java (~341, ~965), npc/SeaBonds, server/FamilyServer:
find why they no longer show and restore them exactly as 4.2.0 made them; render the menu; release 4.7.2. (4.7.0 fixed the clash's dropped taps: the owner could never win a clash; a player-vs-player clash was mastery alone.)
(2) The owner's word in game (Shanks in 4.6.5-4.6.9, the forms 4.6.7, the body lock and throws 4.6.9); write it verbatim into the
handoff, then do it. Still asked of the owner: idle moves remade for Shanks's one straight arm, or skip (they have not answered).
SHANKS (the owner, section 2 items 17, 19, 20, 21; 4.6.6 his OWN clips, tools/shanks_anims.py: an NPC has no elbows, so never put
a player's clip on him; JUDGE THE BODY in every render, the owner: "Have you seen the fucking body"): a MAN, the wide arms, 2.0 blocks tall (the owner chose it from four renders: never
make him bigger again unless asked), no left arm, Gryphon; his Conqueror's Haki answers a player's charge (server/ShanksHaki,
npc/ShanksRules, server/ConquerorClash's LivingEntity parties). tools/shanks_preview.py renders him.
NEVER stop early to save usage: the owner was furious when this session wrote a design at 82% instead of building. Build until 92%
of the 5-hour window, then park unfinished work as a patch, write the handoff and this prompt, push, stop.
THE OWNER'S STOPPING RULE (CLAUDE.md): at 92% of the 5-hour usage (or 98% weekly), or the moment the owner says so: handoff and this
prompt first, unfinished work parked as a patch, commit, push, stop without checking CI. HOW TO SEE THE USAGE (next-ai-4.4.9.md section
2, after item 13): claude-code-remote get_session (no id) for this session's id, then list_events with kinds ["rate_limit_event"]:
rate_limit_info.unifiedWindows.five_hour.utilization and seven_day.utilization (0..1). Check it after every step.

If `git status` says the branch and origin diverged, check the local head is an ancestor of origin's and fast-forward. Building and
proving names: next-ai-4.4.9.md section 5 (the maps from GitHub raw into the scratchpad, tools/srg_prove.py, tools/srg_shapes.py,
verify/api-allowlist.txt). THE LEOPARD AND THE IMU FRUIT ARE GONE FOR GOOD (CLAUDE.md). The clothes stay parked
(docs/handoff/clothes-wip-3.9.7.patch).

The rules that matter most: answer in English and do exactly what the owner asks, nothing unasked (a look they did not mention stays
exactly as it is); write every new request verbatim into the handoff the moment it arrives; never claim in-game testing; render and
judge every animation, effect and menu yourself and NAME EVERY DEFECT you see before calling it done; never key the head or unused
limbs (every Conqueror clip the upper body only); versions roll over at 9 (4.7.2 next, then 4.7.3; never a skip); a push is done only
when GitHub's runs are green; at 98% weekly usage write the handoff and this prompt first, commit, push and stop without checking CI.
