# HexPiece: handoff at 5.8.0 (THE FLEET in multiplayer, second part: the boarding hook on a ship under way, crowds on deck, a step off an edge) (read next-ai-5.7.9.md, next-ai-5.7.8.md, next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.8.0)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORK THIS BRANCH AT ONCE (2026-12-11).** 5.7.1 and 5.7.3
are session A's; 5.7.2, 5.7.4 to 5.7.9 and 5.8.0 are session B's. `git fetch` before every push, read the newest handoff before
starting an item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 to 5.8.0 did.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.7.6 | The full review, step 4 (session B) | Release green (Build cancelled by the next push) |
| 5.7.7 | The full review, step 5 (session B) | Build and Release green |
| 5.7.8 | The full review, step 6: ships at rest told less often; the sea beasts' search (session B) | Release green (Build cancelled by the 5.7.9 push) |
| 5.7.9 | The full review, step 7: what is saved and what is sent; FleetTests.crowd (session B) | check |
| 5.8.0 | THE FLEET in multiplayer, second part (session B) | pushed with this handoff: check |

## 1. What 5.8.0 made

Two new tests against the real fleet code (FleetTests.boardingUnderWay, DeckTests.crowded) and four faults they found, fixed. No
model, animation, effect or menu changed (nothing to render).

- **The boarding pull on a ship under way (fleet/Boarding.follow, client/fleet/BoardingClient).** client/fleet/BoardingClient drew
  its thrower toward over her rail and their landing in the world, every tick against where she lay. Boarding.pull's arrival tests
  (within ARRIVE 0.5 of over her rail; within ABOVE of above the landing) were measured in the world, while those points sail on with
  her: on a ship faster than about half a block a tick at that point (at her fastest, 0.36 x root 1.16 x 1.1 = 0.43 a tick, or the
  ends of a long hull turning at her hardest, 1.32 degrees a tick: 23 blocks from her pivot is 0.53 a tick) the point moved on more
  than ARRIVE every tick: the thrower caught up exactly and never "arrived", hanging by her rail till STALLED let them go into the
  sea (traced: the sloop at 0.45 turning, stuck at 0.538). Now Boarding.follow makes the pull on her, in her frame: their feet in her
  frame now if she carried them this tick (aboard, or near her on her rope, below), else as she left them (her frame a tick ago) with
  her own way at them added in (dragged on her rope); the arrival tests and the snag rule's distance on her. BoardingClient is no
  longer an event subscriber of its own: client/fleet/FleetClient.start calls BoardingClient.tick once the ships have sailed and
  carried whoever is aboard, so the two always run in that order.
- **Near her on her rope, on her word (Boarding.near, BoardingClient.hanging, FleetClient.playerTick, BoardingHook).** The pull's way
  added to her own way was swept against her hull where she is now, from where she left them: up her stern as she turned, their path
  cut across her taffrail 0.7 blocks off the pulled line and caught on her stern post (the Breakwater, from astern, turning 1.4 a
  tick). And in multiplayer the server replayed a hanging thrower's world moves against its own view of her, a few ticks ahead of
  the client's (a move up her bow as she sails on to them met her there on the server: "moved wrongly", put back). Now within
  Boarding.NEAR (2.5 blocks) of her bounds (the server takes a word within 3: FleetServer.said) BoardingClient.hanging names her
  ship: FleetClient.playerTick tells the server their place on her (C2SFleetMove, as anyone aboard), so the server takes their moves
  on her (mixin/ServerPacketMixin, FleetShip.putSaid), and FleetClient.start carries them with her next tick (carryLocal); only the
  pull's own way goes through her solids. fleet/BoardingHook (the server) now lets go AFTER ticks once its thrower stands on her by
  her word (saidShip and onGround), no longer as soon as their word names her (they are on her word while still hanging).
  The readers of a player's word were all checked for one hanging on her rope: the riders other clients draw (now in her frame:
  smoother), her crew fighting a boarder at their elbow (fit), a logout saving their place by her, repair and beds (their own
  conditions) are all fine.
