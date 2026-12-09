# HexPiece: handoff at 5.4.8 (the owner's list, part one), then THE REST OF THE OWNER'S LIST (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. Fetch it first: it is the newest. Push to the branch your session
names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.

Read with this file:
- **docs/handoff/owner-requests-5.4.8.md: the owner's newest list, verbatim, item by item.** It is the work now.
- docs/handoff/next-ai-5.4.7.md (whole), docs/handoff/next-ai-5.4.6.md (whole), docs/handoff/next-ai-5.4.5.md (whole).
- docs/handoff/next-ai-5.4.4.md (whole: its reading list, the wake-ups, the personality, its section 3b VILLAGE 2.0, its rules in
  section 7).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WEEKLY USAGE (the owner, 2026-12-08):** "at 99%, we're gonna call it a day ... When it reaches 99, a handoff is to be written, push
the final version that we got, and calling it a day." CLAUDE.md's usage rule says the same: at 99% of the WEEKLY usage, stop at once,
write the handoff and next-prompt, commit, push.

**THE WAKE-UPS:** as next-ai-5.4.4.md says (list_triggers first, then send_later 305 minutes, human_schedule, "HexPiece wake-up (every
5h05)", the same message). Start your own chain; an old session's chain lands in the old session.

**FIRST PERSON IS CANCELLED.**

**THE ORDER, FROM HERE** (the owner's list, owner-requests-5.4.8.md; the owner: "these are just the changes that have to be, like,
done"):
1. Check 5.4.8's runs are green (if not, fix that first).
2. **The ship as the player's one base** (items 6, 7, 8; the owner: "we have to be careful with this ... We need to be very careful how
   we're going to approach this"). See section 3a.
3. **The boarding rope** (item 9). Section 3b.
3a. **Armament/Ryou lag and Ryou's speed boost** (items 15, 16, the owner 2026-12-09: "check WHY armament haki (tested with only ryou)
   causes a ton of lag whenever it's turned on + Ryou no longer will give a speed boost"): find the cause, fix it, remove the boost.
4. **Robbing townsfolk** (item 10). Section 3c.
5. **VILLAGE 2.0** (item 14; next-ai-5.4.4.md section 3b, the research below in section 3d).
6. **More ships at sea:** pirates more often and some just passing by, civilian passenger ships, sea beasts that attack ships (items 1,
   3, 4; the owner: "after you're done with the villages, try to incorporate civilian ships"). Section 3e.
7. Then the Navy combat, the ships' lag, the hull collection, crews, the waiting questions (section 6), as next-ai-5.4.4.md says.
8. **THE OWNER'S NEXT LIST (2026-12-09), after all the above:** the Progression, Masteries & Quest Overhaul (the P menu's Masteries
   and Quests tabs, eight attributes, progression/daily/event/faction/long-term quests), then the one /hp command (/hp and /hexpiece
   erased). Verbatim in **docs/handoff/owner-requests-progression.md**, with notes. The owner: "this is a to-do list for after the
   current one".
9. Finally the full review, as next-ai-5.4.4.md says (last, so it reviews everything once).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.4.7 | Cooking in the World Living: the owner's 500 seafood foods, fishing, recipes, the cookbook, the village cook | green |
| 5.4.8 | The owner's list, part one: the Soul fruit's empty hand, treasure maps you can follow, bigger and slower sea beasts with a catch and no camping, a player's ship immortal while they are offline and found again on login, fruits never hurt players' ships, 50 new homie conversations | this push: check |

## 1. What 5.4.8 made (items 1, 2, 5, 11, 12, 13 of the list; release notes 5.4.8)

