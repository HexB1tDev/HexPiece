# HexPiece: handoff at 5.4.4 (treasure maps, buried gold and diamond chests, one of each Devil Fruit per world), then COOKING IN THE WORLD LIVING (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. Fetch it first: it is the newest. Push to the branch your session
names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.4.3.md: 5.4.3 (the sea's chests, the crate spear, the ranked chests: fleet/ChestArt) and its section 2.
- docs/handoff/next-ai-5.4.2.md: 5.4.0 to 5.4.2 (sea combat, mending, the owner's fixes on 5.3.9) and its section 2 (defects left).
- docs/handoff/next-ai-5.3.9.md sections 4 to 7 and docs/handoff/next-ai-5.3.8.md sections 1 and 2 (the sea's own ships).
- docs/handoff/sea-exploration-brief.md: THE OWNER'S SEA EXPLORATION LIST, VERBATIM.
- docs/handoff/next-ai-5.2.7.md: section 3 THE NAVY COMBAT, section 9 THE PERSONALITY.
- docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md, before any ship work.
- docs/handoff/next-ai-4.4.9.md section 5: building and proving names.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS (the owner, 2026-12-07):** a one-shot scheduled task into the working session every 5 hours 5 minutes. Each wake-up's
FIRST act: list_triggers (never two pending), then send_later (delay_minutes 305, initiation human_schedule, name "HexPiece wake-up
(every 5h05)", the same message word for word), then report where things stand, then carry on. A new session starts its own chain as
its first act; an old session's wake-ups land in the old session.

**FIRST PERSON IS CANCELLED** (the owner, 2026-12-07: "We're not doing first persons anymore").

**THE ORDER, FROM HERE** (the owner, 2026-12-07, after 5.4.3: "Okay, you did good. Next patch, welcome to the new Cooking in
the World Living expansion"):
1. Check 5.4.4's runs are green (if not, fix that first).
1b. **THE HOMIES TALK (5.4.5, started right after 5.4.4):** the owner, verbatim: "I also want the homies to make conversation sometimes
   to the user like SOMETIMES when you use an ability they send a message to you saying 'Yes mama!' or 'Yes papa!' depending on the
   players gender (we got that in the game) and other conversation lots of lines". If 5.4.5 is not on the branch, its draft is
   soru/HomieTalk (the lines and rules, pure), server/HomieTalkServer and HomieTalkTests: see the next handoff.
2. **COOKING IN THE WORLD LIVING: NEXT, section 3.** The owner's 500 seafood textures (input/food/Hex_Seafood_500_Named_Textures.zip).
3. **VILLAGE 2.0** (section 3b): real fishing villages from schematics off the web, on islands only, booming.
4. **Then:** THE NAVY COMBAT (next-ai-5.2.7.md section 3; merge it with the sea exploration, much is built now: don't build twice),
   the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch), the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch), crews
   (docs/handoff/crews-wip-5.1.4.patch: check what 5.4.2 already gives the sea's ships before using it), the waiting questions
   (section 6).
5. **FINALLY, THE FULL REVIEW** (the owner: "review the mod step by step, check that it's as optimized as can be ... compatible with
   multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that
   is not needed anymore").

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.4.2 | the owner's fixes on 5.3.9: helmsman, gun crews, crew dead sinks her, slower, near islands by stars, no jib | green |
| 5.4.3 | crates from sunk ships and the crate spear (items 7, 8), chests coloured by rank | green (Build and Release) |
| 5.4.4 | treasure maps (items 9, 10), the buried chest, one of each fruit per world (item 11) | this push: check |

The sea exploration list (docs/handoff/sea-exploration-brief.md) is done through item 11.

## 1. What 5.4.4 made

**The world's ledger of its devil fruits** (treasure/FruitLedger, pure; server/TreasureServer):
- One entry a fruit (every Fruit but NONE, and "NIKA" for the original's Nika fruit, ModItems.NIKA_FRUIT / GearData.hasFruit), in
  FruitRanks' ranks. States FREE, MAPPED (buried under a map's X: its token, X, placed), ITEM (dug up: an item carrying its token),
  EATEN (its eater's UUID). Saved in the overworld's SavedData "hexhaki_fruit_ledger" (one string a fruit not free:
  "state token eater x z placed"), reached from any level through MinecraftServer.m_129783_ (overworld).
- mayEat(key, token): FREE CLAIM, EATEN REFUSE (every copy, its own eater's too: the original kills a second fruit's eater),
  MAPPED/ITEM ONE only with the entry's token. A fruit item's token is in its tag "hexhaki_fruit_token" (putUUID).
- TreasureServer.bite (LivingEntityUseItemEvent.Start, both sides) cancels a REFUSE bite before it starts, with why (by state). The
  client judges with FruitLedger.SEEN, its copy of the server's, sent whole by network/S2CLedger (59; protocol 50) to each player as
  they join and after every change (a version count; checked every 10 ticks per level). eaten (Finish, the server): the eater's if
  they have its power after (FruitData.fruit / GearData.hasFruit), else (torn apart) released by its token.
- Lost for good (EntityLeaveLevelEvent, KILLED or DISCARDED, not unloaded or changing level): an ItemEntity's stack (TreasureServer.lost:
  a fruit with a token is released; a map's unfound fruit abandoned; a sea chest item's contents in turn; a picked-up item's stack is
  emptied before its discard, so never), an unopened BuriedChest (released), a FloatingCrate KILLED (its provisions). A FloatingCrate
  the sea takes (its LIFE) frees its maps in its own tick (caught, it is discarded too: not handled there).
- The audit (every 40 ticks, each level's players): an eater who no longer has the fruit frees it (lost); a fruit a player had before
  the ledger is claimed for them if free.
- The only fruit items made anywhere are the creative tabs' (the original's ModItems$Tabs and our PieceItems tab): the maps are the
  one survival source; every other copy is judged at the bite.
- `/hexpiece fruits` lists the ledger; `/hexpiece fruits free <fruit>` (FruitLedger.forget) frees one stuck by hand.

**The maps** (treasure/TreasureRules, pure; treasure/TreasureMapItem; ui/TreasureMapView; client/treasure/TreasureMapScreen):
- FleetShip.provisions: TreasureRules.found(tier) (CHANCE 12/22/38%), its rank TreasureRules.rank(tier) (WEIGHTS), drawn by
  TreasureServer.draw (a free fruit of that rank or below: FruitLedger.pick; its X by TreasureRules.place on one of the nine cells'
  islands about the wreck, inland 0.15 to 0.55 of the way to the coast, IslandField.field >= COAST + 0.3, RiverField >= 0.55; the token a
  random UUID). It goes into one of her chests at random; that chest takes the map's rank (gold, diamond in the sea).
- hexhaki:treasure_map_<common..mythical> (PieceItems.TREASURE_MAPS), its tag "hexhaki_treasure": the island's six numbers
  (IslandField.held's: a client has no seed), x, z, its fruit and token (to free it if the map is lost; never shown). A blank one (the
  creative tab's) is inked by the server the first time it is read in the overworld, for its rank about its reader.
- Read (use, the client): TreasureMapScreen draws TreasureMapView over the game (no pause), the reader from the local player each frame;
  a page turn by name (minecraft:item.book.page_turn). The view: parchment, title, stars and rank, a wax seal; the island's coast and
  shallows from IslandField.coast, world-anchored tufts, a faint grid, the X, a dashed trail from the X's nearest shore, a compass rose on
  a disc (N in red), a scale; the reader's arrow, or an edge arrow off the chart; within NEAR 260 the chart closes in on the X (span
  max(40, d * 2.6)); "The X: 2,637 blocks east", "You stand on the X: dig down.", "Buried a few blocks deep."
- Icons: tools/treasure_icons.py (16 x 16 by hand: a chart between rods of its chest's metal, a seal of its chest's gem).

**The buried chest** (treasure/BuriedChest, hexhaki:buried_chest; client/treasure/BuriedChestRenderer):
- Put under the X (TreasureServer.place, the overworld, every 20 ticks) once a player is within PLACE_NEAR 96 and the X's chunk is
  loaded: its foot DEPTH 3 under MOTION_BLOCKING_NO_LEAVES's top, facing a random quarter. No physics, no gravity, never moves.
- A click: its lid opens (synced OPENED tick; ChestArt.swing over OPENING 12 ticks: fast out of the latch, a settle past 1), Minecraft's
  chest opening by name (minecraft:block.chest.open), ledger.dug -> the fruit with its token into the finder's pack or at their feet,
  a line with its rank's stars and its name. Gone in a puff (POOF) STAYS 100 ticks after; saved opened, gone on load.
- fleet/ChestArt open: a hinged lid (OPEN_MOST 105 degrees about y = LID_FOOT, z = 7, normals turned), and now a real hold when open
  (dark walls and a darker floor inside the planks, no glint in it: Mesh.dull), the rim a frame round the mouth, the bands straps
  (front, under, back; front, over, back on the lid) clear of the mouth and of the planks' faces, the corner caps three outside plates
  each (nothing of them inside), the latch and gem on the lid (they go up with it, as Minecraft's).

**Tests:** TreasureTests (new): the ledger's every path, a 60,000-step random world (no fruit ever in two eaters or eaten from a copy
while not free), the chances and ranks, the X on dry inland ground for five seeds, the map's frame and fit, the lid's swing, the wiring.

**Renders judged** (scratchpad only): tools/ui_preview (`UiPreview OUT treasure`: far, every rank, ashore, near, on the X, a small
screen), the lid's opening frame by frame from above (tools/crate_preview's dump with an open value), the five ranks shut (unchanged
from 5.4.3), the map icons at 128, 32 and 16 pixels.

## 2. Defects I named and left

- Only the owner can see it in the game: the map screen's text sizes rest on Minecraft's font as GuiCanvas draws it; the buried chest's
  lighting in a dug pit rests on the packed light at its foot.
- A chest buried under a map later lost stays in the ground, empty (its token no longer the fruit's): harmless, never cleaned up.
- A fruit item lost where no event sees it (a creative player's deleting it, a modded storage voided) stays ITEM: `/hexpiece fruits free`.
- An eater who never comes back keeps their fruit EATEN for good (only online players are audited).
- next-ai-5.4.3.md section 2 stands.

## 3. NEXT: COOKING IN THE WORLD LIVING (the owner's new expansion)

The owner, verbatim (2026-12-07): "Next patch, welcome to the new Cooking in the World Living expansion. Your first task is going to be
to simply add these foods all to the world. They are different fish that can be gathered from normal Minecraft fishing, and yeah, all the
other foods are going to be needing a recipe and a cookbook, exactly like we got in the Hex School mod. There is a cookbook already in
place there. This cookbook is going to be for later parts of the mod. They're going to be able to be bought from a cook in a village."

- The pack: input/food/Hex_Seafood_500_Named_Textures.zip: README.txt, manifest.csv (texture_path, item_id, food_name, category,
  previous_item_id, artwork_batch), food_names.txt, 500 PNGs at 64 x 64 in 11 folders: whole_fish 48 (anchovy ... yellowfin_tuna,
  shellfish and squid too: the fishing catches), raw_cuts 20, sushi 94, fried_snacks 70, grilled_baked 53, international_meals 50,
  rice_bowls 43, soups_stews 41, sashimi_salads 27, sandwiches_wraps 25, preserved_and_other 29. Every file name is its item id. Never
  alter the owner's files: copy them into the jar as they are.
- The Hex School mod is not reachable from these sessions (only HexPiece and HexGhoul are): its cookbook can't be copied as it is.
  Ask the owner to attach it; meanwhile build ours in the mod's own style (a book screen like the Captain's Log, ui/ pure views) and
  look at HexGhoul for any cooking of its own first.
- A plan to start from: every food an item (hexhaki:<id>, its name from manifest.csv, food values by category); the whole fish into
  Minecraft's fishing (a global loot modifier on gameplay/fishing/fish, or the fish table's pool: prove the Forge names); every dish a
  recipe from the raw cuts and staples (a cooking way: smoker/campfire for the grilled, crafting for sushi and bowls...), all of them in
  the cookbook; a cook NPC in the villages selling them (section 3b).

## 3b. THEN: VILLAGE 2.0

The owner, verbatim: "Village 2.0. The villages are going to require a major overhaul with the new schematic from from the online. I
don't know, just to get it from the web somewhere. Because the current villages, all of them are literally dog shit. Like, I don't care
what you do, just get a proper fishing village, multiple of them from the internet, and place them on the islands. Never on the water,
always on islands. Doesn't matter the biome, redundant. Even if it's Biomes of Plenty or Terra Blender, pointless. They spawn anywhere,
as long as it's not in the water. NPCs will inhabit these villages. There should be bars and whatever. They should be booming."

- Only builds whose licence lets them ship in the mod (CC0, CC-BY with credit, or the author's written leave): keep each one's source
  and licence beside it in input/. Read the villages' code first (world/, server/CivilianSpawner, the shipwright's yards).
- Found so far (5.4.4's session; nothing taken yet):
  - **Fisherman's Coast** (github.com/MeherBenSalem/the-fisherman-house, Apache-2.0 with a NOTICE, NightBeam Studio 2026): seven
    fishing buildings as 1.20.1 structure NBT (1.20.1/common/src/main/resources/data/fisherman_house/structures/): cottage 42x22x27,
    fisherman_house 42x14x27, harbour_pier 14x26x39, lighthouse 21x38x13, river_boathouse 9x17x19, stilt_shack 11x19x17, plus an ice
    camp and a sunken trawler. Their crab pots and fishing nets (fisherman_house:crab_pot, :fishing_net) and their villagers, boats,
    paintings and item frames must be swapped for vanilla blocks or stripped. They are generated by its tools/structures.py (nbtlib).
    Apache-2.0: ship its LICENSE and NOTICE and say what was changed.
  - **Repurposed Structures** (github.com/TelepathicGrunt/RepurposedStructures, LGPL-3.0; branch 1.20.1-MDG): full jigsaw villages
    (town centres, streets, houses, decor, terminators) in badlands, bamboo, birch, cherry, crimson, dark forest, jungle, mountains,
    mushroom, oak, swamp, warped... wood sets. LGPL-3.0: ship the licence; the NBT stays as open as it came.
  - Nothing found yet with a tavern or bar under a shipping licence: build one with a tool like Fisherman's Coast's (our own work).
  - A plan: a jigsaw village of an RS set as the streets and houses, Fisherman's Coast's pier and lighthouse on its shore, our own
    tavern and cook's house, placed only where the whole footprint is dry island ground (never water), with our NPCs living in it.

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

The release notes of 5.4.4 carry them, numbered as here.
1. (5.4.3) May a chest be taken out of the sea by hand? Default: no, the spear only (a hint says so).
2. (5.4.3) Should the sea's chests float longer than 10 minutes? Default: 10.
3. (5.4.3) Sea chests top out at Rare ("nothing too valuable"). Should a sunk flagship's chest sometimes be Legendary? Default: no.
4. (5.4.3) A placed sea chest is Minecraft's own chest (it loses its rank's look). Placed chests in their rank's look (new blocks)?
   Default: not yet.
5. (5.4.2) Your own ship: take her sails in when no one is at her wheel? Default: no, only the sea's ships need a helmsman.
6. (5.3.9) Sea ships: hunt the ships of players on the other side, or only fight back when shot at? Default: hunt.
7. (5.3.8) Should the Marines' flags vary (a division number, a field), or stay the Navy's one emblem? Default: one emblem.
8. (5.3.7) Block Homies: sneak + right-click on a block with Napoleon, the right gesture? Default: yes.
9. (5.3.7) Should a Block Homie's soul come back to the bar when it turns back into its block? Default: no, it is spent.
10. (5.3.7) Zeus: the sword's idle over the ride pose, is that what the owner meant? Default: yes.
11. (5.3.3) Napoleon's reach (about 1.93) is longer than Yoru's (1.55). Keep it, or cap it at Yoru's? Default: keep it.
12. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
13. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
14. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
15. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
16. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
17. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back. Allow any of those? Default: none.
18. The jar's size (next-ai-5.3.2.md section 3b): the offered savings. Default: nothing changed until the owner says.
19. Ikoku Sovereignty (and Maser Cannon) with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.
20. Maser Cannon's 45 seconds of cooldown and 3 souls: right for an ultimate? Default: keep.
21. (5.4.0) Should a bare fist (no Armament Haki) dent a hull? Default: no, only with Haki.
22. (5.4.0) Sword fights on an enemy ship's deck: should they hurt her too? Default: no, only blows that reach into her deck.
23. (5.4.1) Mending is cheap (a plank mends 10). Cost more, or iron nails for the bigger hulls? Default: planks only.
24. (5.4.1) Your own ship sunk is lost for good. Should the shipwright raise her for a price? Default: not yet.
25. (5.4.4) Death: in the story a fruit comes back when its user dies. Should dying free the fruit for a new map? Default: no, death
    keeps it, as today.
26. (5.4.4) Should the treasure map also show the X's coordinates? Default: no, the distance and the way.
27. (5.4.4) The buried chest goes a few seconds after it is opened. Keep it as a chest instead? Default: it goes.

## 7. The rules that matter most

next-ai-5.3.9.md section 7, all of it, plus next-ai-5.4.2.md section 7, plus:
- A class our code extends that Forge patches (BlockItem here) must be in verify/forge-patches.txt: tools/forge_patches.py scans the
  `extends` of our classes now.
- A client renderer's static ResourceLocation breaks the pure tests (the stubs): make it on first use (CrateRenderer, CrateHookRenderer).
- The usage rule (CLAUDE.md): at 99% of the WEEKLY usage, stop at once: this handoff and next-prompt.md, unfinished work parked as a
  patch, commit, push.
- (5.4.4) A sound of Minecraft's own that no original class names is played by its name (SoundEvent.m_262824_ on
  minecraft:<event>, a direct holder: BuriedChest, TreasureMapScreen): a SoundEvents field the original never reads cannot be proven
  here (yarn names those fields from their ids, the files do not hold them).
- (5.4.4) A class that runs only on the client but holds plain data (FruitLedger.SEEN) may live in a common package; a packet handler
  that only writes it needs no DistExecutor (S2CLedger).
