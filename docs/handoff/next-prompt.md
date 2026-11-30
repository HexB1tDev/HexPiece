Continue HexPiece (repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf: fetch it first, it is the newest; push there; no pull
requests).

Read CLAUDE.md, then docs/handoff/next-ai-3.8.1.md WHOLE (the owner's messages verbatim and every version since 3.8.1). Its newest
sections matter most: 43 THE OWNER'S LIST ON THE ITSUMADE IN GAME (verbatim), 44-46 (the rebuke: change ONLY what the owner asks), 47
THE OWNER'S RIGGED ITSUMADE and their words on it, 49 THE BIRD RESEARCH, 50 THE RIBBON RULE (always its perfect arch), 51-52 the Haki
colour, 53 the skeleton's facts (BUT its reading of "the mane is also on the side" as the head's hair was WRONG: see 54), 54 THE OWNER
ON THE BAKE'S TEXTURES AND THE MANE (verbatim: "the textures are pretty glitchy", "The face again", "fix the goddamn hair ... The main is
still broken": "the main" = THE TAIL'S FIERY MANE, now down the middle of the tail's back) and how the bake was fixed (every tube
resampled on its own grid, per-tube texture tiles with the owner's temple paint and thin ink curves), 55 4.0.5 (the new ItsuForm on the
owner's bones: every constant, the tools, the tests), 56 what to do next, 57 the owner's "Continue" (never stop between steps) 58
4.0.6 (the fold done: each feather laid by ItsuForm.fold) and 59 (4.0.7: the transformation's particles; the owner's "Stop" and
"continue"), and the newest: 75-78 (the talk and the family, 4.1.9-4.2.0) and 79-81 (the gun's first-person aim and the crosshair,
4.2.1), 82-85 (4.2.2: no combat mode, the sword only when selected; 4.2.3: the G tap a stare), 84/86/87 (4.2.4: the Lord of the Coast),
88 (THE OWNER'S NEXT REQUEST, verbatim: the Love Kibble, max standing, reactions by rank, wanted stars, island events, villages), 89-90
(the owner's word on the Lord and 4.2.5: super big, swimming that flows, deep unless attacking), 91 (4.2.6: the Love Kibble, /hexpiece max), 92 (4.2.7: reactions by rank, pirates terrified of admirals), 93 (4.2.8: NPCs scared of sea kings), 94 (4.2.9: the wanted stars), 95 (4.3.0: island events), 96-97 (4.3.1: the villages, our own: no free-to-use schematic found), 98 (the owner: more lines, more interactions), 99-100 (4.3.2:
the Lord fixed in game), 101 (4.3.3: more lines, the page of other things), 102-104 (the owner's new Itsumade, 4.3.4-4.3.7), 105-106 (THE BUILDABLE SHIPS: the
owner's request, the study of Valkyrien Skies, the design, 4.3.8 released). Then docs/handoff/next-ai-3.7.6.md
and the older handoffs it names as needed.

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
never a ring the owner did not ask for. Fruit sounds are Minecraft's own (tools/vanilla_sounds.py), except explosions and Haki. The
Itsumade's Haki is its own: vivid electric blue fading into teal-green (haki/HakiColour.ITSU_*, 4.0.4). EVERY other Conqueror's
Haki is red with a pure black core, never chosen (the owner, 64-65; CLAUDE.md).

Do next, in this order: (1) THE OWNER AFTER 4.4.3 (section 113, verbatim): item 1 the ship bugs DONE as 4.4.4 (114) and 4.4.5 (115:
the ships' rendering cached); item 2 the clash of two wills DONE as 4.4.6 (117; the owner's words during it: 116); the Lord of
the Coast smaller DONE as 4.4.7 (118); item 3 no Ryou colour menu DONE as 4.4.8 (119); NEXT items 4-5: the Conqueror's clash of two wills (the bar shattering,
the winner's line by their will and their picture, the bubble exploding on the loser, both posed: references input/clash/), no Ryou
colour menu at the start, the Conqueror's will chosen by a questionnaire on unlocking it (GOOD red/black, STRENGTH purple/pink, KING
gold/yellow, the ITSUMADE's own; mastery by deeds; lines in the clash; update CLAUDE.md's colour rule with the owner's new word), the
release (G) more epic and the player held still. Before them, 107's list is done (108-112: dry hold, building at sea, mobs aboard,
sails, cannons, damage). Read 105-114. Check each push's runs are green. (2) then the owner's word in game: write it verbatim into the
handoff, fix, render, release. Never stop between steps (57). If `git status` says the branch and origin diverged, check the local
head is an ancestor of origin's and fast-forward (106). Building: fetch MCPConfig 1.20.1 joined.tsrg and FabricMC intermediary
1.20.1.tiny from GitHub raw into the scratchpad's maps/; when build.py names an SRG reference missing from verify/srg-shapes.txt, run
`python3 tools/srg_shapes.py <maps>/joined.tsrg`; new Minecraft references are proven with tools/srg_prove.py into
verify/api-allowlist.txt. THE LEOPARD AND THE IMU FRUIT ARE GONE FOR GOOD (CLAUDE.md). The clothes stay parked
(docs/handoff/clothes-wip-3.9.7.patch).

To work on the Itsumade (4.3.4: the owner's Blockbench model, input/itsumade_v2/Itsumade_Compressed.bbmodel): python3
tools/itsumade_bb_bake.py [--out DIR for a trial] [--full: no face cut] (tools/bbmodel_unpack.py reads the file, tools/mesh_reduce.py
cuts the faces; 102 has the frame, the sign convention and the clips). The old Blender bake (tools/itsumade_rig_bake.py) is the old
model's and is no longer used. Compile the form and the preview alone for fast work:
javac -d DIR src/main/java/com/hexhaki/piece/dragon/*.java src/main/java/com/hexhaki/piece/itsumade/ItsuForm.java
tools/preview/ItsuPreview.java, then java -cp DIR ItsuPreview <sry> <png> out.png [--hide=3,4] [--only=name] [--f=FIELD=v]
state:seconds:yaw:pitch:dist:c:0:0.

The rules that matter most: answer in English and do exactly what the owner asks, nothing unasked (a look they did not mention stays
exactly as it is); write every new request verbatim into the handoff the moment it arrives; never claim in-game testing; render and
judge every animation, effect and menu yourself and NAME EVERY DEFECT you see before calling it done (the owner: "How does this shit
pass your tests and you have the balls to say that they pass?"); judge a bake against the owner's own render, never against your own
previous bake, and make sure your viewer draws as the game does before trusting it (sry_view once painted without a depth buffer and
sampled the face only at its corners: the smears the owner saw); never key the head or unused limbs; everything alpha-blended, never
additive, and never a see-through glow over something drawn after it; versions roll over at 9 (4.4.5 next; never a skip); a push is done only when
GitHub's runs are green; at 98% weekly usage write the handoff and this prompt first, commit, push and stop without checking CI.