- **Boarding.landing never off her sides.** The Vermilion Wyrm's walking graph (DeckNav) holds nodes at x 7.00, y 5.49 amidships:
  the lip of her outer planking, outside her bulwark (her half width there 6.72; the bulwark's top 6.10 from x 6.45). Thrown at her
  side amidships (also at anchor), the hook chose one for the landing: its thrower was set down outside her rail, and a step off it
  dropped them into the pocket under it (traced: wedged at 4.725). The landing now takes only a node within her sides
  (ShipType.inside with the margin -DeckNav.W: the whole body inside her half width); FleetTests.boarding checks it on every throw.
  The lip's nodes are an island of her graph no path reaches (mobs plan from where they stand), so only the landing was hurt.
- **A step off an edge is no landing (fleet/DeckSolver.move).** A body brushing a wall across as it walks off an edge (onGround the
  tick it walks off) takes Minecraft's step: up, across, down by what it rose and its own fall. With nothing under it, up + (dy - up)
  differs from dy in its last bit; the solver reported it as a vertical change, DeckMover handed the game that dy, and Entity.move
  (verticalCollision = the move asked != the move made; onGround = that and falling) set it on the ground in mid-air for a tick (a
  jump off nothing). A step whose way down nothing stopped now gives the fall exactly as asked, and only a fall or rise something
  met counts as vertical. Found by DeckTests.crowded on the fitted Marine Patrol Brig (a mob shoved off a gun carriage's top).
- **FleetTests.boardingUnderWay (new).** Every ship (bare), boarding()'s five throws (both sides amidships, her quarter, from ahead,
  from astern), at 0.45 a tick straight and turning 1.4 degrees a tick each way, 0.1 turning 0.4, 0.07 astern turning -0.4 (her
  fastest is 0.43 and her hardest turn 1.32), the thrower still or holding ahead: 300 pulls, drawn by Boarding.follow exactly as the
  client draws them (the same STALLED rule), through DeckTests' body and carry, carried near her on her rope as the client is. Every
  pull: never inside her, never into the sea, never snagged, on her deck within PULL_TICKS (the longest is checked under it); let
  go, standing on her deck and carried.
- **DeckTests.crowded (new), on every hull, fitted and furnished both ways, and every hull shape bare and fitted.** Bodies push one
  another as Minecraft pushes them (LivingEntity.pushEntities after each one's own move, Entity.push: along the larger axis's root,
  at most 0.05 a tick; each pair pushed in both their turns), the ship sailing 0.4 and turning 1.3 each way, in both orders the game
  ticks her and them and both orders among themselves: four players and two mobs packed in her waist (one walking through, one
  running to and fro, the mobs wandering); three players crushed against her rail (pressing and sprinting into it; no jump: one over
  her low rail by a jump is meant, DeckTests.jumping); two players set down overlapping, ending apart. Every tick: no one in a wall,
  on air or sunk, every one aboard her (none shoved over her rail or out through her).

Suites: DeckTests 3,838,242 checks, FleetTests 4,086,320 (with the new tests).

## 2. Still to do

- **THE FULL REVIEW is done** (docs/handoff/full-review.md). THE ORDER after it: anything the owner reports, the roars.
- **Session B TAKES THIS NEXT (5.8.1): THE FLEET in multiplayer, third part:** a player coming into range of (or logging in by) a
  ship already sailing with others aboard: her playback starting mid-voyage (no leap, no one drawn off her, the riders placed at
  once), and two players at one ship's chest, bed or seat at once; each a test against the real fleet code, any fault it finds
  fixed.
- **Noticed, not changed (the owner's call):** FleetServer.said takes a player's word for their place on her within her bounds once
  aboard (next-ai-5.7.9.md); ObservationServer.dodgesBall does not post the DODGE quest deed (next-ai-5.7.9.md).
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
