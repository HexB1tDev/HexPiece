# HexPiece: handoff at 6.0.7 (then read next-ai-6.0.6.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 5 below) and POINT ONE (section 6 below) are repeated in every handoff and every next prompt.**

The version after 6.0.7 is 6.0.8.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.5 | new sounds for the three fighting styles and the Swordsman's blades | Build and Release green (`4d39b74`) |
| 6.0.6 | hit weight, new impacts and reworked animations for Black Leg, the Six Powers and Iron Fist | Build and Release green (`da4a7b9`) |
| 6.0.7 | no NPC appears out of nowhere; island events cast from the people already there; the sea only while sailing | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's request behind 6.0.7

After 6.0.6, HexB1tDev found the world far too busy:
- sea beasts too common; pirate and Marine ships fighting each other too common;
- the wanted system's Marines, and Marines and pirates in events, appearing right in front of the player ("you're just walking and 3
  appear out of nowhere"); events were to start with the NPCs already in the villages, not spawn new ones;
- a ship sunk after five minutes away from the keyboard: ships should come only while the player's ship is actively sailing, as in
  other sea games, so a ship at rest or an idle player draws nothing.

## 2. What 6.0.7 made

### 2.1 server/Activity (new): at the game, and sailing

- Every 10 ticks per player it compares the view (yaw against the ship's heading when aboard, pitch), the place (in the deck's own
  frame when aboard, so the ship's way and turning count for nothing) and the helm keys (`f_20902_`/`f_20900_` while riding, the same
  keys FleetShip reads). Any change marks the player active.
- `active(player)`: active within IDLE_AFTER (1200 ticks, one minute). A player not seen yet counts as active.
- `sailing(player)`: aboard or riding a FleetShip (`m_20202_`, else Decks.aboard) that is under way (sails > 0, anchor up, |speed| >=
  0.05) and the player is active.

### 2.2 server/Arrivals (new): out-of-sight placement

- `hidden(level, anchor, near, far, random)`: up to 12 tries, the first six behind the anchor (WantedRules.bearing), the rest anywhere
  round them; null if none.
- `unseen(level, x, z, near)`: the chunk loaded (`m_46749_`); every non-spectator player at least `near` away; within WATCHED (160),
  the spot's head (y + 1.7) and feet (y + 0.2) are each either more than VIEW (80 degrees) off the player's look or hidden behind a
  block (`m_45547_` ClipContext COLLIDER, Fluid NONE).
- Every distance stays under 128, the game's despawn distance, so those placed are still there when they arrive.

### 2.3 npc/SeaFighter: hunt, march, free, letBe

- `hunt(player, until)`: walks toward the player in 24-block legs (heightmap Y, speed 1.1, re-pathed every 20 ticks or when the path
  ends); within SeaRules.SIGHT it ends the march and holds a grudge until the hunt's end (at least 600 ticks). A hunted player gone,
  in creative or spectating ends it. `hunting(player)` counts a hunt under way.
- `march(x, z, until)`: walks to a spot and stops within 4 blocks.
- Run from the idle branch of both brains (bare hands before followLeader; swords before the idle check). A foe found on the way
  takes priority; the march resumes after.
- `free()`: alive, no leader, not busy, not called, no ship's crew tag, no WorldEvents TAG.
- `letBe(other)`: ends an island event's feud with `other`.

### 2.4 Who uses them

