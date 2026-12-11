# HexPiece: handoff at 5.8.3 (THE FLEET in multiplayer, fifth part: a ship's own move into someone not aboard her; two ships side by side) (read next-ai-5.8.2.md, next-ai-5.8.1.md, next-ai-5.8.0.md, next-ai-5.7.9.md, next-ai-5.7.8.md, next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.8.3)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORK THIS BRANCH AT ONCE (2026-12-11).** 5.7.1 and 5.7.3
are session A's; 5.7.2, 5.7.4 to 5.7.9 and 5.8.0 to 5.8.3 are session B's. `git fetch` before every push, read the newest handoff
before starting an item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 to 5.8.3 did.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.8.0 | THE FLEET in multiplayer, second part (session B) | Build and Release green |
| 5.8.1 | THE FLEET in multiplayer, third part (session B) | Release green, Build: check |
| 5.8.2 | THE FLEET in multiplayer, fourth part (session B) | check |
| 5.8.3 | THE FLEET in multiplayer, fifth part (session B) | pushed with this handoff: check |

5.8.2's first full build stopped at build.py's check_srg_shapes: FleetShip.inTheWay calls AABB.intersects (m_82381_), not yet in
verify/srg-shapes.txt. Its line was added (from MCPConfig's joined.tsrg, eed c (Leed;)Z) into the 5.8.2 commit before it was pushed.
**A standalone javac and the suites are not the build:** a new SRG name needs its line in srg-shapes.txt (tools/srg_shapes.py with
joined.tsrg from raw.githubusercontent.com/MinecraftForge/MCPConfig/master/versions/release/1.20.1/joined.tsrg), a new field or
method its allowlist line; run `python3 build.py` before every push.

## 1. What 5.8.3 made

Two new tests against the real fleet code (DeckTests.sweeps, DeckTests.crossings) and the fault they found fixed. No model, animation,
effect or menu changed (nothing to render).

**The fault.** A ship's own move (sailing, turning) that swept her solids into a body not aboard her left her planks inside it:
nothing moved it out. On the server, only a mob whose middle her move would bring into her hull was carried (FleetShip.carry,
inHull: pushed ahead by her); the client's player, nothing at all. And a body more than DeckSolver.TOUCH inside a solid leaves it
freely (timeOfImpact): so one pressed against her tall side as she turned, a swimmer at her side, one on a dock as she came
alongside, could walk or fall on into her through her side. Found by 5.8.2's CrossProbe: 18 of 90 sprint-jumps from a cutter's
rail to the Wyrm (her side over a jump) hung 0.005 to 0.03 inside her planks.

**The fix: she pushes them out, as a shulker box pushes.**
- **fleet/DeckSolver.pushOut (pure):** a box in her solids deeper than TOUCH: the least move out of them. Each step (up to 4): the solid
  it is deepest in, its ways out (along each of its rectangle's axes, either way; up onto its top; down under its bottom), the
  shortest that clears her. Never into her: `inness` (as Aboard.find tells who is aboard: under her bulwarks' foot its middle in her
  outline with Aboard.MARGIN, over it its box over her plan) no deeper than it is, out of her space if it was out; up onto a top at her
  weather deck's foot or over is allowed (it stands on her). One that clears her solids with its middle still in her space (her bow or
  swinging stern sweeping fast, her outline sampled each half block) is taken on along its line until out (RING_STEP 0.05), within
  PUSH_REACH 1.0 of where it was. A `Room` (if given) refuses any place another ship holds it deeper than it is. No way across:
  `squeezed`, up or down along her side to the nearest height with room (SQUEEZE_STEP 0.05 to SQUEEZE_REACH = PUSH_REACH).
- **fleet/DeckMover.pushOut (pure):** the same in the world for hull `index` of a list: the Room is the other hulls (each no deeper
  than the body is now): squeezed between two hulls, it goes out the way they leave it room.
- **fleet/Decks.shove (both sides):** gathers the hulls round the body, DeckMover.pushOut, then Entity.move(MoverType.SHULKER_BOX, push)
  (world blocks and the other ships still hold it; SHULKER_BOX: Player.maybeBackOffFromEdge never holds it at an edge), with
  DeckState.shoveFrom = her id during that move so Decks.collide leaves her own solids out of it (the way out was found in them: swept
  through her, another plank of hers on the line held it short). onGround and DeckState.standingOn put back as they were (its own
  next move says).
- **The server (FleetShip.carry and tick):** a LivingEntity near her, not a player, not aboard her and not carried by her (inHull, as
  before), goes on `shoved`; after her frame is set to her new place, each is shoved.
- **The client (client/fleet/FleetClient.shoveLocal, from start() after the carry):** the player, not riding, not a spectator, not
  asleep, is shoved by every ready ship they are not aboard.
- **verify:** MoverType.SHULKER_BOX in api-allowlist.txt (joined.tsrg bgf "d SHULKER_BOX"); Entity.setOnGround m_6853_ (Z)V in
  srg-shapes.txt.

**DeckTests' world does the same** (shipsTick, after the carry: every body, every ship that moved and it is not aboard:
MOVER.pushOut then `shove`: DeckMover.collide without her hull, the dock, the velocity as Entity.move and Decks.afterMove leave it,
onGround and standingOn kept). `shoves` counts them.

