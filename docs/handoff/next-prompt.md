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
(1) Check 4.8.1's GitHub runs ("Build HexPiece", "Release HexPiece") and fix anything red; record them in next-ai-4.4.9.md section 1.
(2) THE OWNER'S ITEM 27 (next-ai-4.4.9.md section 2, verbatim; section 7m has what is done and what is left): the clash win
card's lettering (ui/ClashCutInView): detailed letters (ui/ClashFont, Bangers), slanted along the band, burning in with fire streaming
toward the player's side without touching the portrait; render and judge it (tools/preview/CutInPreview.java). (3) THE SOLE MISSION (the owner's items 25, 26; next-ai-4.4.9.md section 7m): the NPC talk's immersion. HexGhoul's Romance tab is
ported (4.7.3: flirt, the romance page, kiss, hug, talking about us); left of it: the walk hand in hand and the FEELINGS/BABY/BED
topics. 4.7.4 added ~170 lines and the idle-chatter and player-fallen events; keep going: more lines in every talk choice
(standing.txt: greet, who, news, chat, topics, brag, advice, rumours are next), more events (4.7.5 a bounty raised and Shanks about, 4.7.6 rain, storm, night and a Conqueror's Haki felt, 4.7.7 the children speak
up, 4.7.8 the town watches a player's fight, 4.7.9 the Sea King slain cheered; next: a ship sighted, HexGhoul's walk hand in
hand, more lines in greet/who/news). Next version 4.8.2. Nothing else
until the owner says otherwise.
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
limbs (every Conqueror clip the upper body only); versions roll over at 9 (4.7.3 next, then 4.7.4; never a skip); a push is done only
when GitHub's runs are green; at 98% weekly usage write the handoff and this prompt first, commit, push and stop without checking CI.