- **WantedServer.reinforce**: free Marines within WantedRules.RECRUIT (96), nearest first, `hunt` the player for WantedRules.HUNT (2400);
  the rest of the squad is placed round one Arrivals.hidden spot (NEAR 64 to FAR 104, each member's spot also unseen) and `hunt`s.
  HUNTERS_RANGE went from 72 to 112 so the Marines walking in are counted.
- **SeaSpawner patrols**: PATROL_CHANCE 0.22 to 0.12, only round an active player; stood up at a hidden spot (PATROL_NEAR 64 to
  PATROL_FAR 100) and `march` through the player's ground (up to PATROL_PAST 24 beyond, PATROL_WIDE 16 aside, PATROL_MARCH 1800 ticks).
  `patrol(...)` keeps its signature (returns how many stood up).
- **CivilianSpawner**: only round an active player; hidden spot CivilianRules NEAR 40 to FAR 80.
- **IslandEventServer**: `stage` keeps its signature (PieceCommands uses it) and now casts: free pirates and Marines and calm townsfolk
  within IslandEvents.HEARD (48) of the player; the one set upon picked at random, those who go after them the nearest within
  IslandEvents.PAIR (28). The wished-for kind falls back to any other kind that can be cast; none, nothing happens. Never a spawn.
  - MUGGING never falls on the shipwright, innkeeper, cook or doctor. AMBUSH and CHASE take only roaming pirates (no HexPieceStays).
  - A village's own (HexPieceStays) set upon is spared (`spare`, LivingHurtEvent): struck by the event's attackers below
    IslandEvents.SPARED (0.3) of their health, the blow is cut to leave them there, the attackers `letBe` them, a townsperson runs.
  - IslandEvents CHANCE 0.35 to 0.25, APART 2400 to 6000; the old crowd limit is gone (a crowd is now what an event needs).
- **WorldEvents**: `near()` (every sea event's spawns) only counts an active player. The raid's pirates and the manhunt's wanted man
  and guards are placed at hidden spots (RAID_NEAR 48 to RAID_FAR 88) and `march` on the player's ground. Marines after pirate
  players: a free Marine within RECRUIT `hunt`s first, else one is placed at a hidden spot and `hunt`s; the count is of Marines
  hunting the player within 48.
- **SeaShipsServer.tick**: only for `Activity.sailing(p)`; while a player is not sailing, their timer is pushed a full TRY_EVERY on, so
  the clock runs only under sail. SeaShips TRY_EVERY 1200 to 1800, BASE_CHANCE 0.22 to 0.15, MOST_AROUND 3 to 2.
- **SeaShipsServer.hostile**: two of the sea's own ships of the two sides are foes only when `SeaShips.atWar` says so (AT_WAR 0.25 of
  pairs, a symmetric hash of the two UUIDs, so both agree and it never flips), or both belong to the same world event (the naval
  battle). A player's ship is no foe while its owner is not active (a ship that fires is still fought: provokedBy).
- **SeaBeastServer**: only for `Activity.sailing(player)`; EVERY 1200 to 2400, CHANCE 0.3 to 0.2.

### 2.5 Tests

- FleetTests: TRY_EVERY >= 1800, chance(0) in [0.1, 0.2]; atWar symmetric and about AT_WAR of 4000 random pairs.
- WorldTests: every arrival NEAR >= 48 (townsfolk >= 32), every FAR < 128, HUNTERS_RANGE >= FAR, Arrivals.VIEW in [60, 90).

## 3. NEXT

1. Whatever HexB1tDev says of 6.0.7's quieter world. If something is now too rare, the knobs are in section 2.4.
2. Marines are not stationed in villages (only townsfolk, tavern pirates, the innkeeper and the shipwright are). If HexB1tDev wants the
   island's Marines to come from a base, a Marine post in the village structures (tools/village2_build.py, with HexPieceStays) would
   give the wanted system and the events their Marines on the spot.
3. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3).
4. Request-quoting comments: rewrite as files are touched (6.0.7 rewrote WantedRules, WantedServer, CivilianSpawner, IslandEvents and
   IslandEventServer).
5. The fleet: keep testing crews and pets on every hull.

## 4. The tools

As in next-ai-6.0.6.md.

## 5. THE CREDIT RULE (unchanged; repeat it in every handoff and next prompt)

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
    ONE PIECE by Eiichiro Oda, owned by Eiichiro Oda, Shueisha and Toei Animation, that HexB1tDev does not own the source material,
    and "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- New code comments are neutral design notes that never quote chat. Rewrite old quoting comments as files are touched.

## 6. POINT ONE (unchanged; repeat it in every handoff and next prompt)

Every fruit's effects are 3D FireMesh geometry like the Light, Gura and Magma fruits'. Clips key no leg or head, and every move has a
first-person hand move. With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning; a move ending in an
explosion throws it out of the explosion. No black impact lines, no ground tracers, cutscenes in the third person. Sounds: CC0, the
game's own, or (since 6.0.5, HexB1tDev's decision) HexPiece's own made with the generator for the styles and the swords.
