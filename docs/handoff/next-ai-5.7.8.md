# HexPiece: handoff at 5.7.8 (the full review, step 6: ships at rest told less often; the sea beasts' search; what ticks and sends; the tools checked) (read next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.7.8)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORK THIS BRANCH AT ONCE (2026-12-11).** 5.7.1 and 5.7.3
are session A's; 5.7.2 and 5.7.4 to 5.7.8 are session B's. `git fetch` before every push, read the newest handoff before starting an
item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 to 5.7.8 did.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.7.4 | The full review, step 2: the P menu's Style & Haki leftovers (session B) | Release green (its Build was cancelled by 5.7.5's push, as the workflow's concurrency does) |
| 5.7.5 | The full review, step 3: dead code swept out (session B) | check |
| 5.7.6 | The full review, step 4: a world event's outcome stuck on the HUD; values kept for nothing; the frame's boss searches (session B) | check |
| 5.7.7 | The full review, step 5: what the one power system left behind; the will page (session B) | check |
| 5.7.8 | The full review, step 6: ships at rest told less often; the sea beasts' per-tick search; two client allocations a frame; the client's memory (HakiSkin's copies, two tables) let go; the senders, searches and NPC ticks reviewed; the tools checked (session B) | pushed with this handoff: check |

## 1. What 5.7.8 made (nothing visible)

- **A ship at rest told every 5 ticks, not every tick (fleet/FleetServer.fleetTick).** Every ship sent her whole state
  (S2CFleet: frame, helm, guns, stations, everyone aboard) to every player tracking her on every server tick, changed or not. Now a
  ship with no one aboard (FleetPlayback.State.riders empty: no player, no crew, no mob) whose state is FleetPlayback.same as the one
  last sent (FleetShip.told, server only) is sent again only every FleetPlayback.IDLE_EVERY = 5 ticks. same() compares everything but
  the tick and is false whenever a gun fired or a hit landed (so nothing waiting in ship.shots or ship.hits is ever skipped). Anything
  new is sent at once. Ships with anyone aboard and wrecks (every 20 ticks, as before) are unchanged.
  - Why the client never sees it: FleetPlayback's clock leans toward newest - DELAY and, with no new state, settles 1 / LEAN = 5 ticks
    ahead of its mark (3 past the newest state); IDLE_EVERY is that. A ship that gets under way is sent at once, so the clock leans
    to her new states as before.
  - FleetTests.idle: same() true and false where it should be; a ship still for 300 ticks then gathering way to 0.3 a tick, played
    from every state and from the sparse ones: within 0.05 blocks of each other on every tick, the clock's step in 0..2, at most
    300 / 5 + 301 states sent. Measured apart (any offset of the start inside the 5 ticks): the worst gap 0.032 blocks, 357 to 360
    of 600 states sent.
  - A player who starts tracking a ship mid-gap gets her first state up to 4 ticks late; until then the client draws her where her
    spawn packet put her, which for a ship at rest is where she is.
- **npc/SeaBeast.anyone: the level's players looked over (level.m_6907_()), not an entity search.** lonely() asked it every tick
  with BeastRules.LONELY = 192 (a Player.class search over a box of some 600 chunk columns, for every beast, every tick), flee()
  with GONE = 64 every tick. The bosses already did it this way (npc/Kraken, RedDragon, KrakenBubble). Same answer: the predicate
  (alive, no spectator, within reach of its position) already let through only players the box held.
- **What the server sends as it ticks, besides the fleet (taken as 5.7.9's item, done here): nothing else to change.** The 18
  server classes that both tick and send (server/Quests, TreasureServer, ShipBoard, SwordServer, FamilyServer, ObservationServer,
  FruitEnergy, BossServer, PhoenixServer, WorldEvents, ItsuServer, StyleServer, HakiFalls, WantedServer, RyouServer, DragonServer,
  ProgressServer, GunServer) each send on change (a sent value or version kept: Sword sync, FruitEnergy.sent, Wanted shown*,
  TreasureServer.SENT, WorldEvents.TOLD) or while a move or a held Haki runs (Observation's sense every SENSE_EVERY). One repeat
  kept: FamilyServer re-tells a carrying mother's belly every 200 ticks around her: tiny, rare, and her own client has no
  start-tracking of itself. Only server/ and fleet/ send at all. SynchedEntityData sends only what differs (SeaFighter's AIM_AT -1
  each tick costs nothing).
- **The server's entity searches (99 outside client/) by box:** every one with a named radius of 32 blocks or more (SeaBeastServer.FAR
  160, WantedRules.HUNTERS_RANGE 72, Quests.ESCORT 64, NpcBarks 48 and 32, HoroMoves.NETWORK_RANGE 48, IslandEvents.HEARD 48 and
  FAR + 16, Robbery.MARINE_NEAR 40, ItsuMoves.SWARM_RANGE 40) runs on an event, a move or a clock of 20 ticks or more; the only
  large one made every tick was SeaBeast's above. The searches with a computed box (reach, range, radius) were not each traced. Kept: FleetShip.carry's box (her own size + 3) every tick, which is how she knows who is aboard;
  SeaFighter.terror's 16-block box every 10 ticks for pirates.
- **The NPCs' own ticks (npc/SeaFighter, Civilian, Child: first claimed as 5.7.9's item, done here): nothing to change.** Their
  server steps (m_8024_) search for foes every 10 ticks (SeaRules.SIGHT 18), for fights every 20 (Civilian), for the leader or
  parent among the level's players every 40, path every 5 to 10; RomanceActs, talk, gestures and wandering are a few fields.
  The swords' searches run only mid-swing; IslandField.held (Wanted's island shapes) is arithmetic.
