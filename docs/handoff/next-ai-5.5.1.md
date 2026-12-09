# HexPiece: handoff at 5.5.1 (more ships at sea, passenger ships, beasts biting ships), then THE REST OF THE OWNER'S LIST (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.1; it holds everything of `claude/nice-bell-gam7qf`,
5.4.8). Fetch it first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English. Check the
runs with `gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- **docs/handoff/owner-requests-5.4.8.md: the owner's list, verbatim, item by item, with their additions of 2026-12-09 at its end**
  (the respawn point dropped for /hp board; the Ryou lag; the Gura logo; the renders rule).
- **docs/handoff/owner-requests-progression.md: the owner's NEXT list (the Progression, Masteries & Quest Overhaul, then the one /hp
  command), verbatim, with notes. After the current list, before the full review.**
- **docs/handoff/next-ai-5.5.0.md and next-ai-5.4.9.md (whole: what they made, their rules and questions; all of it stands).**
- docs/handoff/next-ai-5.4.8.md (whole: its section 3e is the next work), next-ai-5.4.7.md, next-ai-5.4.6.md, next-ai-5.4.5.md,
  next-ai-5.4.4.md (its reading list, its section 3b VILLAGE 2.0, its rules in section 7).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE OWNER, 2026-12-09 (Execution Efficiency Protocol):** maximum speed without compromising quality: work in parallel, batch, never
re-read what has not changed, reuse what exists, decide technical things yourself; never skip a feature, never a placeholder or a TODO,
never claim done unverified; targeted checks while building, a full validation at the end, no needless full rebuilds.

**THE RENDERS RULE (the owner, 2026-12-09):** "at the end of each to-do list article I insist I get a picture of whatever render is
possible (for new things, not bug fixes ...)". Every new thing (a model, an effect, a menu, an icon) ends with its renders SENT to the
owner (SendUserFile), besides judging them yourself.

**THE WEEKLY USAGE (the owner, 2026-12-08):** "at 99%, we're gonna call it a day ... When it reaches 99, a handoff is to be written, push
the final version that we got, and calling it a day." CLAUDE.md's usage rule says the same.

**THE WAKE-UPS:** as next-ai-5.4.4.md says (list_triggers first, then send_later 305 minutes, human_schedule, "HexPiece wake-up (every
5h05)", the same message). Start your own chain; an old session's chain lands in the old session.

**FIRST PERSON IS CANCELLED.**

**THE OWNER, 2026-12-09: NO OLD WORLDS.** "you dont have to worry about old worlds, theres no server anymore, no worlds to worry, work
freely". No compatibility with saves from earlier versions is needed: no migration code, no keeping old data's shapes, no "ships doubled
in old worlds kept" (the full review may remove such code: ProfileServer.migrate, old berths without owners, FURNITURE_VERSION readers,
the old kits' turning into pieces...).

**THE ORDER, FROM HERE:**
1. Check 5.5.1's runs are green (if not, fix that first).
2. The ships' lag (5.5.2: fleet/ShipDetail, in progress), then **THE OWNER'S HUD AND CONQUEROR LIST (2026-12-09, "Next on the
   to-do list"): docs/handoff/owner-requests-hud-conqueror.md, verbatim**: /hp haki on gone (Haki on after the welcome screen), the HUD
   overhaul (fruit green/pink with plants, style red with fists and swords), the keys (Z X C V B N M; G H J; R preset, hold R
   toggle; small grey key text), two bugs (an empty HUD; moves dead after eating a fruit), the Conqueror rework (G tap a 3D wind gust:
   stun 2 s and push the weaker; G hold no damage ever, better hits, shorter cooldowns, range by mastery, better effects).
   THE NAVY COMBAT (next-ai-5.2.7.md section 3) is DONE by the sea work (5.3.8 to 5.5.1: Marine ships of every size, gunned, firing on
   pirates' and wanted players' ships, closing to keep them in range, never near spawn, capped, gone when left). Then the ships' lag
   (docs/handoff/lag-deck-eye-wip-5.2.8.patch), the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch), crews
   (docs/handoff/crews-wip-5.1.4.patch: check what 5.4.2 gives the sea's ships first), the waiting questions (next-ai-5.4.9.md section 6
   and below).
3. **The owner's next list:** docs/handoff/owner-requests-progression.md (the Progression, Masteries & Quest Overhaul, then the one /hp:
   5.4.9 already rebuilt /hp, next-ai-5.4.9.md 1a; and, also last, the fruits' sea weakness only when FULLY under water).
4. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.0 | Village 2.0 | check (pushed just before 5.5.1) |
| 5.5.1 | more ships at sea, passing warships, passenger ships, sea beasts biting ships | this push: check |

## 1. What 5.5.1 made (items 1, 3, 4 of the list; release notes 5.5.1)

- fleet/SeaShips: BASE_CHANCE 0.22 (a ship every 4 to 5 minutes by an island with no stars), OPEN_SEA 0.6 (the open sea too:
  SeaShipsServer.tick no longer needs land near), MOST_AROUND 3; kind(roll, roll2, stars): CIVILIAN (CIVILIAN_SHARE 0.35, fewer with
  stars), PASSING (PASSING_SHARE 0.5 of the warships, fewer with stars), HUNTING; passengers(tier); civilianName.
- fleet/FleetShip.seaKind (never saved, as the sea's ships are not): a CIVILIAN ship's helm is always manned (no helmsman: she sails on),
  her crewTick skipped (her passengers are no crew of the sea's: their deaths never sink her), she takes no foe. SeaShipsServer.hostile:
  no one's foe is a passenger ship and she is no one's; a PASSING warship takes no player's ship for a foe (FleetShip.provokedBy keeps
  the one that fired on her). Pirate and Marine ships still war on sight.
- SeaShipsServer.launch(kind): a passenger ship: a sloop or a brig, every slot but her guns, a merchant's flag (fleet/SeaFlags.civilian:
  white, bands top and bottom, an anchor, every cell drawn so her sails' hull emblem never shows), plain canvas where her hull has it,
  a merchant's name; crew(): her passengers (npc/Civilian, PASSENGER_LOOKS, marked CREW, in her crew list: they go with her).
- npc/SeaBeast.land: a strike whose jaws are at a ship's hull (within reach, under her deck + 1) damages her (beast/BeastRules.hullBite:
  its bite, or its ram's or toss's, x HULL_SHARE 1.0) through FleetShip.damage, quietly (its bite the moment's sound).
- Tests: FleetTests (the odds, the kinds' shares, passengers, the hostility rules' code), BeastTests (hull bites).
- Render (judged, SENT): docs/images/passenger-ships-5.5.1.png (tools/sea_ship_preview.py --civilian: the four lesser hulls).

## 2. Defects I named and left

- A passenger ship's hull keeps her line's paint (a pirate brig's dark red under merchant sails).
- Passengers are townsfolk with no HexPieceStays: Minecraft may let one go when no player is near (as townsfolk ashore).
- Passengers stand about her deck (the deck's walking graph steers only crews to posts); they run from a fight as townsfolk do.
- Only the owner can see the new odds, the passing warships, a passenger ship and a beast biting a hull in game.
- next-ai-5.5.0.md section 2 and next-ai-5.4.9.md section 2 stand.

## 3. NEXT: the Navy combat (next-ai-5.2.7.md section 3), merged with the sea exploration already built.

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions:
44. (5.5.1) A ship every 4 to 5 minutes at sea with no stars: more, fewer? Default: as is.
45. (5.5.1) Pirates leave passenger ships alone (no raids on them). Should pirate ships raid passenger ships? Default: no.
