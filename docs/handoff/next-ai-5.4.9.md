# HexPiece: handoff at 5.4.9 (the ship as the player's base, the Boarding Hook, robberies, the Ryou lag, the Gura logo), then THE REST OF THE OWNER'S LIST (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.4.9; it holds everything of `claude/nice-bell-gam7qf`,
5.4.8). Fetch it first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English. Check the
runs with `gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- **docs/handoff/owner-requests-5.4.8.md: the owner's list, verbatim, item by item, with their additions of 2026-12-09 at its end**
  (the respawn point dropped for /hp board; the Ryou lag; the Gura logo; the renders rule).
- **docs/handoff/owner-requests-progression.md: the owner's NEXT list (the Progression, Masteries & Quest Overhaul, then the one /hp
  command), verbatim, with notes. After the current list, before the full review.**
- docs/handoff/next-ai-5.4.8.md (whole: its sections 3d and 3e are the next work), next-ai-5.4.7.md, next-ai-5.4.6.md, next-ai-5.4.5.md,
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

**THE ORDER, FROM HERE:**
1. Check 5.4.9's runs are green (if not, fix that first).
2. **VILLAGE 2.0** (item 14; next-ai-5.4.8.md section 3d below, next-ai-5.4.4.md section 3b).
3. **More ships at sea** (items 1, 3, 4): pirates more often and some passing by, civilian passenger ships (robbable: npc/Robbery has the
   rules), sea beasts attacking ships (section 3e of next-ai-5.4.8.md).
4. Then the Navy combat, the ships' lag, the hull collection, crews, the waiting questions (section 6), as next-ai-5.4.4.md says.
5. **The owner's next list:** docs/handoff/owner-requests-progression.md (the Progression, Masteries & Quest Overhaul, then the one /hp:
   note that 5.4.9 already rebuilt /hp, see 1a; and, also last, the fruits' sea weakness only when FULLY under water).
6. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.4.8 | the owner's list, part one (empty-hand Soul, treasure maps, beasts, offline ships, homie talk) | green |
| 5.4.9 | /hp board, one ship each, safe upgrades, the Boarding Hook, robberies and the Navy's pay, the Ryou lag and speed, the Gura logo | this push: check |

## 1. What 5.4.9 made (items 6 to 10, 15 to 17 of the list; release notes 5.4.9)

### 1a. /hp board and the /hp command (the owner: "respawn point idea is removed and will be instead a command /hp board")
- The original registered /hp and /hexpiece with one op-only tree (com.hexhaki.command.HakiCommands.root, requires level 2). PiecePatch
  now TRAMPOLINES HakiCommands.register to server/PieceCommands.original (the original's /hexpiece alone) and WIDENS root. /hp is
  server/PieceCommands.hp: the root open to all, `board` open to all, every one of the original's /hp children copied under it closed to
  operators (gated: the node's command and children, its requirement and OPERATOR's), the original's "board on|off" (its HUD board)
  under our board for operators, and `ship forget <player>` (operators). Brigadier's node API is in stubs and verify/api-allowlist.txt
  ([lib], proven from Mojang/brigadier's sources).
- server/ShipBoard.board: refused asleep or hurt by a creature within 5 s (LivingEntity.getLastHurtByMob, kept 100 ticks; creative
  exempt); a loaded ship of theirs in any level (nearest in their level first) -> teleported (ServerPlayer.teleportTo(level, ...)) to
  FleetServer.deckSpot (her walking graph's floor nearest her helm) and S2CFleetPlace; unloaded -> to where ShipBerths last noted her,
  PENDING until her entity appears (then set where her fitted decks have room), else after WAIT 160 ticks she is struck off and the
  player sent back (S2CFleetPlace.NONE cancels the client's hold first).
- server/ShipBerths keeps each berth's owner, hull id and game time now, successors of traded-up hulls, and strikes off a ship KILLED or
  DISCARDED (EntityLeaveLevelEvent). owned(server, owner), forgetOwner, now(server, id) (the successor chain).
- The respawn point was CANCELLED by the owner: respawn stays Minecraft's own.

### 1b. One ship each (item 7)
- ShipBoard.oneShipBlocked(player): null in creative; else a loaded ship of theirs afloat anywhere, or a berth of theirs in a level the
  server has: "One ship per captain: your X is still afloat" (Shipwright.oneShip). Checked at the shipwright's counter (shown as each
  starter's reason, and again in buy before paying) and by a deed (FleetItem). Old worlds' doubled ships kept.

### 1c. Upgrades proven safe (item 8)
- fleet/Shipwright.carry: the one plan ShipyardServer.upgrade follows (kept slots by name and kind, returned slots, furniture moves by
  Dockyard.moved, furniture back). FleetTests.upgradeKeepsAll proves it on every line, fully fitted and furnished: every slot kept xor
  returned, every piece moved xor returned, no two pieces on one place, no piece on a kept slot's name, the bigger hull takes all.
- Fixed: the ship's `recovered` (furniture kept for her owner) was lost on an upgrade: carried now. A locker made smaller dropped its
  overflow: kept in `recovered` now. Everyone aboard is set at deckSpot on the new hull, players with S2CFleetPlace. ShipBerths.succeed
  and FleetServer.loggedIn follow a traded-up hull (her helm's spot, as the old deck's place is not hers).

### 1d. The Boarding Hook (item 9)
- fleet/Boarding (pure): hit (her hull or her deck within BAND_ABOVE), landing (her walking graph's nearest floor on her weather deck
  or a raised one, proven open by running the very pull through her movement collision from over her rail and four starts round it:
  rails stand RAIL_HEAD higher to a mover than DeckSolver.penetration sees), over (off her side, CLEAR over the landing's deck), pull
  (RISING to over her rail, IN across at that height to above the landing, DOWN onto it, THERE), waypoint.
- fleet/BoardingHook (the entity, CrateHook's pattern: OWNER, SHIP, STATE, the bite and landing as float bits in int data), fleet/
  BoardingHookItem (hexhaki:fleet_boarding_hook, 96 uses, recipe 4 iron + 2 string), fleet/HookArt (the 3D grapnel mesh, SpearArt's
  way), client/fleet/BoardingHookRenderer, client/fleet/BoardingClient (the local player's pull, before they move: smooth, through
  the same collision as walking; gives up when no nearer for 15 ticks). Icon: tools/kit_icons.py "boarding_hook".
- FleetTests.boarding: every hull, 5 throws (both sides amidships, the quarter, both ends) from the water's edge: bites, lands on a deck,
  never inside her, never below the sea's surface, rises first, stands on her deck after. Two misses checked.

### 1e. Robberies (item 10)
- npc/Robbery (pure): outcome (ALREADY once tried; SHAKING from band DARE_NOT 4, Emperor of the Sea; else FIGHT / FETCH (a Marine within
  40) / HAND_OVER by temper, fewer as the bounty grows), loot by trade (Minecraft's things and the owner's seafood), 100 lines (5 outcomes
  x 5 tempers x 4) plus the report and the Marine's answer. SeaTalk.Choice.ROB (appended), offered to a pirate before a townsperson only;
  the insult is just an insult again.
- server/RobberyServer.rob (SeaTalkServer.heard sends ROB there): the townsperson's saved "HexPieceRobbedBy" (one try each), regard
  INSULT x 2, WantedRules.Crime.ROBBED_TOWNSFOLK (appended), loot into the pack, the last words page. npc/Civilian.brawl (punches
  CivilianRules.PUNCH, fights on until under BRAWL_HURT of its health) and Civilian.fetch (runs to the Marine, reports over its head, the
  Marine answers and SeaFighter.grudge-s the robber).
- server/NavyPay.sunk (FleetShip.damage, as she goes down): a Marine whose blow sinks a pirate ship of the sea's is paid
  SeaShips.navyPay(tier) in iron, gold and diamonds.
- TalkTests.robbery covers the rules, loot and pay; TalkTests.everyVoice hears every robbery line in every civilian temper.

### 1f. The Ryou lag and speed (items 15, 16)
- The original's HakiServerController.applyHakiMovement re-adds its Haki effects EVERY tick (Ryou: speed 2, resistance, jump, fire
  resistance; Armament: speed, resistance; each 8 ticks): every re-add re-applies attribute modifiers, sends the effect packet and runs
  the effects advancement trigger. PiecePatch VIRTUAL_REDIRECTS sends its 6 addEffect calls to RyouServer.hakiEffect: given again only
  when the one held has EFFECT_REFRESH (2) ticks or fewer left, and no speed while acocOn (Ryou).
- client/haki/HakiSkin read the skin back from the graphics card on every check (1, 2, 5, 12 s, then every 60 s, and at every turn-on
  past a check's time): READ_CHECKS 4, later checks compare the texture object only.
- NOT PROFILED on the owner's device (impossible here): if it still lags, ask what they see (FPS, stutter, rubber-banding).

### 1g. The Gura Gura logo (item 17)
- tools/gura_icon.py (input/gura/GuraGura2d.zip, sha256 pinned) -> src/main/logos/gura_gura_no_mi.png (64 px); build.py
  OWNER_LOGO_FILES puts it in place of the original's icon (and allows that change).

## 2. Defects I named and left

- Only the owner can see it in game: /hp board's teleport and hold, the hook's throw and pull (BoardingClient sets the local player's
  movement), the townsfolk's brawl and run for a Marine, the lag fix's effect.
- The Gura logo at slot size: the fruit sits a little small (the owner's art's tremor waves fill the frame's edges).
- The hook icon at 16 px: its eye is tight, the rope through it reads busy.
- The caught hook is drawn at BoardingHook.RAIL_SIT (0.55 over her deck) and 0.3 inboard (BoardingHookRenderer.INBOARD), rolled so two
  prongs hang toward the rope: on the sloop its prongs ride a little over her deck instead of gripping her rail's inner face; her
  rails' heights differ by hull (a height per hull from her rail solids would fit each). Renders: docs/images/boarding-hook-5.4.9.png
  (tools/crate_preview.py --hook), docs/images/boarding-hook-icon-5.4.9.png, docs/images/gura-logo-5.4.9.png; all three SENT to the
  owner.
- A fruit user pulled out of the water: the original's sea check may still drag them; untested.
- A robbed townsperson that despawns (townsfolk go when no one is near) forgets; a new one can be robbed.
- next-ai-5.4.4.md section 2, next-ai-5.4.6.md section 2, next-ai-5.4.7.md section 2 and next-ai-5.4.8.md section 2 stand.

## 3. NEXT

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

### 3d+. Village 2.0: what 5.4.9's session found (on top of the above)

- Fisherman's Coast, read whole (a reader with INT_ARRAY/LONG_ARRAY): cottage [42,22,27] (1 crab pot; 4 boats, a villager, 6
  paintings, 3 item frames), harbour_pier [14,26,39] (5 crab pots, 25 fishing nets; its signs "BAIT & TACKLE", "~ harbour ~"),
  lighthouse [21,38,13], river_boathouse [9,17,19], stilt_shack [11,19,17] (all DataVersion 3465); fisherman_house is 3955 (1.21) and
  stands in 4,200 water: not used; ice_fishing_camp (ice) and sunken_trawler (under water) not for villages.
- Repurposed Structures 1.20.1-MDG (`git clone --depth 1 --filter=blob:none --sparse -b 1.20.1-MDG`, files under
  common/src/main/resources/data/repurposed_structures/): 14 village sets. The "ocean" set is an UNDERWATER village (drowned in it):
  not used ("never on the water"). The oak set (110 files: town_centers, streets, houses incl. fisher_cottage_1, decor, terminators)
  is the plan's streets and houses; its jigsaw pools under worldgen/template_pool/villages/oak/ (renamed into hexhaki's namespace).
- Dry ground, any biome: treasure/TreasureRules already tests a column dry without a chunk (IslandField.field >= DRY and
  RiverField.field >= CLEAR_OF_RIVER, the level's seed). A village's whole footprint can be tested the same way before it is placed:
  a mixin on the structure's generation point (Structure.findValidGenerationPoint, its SRG names to prove) that drops hexhaki:sea_village
  where any sample of its footprint is not dry; its biome tag then opened to every land biome (#minecraft:is_overworld; the test, not
  the biome, keeps it off the sea).

### 3e. More ships at sea (items 1, 3, 4)

- The sea's own ships (5.3.8, fleet/SeaShips): spawn them more often (the owner: "not ... one every 5 minutes, just there should be more
  of a thing"). Some just sail past (no target), not all hunting the player.
- **Civilian passenger ships:** the sea's ship with townsfolk aboard and no guns. Rob them (3c) or sink them. Common. Gone when the
  player is far off (as the sea's ships already vanish: FleetShip.vanish).
- **The beasts attack ships:** a beast near a ship bites her hull (FleetShip.damage, so an offline owner's ship stays immortal). The
  owner: "fruit damage affects ships, just not player-owned ships. But damage is reduced".

### 3d+. Village 2.0: what 5.4.9's session found (on top of the above)

- Fisherman's Coast, read whole (a reader with INT_ARRAY/LONG_ARRAY): cottage [42,22,27] (1 crab pot; 4 boats, a villager, 6
  paintings, 3 item frames), harbour_pier [14,26,39] (5 crab pots, 25 fishing nets; its signs "BAIT & TACKLE", "~ harbour ~"),
  lighthouse [21,38,13], river_boathouse [9,17,19], stilt_shack [11,19,17] (all DataVersion 3465); fisherman_house is 3955 (1.21) and
  stands in 4,200 water: not used; ice_fishing_camp (ice) and sunken_trawler (under water) not for villages.
- Repurposed Structures 1.20.1-MDG (`git clone --depth 1 --filter=blob:none --sparse -b 1.20.1-MDG`, files under
  common/src/main/resources/data/repurposed_structures/): 14 village sets. The "ocean" set is an UNDERWATER village (drowned in it):
  not used ("never on the water"). The oak set (110 files: town_centers, streets, houses incl. fisher_cottage_1, decor, terminators)
  is the plan's streets and houses; its jigsaw pools under worldgen/template_pool/villages/oak/ (renamed into hexhaki's namespace).
- Dry ground, any biome: treasure/TreasureRules already tests a column dry without a chunk (IslandField.field >= DRY and
  RiverField.field >= CLEAR_OF_RIVER, the level's seed). A village's whole footprint can be tested the same way before it is placed:
  a mixin on the structure's generation point (Structure.findValidGenerationPoint, its SRG names to prove) that drops hexhaki:sea_village
  where any sample of its footprint is not dry; its biome tag then opened to every land biome (#minecraft:is_overworld; the test, not
  the biome, keeps it off the sea).

### 3e. More ships at sea (items 1, 3, 4)

As next-ai-5.4.8.md section 3e. A civilian passenger ship's townsfolk are robbable by npc/Robbery's rules.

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
41. (5.4.9) /hp board is refused within 5 s of being hurt by a creature (no escape from a fight). Keep it? Default: yes.
42. (5.4.9) One ship each was asked with the respawn point, which is dropped. Keep the cap? Default: yes (it keeps "their ship" one).
43. (5.4.9) A pirate gets one robbery try at each townsperson, success or not. Default: as is.

## 7. The rules that matter most

next-ai-5.4.4.md section 7, next-ai-5.4.6.md section 7 and next-ai-5.4.7.md section 7, all of them, plus:
- (5.4.8) Every harm to a ship goes through FleetShip.damage (or founder): keep it that way, so FleetShip.immortal() covers everything.
  Never take a ship's health down anywhere else.
- (5.4.8) A Minecraft type the stubs lack a method for (CompoundTag has no getAllKeys in stubs/): use what the stub has (ShipBerths
  keeps "n" and "b0".."bN") or add the method to the stub and prove it (tools/srg_shapes.py).
- (5.4.8) The original's fruit keys take an empty hand's clicks in fruit mode (FruitKeys.interact): a fruit's empty-hand gesture comes
  as the kit's action, never as a block or item event.
- (5.4.9) The original's /hp is ours now (PieceCommands.hp): add /hp commands there; an original child keeps its operator gate. The
  owner's next list rebuilds /hp entirely.
- (5.4.9) A pull or a landing is proven by running the very steps through DeckSolver.move (movement collision), never by
  DeckSolver.penetration alone: a mover sees rails RAIL_HEAD higher.
- (5.4.9) A full build in a copy: copy src, tools, stubs, verify, patch, input/<new>, build.py, .github, then run it; copy back
  verify/srg-shapes.txt and verify/forge-patches.txt after tools/srg_shapes.py and tools/forge_patches.py (both read the copy's build/).
