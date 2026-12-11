# HexPiece: handoff at 5.8.1 (THE FLEET in multiplayer, third part: a ship first seen mid-voyage, the cargo chests, two at one seat, bed or chest) (read next-ai-5.8.0.md, next-ai-5.7.9.md, next-ai-5.7.8.md, next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.8.1)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORK THIS BRANCH AT ONCE (2026-12-11).** 5.7.1 and 5.7.3
are session A's; 5.7.2, 5.7.4 to 5.7.9, 5.8.0 and 5.8.1 are session B's. `git fetch` before every push, read the newest handoff
before starting an item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 to 5.8.1 did.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.7.8 | The full review, step 6 (session B) | Release green (Build cancelled by the 5.7.9 push) |
| 5.7.9 | The full review, step 7, the last (session B) | Release green; Build: check |
| 5.8.0 | THE FLEET in multiplayer, second part (session B) | check |
| 5.8.1 | THE FLEET in multiplayer, third part (session B) | pushed with this handoff: check |

## 1. What 5.8.1 made

One new test against the real fleet code (FleetTests.midVoyage), a review of two players at one seat, bed or chest, and two faults
found and fixed. No model, animation, effect or menu changed (nothing to render).

- **The cargo chests' menus closed the tick they opened (fleet/FleetServer.chest, keepChest; FleetShip.chest).** A ship's cargo
  chests are fleet/Locker (since at least 5.3.9, when they and the furniture's lockers became one kind), whose stillValid is its
  `near` rule, false while none is set: server/FurnitureServer sets one for every locker, stove and brewing table it opens; the
  cargo chest's menu (FleetServer.chest) never did, so Minecraft (ServerPlayer.tick: a menu not stillValid is closed) shut it the
  tick it opened and refused any click on it: a fitted cargo chest could never be filled or emptied (its contents were never lost).
  Now FleetServer.chest sets it: keepChest holds while the player is alive, she is alive and solid (not sinking), the chest is still
  fitted (FleetShip.installed) and still the same box (FleetShip.chests: every way one leaves her, taken off, rekeyed, moved to her
  traded-up hull, removes it or sets its near to null), and their eyes within CHEST_KEEP (8 blocks, Minecraft's own chests' reach)
  of its anchor where she is now. FleetShip.chest returns the Locker (it returned it as a SimpleContainer).
- **A ship first seen spun round whole turns (fleet/Frame.unwind, FleetShip.clientTick).** Her heading (Frame.yaw, fleet/ShipMotion)
  counts every turn she has made since she was launched (never wrapped: the playback interpolates states straight). Minecraft adds her
  entity to a client (ClientboundAddEntityPacket) with her yaw as a signed byte: within one turn. FleetShip.place (onAddedToWorld)
  set her frame from that; the tick her first state played, her frame went to the server's heading, and FleetRenderer (her heading
  drawn between her last frame and her new one) and client/fleet/FurnitureAim (likewise) spun her round as many whole turns as she had
  made, in a twentieth of a second: on coming into range of her, logging in on her, coming back through a portal. Frame.unwind moves
  her last frame's heading by whole turns to the one nearest her new one (no place in her frame changes); clientTick calls it every
  tick after the playback sets her frame. The carry (Frame.carry, Frame.turnDegrees the short way) never minded; the drawing did.
- **FleetTests.midVoyage (new).** 60 starts of FleetTests.crowd's ship (sailing 0.25 a tick and turning 0.02 rad a tick, over 3
  whole turns since launched; one player walking across her deck and back, one at her helm, one who boards at 1100 and steps off at
  1300) first seen at a tick from 1050 to 1350: her entity added where the server had her a tick before (Minecraft adds it as it
  tracks her, before her tick; FleetServer.fleetTick tells her state at the level tick's end), her yaw a signed byte; the client
  ticking 0 to 2 ticks before her first states, which come alone or bunched up to four, now and then a 6-tick silence just after,
  then the network of FleetTests.crowd (a state in ten late, one in ten bunched). Every tick, as FleetShip.clientTick plays her (the
  playback's frame, then Frame.unwind): the clock starts two ticks behind the newest, never runs back nor leaps; she and everyone
  aboard drawn exactly where the server had them (at the clock, or at her first state while the clock is before it), everyone aboard
  placed from her first frame; never a leap (no further than she sails in the clock's step, from her entity's place by the ticks
  since it and its byte's turn), never a spin; the helmsman never drifting on her deck; she holds on her first state no more than
  DELAY + 1 ticks (the longest seen: 2); then behind the newest as ever (on that network about a tick on average) and inside what is
  known at least 70% of the ticks (the worst start 79%). Without Frame.unwind it fails: a 25.19 rad spin in one tick.
- **Two players at one seat, bed or chest (reviewed).** A station or seat taken (FleetShip.takeStation: stationRider) refuses a second
  player, FleetShip.sit picks the nearest free seat of a bench; a bed slept in refuses a second sleeper (next-ai-5.8.0.md's review);
  a cargo chest is shared as any Minecraft chest (both menus on one Locker, Minecraft's ChestMenu tells each the other's changes), and
  every way the chest leaves her closes both at once (keepChest) and Minecraft refuses a click on a menu no longer valid
  (handleContainerClick asks stillValid first): no duplication. Logging in aboard was looked at: client/fleet/FleetClient's pending
  place waits for her playback (placePending) and sets the player in her frame from the server's word, so the byte's heading never
  reaches them.

Suites: FleetTests with midVoyage (and every earlier test) pass.

## 2. Still to do

- **THE FULL REVIEW is done** (docs/handoff/full-review.md). THE ORDER after it: anything the owner reports, the roars.
- **Session B TAKES THIS NEXT (5.8.2): THE FLEET in multiplayer, fourth part:** a ship traded up, refitted or reshaped at a shipwright
  while others are aboard her (each carried onto her new hull in their place or set down safely, none inside her, none in the sea),
  and a player logging back in after their ship sailed on, was traded up or sank meanwhile; each a test against the real fleet code,
  any fault it finds fixed.
- **Noticed, not changed (the owner's call):** FleetServer.said takes a player's word for their place on her within her bounds once
  aboard (next-ai-5.7.9.md); ObservationServer.dodgesBall does not post the DODGE quest deed (next-ai-5.7.9.md).
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
