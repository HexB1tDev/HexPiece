# HexPiece: handoff at 5.8.2 (THE FLEET in multiplayer, fourth part: refits and trade-ups with people aboard, logging back in) (read next-ai-5.8.1.md, next-ai-5.8.0.md, next-ai-5.7.9.md, next-ai-5.7.8.md, next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.8.2)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORK THIS BRANCH AT ONCE (2026-12-11).** 5.7.1 and 5.7.3
are session A's; 5.7.2, 5.7.4 to 5.7.9 and 5.8.0 to 5.8.2 are session B's. `git fetch` before every push, read the newest handoff
before starting an item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 to 5.8.2 did.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.7.9 | The full review, step 7, the last (session B) | Build and Release green |
| 5.8.0 | THE FLEET in multiplayer, second part (session B) | check |
| 5.8.1 | THE FLEET in multiplayer, third part (session B) | check |
| 5.8.2 | THE FLEET in multiplayer, fourth part (session B) | pushed with this handoff: check |

## 1. What 5.8.2 made

New tests against the real fleet code (DeckTests.refits) and six faults found and fixed. No model, animation, effect or menu changed
(nothing to render).

- **fleet/Refit (new, pure): a body aboard her when her solids change under it.** `inTheWay(was, now, body)`: inside a solid of `now`
  deeper than it was inside `was`'s (beyond DeckSolver.TOUCH x 2), or standing on `was` and over nothing of `now`'s (her deck gone: the
  sea). `settle(now, body)`: the nearest spot it stands clear on `now` (on her floor, inside her sides with its own half width, in no
  solid), within REACH 4 across, UP 1 and DOWN 1.5; rings 0.125 apart, every floor of each column; nearest by the way across plus
  the way up or down (a step's worth, DeckNav.STEP, as it is; more four times over: aside before through a deck). `place`: settle,
  else settle about her helm, else her deck amidships. `unsafe(now, body)`: inside her or over the sea (for a place kept from before).
- **A hull refitted to another shape with people aboard (server/ShipyardServer.shell).** Measured over every ship, bare and fitted, from
  every shape to every other, on every spot of her walking graph inside her sides: 3.5% of them are in the way: her hold's floor rises
  up to 0.4 (deep_v, round_bilge, twin_keel holds), a side comes in, a wider deck's edge goes (to the sea). DeckSolver.recover lifts
  feet out of a floor by at most RECOVER 0.3 and a box deeper inside a solid leaves it freely (timeOfImpact): so one standing in her
  hold dropped through its floor, one by a wall could walk out through her side, one at the edge fell in the sea. Now:
  - mobs: FleetShip.refit (the server, when her type changes) calls settleAboard: each mob aboard in the way is set where Refit.place
    puts it (no way on, no fall, its path dropped);
  - players, by their own game: FleetShip.typeBefore (her type before this client tick's clientTick, which applies her outfit as the
    server sent it) and client/fleet/FleetClient.settleLocal (start(), after carrying them): the tick their game first has her new
    planks, if they stand in the way they are set clear (Refit.place); FleetClient.playerTick tells the server their new place on her and
    FleetServer.said takes it. (Not the server: it does not move players itself, and a teleport would land in the server's frame of
    her, a few ticks ahead of their game's.)
- **A kit fitted where someone stands (server/ShipyardServer.place).** A cannon, berth or chest kit's own solids were set round whoever
  stood in its slot. FleetShip.inTheWay(now) (everyone aboard and any player by her: Refit.inTheWay against her fitted type with the
  slot) refuses it: "Someone is standing there", as server/FurnitureServer.standing refuses a piece of furniture.
- **A mob's path followed on another graph: a server crash (DeckState.navOf, FleetShip.steer and plan).** A mob's path is node ids of
  her walking graph (fleet/DeckNav), and her type's change (a piece of furniture, a kit, a hull shape: DeckNav.of builds a new graph
  for the new type) or the mob crossing onto another ship left it following the old ids on the new graph: DeckNav.follow and aim read
  nx[node] unguarded, so a smaller graph threw ArrayIndexOutOfBounds in her tick ("Ticking entity": the server stops), a bigger one
  walked it anywhere. Now plan() records the graph the path is of (navOf) and steer() drops a path of any other graph before using it.
- **Logging back in (fleet/FleetServer.loggedOut and loggedIn, client/fleet/FleetClient.placePending).**
  - A place kept over a logout is checked against her as she is now: placePending (the client, which has her fitted type) sets it
    clear (Refit.unsafe, Refit.place) if her planks have taken it since (a crate set there, a fitting, her hull reshaped: none of them
    could see one logged out) or her deck is no longer under it. Not a place in her bed (the bed keeps them).
  - A player's ship that went down while they were away (struck off ShipBerths as she sinks) or lies a wreck: loggedIn no longer
    sends her place, so their game no longer holds them still in the air for PLACE_WAIT (10 seconds) waiting for her; they wake where
    they were. loggedOut keeps "owned" and notes her berth there and then (a ship launched under NOTE_EVERY ticks before has one too).
    A sea ship (no owner, no berth) is still waited for: she may be loading round them.
- **Never broken up or reshaped under a sleeper.** server/ShipwrightServer.commissionBlocked (the trade up) and ShipyardServer.shellBlocked
  refuse while anyone is asleep aboard her ("Someone is asleep aboard her", as a berth fitted or taken off already did).
- **DeckTests.refits (new).** Every ship, bare and fitted, every shape to every other: one standing on every spot in the way and every
  REFIT_EVERY (16th) of the rest (89,852 in the way, 156,124 not): those in the way set by Refit.place, all set clear; then 8
  ticks of Minecraft's gravity on her new planks (DeckTests' body, sound() every tick): never inside her, never on air, standing on
  her at the end, never a fall that hurts (SAFE_FALL 3: a new floor lower is a drop, up to 1.5). Left where they stood, 64,260 of those
  in the way are hurt (the danger proven); by her helm only 2 (the brig's forepeak, from the icebreaker to the twin keel); the
  farthest settle 2 blocks. Every slot's solids: one standing on her floor in it is in the way of fitting it (the refusal). Logged out
  on every third spot of each bare ship, back to her furnished as the showroom (21,983 places, 2,708 of them taken by her furniture):
  every place taken is set clear, all stand. About 50 seconds.

Suites: DeckTests 6,585,753 checks (was 3,838,242), FleetTests 4,262,231.

## 2. Still to do

- **THE FULL REVIEW is done** (docs/handoff/full-review.md). THE ORDER after it: anything the owner reports, the roars.
- **Session B TAKES THIS NEXT (5.8.3): THE FLEET in multiplayer, fifth part:** two ships side by side (a boarding fight: players and
  mobs crossing from one deck to the other while both sail and turn; who is carried by which; the mob path guard above), and a
  player's death and respawn aboard; each a test against the real fleet code, any fault it finds fixed.
- **Noticed, not changed (the owner's call):** FleetServer.said takes a player's word for their place on her within her bounds once
  aboard (next-ai-5.7.9.md); ObservationServer.dodgesBall does not post the DODGE quest deed (next-ai-5.7.9.md).
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