- **Item 11, the Soul fruit's empty hand.**
  - The cause, found in the original jar: com.hexhaki.fruit.client.FruitKeys.interact cancels the use key in fruit mode when the main
    hand is EMPTY and sends its own C2SFruit click, so no block click ever reached the server.
  - That click arrives as the Soru kit's use (server/SoruKit.action kind 3, server/SoruMoves.barrage). barrage now asks
    homieGesture(player), which returns the block in reach (4.5 blocks, 5 in creative) or null, and calls
    BlockHomieServer.infuse(player, pos): the same checks and the same homie as the block-click path (infuse(RightClickBlock), kept for
    a hand holding something).
  - HomieTalkTests proves the wiring.
- **Item 12, the treasure map** (ui/TreasureMapView):
  - frame() opens the chart to hold the reader and the island both, up to FARTHEST (4,000 blocks across); past that the island sits by
    the far edge.
  - side() says where the X lies from the reader's facing.
  - The reader's arrow carries a "You" tag; a dotted line runs from them to the X; the island is ringed in red when under RINGED pixels.
  - Under the chart: "Go east: 2,738 blocks" in the reader's blue, "The X is behind you.", then "Buried a few blocks deep."
  - Previews: tools/preview/UiPreview treasure, the new treasure-owner, treasure-owner-small and treasure-farthest shots. Judged; the
    owner's own case reads clearly.