- **Two client allocations a frame:** client/sword/KatanaRenderer.texture made each blade's ResourceLocation (string, path
  check) twice a frame per blade drawn: now one table by Katana.ordinal(). client/ui/GuiCanvas parsed "namespace:path" into a new
  ResourceLocation on every tinted, texture and item draw (the clash cut-in's letters): now a static map, made once per name.
  Looked at and left: ShipTextures.of builds its key a few times a frame per ship (small next to her mesh); every other client
  ResourceLocation is a static or a constructor's.
- **The client's memory over a long session (claimed as 5.7.9's item, done here).** client/haki/HakiSkin kept every player's
  blackened-hands copy (a 64x64 texture and its images: kept while their Haki is off, by design, 2.6.7) and their fade, retry and
  fail clocks until this client changed world, so a server's comings and goings left one each: now HakiSkin.sweep, every
  SWEEP_NANOS (10 s) as players are drawn, lets go of whoever is no longer in the level (a Fuku Fuku stand-in has the profile of a
  player who is, so it is kept). client/gun/GunLayer.SMOKED and client/sword/HakiDraw.HEARD (one entry a player ever seen firing or
  drawing with Haki, by entity id) were never cleared: now at logout with their packages' others (GunClient and SwordClient
  .loggedOut). Checked and kept: ShipTextures and ChartTextures (swept every 100 ticks, all at logout), DragonTextures (one per
  palette), ScreenSplit's and ClashFx's one view each. A scan of every static collection keyed by entity, player, id or UUID
  (client and server) for one never cleared or trimmed found only these two (and PieceItems' registry list); none is non-final.
- **The tools/ review (claimed by 5.7.7): nothing to remove.** Every tools/*.py and tools/preview class was checked against what it
  writes or reads: each still makes something the jar ships (build.py imports deck_lantern, dockyard_assets and the other fleet
  makers, which read the owner's fleet zip at build), something committed and read by the game (the phoenix, gura, soru, mace and
  gun bakes), or a preview the RENDERS rule needs. Only conqueror_sounds.py was dead (removed by 5.7.7). Two stale docs fixed:
  phoenix_bake.py named client/phoenix/PhoenixRenderer (gone; client/phoenix/PhoenixFx reads marco.sry now), conqueror_anims.py
  named server/ConquerorStare.AT (the G tap is the gust since 5.5.3: haki/GustRules.AT, server/ConquerorGust).

## 2. Still to do

- **Session B TAKES THIS NEXT (5.7.9): what is saved, and how often** (THE FULL REVIEW: "as optimized as can be"): each
  player's HexPiece data (getPersistentData and the saved data classes), the ships' and NPCs' NBT and the world's saved data: keys
  nothing reads any more (NO OLD WORLDS), data marked dirty (setDirty) when nothing changed, big lists written every save.
- **Noticed, not changed (the owner's call):** ObservationServer.dodgesBall (a gun's ball dodged with Visual Haki) does not post
  the DODGE quest deed; the dodge of a blow does. If the owner wants bullets to count for "dodge" quests, it is one line.
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
