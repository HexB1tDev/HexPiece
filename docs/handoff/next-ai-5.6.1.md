# HexPiece: handoff at 5.6.1 (the owner's Progression list, phase 6: the timed world events), then the Kraken and the Red Dragon (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.6.1). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file: docs/handoff/next-ai-5.6.0.md and the handoffs it names (whole), docs/handoff/owner-requests-5.4.8.md (whole,
with its additions: **the owner's 2026-12-10 requests at its end: the new Phoenix model, the Kraken, the Red Dragon, and "we gotta
speed things up"**), docs/handoff/owner-requests-progression.md and docs/handoff/progression-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **Every standing rule of next-ai-5.5.3.md
stands.** THE OWNER ON SPEED (2026-12-10): "we're already at 67% usage ... we gotta speed things up now": push a version as soon as its
full local build passes; 5.6.0 went up carrying 5.5.8 and 5.5.9 inside it.

**THE ORDER, FROM HERE:**
1. Check 5.6.1's runs are green (if not, fix that first).
2. **The Kraken and the Red Dragon** (owner-requests-5.4.8.md, 2026-12-10; their GeckoLib packs in input/kraken and input/dragon):
   legendary bosses, rare (the Kraken at sea, never as a sea beast's spawn; the dragon only on islands), /hp kraken and /hp dragon,
   one-time quests; the Kraken's eight tentacles each with a health bar (slaps that break ships only after many; extra damage from
   cannon fire; fruit powers, explosions, blades, punches and kicks fell them), then the Kraken itself with a final bar; the dragon's
   fire breath, bite, flight with fire, wing slap, a leap away from anyone too close; each drops a mythical chest (great ores and
   foods, a guaranteed mythical fruit scroll: where a random mythical fruit lies). Flashy, light.
3. **The new Phoenix model** (input/phoenix/Marco_-_Phoenix_Rebuilt.blend, zstd-compressed Blender: tools/blend_read.py): the full
   form only, the same animations, look and transformation; the half form untouched.
4. The Progression list's phase 7 (the one /hp) and 8 (the sea weakness only fully under water), then the full review.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.7 | Progression phase 1 | green |
| 5.6.0 | Progression phases 2 to 5 (5.5.8 and 5.5.9 inside it) | check |
| 5.6.1 | Progression phase 6: the timed world events | this push: check |

## 1. What 5.6.1 made (release notes 5.6.1)

- **event/WorldEvent** (the eleven: title, about, where SEA/ISLAND/COAST/ANYWHERE, goal ALL/PIRATE/NOT_PIRATE/SIDES, defaults: least
  level, minutes, XP and emeralds of an average share, the top hand's prize; objective() and how(side) words) and **event/EventRules**
  (pure: gap, pick never the same twice, difficulty by hands and levels, tier, count and target by hands, atOnce, worth, hurt points,
  fighterKill, deed(e, deed, detail, count, side, there, dishes), bonus by goal, reward by share (0.4 to 2.5 of the average, x1.5
  success, +10% a crewmate up to 30%, under 10 points nothing), clock, compass).
- **server/WorldEvents**: the state in the overworld's saved data ("hexpiece_events": phase NONE/COMING/ON, serial, place, counts,
  points and names packed "uuid=value;...", rewards owed to the offline paid at login); the 1 s tick (announce, begin, run, finish);
  place() (SEA: 350 to 600 from a random online player, clear of every island by the seed's IslandField; ISLAND: the nearest island's
  middle, reach its radius + 80; COAST: 90 off its shore); foes spawned only within SPAWN_NEAR 176 of a player, tagged TAG with the
  serial, never saved, counted out after 10 s missing (they come again); hurt/died (LivingHurtEvent, LivingDeathEvent), shipHit and
  shipSunk (FleetShip.damage, founder), mendable/mended (FleetServer.repair: the rescue's ship, though the sea's own), dug
  (BuriedChest: the expedition's token), merchant/wares/bought (GalleyServer, SeaTalkServer); deed() from Quests.post; /hp event
  [name|stop] (start, stop).
- **fleet/FleetShip**: event (the serial, -1 none), adrift (held: sails in, anchored, no autopilot), sinking().
- **cooking/Galley**: WARES, ware(id), wares(serial) (fittings, stores, two furniture pieces, 3 catches, 3 grand dishes, MAP), prices,
  receipts; ui/GalleyView shows wares (icon, name, note, "Rare Goods", one at a time with no "Buy 5").
- **progress/ProgressConfig**: "events" (every_least/most_minutes, countdown_seconds, each event on/minutes/xp/emeralds/min_level).
- **network/S2CEvent** (68; PROTOCOL 56), **ui/EventInfo** (the client's copy, its words), **ui/EventHudView** (the card above the
  tracked quests: ui/QuestHudView.draw's new overload, client/QuestHud), **ui/QuestsView** (EVENTS section, eventRow, eventDetail).
- Tests: EventTests (1,439 checks). Render (judged, SENT): docs/images/world-events-5.6.1.png.

## 2. Defects I named and left

- Only the owner can see the events in game. The raiders' targets are townsfolk within 48 blocks of each raider; an island without a
  village gives them none (they fight whoever is near).
- The merchant fleet's wares show magenta in the offline preview (it has no item textures); the game draws them.
- next-ai-5.6.0.md section 2 and before stand.

## 3. NEXT: the Kraken and the Red Dragon (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions 44 to 49 (next-ai-5.5.3.md), 50 and 51
(next-ai-5.5.4.md), 52 to 54 (next-ai-5.5.5.md, repeated here), and:
55. (5.5.7) The attributes' strengths (Vitality +2 health a point; the most each gives: Endurance half the damage, Combat double,
    Fruit +80%, Visual +25% dodge, Conqueror's +60% range and +80% stun) and the XP curve (6,500 to level 25, 5.7 million to 350).
    Stronger, weaker? Default: as is (all in config/hexpiece-progression.json).
56. (5.5.7) N needs 40 Fruit points (the owner named Z X C V B and the Awakening only). Default: 40.
57. (5.5.8) Quest rewards pay emeralds as the money (the mod's shops take emeralds). Berries instead? Default: emeralds.
58. (5.5.9) New players have no Haki until the level-25 chain is done (the Progression list), though 5.5.2 put Haki on at the welcome
    screen. Keep the quests' rule? Default: yes. And the chains' stages (fighters, officers, captains, sea beasts, Shanks): harder,
    easier? Default: as is.
52. (5.5.5) A crew is one side only (pirates with pirates, Marines with Marines). Mixed crews? Default: one side.
53. (5.5.5) Crewmates can never hurt one another, nor each other's ships, and the Conqueror's Haki passes them by (no sparring). A
    sparring switch? Default: as is.
54. (5.5.5) Crews are run from a fourth page of the log (P). The owner's Progression list makes P two tabs (Masteries, Quests): the crew
    page moves to a third tab there, or to the ship's hammer? Default: a third tab.
