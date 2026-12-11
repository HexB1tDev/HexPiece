# HexPiece: handoff at 5.7.9 (the full review, step 7: what is saved and what is sent, to the last field; the fleet's riders in multiplayer) (read next-ai-5.7.8.md, next-ai-5.7.7.md, next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.7.9)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORK THIS BRANCH AT ONCE (2026-12-11).** 5.7.1 and 5.7.3
are session A's; 5.7.2 and 5.7.4 to 5.7.9 are session B's. `git fetch` before every push, read the newest handoff before starting an
item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 to 5.7.9 did.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.7.4 | The full review, step 2: the P menu's Style & Haki leftovers (session B) | Release green |
| 5.7.5 | The full review, step 3: dead code swept out (session B) | Release green (Build cancelled by the next push) |
| 5.7.6 | The full review, step 4: a world event's outcome stuck on the HUD; values kept for nothing; the frame's boss searches (session B) | Release green (Build cancelled by the next push) |
| 5.7.7 | The full review, step 5: what the one power system left behind; the will page (session B) | Build and Release green |
| 5.7.8 | The full review, step 6: ships at rest told less often; the sea beasts' search; the client's memory; reviews (session B) | check |
| 5.7.9 | The full review, step 7: what is saved and what is sent (session B) | pushed with this handoff: check |

## 1. What 5.7.9 made (nothing visible)

- **server/PikaKit.view and PikaMoves.view removed.** They put "sword" (the light sword out) into the fruit's view tag, which the
  original's FruitServer sends the player every 20 ticks (S2CFruitState) and on start-tracking; no client reads "sword" (the
  original's own Light client reads "swordUntil", and HexPiece's PikaKit replaced its kit; client/pika knows the sword from
  PikaFx.sword, fed by the moves' effects). FruitKit.view's default (nothing) stands. SoruKit.view stays: client/soru reads
  soruSouls and soruHomies.
- **server/FamilyServer.join no longer writes "PartnerFemale"** (nothing reads it).
- **docs/handoff/full-review.md (new): THE FULL REVIEW in plain words for the owner**: every step 5.7.1 to 5.7.9 (what changed, what
  was looked at and left, what only the owner can decide). Keep it up to date if the review goes on.
- **THE FLEET in multiplayer, first part (claimed as 5.8.0's item, done here): FleetTests.crowd (new).** Three players aboard one
  ship sailing 0.25 a tick and turning 0.02 rad a tick, as another player's client draws them (FleetPlayback.rider in her frame at
  the clock, as client/fleet/FleetClient.placeOther does): one walking across her deck and back, one still at the helm, one who
  comes aboard, sprints along her and steps off; the states over a wire that brings them late, bunched and once silent for six
  ticks. Each is drawn exactly where the server had them (within 0.001) whenever the clock is inside what is known (over a
  thousand checks), never moved further in a tick than they truly go in the clock's step, the one at the helm never drifts nor
  turns their head; in the silence the worst is 0.18 blocks off (they hold on her deck as she coasts), caught up when the news
  comes. Nothing to fix.
  - Stations: FleetShip.takeStation refuses a taken station and a player already riding; packets are handled one at a time on
    the server thread, so two players reaching for one helm or gun cannot both have it; a station whose rider is gone, dead or
    off her is freed every tick.
  - **Noticed, not changed (the owner's call):** FleetServer.said takes a player's word for their place on her deck within her
    bounds (+3 blocks, +8 up) and, coming aboard, within BOARD_REACH of where the server has them; once aboard, a modified
    client could put itself anywhere inside her bounds in one message (a locked cabin, the hold). A per-message step limit would
    stop it but could pull an honest lagging player back; untested in game, so left.
- **Checked and left:**
  - **Saved data:** server/TreasureServer, CrewStore, WorldEvents and ShipBerths (the four SavedData) call setDirty only on a
    change. A ship's NBT (FleetShip.m_7380_) is bounded: her chart is capped (Chart.MOST_POINTS 600, MOST_CELLS 16384).
  - **NBT keys:** a scan of every literal or constant key put and got (CompoundTag's put and get methods) across the code finds no
    key written and never read but the two above and Minecraft's own (Potion, Slot), and no key read and never written (those that
    look so are written through a constant path, a loop over names or "P_" + id).
  - **C2S packets:** every field of every network/C2S* record is read outside its encoder (5.7.6 did S2C).
  - **Config:** every field of PieceConfig and progress/ProgressConfig is read outside its class.
  - **Single player's two threads (the integrated server and the client share statics):** every non-client class with a static
    collection that client code also calls was checked: fleet/Decks keeps SERVER and CLIENT apart; Dockyard.rooms, ShipClips.get
    and PhoenixEye.of are synchronized; SwordAnims' are ConcurrentHashMaps; PieceItems, PieceEntities, PieceSounds, ToonForce and
    QuestBook fill once at start; BoardingHook.OUT and CrateHook.OUT are touched only behind a ServerLevel; StyleShow.STRIKES only
    from attached() (the render thread).
  - **Tick phases:** all 26 server PlayerTickEvent handlers and 32 Level/ServerTickEvent handlers check event.phase first.
  - **The original's fruit sync** (FruitServer.tick: S2CFruitState to the player every 20 ticks) is one small packet a second per
    fruit user: left as the original made it.

## 2. Still to do

- **THE FULL REVIEW is done** (docs/handoff/full-review.md). THE ORDER after it: anything the owner reports, the roars.
- **Session B TAKES THIS NEXT (5.8.0): THE FLEET in multiplayer, second part:** DeckTests with two bodies on one deck at once
  (players push each other: LivingEntity.pushEntities, aboard a ship that sails and turns, in both tick orders: neither through a
  wall nor over the side), and the boarding hook (fleet/BoardingHook) thrown at a ship that turns and sails, its thrower drawn up
  onto her deck; each a test against the real fleet code, any fault it finds fixed.
- **Noticed, not changed (the owner's call):** ObservationServer.dodgesBall (a gun's ball dodged with Visual Haki) does not post
  the DODGE quest deed; the dodge of a blow does. If the owner wants bullets to count for "dodge" quests, it is one line.
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
