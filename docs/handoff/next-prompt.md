Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf.

Start:
- Fetch first. Another session may be working too: take the newest branch by its last commit (git branch -a --sort=-committerdate).
- Read that branch's newest handoff before anything. Today that is docs/handoff/next-ai-6.1.5.md (its sections 6 and 7 hold THE
  CREDIT RULE and POINT ONE in full; section 1 is HexB1tDev's whole list in order) and docs/handoff/yokai-plan.md; then
  next-ai-6.1.4.md, next-ai-6.1.3.md, next-ai-6.1.2.md, next-ai-6.1.1.md, next-ai-6.1.0.md, next-ai-6.0.9.md, next-ai-6.0.8.md, next-ai-6.0.7.md, next-ai-6.0.6.md, next-ai-6.0.5.md, next-ai-6.0.4.md, next-ai-6.0.3.md, next-ai-6.0.2.md, next-ai-6.0.1.md, next-ai-6.0.0.md,
  next-ai-5.9.9.md, next-ai-5.9.8.md, next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md, next-ai-5.9.4.md, next-ai-5.9.3.md,
  next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists (next-ai-5.7.2.md is the full one).
- Follow CLAUDE.md to the letter. Answer HexB1tDev in English.

Where things stand:
- 5.8.7 to 6.0.5 are pushed, each with its release notes, their Build and Release runs green. 6.0.1 to 6.0.3 rebuilt Black Leg, the
  Six Powers (with Moon Walk and Sky Walk as real kicks off the air) and Iron Fist from ONE PIECE references; 6.0.4 placed every
  blow's hit where it is thrown and put a sunk ship's salvage in a floating chest on the five-minute countdown.
- 6.0.5 gave the three fighting styles and the Swordsman's blades new sounds of HexPiece's own, made with the online sound-effect
  generator HexB1tDev asked for (next-ai-6.0.5.md sections 1 and 2).
- 6.0.6 (Build and Release green, `da4a7b9`) added hit weight, new layered impacts and reworked animations to the three styles
  (next-ai-6.0.6.md sections 1 and 2).
