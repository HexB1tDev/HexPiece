# HexPiece: handoff at 6.0.9 (then read next-ai-6.0.8.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 5 below) and POINT ONE (section 6 below) are repeated in every handoff and every next prompt.**

The version after 6.0.9 is 6.1.0.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.7 | no NPC appears out of nowhere; island events cast from the people already there; the sea only while sailing | Build and Release green (`eea6943`) |
| 6.0.8 | slower ships; whirlpools; lightning on ships in thunderstorms; the view aboard rolled by the weather | Build and Release green (`39e04d4`) |
| 6.0.9 | the crew's official ship (the captain's); who may build, sail, man the guns and sleep aboard; ships held still while their owner is away | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's request behind 6.0.9

Ship permissions, and a check of what was already there:
- the owner builds aboard their own ship; the crew captain's ship is the crew's official ship (members may still keep their own);
- anyone in the crew, whatever their place, may build on the official ship, sail it, sleep in it and do anything its owner does,
  except damage it: the crew's attacks pass through it as through one's own ship;
- anyone outside the crew may damage the ship but may not build on it, drive it or sleep on it;
- while its owner is offline a ship is immortal and stays in place; a crew member may still move it, and whoever logged off aboard it
  (its owner or a crew member) logs back in aboard it wherever it is.

## 2. What 6.0.9 made, and what was already there

### 2.1 Already there before 6.0.9 (checked, unchanged)

- **Immortal while the owner is away** (5.4.8): FleetShip.immortal() is true for a player's ship whose owner is not on the server;
  damage() and founder() return at once for it, so no ball, blow, beast, lightning (server/SeaStorms) or whirlpool wringing
  (server/Whirlpools.carry) harms it.
- **Back aboard wherever she lies** (5.4.8, 5.4.9, 5.8.2): FleetServer.loggedOut saves the ship of anyone who logs out aboard (owner or
  not); FleetServer.loggedIn and broughtBack put them on her deck where she is now (loaded: her frame; else server/ShipBerths, noted
  every NOTE_EVERY ticks whoever sails her), follow a hull traded up, and do not follow a ship that sank.
- **A crewmate's blow spares her** (5.5.5): FleetShip.damage asks CrewServer.spares.

### 2.2 New in 6.0.9

- **crew/CrewRules** (pure): `Right {BUILD, HELM, GUNS, SLEEP}`; `aboard(own, mine, owners, right)`: her owner everything; outside her
  owner's crew nothing; on a crew captain's ship (`official(owners)`) every member everything; on a member's own ship the crew HELM,
  GUNS and SLEEP, BUILD only her owner and those with Act.REFIT (captain, officers). `refusal(right, crewmate)` holds the wording.
- **server/CrewServer**: `refusedAboard(player, ship, right)` / `mayAboard` (ops always; the sea's own ships, owner null, are left to
  their own rules); `passes(ship, uuid)`: her owner or one of her owner's crew, used by `spares` (now also her owner's own blows) and
  by every place a strike meets a hull. `mayWork` is gone (one rule).
- **Building**: ShipyardServer.refused (FurnitureServer place / turn / take up; every action of the hammer's menu: parts, figurehead,
  look, rig, shape, mending, her next hull) asks BUILD. Her owner stays her owner whoever refits her (ShipyardServer.upgrade keeps
  `ship.owner`). The shipwright's counter (ShipwrightServer.ownShip) still lists only the player's own ship. PRIVATE lockers stay the owner's alone (FurnitureServer, unchanged); other stores, lamps, stoves and seats stay open.
- **Helm and guns**: FleetShip.takeStation refuses a non-seat station without HELM (station 0) or GUNS. Seats stay anyone's.
- **Beds**: FleetServer.sleep refuses without SLEEP (the bed furniture goes through it).
- **Attacks pass through**: ShipStrikes.hull (moves and gunshots stopping at a hull) and ShipStrikes.Blow.may skip a ship that
  `passes` the user; FleetShot.hitShipOrBody lets a ball through its gunner's ship and the gunner's crew's.
- **Held in place**: FleetShip.held(level): a player's ship whose owner is away with no player aboard (on deck by their word or at a
  station). Her tick then furls her sails and lets go her anchor (she stops within a few ticks) and skips Whirlpools.carry. A crew
  member who comes aboard can weigh anchor and sail her.
- Refusals are silent: the mod shows no action-bar messages (owner-requests-5.6.9.md item 12); `refusal` keeps the words for the
  day a message is wanted.
- **CrewTests.aboard** pins the table; CrewTests.wiring pins every call site above.

## 3. NEXT

1. Whatever HexB1tDev says of the crew's ships. Open questions worth raising only if asked: whether outsiders should be kept out of
   a ship's ordinary stores too (today only PRIVATE lockers are locked), and whether crewmates should sail members' own ships (today
   yes; building there stays with the owner, captain and officers).
2. Whatever HexB1tDev says of 6.0.8 (whirlpools, storms, slower ships: next-ai-6.0.8.md section 3) and 6.0.7.
3. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3).
4. Request-quoting comments: rewrite as files are touched.

## 4. The tools

As in next-ai-6.0.8.md.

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
