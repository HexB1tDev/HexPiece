Continue HexPiece (repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf: fetch it first, it is the newest; push there; no pull
requests).

Read CLAUDE.md, then docs/handoff/next-ai-3.8.1.md WHOLE (the owner's messages verbatim and every version since 3.8.1). Its newest
sections matter most: 43 THE OWNER'S LIST ON THE ITSUMADE IN GAME (verbatim), 44-46 (the human's moves, 4.0.2, the rebuke: change ONLY
what the owner asks), 47 THE OWNER'S RIGGED ITSUMADE (input/itsumade/rigged/Saint_Marcus_Mars_Itsumade.blend) and their words on it,
48 the rig, 49 THE BIRD RESEARCH (folding, landing, flapping, legs, with sources), 50 THE RIBBON RULE (always its perfect arch, with
their drawing input/itsumade/rigged/ribbon_shape.png), 51-52 the Haki colour (released in 4.0.4), and 53 WHERE THE WORK STANDS: the
bake (tools/itsumade_rig_bake.py, fixed and committed; its outputs NOT committed), the new skeleton's facts, and the plan for the new
itsumade/ItsuForm. Then docs/handoff/next-ai-3.7.6.md and the older handoffs it names as needed.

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
Itsumade's Haki is its own: vivid electric blue fading into teal-green (haki/HakiColour.ITSU_*, 4.0.4).

Do next, in this order: (1) check 4.0.4's runs are green (they were at the end of the last session) and the newest push's; (2) the
owner's word on 4.0.4 in game comes first (write it verbatim into the handoff, fix, render, release); (3) the rigged Itsumade (53):
re-run the bake, write the new ItsuForm on the new skeleton by the plan in 53 (the research in 49: the Z-folded wings on the ground,
slow beats with glides, the deep-stall landing, legs tucked in flight, walking with planted feet, talons gripping, the neck free, the
jaw, hair physics on the mane's lock chains down both sides, tail physics following the player's turns, the ribbon ALWAYS its rigid
arch, the fire alive), re-hook client/itsumade/ItsuFx (the anchor on the claws, the mouth from the Head bone out along the beak so
every move comes from the beak), tools/preview/ItsuPreview and DragonTests (tail 15 bones; the face budget: 45,676 now against 20,000),
render and judge every state, then commit the new model with the code as 4.0.5 with release notes. THE LEOPARD AND THE IMU FRUIT ARE
GONE FOR GOOD (CLAUDE.md). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).

The rules that matter most: answer in English and do exactly what the owner asks, nothing unasked (a look they did not mention stays
exactly as it is); write every new request verbatim into the handoff the moment it arrives; never claim in-game testing; render and
judge every animation, effect and menu yourself and NAME EVERY DEFECT you see before calling it done (the owner: "How does this shit
pass your tests and you have the balls to say that they pass?"): tools/preview/ItsuPreview for the form, tools/sry_view.py for a bake
at rest, tools/anim_preview.py for clips, tools/preview/FxPreview (ItsuArt: iball, ibeam, iring, iwave, iclouds, iburst, ipenta,
ipillar, iengulf), SparkPreview "<out> itsu" for its bolts, UiPreview "<dir> gates" for its menu, tools/archipelago_preview.py for the
world; never key the head or unused limbs; everything alpha-blended, never additive, and never a see-through glow over something
drawn after it; versions roll over at 9 (4.0.5 next); a push is done only when GitHub's runs are green; at 98% weekly usage write the
handoff and this prompt first, commit, push and stop without checking CI.