- 6.0.7 (Build and Release green, `eea6943`): HexB1tDev found the world too busy: sea beasts and pirate-against-Marine ship battles too common, Marines (the wanted system's and
  the events') and event NPCs appearing right in front of the player, and a ship sunk while away from the keyboard. 6.0.7:
  server/Activity (at the game; sailing), server/Arrivals (out-of-sight placement 64 to 104 blocks out), SeaFighter hunt/march (they
  walk in), the wanted system recruiting the Marines already about first, island events cast from the people already there (village
  people spared), ships and sea beasts only while actively sailing and rarer, NPC ship battles in a quarter of meetings, no warship
  taking an idle player's ship (next-ai-6.0.7.md sections 1 and 2).
- 6.0.8 (Build and Release green, `39e04d4`): HexB1tDev asked for whirlpools (big, forming well ahead of a ship so there is time to
  react, spinning a ship that goes in and
  wringing her hull, hard but possible to escape), more aggressive thunderstorms (lightning that damages ships, more shaking while
  sailing) and a lower top speed (one sail's old speed is now every sail's). 6.0.8: ShipMotion.SAIL_SPEED {-0.04, 0, 0.08, 0.10,
  0.12}; fleet/Whirlpool, fleet/WhirlRules, fleet/WhirlArt (opaque 3D mesh), server/Whirlpools (forming, carrying ships, wringing
  hulls, drowning swimmers, NPC ships steering round), fleet/StormRules and server/SeaStorms (Minecraft's own lightning, visual only,
  on and round ships actively sailed in thunder), client/fleet/SeaSway (the view aboard rolled by rain, thunder and whirlpools)
  (next-ai-6.0.8.md sections 1 and 2).
- 6.0.9 (Build and Release green, `fdfb196`): HexB1tDev asked for ship permissions: the crew captain's ship is the crew's official ship, where every member builds, sails, mans
  the guns and sleeps as the owner does and the crew's attacks pass through; anyone outside the crew may damage a ship but not build
  on it, sail it or sleep aboard; a ship whose owner is offline is immortal and stays in place, and whoever logged off aboard logs
  back in aboard wherever she is. 6.0.9: crew/CrewRules.Right and aboard(), server/CrewServer.refusedAboard/mayAboard/passes, checks
  in ShipyardServer.refused, FleetShip.takeStation, FleetServer.sleep, ShipStrikes and FleetShot, and FleetShip.held (an owner-away
  ship with no player aboard lies at anchor, out of the whirlpools' reach). Immortality and logging back in aboard were already
  there (5.4.8) (next-ai-6.0.9.md sections 1 and 2).
- 6.1.0 (Build and Release green, `24e16ba`): HexB1tDev supplied the Grand Line Wardrobe (one Blockbench project, 48 outfits: hats, capes and cloaks, fur and feather coats,
  jackets and vests, robes), kept unaltered in input/wardrobe/. tools/wardrobe_bake.py bakes it beside the first wardrobe (cubes and
  meshes, limb groups by side, slim sleeves for the Alex fit, normals found again); PieceArmor has the 48 pieces (creative tab only)
  (next-ai-6.1.0.md sections 1 and 2).
- 6.1.1 (Build and Release green, `c3a7812`): HexB1tDev asked for the yokai fruits to be drastically reimagined (abilities,
  playability, looks: unfun, bad-looking and unused, when as Mythical fruits they should be insanely fun). 6.1.1 rebuilt the SandWorm
  as an ambush predator: server/WormBelly swallows bodies whole, every clip entered past its slow opening, Sandworm Fangs, Sand Dive
  with its breach, Abyssal Ambush, short cooldowns, the form redrawn for the rider's own view; tools/preview/WormPreview renders the
  form from the game's own camera (next-ai-6.1.1.md sections 2 and 4, docs/handoff/yokai-plan.md).
- 6.1.2 (`cd73f12`) is the bosses' guard (HexB1tDev's standing rule below): boss/BossGuard; LegendBoss, SeaBeast and SeaBeastPart
  refuse any motion, place, mount, gravity or AI change their own code did not make (decided from the stack), take no knockback and
  refuse the effects that slow or stun; every hold (freeze, swallow, grab, carry, pin, launch, knockdown, stagger, finisher, puppet,
  gate, slow, despair, the Conqueror's Haki) asks BossGuard.immovable at its door; BossTests.guard walks every server source file that
  holds a body (next-ai-6.1.2.md section 2.1).
- 6.1.3 (Build and Release green, `e01443a`) rebuilt the Bakotsu around speed (next-ai-6.1.3.md section 2).
- 6.1.4 (`07ff2cd`): the Itsumade flies as a sky predator (itsumade/ItsuFlight, client/itsumade/ItsuFlightClient), its beams fire
  on a tap, Calamity Sweep's fire along the ground is gone, shorter cooldowns (next-ai-6.1.4.md section 2). Check its runs ended green.
- 6.1.5 is pushed with its release notes and handoff: check its Build and Release runs ended green; if not, fix that first. 6.1.5: the
  Phoenix's elytra-like flight for the bird and the winged human (phoenix/PhoenixFlight, client/phoenix/PhoenixWingsClient), shorter
  cooldowns (next-ai-6.1.5.md section 2).
- 6.1.6, the Ice fruit, is READY: docs/handoff/ice-6.1.6.patch (on 6.1.5): the Ice Saber gone, the Ice Glove in its place, Ice Road
  held (skating on real ice that melts back), Ice Age's freezing wind, shorter cooldowns, HieTests, release notes (next-ai-6.1.5.md
  section 3): apply, VERSION "6.1.6", build, handoff, push once 6.1.5's Build is green.
- 6.1.7, the Gura Gura no Mi, is STARTED: docs/handoff/gura-6.1.7-wip.patch (on 6.1.6): Shima Yurashi holds the user still, the
  shattered-mirror cracks, the new sounds; still to do in next-ai-6.1.5.md section 4.
- WORK WHILE A BUILD RUNS: never wait idle for a build (HexB1tDev's order); work on the next version in a separate git worktree
  (next-ai-6.1.4.md, the paragraph at the top).
- The version after 6.1.5 is 6.1.6.

HexB1tDev's standing request: every fighting style redone, M1s and M2s rethought, from web references of ONE PIECE, never invented,
done with care. Black Leg, Six Powers and Iron Fist are done; HexB1tDev's next job is polishing those three styles. The Swordsman's
moves and animations are NOT part of it and are not to be touched (HexB1tDev: "The sword is fine ... It was just all the other
styles, not the swords"); its sounds were remade in 6.0.5 at HexB1tDev's request.

Sounds: the generator's host and HexB1tDev's key are saved on the "HexPiece" cloud environment (a network secret); never ask for the
key in chat. Make a new sound as next-ai-6.0.5.md section 3 says (several takes, tools/sound_mix.py, judge the sheets,
tools/fight_sounds.py). Never name the service in anything published; the sounds are credited as HexPiece's own, created for HexPiece
by HexB1tDev. Only the swords' and the styles' sounds were asked for: no fruit's or monster's sound changes unless HexB1tDev asks.

For any later move work: use WebSearch for references (the fandom wiki is blocked by the network allowlist; never get round a blocked
site). Solve every blow onto its target with the rig (an arm solver over tools/style_rig.py, next-ai-6.0.3.md section 4), rest every
pose that touches the floor on it, render from several sides with anim_preview and with StylePreview and FxPreview, judge, then ship
one version per push. Diable Jambe's fire mode stays as it is. A breakdance or any floor move: several real moves, never one spin, and
the head never on the floor. Any move done in the air is a whole-body effort: key the arms, and never let the body drop back into a
standing pose in mid-air. Every first-person hand track must stay on screen and smooth (StyleTests.hands).

HexB1tDev's rules (CLAUDE.md, under POINT ONE): no black manga impact lines on any move; no ground tracers (nothing drawn along the
floor as a trail: moves are often thrown in midair); cutscenes stay in the third person. Storm Leg's blade flies belly first
(next-ai-5.9.8.md section 1). The camera must stay easy to control.

BOSSES (HexB1tDev, a standing rule): grab moves, stuns, the Conqueror's Haki and anything that pushes or moves a body do NOT affect
the bosses: the Kraken (and its tentacles), the dragon and the sea beasts. They still take damage, but no move throws, pulls,
carries, swallows, freezes, locks, holds, grabs, slows to a standstill or stuns them. 6.1.2 built the guard (boss/BossGuard) and its
test (BossTests.guard): a new move that holds a body must ask BossGuard.immovable at its door (next-ai-6.1.2.md section 2.1).

NEXT, HexB1tDev's list in HexB1tDev's order (next-ai-6.1.5.md section 1; skip none):
1. Check 6.1.4's and 6.1.5's Build and Release runs ended green; fix first if not.
2. Ship the Ice fruit (6.1.6) from docs/handoff/ice-6.1.6.patch (HexB1tDev: "Ice Road and Ice Age are equally as bad if not more so,
   the moves should be better, proper freezing wind particles, the ice should melt after a bit (return blocks to the original), ice
   road should be a held move, etc etc SO MANY POSSIBILITIES"; next-ai-6.1.5.md section 3).
3. Finish the Gura Gura no Mi (6.1.7) from docs/handoff/gura-6.1.7-wip.patch: flashier moves; better, more realistic cracks in the air
   (like a shattered mirror, with a better fade out); its Z (Shima Yurashi, held) keeps the player still while held; new flashier
   sounds with reverb and heavy bass (next-ai-6.1.5.md section 4).
4. The String fruit (Ito Ito no Mi): a better X (Overheat, the heated string); a more violent release: a more fiery string and a ball of
   strings forming in front of the palm, with better effects.
5. The new animals: 41 creatures from input/animals/ (next-ai-6.1.3.md section 1 item 4), every biome (vanilla and Terrablender /
   Biomes O' Plenty by biome tags), spawns balanced so they never swarm a server or cause lag, sounds made with the generator from
   well-written prompts (the key is on the "HexPiece" environment for api.elevenlabs.io; never ask for it in chat; never name the
   service in anything published).
6. Six Powers: the break dance an inverted spin in the air, legs spun faster and faster while the key is held (the GIF's frames:
   docs/handoff/six-powers-spin-ref.png), never on the floor; the air slash shaped as Yoru's slash, horizontal and made of air
   (next-ai-6.1.4.md section 1 item 3). The Swordsman's own moves stay untouched.
7. LAST: the Ushi Ushi no Mi, Model: Giraffe (Kaku), an Uncommon Zoan, to HexB1tDev's spec word for word (next-ai-6.1.5.md section 5;
   the model and icon in input/kaku/).
8. Whatever HexB1tDev says of the shipped versions. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3).
   Request-quoting comments: rewrite as files are touched. The fleet: never let a body stand in her planks or float on her.
One version per push, rendered and judged, under POINT ONE, the bosses' guard kept (BossGuard.immovable at every new hold's door).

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