- **Items 1 (part) and the beasts' pace** (beast/BeastKind):
  - SIZE 1.4: the renderer scales the model about its feet. The body's boxes (npc/SeaBeast.placeParts, world()), the part sizes,
    length, waterline(), boxWidth()/boxHeight() all scale with it. under() grows by the extra height.
  - PACE 0.55 on roam, hunt and flee.
  - Drops: npc/BeastSpoils (5 to 10 Catch fish, 1 to 4 dishes, the Lord double, Looting a fish a level), put at the surface over it
    (SeaBeast.m_7472_).
  - No camping: SeaBeast.camped. After BeastRules.CAMP_TICKS (240) hunting prey that stays aboard a ship, it gives up, dives, swims off
    the other way and leaves everyone aboard ships be for ALOOF_TICKS (2400). wanted() checks it.
  - BeastTests cover size, pace and spoils.
  - Not done: beasts attacking ships themselves (item 1's "They should attack ships"): section 3e.
- **Item 2, fruit damage on ships.**
  - server/ShipStrikes.Blow.may now spares EVERY player's ship (owner != null). The sea's own ships still take ShipBlows.share.
  - ShipStrikes.hull is unchanged: another player's hull still stops a flying move as a wall, but its blow then spares her.
- **Item 5, logging out aboard.**
  - fleet/FleetShip.immortal(): a ship whose owner is not on the server takes nothing. It is checked in damage() (balls, explosions,
    fruits, beasts, everything goes through it) and founder().
  - server/ShipBerths (saved data "hexpiece_ship_berths" in the overworld): every player ship's last level, origin and heading, noted
    every 40 ticks when she moved; struck off when she starts to sink.
  - fleet/FleetServer.broughtBack (from loggedIn): a returning player whose place on deck is more than 6 blocks from them is teleported
    to it, worked out from where the ship is now (loaded) or was last noted. The client's S2CFleetPlace then sets them on deck as
    before (it waits 200 ticks for her).
- **Item 13, the homies' talk** (soru/HomieTalk, server/HomieTalkServer):
  - 20 new idle EXCHANGES: the parent's strength, the progress, the moves together, their squabbles.
  - AFTER: 20 talk-overs after the Maser Cannon, Heavenly Fire, Heavenly Feuer Blitz, Ikoku, a soul taken and Zeus's storm, at
    AFTER_CHANCE 0.4 when the moment is answered.
  - HAKI: 10 talks about the parent's Conqueror's Haki, only when ConquerorAura.conqueror(player), 3 in 10 idle exchanges. Two of them
    are without Napoleon, so a player without him hears them too.

## 2. Defects I named and left

- Only the owner can see it in the game: the empty-hand infusion in play, the map's look in the real font, the beasts' new size in the
  sea, the login on a moved ship.
- The bigger beasts need deeper water to roam (under() + 2 blocks: about 12 for the Lord, 17 for the others). In shallow seas they are
  rarer. If the owner sees none, lower BeastKind.SIZE's effect on under() first.
- A returning player whose ship is in another dimension is left where they were (ShipBerths keeps one level a ship).
- The beasts do not yet attack ships themselves (only the players aboard): section 3e.
- next-ai-5.4.4.md section 2, next-ai-5.4.6.md section 2 and next-ai-5.4.7.md section 2 stand.

## 3. NEXT: the rest of the owner's list (owner-requests-5.4.8.md)

### 3a. The ship as the player's one base (items 6, 7, 8)

The owner: "the player's spawn point should always be the bed of the ship. As soon as you make a ship, it becomes your spawn point ...
until it's sunk ... the player will be capped at one ship per player. Please double check also that the ships are able to be upgraded to
the bigger version safely. And be careful with the interactions of the ship with other entities."

- **Read first:** fleet/Beds, the respawn code in fleet/FleetServer.respawned and client/fleet/FleetClient's bed placing
  (st.bedShip, Beds.nearest), the shipyard's making and upgrading (fleet/Shipyard, fleet/Shipwright, server/ShipyardServer), and how a
  ship is owned (FleetShip.owner).
- **The respawn:** a player's respawn is their ship's bed while she is afloat:
  - on PlayerRespawnEvent, bring them to her bed the way loggedIn does (ShipBerths finds her when unloaded);
  - when she sinks, the spawn falls back to Minecraft's own;
  - never leave a player in the void or the sea if she is gone.
- **One ship each:** the shipyard refuses a second (server/ShipwrightServer.buy, before pay); a test proves it. Ships already doubled in
  old worlds: keep both, refuse new ones.
  - The owner's ships can be found through server/ShipBerths: add the owner's id to its Berth.
  - Beware a stale berth: a ship removed without sinking (a command, another mod) would block a new purchase forever. Clear a berth
    whose chunk is loaded with no such ship in it, and give an operator command to free a player's slot.
- **The upgrade:** check every stored item, every chest's contents and every crew member carries over when a ship is upgraded. Write a
  test over the upgrade's own code. Losing stores is the owner's worst case.
- **Other creatures:** check mobs standing on her, beasts (camped, 5.4.8), crews, and items dropped on deck. The owner: "No glitches,
  no mobs flying on top of the ship."

### 3b. The boarding rope (item 9)

The owner: "a ladder or something to climb into the ship ... if he's a fruit user, like getting into the ship is going to be really
frustrating ... a rope that it serves as the grappling hook only for the ship ... like the harpoon for the catching crates".

- Model it on the crate spear (fleet/CrateSpearItem, fleet/CrateHook, fleet/SpearArt): thrown at a hull, it hooks the rail and pulls the
  player up onto the deck. Decks.aboard and DeckMover place them on her deck the moment they are over it.
- Only ships take it. A fruit user out of the water climbs without touching the sea.

### 3c. Robbing townsfolk (item 10)

The owner:
- "The rob dialogue is pretty flat, and they don't really give you anything. After robbing an NPC once ... you shouldn't be able to
  rob them again."
- "There should also be chances of the NPC running away to call a marine if anyone is nearby, or them fighting back if the player
  isn't, like, a big pirate ... if the pirate is like an emperor ... with a big bounty, then they shouldn't."
- "As a marine, you shouldn't be able to rob people, but you should be able to gain ... ores by sinking pirate ships."

- Read npc/SeaTalk and server/SeaTalkServer. There is no ROB choice: the robbery is Choice.INSULT, which SeaTalk.options words
  "Hand over your valuables." when a pirate speaks to a townsperson (Marines already never see it). Read its answer and Effect in
  SeaTalk.answer, the bounty (wanted/), and the factions (Faction, Alignment).
- A robbed mark goes in the NPC's own saved data: one robbery each.
- Loot by the NPC's trade: a cook's dishes, a shipwright's planks, emeralds, the seafood. Many lines of their own.
- Their answer by the robber's bounty:
  - an Emperor's bounty: they hand it over shaking;
  - a small one: a chance they fight (Civilian has a fighting side?), or run to the nearest Marine within reach and bring him.
- Marines: the ROB choice is never shown. Sinking a pirate ship (FleetShip.natural, the pirates' side) pays the Marine who sank her in
  ores (iron, gold, diamonds by her size) into their pack, or at their feet.

### 3d. VILLAGE 2.0 (item 14): the research so far

next-ai-5.4.4.md section 3b, whole, and this:

- **Fisherman's Coast** (github.com/MeherBenSalem/the-fisherman-house, Apache-2.0 with a NOTICE, NightBeam Studio 2026).
  - A public repository: `GIT_LFS_SKIP_SMUDGE=1 git clone --depth 1 https://github.com/MeherBenSalem/the-fisherman-house` works
    through the session's proxy (add_repo answers "read_available"). Its LICENSE and NOTICE come with it.
  - The 1.20.1 structures (1.20.1/common/src/main/resources/data/fisherman_house/structures/), read with a full NBT reader (the
    repository's tools/village_build.py reader lacks INT_ARRAY; tags 7, 11 and 12 are needed):

    | file | size | DataVersion | notes |
    |---|---|---|---|
    | cottage | 42x22x27 | 3465 | the fisherman's house on dry ground: use this one |
    | fisherman_house | 42x14x27 | **3955 (1.21)** | the same house standing in 4,200 water blocks: do not use (a 1.21 file in 1.20.1) |
    | harbour_pier | 14x26x39 | 3465 | stands in water: only at a shore |
    | lighthouse | 21x38x13 | 3465 | cobblestone, white and red concrete |
    | river_boathouse | 9x17x19 | 3465 | |
    | stilt_shack | 11x19x17 | 3465 | mangrove |
    | ice_fishing_camp | 15x33x13 | 3465 | ice: not for the islands |
    | sunken_trawler | 13x10x28 | 3465 | under water, drowned: not for a village |

  - Swap or strip their own blocks: fisherman_house:crab_pot (barrel or composter) and fisherman_house:fishing_net (cobweb or
    string).
  - Strip their entities: villagers (our NPCs instead), boats, paintings, item frames.
  - The cottage's 78 signs and 15 barrels: check what is written on the signs before shipping.
- **Repurposed Structures** (github.com/TelepathicGrunt/RepurposedStructures, LGPL-3.0, branch 1.20.1-MDG, public: clone the same way)
  for the streets and houses of a jigsaw village. Ship its licence.
- Our own tavern (a bar) and the cook's kitchen: build them with tools/village_build.py (our own work).
- **Placement:**
  - our sea_village is a jigsaw of size 1 (worldgen/structure/sea_village.json, template_pool village/start);
  - the islands are world/IslandField's;
  - the owner: "Never on the water, always on islands ... Doesn't matter the biome": check the whole footprint is dry land, not the
    biome tag.
- **Inhabited:** our townsfolk spawn round players (server/CivilianSpawner); give each village its own people, the cook in the kitchen
  and pirates in the bar.

### 3e. More ships at sea (items 1, 3, 4)

- The sea's own ships (5.3.8, fleet/SeaShips): spawn them more often (the owner: "not ... one every 5 minutes, just there should be more
  of a thing"). Some just sail past (no target), not all hunting the player.
- **Civilian passenger ships:** the sea's ship with townsfolk aboard and no guns. Rob them (3c) or sink them. Common. Gone when the
  player is far off (as the sea's ships already vanish: FleetShip.vanish).
- **The beasts attack ships:** a beast near a ship bites her hull (FleetShip.damage, so an offline owner's ship stays immortal). The
  owner: "fruit damage affects ships, just not player-owned ships. But damage is reduced".

## 4. THE STANDING RULE (copy into every handoff)

The owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every handoff". Every weapon comes
with a category, made with its category's animations:
- **Katana:** as the katanas are now.
- **Saber:** more aggressive than the katanas; idle and draw as they are (Gryphon).
- **Mace** (renamed Kanabo in 5.0.6): right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach,
  ragdolling hits, slow to cock, fast swing.
- **Yoru:** Yoru alone, the strongest blade ever.
- **Gun:** one-handed, badass pose, one bullet a shot, reload one bullet into the barrel, the owner's bullet model. Haki on: pure black,
  faster bullets through up to 10 blocks. Relaxed lowered poses, spun on the hand, a running animation. 4.9.4: a long gun (the Marine
  Longarm) is held in both hands with its own clips (gun/GunRules.Spec per gun).

Napoleon's blade is a KANABO (the owner's spec), coated with Haki like every blade (the owner: "blade gets also coated with haki,
remember that"). From 5.3.3, he is always slow ("because it's a big sword"), and he is never droppable or storable. From 5.3.7 his hits
show no picture: Minecraft's own damage only.

## 5. POINT ONE AND THE SOUND RULE (never drop them, pass them on)

**POINT ONE:**
- Every fruit is made in the style of the Light, Gura and Magma fruits: 3D meshes and clips without the head or unused limbs. (The
  first-person hand moves are suspended: the owner dropped first person.)
- With the Conqueror's Haki and Ryou on, every move of every fruit throws the Conqueror's lightning, out of its end explosion when it
  has one.
- There is ONE Haki lightning in the game, the Conqueror's release's: 3D tubes with needle tips. A bolt between two points is
  ConquerorStorm.between. Never add another lightning look.
- Fruit sounds are Minecraft's own, except explosions and Haki (CC0 from the web), and except the owner's recordings, which win
  wherever they fit.
- The Conqueror's Haki colour is the player's WILL's (CLAUDE.md).

**THE SOUND RULE:**
- One sound a moment, never two or more stacked (Haki sounds go through haki/LightningGate). (5.4.0: a blow on a hull is quiet; 5.4.2:
  her sails come in quietly when her helmsman falls, his fall is the moment's sound; 5.4.3: a sinking ship's chests splash quietly, a
  spear landing on a chest bites without a splash, a broken spear's break is the catch's sound.)
- The owner's recordings replace the old sounds wherever they fit, and the old layers are removed.
- Nothing too quiet: measure loudness.
- **A sound on a release must never sit in a tick 0**: the let-go's packet lands between ticks.

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

1 to 29 as next-ai-5.4.5.md section 6 lists them (8 answered), 30 to 33 as next-ai-5.4.6.md section 6, 34 to 37 as next-ai-5.4.7.md
section 6. Then:
38. (5.4.8) The sea beasts at 1.4 times the pack's size and 0.55 of its speed: bigger still, or slower? Default: as they are.
39. (5.4.8) A beast gives up on prey aboard a ship after 12 seconds and leaves ships alone 2 minutes. Longer, shorter? Default: as they
    are.
40. (5.4.8) Fruits now spare every player's ship, not only the user's own (the owner's words: "just not player-owned ships"). Should
    players at war still sink each other's ships with fruits? Default: no.

## 7. The rules that matter most

next-ai-5.4.4.md section 7, next-ai-5.4.6.md section 7 and next-ai-5.4.7.md section 7, all of them, plus:
- (5.4.8) Every harm to a ship goes through FleetShip.damage (or founder): keep it that way, so FleetShip.immortal() covers everything.
  Never take a ship's health down anywhere else.
- (5.4.8) A Minecraft type the stubs lack a method for (CompoundTag has no getAllKeys in stubs/): use what the stub has (ShipBerths
  keeps "n" and "b0".."bN") or add the method to the stub and prove it (tools/srg_shapes.py).
- (5.4.8) The original's fruit keys take an empty hand's clicks in fruit mode (FruitKeys.interact): a fruit's empty-hand gesture comes
  as the kit's action, never as a block or item event.