- **DeckTests.sweeps (new):** every ship, bare and fitted, at SWEEP_SPEED 0.45 straight and at SWEEP_TURN 1.4 degrees a tick each way,
  through swimmers along both her sides from bow to stern a body's width off her planks and ahead of her bow, at her waterline and a
  block and a half under it where her keel goes that deep, held at the sea's face: every tick none inside her, none taken into her
  (aboard), no push longer than PUSH_REACH. 48 runs, 55,448 pushes. It found the three refinements above (her own planks in the push's
  path; the outline's half-block sampling at her stern reading a swimmer in; a 2-block drop where a push across was refused).
- **DeckTests.crossings (new):** a player sprint-jumping from one ship's rail to the other's (sloop to sloop, brig to cutter, brig to
  brig, Wyrm to Breakwater, cutter to Wyrm), both sailing at 0.3 and one turning, gaps 0.5 to 1.5, three places along her side, both
  tick orders: every tick sound; each jump ends standing aboard the other (73) or fallen clear into the sea between (17, all at the
  Wyrm, whose deck is 3.4 over the cutter's). One of them dropped into a gap narrower than a body between the Wyrm's tumblehome and
  the cutter's rail (the Room and `squeezed` above).

Suites: DeckTests 7,579,409 checks (was 6,585,753), FleetTests 4,262,231 (as before: its sea runs no one into a hull).

**Reviewed, sound: a player's death and respawn aboard.** FleetServer.respawned clears their word (saidShip) and their saved place
(SAVED); the respawned player is a new entity with a fresh DeckState on both sides; a station whose rider is gone or dead is freed in
her next tick (FleetShip.tick); there is no respawn on a ship (the owner dropped it: /hp board, 5.4.9). Nothing to change.

**Left as it was:** a mob whose middle her move would bring into her hull is still carried by her (FleetShip.carry, inHull): pushed
ahead of her bow at her full way, never inside her.

## 2. Still to do

- **THE FULL REVIEW is done** (docs/handoff/full-review.md). THE ORDER after it: anything the owner reports, the roars.
- **Session B TAKES THIS NEXT (5.8.4): THE FLEET in multiplayer, sixth part:** mobs between two ships side by side and pets aboard,
  each measured by a test against the real code, a fault fixed, a missing behaviour (pirates boarding) asked of the owner first:
  - a pet aboard never follows its owner about her decks: FollowOwnerGoal's path is refused aboard (mixin/PathNavigationMixin) and
    FleetShip.steer only chases a target or strolls; its teleport to an owner 12 blocks off looks for world blocks, and a ship has
    none, so a pet left on another ship (or on hers when its owner sails off) stays there;
  - a sea ship's crew whose foe stands on the next deck: steer() chases only a foe aboard her, so they stroll (their guns and
    swords still strike within reach).
- **Noticed, not changed (the owner's call):** FleetServer.said takes a player's word for their place on her within her bounds once
  aboard (next-ai-5.7.9.md); ObservationServer.dodgesBall does not post the DODGE quest deed (next-ai-5.7.9.md).
- **Looked at, left:** a player not aboard a ship is moved by Minecraft's own server check (handleMovePlayer replays their move
  through Decks.collide against the server's view of her, a few ticks ahead of their game's: "moved wrongly" past 0.25 blocks sends
  them back). Beside or ahead of her, the server's view of her has swept further into them, and one inside a solid moves freely, so
  a push out of her side replays as it was made. If the owner ever sees a player pulled back at a ship's side, start there.
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
