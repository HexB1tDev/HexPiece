# HexB1tDev's list of 2026-12-27 (after 2.0.4): the living world

In his own words, cut only where he repeats himself. "This is the most important thing I've wanted to say."

1. "I don't think that people should be allowed to be Marines. I think Marines are just pointless and should be only for NPCs. Just no one really wants
   to be a Marine."
2. "we need to better the villages. [...] They don't feel like they're like real villages. They just feel like a bunch of buildings that were thrown
   together."
3. "there should be more like random like buildings, not just villages, but more like dungeons and stuff to explore, more interactivity with the world,
   like statues and pedestals like from our own mod, beautiful things that you can find, buried treasures, like a billion things [...] I wanted to
   make the biggest possible pirate simulator in the entire Minecraft industry."
4. "in islands, there should be ancient ruins of, like, like, Nika, like the sun god Nika, like statues of dragons and mythical creatures, like that are
   broken down and sideways, like mountains with like faces on them. Like there should be tons of that shit. I don't know if you can generate
   buildings."
5. "the dungeons should be insanely complex where you can actually like unlock things by adding items that you find like from other things, and you got to
   go grab this and that and remember that the island is there and add a marker"
6. "your partner should be able to travel with you, your kids too, there should be options for that. Like, I wanted this to be insanely immersive"

7. (added while the first ruins were being drawn) "Every building is as detailed as possible as like a professional builder did it." The bar for every
   ruin, vault, town house and harbour from here on: walls with depth (recesses, pilasters, buttresses), trims, cornices and sills of stairs, slabs, walls
   and trapdoors, two or three stones graded into one another, no bare flat wall and no bare flat roof, real pillars with a base and a capital, insides
   furnished, ground worked round every building (steps, paths, plants, rubble), nothing symmetrical by laziness.

What the towns look like today, drawn whole (tools/village3_layout.py): rows of the same terraced house on a flat slab; no harbour, no wall, no gate, no
landmark, no gardens or fields, streets that lead nowhere, a roof colour drawn at random for each house.

Plan, one version a step, each played by him before the next leans on it:
- 2.0.5: item 1.
- The old world (4): sculptures made by code, not files, so that no two are alike: every island of any size has something ancient on it, whole, broken,
  toppled or half buried. In the islands already explored too, as the towns' growth is.
- The chart's markers and a page of finds (5): a sealed door or an inscription met is marked by itself; the player's own markers beside them.
- The vaults (5): sealed places that open to what is found on other islands, each with its puzzles.
- The family ashore (6): asked along, asked to wait, sent back aboard; they have something to say of what is found, and a hand to lend in a vault.
- The towns made anew (2): done in 2.1.2, the ruined villages in 2.1.3 (both below).
  Decided on 2026-12-27: "Rebuild untouched towns". A town on an island already explored is made new as well, unless a single block of it was placed or broken by a player: then all of
  it stays. Its people keep their trades, partners stay partners. A town lies 140 to 540 blocks (212 in the middle) from the sea: the harbour is a quarter of its own on the
  shore, joined to the square by a road through the gate.
- Smaller finds everywhere between them (3).

Done:
- 1 (2.0.5): no player is a Marine. ui/CreationView asks who one is and nothing else; server/ProfileServer.discharge turns a saved Marine into a pirate (honor
  to bounty, rank and purses kept, CareerServer.discharge), read before anything else of theirs; crews load as pirates; the Marines' quests, purse and
  career are removed. A Marine who loves a player or sails with one talks as one of their own (SeaTalkServer.context). Faction.MARINE stays: it is the
  NPCs'. Tests: CareerTests.discharged.
- 4 (2.0.6): the old world. 43 finds (ruin/Find) carved by code (ruin/Sculpture, Mason, Carving), no two alike; ruin/OldWorld works out a whole island at once
  (great ones near the coast and facing it, small ones between, off villages, strongholds and one another), ruin/Bed fits one into its ground, server/RuinServer
  puts them up (3 ms a tick at most, the rest on a thread of its own; new land at once, explored land only where untouched; ground that is somebody's is left and
  other ground looked for), fills the chests, names a find to whoever finds it, keeps who found what (for the page of finds, next). /hp find. Tests: RuinTests
  (names and states against verify/block-states.txt, nothing hangs in the air, every chest is walked to, where they stand). Pictures: tools/dev/ruins.sh.
- 5, the first half (2.0.7): the chart is the player's own. island/Marks (what a mark is), server/MarkServer (kept with the world), ui/ChartMarks and ui/ChartPress (on the
  Map page: right click, the pin, the card, "Lead me"), ui/GuideView with client/island/GuideHud (the sign in the world), ui/FindsView (the album; its two sheets of pictures
  are drawn by tools/dev/album.sh from the code that builds the finds: run it again whenever ruin/Find changes). A find is on the chart as soon as it is found (S2CFinds);
  stones with words cut in them (Find.inscribed) have their own sign, and a vault's sealed door is to be marked the same way. Quests lt_ruins_5, _20, _all (Deed.RUIN).
  Tests: ui/ChartMarkTests.
- 5, the second half (2.0.8): the vaults. Three finds more (Find.VAULT_SUN, _DRAGON, _DEEP; ruin/Vaults, VaultHalls, VaultPlan: how one lies, in its own place, the door at
  the origin). Pure: vault/VaultState (stages SEALED, 1 to 3, GUARDIAN, OPEN; kept as text), vault/Trials (kings, bells, steps, fires, mirrors, each always to be done), vault/Relic
  (six; a door asks for three, never one of its own island), vault/Scene (what is to be seen of a vault at every stage), vault/Show and vault/Colossus (every moving thing and the
  guardian, moment by moment: the game and the pictures draw the same), vault/Nook (where a relic's stone stands in a find). Server: server/VaultServer (awake within 104 blocks,
  the world set to its state at 160 blocks a tick at most), vault/VaultPiece (never saved), npc/Guardian. Seen: client/vault, ui/VaultView. Seven days after its guardian fell a vault
  is put up anew. Quests lt_relic_1, lt_trials_5, lt_vault_1, lt_vaults_3 (Deed.RELIC, TRIAL, VAULT). Tests: VaultTests. Pictures: tools/preview/ruin/VaultScene (stills and reels),
  Guard (the guardians), RelicIcon (the relics' icons). Sounds: tools/fruit_sounds.py vault; sweep, slam, gaze, hurl, lands, kneels, ends and crown play clips shared with
  others of the mod until they have their own (new takes in input/sounds/vault).

- 8 to 12 (2.0.9). The Bajrang Gun at sea: bajrang/BajrangWater (pure) says where the sea is, nothing of it is torn out, ShipStrikes.crush hits the ships; BajrangTests. The old
  world thinned out and blended: ruin/OldWorld plans one great find and one small one an island at most (thinned() for explored islands); ruin/Plot is a piece of land (the
  world's: server/LandPlot; made up for tests and pictures: MadeLand), ruin/Groundwork works a find into it column by column (RAISED, OWN, ROUND, CLEARED), ruin/Surroundings
  and ruin/Woods read the land's own ground, plants and trees. server/RuinServer does it 3 ms a tick at most, once an island, kept across a restart; ground somebody built on
  is left, the find with it. Pictures: tools/dev/lie.sh (-Dwhat=ONCE is how 2.0.8 left it). The vaults' seal: mixin/LevelMixin with server/Seals. Kingbreaker's wind-up and the
  portraits: client/npc/KingPoses, fist_gather, fist_hold, fist_throw. Tests: RuinTests, VaultTests, FistTests, TalkTests.

- 6 (2.1.0). The family ashore: family/Stroll (pure) has every place of a walk (at the shoulders, behind the grown, a child running ahead and waiting, a sector each where the
  player stands), server/Ashore carries it out for npc/Civilian, npc/Child and a partner who is a SeaFighter; aboard and in the saddle npc/Heels as before. Nobody is sent where there
  is nothing to stand on. "Everyone, come with me!" and "Everyone, wait here." are SeaTalk's ALL_COME and ALL_WAIT. What they say: talk/ashore.txt, read by npc/ShipLines (every find
  of ruin/Find, a relic, a trial, the guardian, a rest). In a vault they wait at vault/Scene.waits and give hints (vault/Hints, pure, always true) after 60 seconds without
  progress, then every 45. Tests: AshoreTests, VaultTests. Pictures: tools/dev/stroll.sh.

- 13 (2.1.1). The vaults' round door was black: an entity's light is read at its eyes, 0.85 of its height up, for the door in the arch over it, for a bell in the ceiling (all bells
  were black too). vault/Show.lamps says where the light before each thing is looked for, client/vault/VaultPieceRenderer takes the brightest. The door carved anew: ruin/Door
  (three rings and fifteen signs, a sixteenth of a block a cell, textures running on over it: ruin/Mesh.carved), all of it in front of the stone behind it, so nothing flickers.
  Tests: VaultTests (lamps, door). Pictures: tools/preview/ruin/DoorShot, and VaultScene, which now draws black what the game would. A held click counted several times (the game
  sends a use again every four ticks): vault/Held makes one touch of it, for fires, bells, kings and mirrors. /hp op solve (and /hp op as it is
  turned on): VaultServer.solve and solves do every puzzle of the vaults within 48 blocks, one after another (VaultState.solve, Hints.next); no quest counts them. No light may
  show the way in a trial: "I dont want that".

- 17 (2.1.6). The seas and the warlords. world/Seas' borders are 10,000 and 18,000 blocks, FARTHEST 30,000 (numbers by distance only: no land changes). fleet/TradeWind (pure) and
  FleetShip.wind: up to three times a full sail's way on the open sea, 1 near anything a ship fights or runs into; HullBarView.wind shows it. In 6.0.8 the ships were made slower
  because their top speed was too high near land and in fights: that speed is untouched there. world/Strongholds era 4 (NOW): DOJO in the East Blue, BASTION in the Grand Line, the
  rest in the New World; Strongholds.stays says which found ones remain, the others are left() (empty walls, still no town and no find on their island), kept with the world by
  WarlordServer.Saved. Tests: IslandTests.seas, WarlordTests.places and behind, FleetTests.tradeWind.
- 16 (2.1.5). The gold: ruin/Gilt is the one rule for what may stand open in the world (gold, raw gold, full copper and coal become PieceBlocks' gilded stone, cut copper, black terracotta).
  The sculptures are still thought out in gold; Carving.plain() gives what is set, Carving.meant() what it was, and only the vaults, which nothing can break, keep theirs. server/Gilding goes
  through finds and strongholds that already stand, once each ("Gilt" in the old world's data), and changes only what stands where the sculpture was gold. New precious blocks in a find need a
  line in Gilt.of; GiltTests fails otherwise. Faces, models and drops: tools/gilt_textures.py.
- 1 (2.1.4). The tiny things and the buried chests: wayside/Wayside (22 kinds, no more than 11 x 11 x 10), wayside/Waysides (where they lie, which has a chest near it and whose barrel keeps
  the paper about it; a plan of its own, so no find moves), wayside/Placing (set on the land; refused where a hand has built, a tree or water is), server/WaysideServer (one at a time, 36 to
  170 blocks off and out of sight, after the island's finds and its town are settled). /hp find small, /hp find treasure. Tests: WaysideTests. Pictures: tools/preview/ruin/WaySheet.
- 2 (2.1.3). The ruined villages: ruin/Hamlet, four ends (FIRE, GUNS, FOREST, LEFT) of six town houses round a green; ruin/Find's four last ones (Size.HAMLET); ruin/OldWorld.hamlets gives
  an island none, one or two beside its other finds, by a lot of its own, so that no other find moves; RuinServer.ruined asks once for the islands worked out before. ruin/Woods.sweep takes
  away what a wall cut off a tree's crown on new land. Tests: RuinTests. Pictures: tools/preview/ruin.
- 2 (2.1.2). The towns. Pure: town/TownPlan (where everything lies on this very land), town/House and the other builders (three looks), town/TownWork (one column at a time, any order),
  town/Folk (who lives where), town/TownLoot, town/OldTown (the first towns known again block by block, data/hexhaki/old_towns.txt from tools/old_towns.py). In the world: new land has its
  town from mixin/ChunkGeneratorMixin and server/TownWorks.made, on the threads that make the land; an explored island is seen to by server/TownJob (looked over whole, then rebuilt while
  everybody is 96 blocks off, 2 to 16 ms a tick, one town at a time). TownWorks.Fate says what becomes of an island: NEW, OLD, WILD, KEPT, WORKS, DONE. TownGrowth goes on only in towns
  that are KEPT. Ships are never built on or moved. Tests: TownPlanTests, OldTownTests, TownWorksTests. Pictures: tools/preview/ruin/TownShot and Street.

Came in on 2026-12-27 while playing 2.0.8 (all of it done in 2.0.9):
8. The Bajrang Gun: "never destroys blocks in the sea, no matter what [...] a major lag problem [...] It interacts with ships and deals a ridiculous amount of damage if anything is caught
   underneath, but no destruction in the sea. [...] Not on the bottom of the sea and not the [...] sea itself." Picture: bajrang-sea-hole.jpg.
9. "One major structure per island with like an additional one mini one max. This is the maximum per island. [...] they don't blend very well with their terrain right now. [...] there can be
   island like ruins of villages and actual villages, like more than one ruin of village [...] Those are the exceptions."
10. "do not let the player mine or break by any means necessary. TNT cannons, TNT abilities, none of that should damage places that you need a key to get into. [...] No digging, none of that.
   You need the tools that you need. You need to find this or that. That's a requirement."
11. Kingbreaker: "the position of charge, it looks horrible [...] the effect is not even stuck on the hand."
12. "Look at the profile picture of the entity": a pink square in a talk.

Came in on 2026-12-27 while playing 2.1.0 (done in 2.1.1):
13. "wheel is kinda bugged": the round door of the sun's vault, black, its hollows flickering.
14. The fires' trial could not be solved: a click held too long counted twice.
15. "I wanted a command that makes every puzzle near the op player (infact it should be in the /hp op command".

Came in on 2026-12-28 while playing 2.1.4 (done in 2.1.5):
16. "In buildings theres far too many gold blocks players will be rich with 1 statue".

Came in on 2026-12-28, after 2.1.5: the balance of a server ("a mod made for multiple people, not just one"), one release each, in this order:
17. "I think the warlords should be in the new world [...] And the East Blue should be smaller [...] I can't even make it to the other ring." (done in 2.1.6)
18. "it feels to me that the dungeons and the warlords are a first come, first serve": loot of one's own for everyone who really fought (a warlord, the Kraken, Pyrrhax), a warlord back
   sooner but paying each player only once in a few hours, his blade sure the first time and a chance after; ruin chests with loot for each player; relics for each player; vaults that
   seal again sooner. Buried treasure stays a race. (done in 2.1.7: treasure/Shares, server/Payouts, server/RuinChests, FloatingCrate.share)
19. "Buying an island should be way more expensive, along with the fruits being more expensive as well. So let's inflate the economy more", with the gems to make treasures worth more;
   "Just balance the game so it's fair and no exploits, and it's actually fun to play and people have a reason to keep grinding."
    - Gone over for five players in 2.2.7, worst first: fruits and charts hoarded for good (treasure/FruitLedger.KEPT, eight hours of play, then loose), the purse saved by quitting a
      fight (HexServer.hexesLeft), two crews swapping one island for its prize (SiegeServer.PRIZE, SiegeRules.TAKEN), the treasure ship's chests for whoever is quickest
      (WorldEvents.spill, EventRules.hands), the merchant fleet's maps for the richest (WorldEvents.mapFor), tax for a body left standing (Realm.realmTick).
      Looked at and sound: the markets, the dealers and nobles, robberies and hold-ups, partners' jewels, ships' kits, the workshops, dailies, bounties. Open: late money has little to
      buy but islands; a sink of style (blades, 37) is the plan.
20. "little tags next to the people's names and items [...] with the rarities as well. Same as the fruits. Common, uncommon, rare, legend, myth."
21. Items that cannot be crafted: ancient cannons for ships ("shoot beams or rechargeable laser beams", "a special title on the name"), the Buster Call ("2 ships with 4 marines in each [...]
   bombard the whole island for let's say 30 seconds", then gone), and more of the kind: Seastone Cuffs, an Impact Dial, a Vivre Card, an Eternal Pose. None of them may destroy what
   players have built.
22. Jewelry: gems to sell (rubies, sapphires, pearls) and pieces to wear, a named treasure to each vault, warlord and beast.
    - The named treasures: in since 2.2.6. Ten of them (jewel/Trove, jewel/TroveArt, jewel/TroveItem, server/TroveServer), one worn at a time, no rank tag and no damage; each player's luck by itself (3 in
      100 and growing for a warlord or a vault, 15 in 100 and growing for the two beasts, who come seldom), the whole server told. A jeweler buys them. Tests: TroveTests.
Turned down: Poneglyphs and Laugh Tale ("it's not confirmed in the show how it even looks, so pointless").
23. The pack input/jewels/HexPiece70.zip (2026-12-28): new pictures for the six relics (in since 2.1.7; "make them an actual item, not a bunch of blocks zoomed out") and 64 pieces of jewelry
   (jewel_*, names and kinds in its catalog.csv, no prices in it: they are priced with 19) for 22. The 64 pieces, the prices of 19 and the tags on items and by players' names
   (20) are in 2.1.8; the pieces to wear and the named treasures are still open.
   Of 21, the ancient cannons are in 2.1.9 (ancient/, server/AncientServer, client/ancient/AncientFx); the Buster Call is in 2.2.0 (buster/, server/BusterServer, client/buster/BusterFx,
   `tools/dev/buster.sh` draws it); the Seastone Cuffs, the Impact Dial, the Vivre Card and the Eternal Pose are in 2.2.1 (find/, server/FindsServer, server/Seastone, client/find; icons and models: tools/find_icons.py,
   clips: tools/find_anims.py, pictures: `tools/dev/moves.sh FindShots cuffs|bound|dial|own`; tests: FindTests). One tag to an item and three equal cannons: 2.2.1 (chat/RankTag.behind, ancient/AncientGun;
   AncientTests.oneTag and .equal; `tools/dev/names.sh`).
24. The pack input/hexes/Hexes-64x64-H.zip (2026-12-28): new pictures for the Hexes and the coin in the texts (in since 2.1.8).
25. The pack HexPiece-Cannons.zip (2026-12-28): the models of the three ancient cannons (its game files in assets/hexpiece/geo/cannons and textures/entity/cannons; the pack itself is not kept here; in since 2.1.9: the Tide Regent is Nature's Might, the Ember Maw the Gravitic Cannon, the
    Frost Lance the Ice Blaster: names given 2026-12-28, each with the plate ANCIENT before it, in since 2.2.0; the item ids stay ancient_pluton, ancient_gaon and ancient_frost). "make sure the beams come from the barrel of the cannons, always".
26. "the chests and treasures find the loot is too organized in the chest, both crates and chests are way too organized" (in since 2.1.9: treasure/Strewn).
27. "NPCS should 100% panic if a buster call is called on their village" (in since 2.2.0: server/BusterServer.alarm, server/Fear.dooms, mind/Fright.doom, npc/SeaFighter.doom; men run with their
    arms down, by 13 of owner-requests-1.8.md).
28. "they're all equal [...] and only 1 tag in items, MAX" (2026-12-28, picture: one-tag.jpg): an ancient cannon has the plate ANCIENT and no other, and no rank stands between the three: the same
    colour, the same chance to be found, worth the same (in since 2.2.1: ancient/AncientGun, chat/RankTag, tests AncientTests).
29. "the run/dash toward the enemy looks like shit", "the body is too stiff, lacks animation, lacks emotion lacks , power" (2026-12-28, on two Kingbreakers meeting): a real charge, before
    the jewelry one can wear (in since 2.2.2: tools/fist_anims.py, tools/warlord_anims.fist_clips, fist/MeetRules, MeetCamera, MeetArt.kick and .wave, client/fist/MeetFx; pictures:
    `tools/dev/moves.sh KingShots meet_5200_5200|watch_5200_5200|beside_0_0|meet_5200_5200_steele`; tests FistTests, WarlordTests).
30. "better the conqueror clash now", then "the poses were good, I wanted just an effect overhaul" (2026-12-28): new effects for two Conqueror's wills clashing, its poses, camera and rules
    as they were (in since 2.2.3: haki/WillArt, haki/ConquerorClashRules.beat/bolts/gloom, client/haki/ConquerorClashFx; pictures: `tools/dev/moves.sh WillClashShots
    clash_160|watch_160|eyes_160|beaten_160|near_160|far_160`; tests LightningTests.storms, PoseGuardTests).
31. The pack input/armory/HexPiece-Grand-Line-Armory.zip (2026-12-28): six new guns, pistols Reef Ripper (Fish-Man Island's shark), Cloudburst (Skypiea's Dial), Oni's Grin (Wano's mask), rifles Dead Reckoning
    (the violet spyglass), Justice Tide (the Marines' gull and sabre), Sakura Storm (Wano's fan). "give each of them a rarity, custom fire (they are all single fire but bullets deal way more damage and
    inflict effects, like fire bullets, bullets with a cloud trail, water dropplet bullets), all pistols can be given to the spouse to hold and use (with custom reactions of imense surprise), the
    rifles, one of them has a scope so can be zooped further, all rifle holding positions are still horrible so these have to be redone", "Pistol holding is also mid and not very good looking";
    "Like the cannons all of them have a chance to spawn in a crate/chest, but again they're RARE not meant to be found easily". The pack's patch gives models, palette and icons only.
    DONE in 2.2.8 (gun/Shot, gun/ShotArt, gun/GunLoot, ui/ScopeView, client/gun/ScopeFx, AimServer.marvels). Of the new holds shown, the pistol's new AIM was crossed out ("however"): a pistol
    aims as it always did; its carry by the cheek, the rifle's on the shoulder and the rifle's aim are new. Added the same day: "the sniper's bullet travels 3 times faster than the normal rifle
    (increases on top of that with haki)" (GunRules.SCOPED_FASTER) and "all gun shots and blade slashes inflict our bleed effect as well" (server/Wounds: one stack for 3 seconds, common cuts up to two
    of the five stacks; not the maces, which are blunt, nor Napoleon, who belongs to the locked Soul fruit). Tests: GunTests.named, .wounds, .lens.
22, as it grew on 2026-12-28 (the jewelry one can wear, in since 2.2.4):
    - "omg you can equip the jewlery???", "Make sure you can give them to your spouse and she/he can wear it even with bikini, but take them off at night!, I want amazing loving reactions!!!!!!!!!!"
      (server/JewelGifts, server/RomanceActs, npc/GesturePose WEAR_*, talk/jewels.txt).
    - "The jewlery MUST be sellable to a Jewler in villages" (SeaTalk.Trade.JEWELER, one to a town, looks 197 to 200; market/Goods.share: a merchant pays 15% less than a jeweler, a noble still more for the finest).
    - "The player can only equip what he has in his inventory" (server/JewelServer.wear and .carried; the Legend page lists what the pack holds).
    - "the earings look quite bad", then "problem is how it's hanging the earing looks like a small lamp post", then "better" (jewel/CrownArt: a stud on the lobe, two links, the pearl straight under them).
    - "there should also be a dialog option like "About what you're wearing...."": borrow all of them ("will be angry"), wear them more often and longer, significantly less often, whatever they want
      (jewel/Habit, JewelGifts.asked and .heard, Hearts.OVER_JEWELS). Tests: WornTests.
32. "a lot of armors still have the player's chest popping out or skin showing when doing an animation" (2026-12-28). DONE in 2.2.5. The cause: armor/ClothDrape cut every part's cloth where it folds
    except the torso's, so a coat's front and back stayed flat boards while the body folded through them (458 of 701 clips bend the torso past 5 degrees). Now the torso's cloth is cut and folded with it.
    Tests: BodyTests lays every coat, shirt and pair of trousers on a body folded by bendy-lib's own bend, written anew, and lets no covered texel show.
33. "The npc Exploration with the player and helping on day to day tasks like chest sorting/in the ship or not, cooking, crafting etc has to be improved so that the player can use the spouse for more than
    love" (2026-12-28). The jobs were put to HexB1tDev and all four are wanted, with more health (2026-12-28): "I want all four, bro. [...] I want literally all of that. And I think that the wife or
    husband, they should have a health boost in regeneration system similar to the player. Because if they go out exploring and if they die, well, it's a bit unfortunate. We need to think of a protection
    system. Either that or we make them immortal. No, that's not a good idea. Not immortality, clearly not. Just we're gonna boost their HP. [...] We boosted HP by a ton, and I mean genuinely a ton, like a
    warden levels of HP". The four: sorts the chests (at home and aboard, nobody else's), cooks from them and brings food to a hungry player, crafts what is asked for, explores with a bag of loot and
    points out chests and danger they can really see. Only with the player online and near; no mining and no Hexes earned. DONE in 2.2.9 (chore/, server/ChoreServer, Bench,
    Stores, Satchels, Vigors; aboard fleet/DeckHome's CHORE): 500 health and the player's own recovery, a bag of 27 slots, danger was pointed at already (server/Bonds).
34. "make sure the player if picking female also has the same body as a npc female (medium chest)" (2026-12-28). DONE in 2.2.5: FemaleBody.HIPS, THIGHS and PLAYER are a townswoman's (npc/Build, the middle
    chest); her full height stays a player's. Her bust folds with her torso (FemaleFigure.bust with a bend), and a chestplate of the game's own is shaped to it (PlateChest, client/armor/PlateBuffers).
35. "properly fucking organize the main page, its a mess (the read me)" (2026-12-28): a short front page and the guide in pages of its own, `docs/guide/`, one to a subject (in since 2026-12-28).
36. "henceforth, the read-me is forever locked and not to be touched again unless controls change, this is to be written in the handoffs from now on" (2026-12-28). README.md is LOCKED: only a change of the
    controls opens it. Everything new goes into `docs/guide/` and the release notes.
37. The Crownforge (2026-12-28), word for word, with two packs, `input/crownforge/HexPiece-Crownforge.zip` and `input/crownforge/HexPiece-Sword-Icons-64x64.zip`. OPEN, at the bottom of the list:
    "Last update: All new swords have gotten a model rework (aside from Yoru, gryphon and mace.) Katanas and saber will now require a moveset and entire system of animations needs rework. Idea: when idle for 10
    seconds, the blade is sheathed. for both katana and saber. Right click is the same move but better looking with our new particles and animation style. Rank all new blades according to how beautiful each looks
    from Common to Mythical. Yoru changed to Legendary Tier instead of top 1. Legendary blades will have a yellowish glint around them when unsheathed and mythical (bluish/purpleish glints). All blades will be in
    reward pools of dungeons/bosses/crates/ships. with matching rarities (legendary and mythical are very very rare). Saber right click from now on will be fast small slashes."
    - The pack: new models, sheaths (three levels of detail each) and icons for the 25 regular katanas, and eight new blades: Crown of Dawn, Cinder Dragon, Jade Shogun, Thousand Wishes (katanas), Sovereign's Cut,
      Scarlet Corsair, Leviathan, Heaven's Compass (sabers). Its integration.patch is written against 2.2.4 and is read, not run: its install.py stays unused, as every pack's scripts do.
    - The icon pack has 64x64 icons of all of them and of Murakumogiri and Yakuza Kasen, but none of Napoleon, whose art belongs to the locked Soul fruit.
    - To decide while doing it: one tag to a blade, so the new rank replaces the old grade in its name; a blade's rank must not take damage from a blade a player already owns; the pools join the rules for
      five players (item 5 of the order).
    - Added the same day: "also all legendary swords based on their names should have a special addition to their right click or left click, like for example a glass sword having a glass effect slash, or ice
      sword freezing a target. etc etc". One effect to a legendary (and mythical) blade, from its name, drawn in 3D (FireMesh/Glow); fair among players: a hold is short, never chains (a target held is safe
      from the next for a while) and only slows a player; no effect adds plain damage; none through a guard or an ally.
    - DONE in 2.3.0: the models, sheaths and 64 x 64 icons, the five ranks (`Katana.rank`; one tag, the old grades gone from the tooltip), Yoru legendary, the glints (`sword/BladeGlint`), the pools
      (`treasure/TreasureBlades`). The mythical blades cut as the legendary ones do (1.36): looks, not power. Pictures and clips of a blade in the hand: `tools/dev/blades.sh` (`tools/preview/BladeShots`).
    - DONE in 2.3.4: the named edges, one to each of the 19 legendary and mythical blades but Napoleon (`sword/NamedEdge` the rules, `sword/NamedArt` the look, `server/NamedEdges`, `client/sword/SwordFx.drawNamed`),
      set free by the right click that lands. No damage; 6 seconds' rest to a wielder, 10 seconds' peace to whoever was caught; a player slowed 1.5 seconds at most. Pictures and films: `tools/preview/NamedShots`.
38. The last chapter (2026-12-28), word for word: "upon ending all of these tasks: Final gigantic lag sweep, performance betterment. Multiplayer bug sweep, final exploit tester, economy with npcs 100% bullet-proof
    check, size reduction (if possible). Command sweep, remove unecessary commands, permission check (OP only commands 100% locked to op). Structure reuseability check, Push the mod to it's limits to make sure
    it can handle it, no crashes allowed. This is the end of a mod that has been in the making everyday for the past 4 months, dont fuck it up." OPEN, after every other item of this list (37 included), one
    release to a sweep:
    a. lag and performance; b. multiplayer bugs; c. exploits and the economy with the NPCs; d. the jar's size; e. commands: the unneeded ones removed, every operator's command locked to operators;
    f. structures: what can be used, looted or triggered again and what that allows; g. the mod at its limits: many players, NPCs, ships, effects at once, and no crash.
39. "the gun should always have a first person mode, just like the right click, but just like in a relaxed state when you're not shooting. [...] no one wants to play in third person" and "the holding animation for the
    guns is atrocious [...] the idle pose of it, you look like a [...] with a broken arm" (2026-12-28, with a picture: the long gun's wrist folded back, the barrel at the sky). OPEN, right after the swings
    (2.3.2): every gun in view in the first person at all times, low and relaxed, raised to aim or fire; every hold, walk and run of the pistols and the long guns made anew, the long guns in both hands.
40. The swings (2026-12-28): "swinging with the sword should be broad, like a large angle. You usually do something that I like to call chicken wing [...] I don't want your [...] sword trails whenever you swing" and
    "The arm twisting out of proportion". DONE in 2.3.1 (tools/broad.py: arm and blade round one tilted plane, the arm at its whole length, its turn about itself chosen for the whole clip at once; `steady`
    does the same for the clips of the numeric solver). This bar holds for every swing from now on: broad, the arm out, the hand on the handle, no roll of the arm, no trail (Napoleon's thin ribbon is the locked
    Soul fruit's).
41. "the swords should also have a first person. They already do have sort of a first person when [...] they're idle. I don't see why the effects like the swing shouldn't be able to be in first person as well"
    (2026-12-28). OPEN, in 2.3.2 together with item 39: every sword's swing, right click and what it throws seen from the player's own eyes.
42. WiFi Haki (2026-12-28): "it should stun the entity in place. It should not deal damage. Canonically, it does not deal damage, so yeah, it's just a stun for players and for things alike that they can't use their
    devil fruits or anything, but of course it should drain energy". DONE in 2.3.1 (server/WifiHold: no damage, held where they stand, the wielder's Energy drained by 3 percent of the whole twice a second,
    the shared ladder between players).
43. The Buster Call (2026-12-28): "should not be able to like hold right click. It should just be like a tap with the item"; the shells appear "to be only around the player"; "the cannonballs should have a lot more
    radius on the explosion, like a lot more, and deal way more damage than what they do". DONE in 2.3.2: one tap calls it (buster/GoldenDenDenItem, BusterRules.PRESS), the shells fall over the whole
    stretch of island and not only within 66 blocks of a person (BusterRules.WIDE), a far wider and harder burst. No shell breaks a block, as before.
44. The creative tabs (2026-12-28): "The valuables and like rare trinkets and all, why are they in the food category? Create another one called like Hex Jewels or just put them in the Hex Fleet. [...] Maybe join X
    armor and X weapons and make the icon switch between the two. Maybe like swords and weapons first, like all the armors then afterwards. [...] and like a separate one for the jewels and the like rare stuff and
    the money". DONE in 2.3.2: one tab of weapons, then armour, its icon turning between the two; one of jewels, finds, trinkets and money; the food tab food alone.
45. The clashes (2026-12-28): "the punch clash, the screen has to be shaking more for everyone around, um, and for the users as well. I mean, for the clash, the same thing. The screen has to shake for both parties.
    I feel like the bubble is too small [...] I just tested max level against the Oni [...] It seemed like a really small bubble. [...] Could it be the distance?" DONE in 2.3.2: the punch clash and the
    Conqueror's clash both shake the screen of the two in it, harder, and of everyone near; the bubble (the clash's sphere) much bigger at a high level, against the bosses too.
46. The Oni's hall (2026-12-28): "the stronghold hall in Oni can never be found. [...] I can never find them with the locate command." DONE in 2.3.2: find out why /locate never finds it and prove it with the island
    maths over many seeds.
47. Kingbreaker in the first person (2026-12-28, with a picture: the bare forearm in the lower right corner, the gathered air and its rings far off in the middle of the view): "also king breaker first person... your
    first person tool is ass". DONE in 2.3.2: the fist cocked and seen, all that gathers on it drawn on it, the punch thrown through the view; the previews take the hand's own field of view and the world's as the
    game has them.
48. The buildings (2026-12-28): "buildings are taking ages to spawn most of them (villages and vaults)". DONE in 2.3.2. The causes: all that is worked out for them ran on one thread of the lowest priority, which
    gets no time while land is being made; what is put up got 3 ms a tick however much the tick had to spare; and once a player had been about for 40 seconds a find waited for 96 blocks' distance or for nobody to
    look. Now two threads as pressing as the land's, the nearest first; 3 to 14 ms by what the tick has to spare; 40 blocks; the next one begun at once.
49. The vaults' guardians (2026-12-28): "also the bosses are black...". DONE in 2.3.2. The guardian was lit by the light at its head, 8 blocks up. The lamp over it sits in the eye in the ceiling, which opens (and goes) once the third
    trial is over: from then on there is no light at all up there, in all three vaults (measured). It now takes the brightest light round it (Colossus.LAMPS); VaultTests.guardianLit keeps it so.
50. The dungeons start over (2026-12-28): "after a dungeon is finished the player should safely be teleported outside if hes inside along with any npc, all the dungeon resets, levels randomize, boss is revived and the gate closes."
    DONE in 2.3.3 (vault/Renewal, VaultState.renew, VaultServer.closes/renew/mend). A minute's warning once everyone inside has had their share, five minutes after the fall at the latest; everyone and everything living is
    set down on firm ground before the door; the three trials are dealt anew by a round number, the relics asked and the chests' places stay. The door's lock goes by player: whoever's share still rests cannot set a relic, whoever's
    does not can, so nobody locks the others out. Fair for all: nobody loses what they have not taken yet, nobody empties it over and over for the rest. Then (with a picture of "You have had your share of
    this vault. It holds another for you in 2 h 59 min." and one of the shaft of light in the middle): "make sure the items from the chests are wiped and re-randomized (the gate up top cannot be unlocked or items placed on the gate
    till the thing in the image also resets (after it closes) and upon unlocking every door, the middle light vanishes (before the last gate on the floor opens)".
51. The guardian's swings and its cloth (2026-12-28): "the vault guardians animations are going inside it's own head during swings sometimes, and the pants,,, players reporting it looking and I quote "a large penis in between
    their legs"." DONE in 2.3.3. Its arms cannot close over a head that broad: in the slam both hands went through it for 13 ticks (94 small blocks of the left forearm at worst), in the sweep the left arm through its chest.
    Both blows are one-armed and broad now; the narrow cloth before and behind is a war skirt all round. VaultTests.moves counts the blocks in its head in every move of all three and lets nothing hang between its legs.
52. The last chapter, sweep a: lag and performance. DONE in 2.3.5. Read through: 253 methods run by server ticks (nearly all return at once when idle), 76 drawing handlers (all behind empty lists), every load of land by force (each
    behind "only if it is there"), what is saved, what is sent, no block entities at all. The cost was in crowds: the women's figures (client/render/CurvedBody, 28 us each a frame) and the Grand Fleet clothes (armor/ClothDrape)
    had no detail for distance. FigureDetail (20 to 30 blocks, 8 steps) now fades them: 40 dressed women in motion 7.3 ms a frame near, 3.2 ms far. Players are always drawn whole; so is everyone through a spyglass or a sight.
53. The swords once more (2026-12-28 and 29, with two pictures): "THE FIRST PERSON IS ASS FOR EVERY SWORD, THE RIGHT CLICK IS ASS FOR SABERS", then "why tf is the katana and saber rotating in the hand". DONE in 2.3.6.
    The cause: the solver kept the arm from turning about itself, so the wrist had to do all of it, up to 170 degrees in one cut, and the idle turned the blade for show. Now the hand is closed on the handle for good
    (tools/broad.py `closed`, sword/DrawView.inHand, sword/SwingView): the blade leaves the fist over the thumb, the arm cuts, the wrist only cocks. SwordTests.swingView holds every first-person clip to it. The crackle
    of Ryou runs along the curved steel (DrawCrackle.held, laid; Bolt.halo) and no longer beside it.
54. The vaults' doors and their number (2026-12-28): "right clicking on a vault door with any relic unlocks it any way" and "Vaults should only exist 1 of each per minecraft map, no more than a total of 3 (1 of each)". DONE in
    2.3.6. The door took whatever it asked for out of the pack; now only the relic in the hand counts, and only one it asks for. ruin/VaultIsles: one of each to a world, one to a sea, from the seed alone. An older world
    keeps one of each, the one somebody has begun on, else the one most players know, else the nearest to the middle of the world; the rest are taken out of the land. A relic held up points the way, since three doors in a world want finding.
55. The last chapter, sweeps b to f. DONE in 2.3.7. b, multiplayer: what a move borrows from a body (its weight, its mind) was saved with it, so whoever left frozen in ice or in a will's gate came back weightless for good,
    and a creature under a finisher stood still for good when its land unloaded. server/Borrowed marks it while it is owed and gives it back at the logout, or as the body comes into a world; GuardTests.borrowed lets no
    move take either in any other way (a warlord, never saved, and the landing party, with marks of its own, apart). Flight needs nothing: the game resets a survival player's at every login (PlayerList, loadGameTypes).
    Read through and sound: the client's packets, the world memory, the clashes, terrain put back at a stop. c, exploits and the economy with the townspeople: sound. d, size: nearly all of the jar is in use; the
    unplayed recordings are left out (build.py `unheard`, over every sound now). e, commands: /hp kibble gone; OpModeTests.gated holds everything but /hp board to operators. f, structures: loot by player, vaults
    sealed, gold leaf worth nothing: sound.
56. The saber's left arm (2026-12-29): "why is the left arm of the player just suddenly snap into like a T-pose state?", "It is literally only the saber that does that shit [...] nor why does it even stand up like that." DONE in
    2.3.7. It was designed as a fencer's, raised 76 degrees behind at rest, and jumped between fixed poses in the cuts, up to 51 degrees in a tick; the pose check looked at the sword arm alone. Now it hangs and swings with
    the body (tools/blade_moves.py `hanging`), 20 degrees from hanging at most and 16 a tick (39 with the hand on the scabbard). tools/sword_anims.py `free_arm`, in the build's own check, refuses it past 45 and 20. The katanas' is as it was.
57. The legs (2026-12-29): "make sure that the like while walking, the animation doesn't cancel the feet animation, like the legs, so they actually work even if you're swinging." DONE in 2.3.8. 55 sword clips (every Kanabo
    swing, the held cuts, the draws) and 20 of the arms' other moves set the feet, and held them there on the move. client/WalkingLegs keeps the legs as the game has them, below every layer, and gives them back above the moves' as
    far as the player walks; standing, the stance stays. Kicks, dodges, flights and scenes keep their own; Napoleon's too (the Soul fruit's). style/WalkLegs says which; ClipTests.walking lets no new clip set the feet unnamed.
58. The Legend by command (2026-12-29): "the command isn't really working [...] /HPOP, it should set your legend level to at least a big number [...] a command like /HP legend space, then the stat, and then the number". DONE in
    2.3.8. The cause: with op on every command that sets points is refused, and op itself read each Haki at its cap, Legend I. Now op reads Legend 100 in all three, and /hp legend all|armament|visual|conqueror <n> sets it,
    with op on (for as long as op lasts) and off (for good, a Haki in chains opened with it).
59. The family of whoever is offline (2026-12-29): "What happens if the server's left on, you leave, but your spouse stays in the server? [...] they all become completely invulnerable, like immune to everything, including
    fishing, like being pulled by anything, fishing, attacks, conquer abilities, everything." DONE in 2.3.8. server/Kin.alone: partner, children, those aboard and the crew of a player who is not on the server. It stands behind
    boss/BossGuard.immovable (asked before every hold) and FruitUtil.foe (every fruit's targets). They strike nobody meanwhile, so nobody can leave unbeatable guards behind.
60. The last chapter, first sweep (item 38; 2026-12-29: "final part time, the massive sweep"): "no crashes allowed", "economy 100% bullet-proof", "exploit tester", "OP only commands 100% locked". DONE in 2.3.9, measured this time:
    - Crashes: whatever is drawn, saved, struck or opened was outside patch/Guarded; now 1,521 places are in (client/DrawGuard puts the pose stack and the buffers back; proven with the game's own classes). The world's files go
      through server/WorldData (beside, then in place; mended and laid by at every start; no reader believes a count or a name; WorldDataTests).
    - Packets: 880,000 of garbage and forged ones to all 44 client messages, no failure. Economy: 2,213 recipes against 646 goods and 801 prices, no loop (only cooking earns, and a town's till bounds it). Commands: the game's own
      dispatcher asked as a player: 2 of 306, /hp and /hp board. Memory: server/WorldMemory.times.
    - NOT done: a load test in a running game (no worlds are made here).
61. The last chapter, second sweep ("Push the mod to it's limits"): a server that stays on. DONE in 2.4.0.
    - Time: the world's clock plus a frame's part was added in float (25 places): a second of animation has 1,200 moments on a new world, 21 after 5 days, 6 after 30. Now in double; WorldDataTests.clock looks. The same
      in the two locked fruits' own classes (8 lines of 7 files), with HexB1tDev's leave ("yes but make sure not to change anything of the looks"): compiled before and after, 279 methods are the same and 8 differ in that sum alone;
      tools/dev/locked.sh takes that one word out of those files and wants the rest as it was.
    - Size: a text past 65,535 bytes is saved by the game as an empty one. RuinServer and RuinChests kept texts that grow with the world: 6,000 entries of each written and read back by the game's own code, all lost before, all kept
      now (server/WorldData.paged). Packets are capped under their limits; everything that is put into the world has a life.
62. "HexPiece Chapter 1", the last update for the coming months (2026-12-29). DONE in 2.4.1, the release titled "HexPiece Chapter 1":
    - Quests only from a custom board in towns: town/QuestBoard (an entity, never a block: BoardSpot finds its place, BoardArt is its model), server/QuestBoards, quest/Board (what hangs where), Dailies (30 jobs), Contracts (39),
      training (pq_*) taken once at its first stage, milestones (lt_/rf_) counting by themselves. Five carried at most. ui/BoardView, client/BoardScreen.
    - The Quests tab anew: ui/QuestsView (In hand, Training, Milestones), quest/Hints (picture, symbol, where to go), "Lead me" to the nearest board (Marks "b<x>:<z>").
    - A player's bounty: wanted/BountyClaim, server/PlayerBounty (BountyTests).
    - A vault's twenty minutes, thrown out with a tumble, three hours of rest: vault/VaultState (TIME, REST), ui/VaultClockView (VaultTests.clock).
    - A release with a name of its own takes it from its notes' heading (build.yml, VersionTests).
63. The great foes too strong (2026-12-29): "Ive had reports already that the Kraken, Pyrrhax and the guardians are too strong, so strong that even at max level is super hard also the warlords". DONE in 2.4.2, FightTests weighs it:
    - Cause for the two legends: armour (12, 10, 4) on a foe whose blows are divided to fit Minecraft's 1,024 health; armour stops the most of small blows, so it took 48% and 40%. No boss/Vast (health divided) may wear armour.
    - Before, someone with every point, alone, a blade's plain string alone: Valeria 8 minutes with 7% of her blows allowed to land; Pyrrhax at the farthest 13 minutes, the Kraken 30. Now 3:40 with 45%, 4:10 with 60%, 7:10 with 59%.
    - Seas.LEGEND_BLOW: the legends' blows have their own curve, no longer the pirates' (8 to 14 times). The siege's commanders and the Dread's floor came down with the warlords. A coated bare fist's added damage is divided too.
64. The first person of the Supa Supa no Mi and the fists of the Magu Magu no Mi (2026-12-29): "know that the first person of the blade blade fruit is supper buggy and the fists of Magma are all off, magma needs a complete overhaul in this update too". DONE in 2.4.3:
    - Supa, the cause: the game draws one hand, turned about the wrist, and the steel hung on the body's arms, which are elsewhere. Now both arms are drawn as limbs: style/OwnArms (tracks a clip, eased), supa/SupaArms,
      client/ArmsPass (in place of the game's hand). OwnArmsTests walks every clip: no jump, no cut end in sight, blows on the crosshair, broad cuts.
    - Magu, the cause: the fists were puffs hung beside the hand. Now the arm itself is lava rock: magu/LavaRock (the rock), magu/LavaArms (what of each arm is rock, by clip), magu/MaguArms (the first person), client/magu/MaguClient (on
      the posed arm). MaguArt and MeigoArt redrawn (rock, chunky fire, solid smoke), 14 clips by tools/magu_anims.py, fists off either hand in turn. Previews: tools/preview/LavaShots, MaguEyes, ArmsEyes, RockEyes.
65. "push another update called Chapter 1 / and delete all others. / Final final sweep as well" (2026-12-29). DONE in 2.4.3, the release titled "HexPiece Chapter 1"; the releases before it were deleted once it was out, their tags stay.
    - The sweep over 2.4.1 and 2.4.2: 66,000 forged packets, no failure; 2,213 recipes against the prices, no loop; 2 of 306 commands open to a player (/hp, /hp board); every saved file cut, lost and overfilled, nothing lost.
    - Found and mended: 36 licence lists named SOURCES.txt, which the game reports as 37 errors at every start (now sources.txt); a quest board that came back up when its answer arrived after it was put away (S2CBoard.opens).
66. The crews' blades and rarer rare ones (2026-12-29, with HexPiece-Deckhands.zip): "These are all the new Common/Uncommon blades, mades and sabers, npcs use them and they are the most common possible, all the others will now be Rare or
    above. / these share the same animations but no special effects or anything", then "update the drops/chances making rare blades way rarer and release this as Chapter 1". DONE in 2.4.4, the release titled "HexPiece Chapter 1":
    - Fifteen blades (sword/Katana.patrol, art/deckhands, tools/deckhands.py): the clips, timing and right click of their kind, BladeTrait.PLAIN (no character, sparks, glint or named edge). The swordsman's own Haki moves stay his.
    - Pirates carry them alone (npc/SeaRules.katana, SeaFighter: maces off the back at half pace; client/npc/PatrolPoses, generated by tools/sword_anims.py; preview tools/preview/DeckhandShots) and leave one in 8 of 100 falls.
    - The eleven older common and uncommon blades are rare. TreasureBlades.OF and BEAST, Shares.BLADE 12 to 5: a rare chest holds a rare blade in 2.2 of 100 (22 before), a legendary one a rare blade or finer in 3.9 (35 before), a mythical one in 11 (50 before).
      The first win over a warlord, a beast or a vault still always gives the blade.
    - The older releases: this kind of session may not delete releases (GitHub's answer 403); they are left to HexB1tDev or to build.yml's own cleanup (KEEP).
67. The maces in the first person (2026-12-29, of the first GIF of the Cooper's Mallet): "wtf is the hammer's first person". DONE in 2.4.4. The cause: a mace had a blade's cuts, laid across the view, and its head, at the far end of a long shaft,
    was off the screen for nearly all of each: an arm and a stick. sword/SwingView.blow: arm and shaft one lever about the shoulder, the head over the crosshair, stopped in sight; DrawView.chargeBlade the same for the charge. The Kanabo
    too; Napoleon (the Soul fruit's, locked) keeps a blade's cuts. SwordTests.maces holds the head on the screen. The preview (BladeShots) also began each next cut at a blade's pace; it now waits for a mace's.
68. The blade hopping in the hand (2026-12-29): "while holding a sword mostly katanas, the blade in hand unsheathed is hopping back and forward as if trying to unsheath and sheath", then "sabers are confirmed to be doing the same". DONE in 2.4.5. The cause:
    since 2.3.6 tools/sword_anims.py closes the hand 1.1 px further down the handle (HOLD) at every beat it is told of, and left the ticks it adds between two beats at 0: the blade slid 1.1 px along its handle at each beat and back, once a second in the
    guard, every 1.3 s in the idle, and in the charge, the drawn iai, the clash, the draw's and the sheathing's hand. densify now carries the hand's place from beat to beat (held_at); eleven clips written again, the arms the same to the last digit.
    SwordTests.steadyGrip fails on any of them that hops.
69. The sweep (2026-12-29): "Do a massive bug sweep, improvement scan, glitch scan". DONE in 2.4.6. Run on a real Forge 1.20.1 server with players driven by script (every fruit, Haki, sword and gun, a siege, a voyage, hold-ups, the Gates, the towns' talk,
    market, crew, bank, deeds), and by reading. Found and mended:
    - Trade-ups and conversions of a ship had never worked: the new hull was blocked by the old one (FleetShip.takesPlaceOf). A restart left those aboard in the sea (server/LastOut). /hp board could strike a sound ship off and stood players on the
      wrong deck of the four starting hulls (ShipBoard.looked, DeckNav.byHelm).
    - The server stood still while the ground of islands not made yet was asked for (Loaded, server/Crossing, server/LandHeights); a town is found in a third of the time. Ships' models are read ahead at the start (fleet/ShipTypes.ahead).
    - About forty refusals never shown since the hotbar's messages went (ShipyardServer.refuse/tell, client/MenuWord). Grudges of townsfolk silent and for good (npc/SeaBonds.mended).
    - Known and left, seldom: FamilyRoll and TownJob.rest still read a chunk at once.
    - The first person's arm ended in mid-air halfway through the draw, the sheathing and the draw into the charge (DrawView.swordArm: the forearm drawn out until its end is out of the view; SwordTests.wholeArms).
70. Hexes by hand (2026-12-29): "Whenever you're holding X's, like in any form, you gotta right click them to send them to your purse. That is a requirement. Like you can't just like pick it up and instantly goes there". DONE in 2.4.6 (hexes/HexItem,
    server/HexServer.hand): whatever is picked up, dug up, robbed or found is a pouch in the pack until it is right clicked. Pay (quests, bounties, events, sales) goes to the purse. Leaving a fight drops the pouches with the purse.
71. The guns in the first person (2026-12-29): "the gun holding poses are still wrong in first person. I don't like the way they look at all". DONE in 2.4.6: gun/GunAimView and RifleAimView set anew, the fist round the middle of the grip and the whole gun
    in view, larger; previews tools/preview/GunEyes and AimShots; GunTests.held.
72. The sabers in the hand (2026-12-29): "The saber also, they feel pretty weird. It's like the hand is not properly gripping it. It's just like the tip of it". DONE in 2.4.6 for every sheathed and drawn blade (HolsterView.REST, REST_SABER,
    KatanaGrip.SABER); preview tools/preview/HiltEyes.
73. Bullets (2026-12-29): "bullets should be required to fire a weapon. We should add a bullet icon, icon to be like craftable", then "They're just like little balls, just like the cannons, but smaller" and "Item in your inventory, bro. Like, why are
    you complicating things so much?". DONE in 2.4.6 (gun/BulletItem, hexhaki:bullet): lead balls in the inventory, one a shot, iron ingot and gunpowder for 8, free in creative only. No counter on the screen, no other kinds.
74. Towns not built (2026-12-29): "people report villages are not spawning anymore" (picture: a dealer, townsfolk and a quest board in an open field). DONE in 2.4.7. Cause: the stub of ChunkPos gave its final x and z the value 0, which
    javac writes into the classes that read them (server/TownWorks.made): every chunk was taken for chunk 0 0 and no town had been built with its land since 2.1.2. build.py check_stub_constants fails if a stub does that again. Worlds explored since:
    an island saved as made with its town by an earlier version is judged anew (TownWorks.Saved.unsure, "Whole", Isle.bare), and server/TownJob builds the town once everybody is 24 blocks off its ground, round whatever players put up (TownWork.full).
75. The Sea Living book's Ships tab (2026-12-29): "the Sea living should have all ship recipes in it in a Ship tab including all craftable items, grappling hook, crate spear etc". DONE in 2.4.7 (tools/ship_book.py, assets/hexhaki/cooking/ships.tsv,
    cooking/SeaBook.ships/groups, ui/SeaLivingView SHIPS): 11 ships, 10 parts, 4 of gear, 54 figureheads, 187 pieces of furniture. build.py fails if the table is not the jar's recipes'.
76. The book at the start (2026-12-29): "and be given to everyone at the start of their jorney". DONE in 2.4.7 (server/SeaBookServer.give): once a player, on setting sail or, already at sea, on joining.
77. Marines and bounty (2026-12-29): "AT 0 BOUNTY marines DO NOT GO AFTER YOU". DONE in 2.4.7 (npc/SeaRules.after, for Marines ashore, Marine ships and the Manhunt): only a bounty, a crime where one stands or a blow struck first brings them.
78. The figure in the inventory (2026-12-29): "wearing armor as a girl and opening inventory the chest should not bounce at all (IN INVENTORY", "its currently twitching a insane speeds". DONE in 2.4.7 (FemaleFigure.sway: at rest in every menu).
79. The guns' hold again (2026-12-29): "also is this what holding a gun now is?" (picture: the flintlock's grip standing out of the end of the arm). DONE in 2.4.8 (gun/GunAimView GRASP/LONG_GRASP, larger(gun); gun/RifleAimView GRASP): the fist close behind the
    trigger, the forearm across from the right, the grip through the hand and its butt behind it. Judge a hold by whether the grip is seen to go INTO the hand and come OUT of it, never by the gun alone.
80. Earrings (2026-12-29): "players report earings should be pointing forward now at the player's cheeks" (picture: the Gold Hoops flat on the side of the head; read as "not at the cheeks"). DONE in 2.4.8 (jewel/CrownArt.ears, FORWARD: the hoops and the emerald
    turned to the front on a wire that holds them clear of the head; the pearls are round and the ear cuff lies on the ear by design).
81. Heat too hard (2026-12-29): a player's report, "Heat system is way too roothless, marines in boats are coming by the 3 at medium heat, its ridiculously hard to even stay alive". DONE in 2.4.8 (wanted/WantedRules.warships, one limit for landing, blockade and the
    sea's own warships; WantedServer.came and Crime.BEAT_*: those sent for a player hardly add heat when beaten; hunters, squads, landings, cooling, BlockadeRules.FROM 4 and SHELLS_FROM 5).
82. Chests too full (2026-12-29): a player's report, " too many items in normal crates, uncommon and rare." (read as the common, uncommon and rare chests). DONE in 2.4.8 (fleet/CrateLoot DRAWS and FULL, jewel/JewelLoot.ONE, treasure/TreasureBlades.CARGO); legendary and mythical unchanged.
83. Stunned by recruits; the maces (2026-12-30): "Show me the current gun and sword gifs in first person, people are complaining about the maces and getting stunned by low level marines over and over". DONE in 2.4.9. The cause: every hit of a sea fighter on a player
    stopped them (Impact's hit-stop), slowed them (a Finger Pistol 8 ticks, again after 5) and, at a string's end, knocked them down, with no pause; measured on a server, four recruits kept a player slowed 94% of the time, and killed a fresh one in half a second.
    style/FootingRules and server/Footing: by rank, with a grace of 80 ticks after every hold; the game's own half second between hurts against grunts and officers; no clash with a grunt. The maces: sword/SwingView HEAVY_*_RIGHT (a blow to the right ended end-on to the eye).
    What exactly is said against the maces beyond their looks (their pace, their knock-down between players) was not told: ask before changing it.
84. The guns' hold, again (2026-12-30): "Gun is still clearly wrong jesus". DONE in 2.5.0. The preview (tools/preview/GunEyes) was laid over a real screenshot of 2.4.6 and matches it; the pose was at fault: the elbow lay beside the gun, so the forearm crossed under the
    handle and the butt lay on the sleeve. gun/GunAimView GRASP, *_SHOULDER, *_TRIGGER, RELOAD_*, L_WAY; gun/RifleAimView the same, LARGER 1.45, STAND_TRIGGER. GunTests.gripped keeps it: the handle in the fist, its end hidden behind the hand, the elbow behind it.
85. The guns' hold, chosen (2026-12-30): "STILL NO", "That is NOT HOW YOU HOLD A GUN", and no fingers on the hand (the game's own block hand stays). Four holds were rendered side by side (A one hand, the handle hidden; B the handle showing, a larger gun; C two hands; D no arm) and
    HexB1tDev chose A. DONE in 2.5.1: gun/GunAimView and RifleAimView, the barrel ahead (LOW_LEFT 5 and 6) and the forearm in line behind it (*_SHOULDER). GunTests.gripped keeps both. Change this hold only from a picture HexB1tDev has chosen.
86. Visual Haki (2027-01-01): "improve visual [Haki] so it functions ... more smoothly", "I don't want to be able to see entities through walls. I just want to like predict ... where and when, like an entity is gonna attack me, and be able to like see where they're gonna move", "We need to improve it
    based on level. It's currently the only thing I'm not happy with in the mod". DONE in 2.5.2: haki/Foresight (what a point sees), haki/Strike (each thrower tells its next blow: SeaFighter, Warlord, Guardian, LegendBoss, Kraken, SeaBeast), server/Foreseer (who is in plain sight, when, where to),
    network/S2CPerceive, client/haki/Foreseen, ForesightFx (the ring, the line of a shot), Echoes (the image), ui/ForesightView (the arc). Measured on a server: blows of fighters, creatures and bosses called within two ticks, nobody told of behind a wall. Preview tools/dev/foresight.sh; ForesightTests.
    A new creature or boss that strikes by a clock of its own implements Strike.Thrower, or it is taken for a creature of the game.
87. The drawn blade's charge (2027-01-01): "When the blade's already drawn and you hold right click, like the animation doesn't play in first person, that it's like charging the move". DONE in 2.5.3: client/sword/HolsterHand had no view for SwordAnims.IAI_DRAWN and showed the blade as it is
    held; sword/SwingView.coil lays it across the view, drawn in as it builds, and QUICK_CUT runs on from there. SwordTests.coiled; tools/preview/HiltEyes coil and iai.
88. A bounty out of nowhere (2027-01-01): "suddenly my bounty rose to like 328 million. Like, where the fuck did that come from? Like, out of nowhere. It was 0 and now it's 380". CAUSE: HexB1tDev's own rule of 4.5.2 (the bounty is updated every 5 Minecraft days): "Renown" was saved up unseen and published in one go.
    DONE in 2.5.3: the first bounty at once (wanted/BountyPosting.due), what waits for the next poster beside the bounty in the P menu (wanted/MyPoster, S2CProfile waiting and days), and every poster names its deeds (wanted/BountyTally, server/BountyPosters.count). The five days stay, as asked then. WorldTests.posters.
89. More at sea (2027-01-01): "more [sea] events. Like we already got whirlpools, but I want more random things like that. I want more stuff, like way more stuff". PUT OFF by HexB1tDev (2027-01-01: "Forget the [sea] events for now").
90. A stolen kiss (2027-01-01): "any NPC you should be able to attempt a kiss. There's like a chance that they accept it ... if you don't know them, like the chances are really, really low", "they'll ask you like, what does this mean that you just did? Like, do you want a date or something? Or like just slap
    you", "first you have to like shift close to them and it will start the kissing animation that the partners and spouse have. But there's a chance it'll push you away". DONE in 2.5.4: server/StolenKiss (leaning in, the answer, the question, together), npc/KissChance (the odds), npc/KissLines and
    talk/kiss.txt (the words), Kiss.SHOVED and Kiss.SLAPPED (tools/kiss_anims.py; npc/KissTable.Down), server/Hearts.first (a date with somebody who is nobody's yet), SeaTalkServer.gift (a meal for it). Only grown-ups: Child is no Civilian. KissTests.stolen, said. Preview: tools/dev/near.sh OUT COLS WxH SLAPPED:19:civilian_45:own/-1.
91. The heat (2027-01-01): "you kill a villager or something, and there's already like heat is already like at fucking half. It's a bit too much". CAUSE: a villager killed was 145 of 500, and every body an area move touched was one more crime. DONE in 2.5.5: wanted/WantedRules.Crime (a villager 48 in all), one
    flurry one crime a player whoever it lands on (WantedServer.wantedHurt, Record.struck). WorldTests.wanted.
92. Crates (2027-01-01): "they should have a drop chance of like crates. It shouldn't be guaranteed". DONE in 2.5.5: fleet/CrateLoot.LEAVES (45, 60, 80 in a hundred leave one or more). FleetTests.crates.
93. Ships stacking up (2027-01-01): "boats are stacking up ... It's ridiculous how many are showing up". CAUSE: a ship went only with nobody within 192 blocks, but the world moves nothing that far out: she froze on the horizon for good, and past 192 was not counted against the next; ships done with a landing, a
    blockade or a Buster Call cruised on for ever; wrecks never went. DONE in 2.5.5: SeaShips.over, SeaShipsServer.clear (asked by the level, not by the ship), FleetShip.leave, errand, settle, relieve; makeRoom; AROUND 288. FleetTests.
94. Conqueror's stun (2027-01-01): "they are not able to be moved at all when they're stunned ... They are still doing animations while on the floor. And they can still shoot you and drive ships ... their eyes should be closed and like, NPCs should not be able to do anything". CAUSE: the original's tick of a stunned
    body set its motion to nothing every tick, and only the body's target and path were dropped, never its mind, its post or its clip. DONE in 2.5.5: HakiFalls.pushed (patch VIRTUAL_REDIRECTS), HakiFalls.still (mixin/MobMixin on Mob.serverAiStep), cutOff, helpless; haki/StunFall.limp, rise; Tumbles.out, limp. Preview
    tools/dev/people.sh OUT COLS WxH stun:AWAY:t:LOOK:VIEW. LightningTests.stunned. A player's own skin has no shut eyes: only the sea's people's do.
95. Clashes (2027-01-01): "During clashes, some NPCs can also use abilities against you, even if they're clashing". CAUSE: a warlord's stars (server/Dreadfall) were asked for before the clash was, and nothing shielded the two of a clash of wills from anybody else. DONE in 2.5.5: Warlord.m_8024_, Dreadfall,
    ConquerorClash.attacked, SeaFighter (holds its fire).
96. The last fruit (2027-01-01): "a new mythical fruit that is going to be called the Yami Yami no Mi. We will discuss, which is a darkness fruit, and so I want you to propose moves for it ... this one has to be extremely well cared for. It is my favorite fruit. So the black, like, darkness, it should seriously feel
    alive and really, like, feels good to use ... This is the final one." Moves proposed in the chat first; no code before they are agreed.
97. The Yami Yami no Mi, agreed so far (2027-01-01): the eight moves as proposed ("I like that"), "but the darkness should be PURE black"; its icon is input/yami/yami_yami_no_mi.png (64 by 64, used as it is); "this fruit has to be ridiculously fun to use and cancel other devil fruits entirely".
    MOVES: Z Black Vortex (tap: one aimed at is ripped into the palm; held: everybody ahead, and bullets, cannonballs and beams with them), X Black Hole (tap: a pit under the one aimed at; held: it spreads from the feet and swallows trees, houses and people; the land comes back), C Liberation (tap: the Hoard thrown
    forward; held: it falls out of the sky), V Sink (into the dark and up where the eater aims; held: moving under it), B Devour (a short counter that eats the next blow), N Singularity (a ball thrown that hangs, draws everything in, falls silent and blows), M The Dark Awakens (a full Hoard: 60 seconds of every move greater), M again
    Black World (ends it: the sun goes out, every other fruit within is off, all is lifted toward a black sun, the fist closes). THE HOARD: whatever it swallows is kept and thrown back. Somebody caught with Z changes the next key: left click punches through them, X slams them into the pit, N seals them in the ball. WEAKNESS: no
    Logia body, blows always land and hurt a fifth more.
    CANCELLING: whoever the darkness holds has no fruit at all: no move, no form, no Logia body, whatever runs ends at once. The Seastone Cuffs' gate does this already (FruitSea.bound, server/Powers.refuse and passives, PikaMoves.inWater), and Powers.set ends Gear 5 from outside the locked files (GearServerController.endGearFive): the Nika fruit's
    own files are not touched.
    THE DARKNESS, as settled: "why does it have tentacles?" (the anime's frame and two GIFs sent: torn black with grey shards and a stippled edge, a vortex on a black hand, a sea, fire, a twister), "that looks horrible" (polygons), "looks good but fire on the player's back looks unnatural", "this whole move looks off" (the
    first hold). So: PAINTED BLACK INK (tools/ink_art.py paints the one picture, textures/piece/ink.png; yami/Ink, DarkArt and DarkMoves lay it on a few quads; client/yami/YamiFx gives them to the game). Never thin curls, streams or loops (they read as tentacles or hair), never flat polygons, nothing on the body:
    only the hand is black, and awake a low pool round the feet.
    BLACK VORTEX HELD: "pull them and grab them by the neck completely stunned, when letting go kick them hard on the chest ragdolling and pushing back hard" (a picture: held up by the neck at arm's length, hanging limp): YamiMoves.Grip, the arm straight out, the hand at the throat, the body limp with its eyes shut.
    BOSSES: sealed 2.5 s at most and not again for 10 s (YamiSeal.BOSS_SEAL, BOSS_REST). SOUNDS: Minecraft's own of the deep dark (tools/vanilla_sounds.py yami).
98. The darkness in the game (2027-01-02, pictures of 2.5.6): "problems with water again and this move doesnt look right" (the held Liberation's neck between ball and hand), the black sea cut into straight wedges on uneven ground, "Devour shouldn't exist, Z move should also absorb abilties of every size along with pulling",
    "black hole should last longer and only deal damage if the entity fully sinks like quicksand, entities and players can get out of it by spam clicking space or moving fast enough upon fully sunk, the entity is ragdolled and stunned for a while". DONE in 2.5.7. WATER: client/yami/DarkPass (the ink writes its depth
    into the particles' picture of Fabulous graphics). HELD: DarkMoves.call. GROUND: yami/DarkSea and client/yami/DarkGround (cut along the edges of the blocks). Z: yami/Mouths is the one place that knows the open vortices; fleet/Hulls.clip ends every power's line in one, UoMoves.explode, blowAway and
    server/Craters ask it before they burst, PieceNetwork.around shows what bursts there small, YamiMoves.darkStruck eats blows from ahead, YamiMoves.drink is what each is worth. X: yami/Mire (the rules), server/YamiMire (who sinks), client/yami/MireFx and ui/MireView (what is seen), S2CMire, C2SPull.
    YamiTests.onSteps, swallowed, quicksand. Preview: STEPS=1 puts steps into tools/preview/MoveScene's ground; VoidShots pit, spread, swallow; UiPreview mire.
99. Custom sounds for the darkness (2027-01-02). DONE in 2.5.8: 46 clips of its own for 28 events (yami/YamiSounds), mixed by tools/fruit_sounds.py ("yami") out of the takes in input/sounds/yami. Those repeated while a move lasts are cut to run into
    themselves at YamiSounds.DRAWS, CREEPS, HANGS, WORLDS and BREATHES ticks; every event fades over 24 blocks times its loudness. New: PULL, whoever mashes their way out of the Black Hole (server/YamiMire).
100. The awakening of the Yami Yami no Mi (2027-01-02): "Upon killing a user with the [Gura fruit] ... 3 of the moves that are the weakest ... the one where it rains darkness and dark awakens and perhaps singularity, get replaced with 3 Gura moves, improved, severely improved. Go check the show for the positions that
    Blackbeard uses ... ridiculously more violent and scarier to witness. The eyes should glow red whenever using those abilities, and the user can control both at the same time. Upon killing the player, there should be a cutscene where the player throws a blanket over the other user"; the idle with both hands up, looking at them and
    laughing; "Right click becomes the same as gura gura but improved and more violent, if held for 7 seconds it becomes a cutscene". DONE in 2.5.9. WHO: server/TremorTheft (the death that waits, the scene), server/Tremor (who has it, kept with the profile; gone with the darkness), TremorGuard (nobody touches the two). Only players are robbed:
    no NPC eats the Gura fruit. `/hp fruit awaken` plays the scene with one of the townsfolk, who comes for it and is gone after it ("a random NPC to simulate the animation"), as often as it is asked for; `rest` takes the tremor away. 2.6.0: "the fruit is removed from that user ... and it's returned back to the wilderness as a fruit that can be achieved from chests once again": the thief is not in the ledger, the fruit is free from the theft on. MOVES: server/TremorMoves; RMB Black Quake, C Void Breaker, N Earthrender, M World's End (YamiKit.BOTH).
    SETTLED LOOK: "The bubble should never have darkness only conquerors haki", "no DARKNESS IN THE GURA PUNCHES", "Bubbles are too big", "Bubbles also never go IN THE HIT ENTITIES", "the bubble should always be ... on the fist, never anywhere else", "the blue ball is Laws fruit not black beard", "player is standing too straight lacks animation".
    FIRST PERSON: "Bubble is too small in first person", "why are both hands on the picture? ... By default, only the right [hand] should be appearing ... left click should remain default Minecraft ... look at that fire ... on the first person" : the
    idle is seen from outside alone, a blow shows the left fist alone with the ball round all of it (TremorArms.NEAR), no ink smokes off a hand there. So: one small clear ball centred on the left fist (TremorClock.FIST, ROUND), the arm held well clear of head and body (TremorTests.bubbled checks every half tick of every clip), a charge seen in its cracks and lightning and never in its size, the whole body in every blow, both feet on the ground. Every blow is taken from Blackbeard's own in
    the story. IN THE AIR: "if the player's in the air, it's a different animation, and also no rocks at all. Like rocks should only appear like on the floor": TremorMoves.aloft picks the yami_quake_sky_ clips (TremorFx.hangs keeps the player's
    own game sinking slowly), TremorMoves.footing is the only ground rocks come out of. Art: yami/TremorArt, TremorRock, TremorHaki, Blanket, TremorEyes; clips tools/tremor_anims.py; the eyes sit on a skin's own (yami/SkinEyes). Preview: tools/preview/TremorShots, QuakeEyes.
101. The keys of the darkness (2027-01-02): "the singularity is now the B move in the Darkness Awakens is the N move, no? Like, why do you think just removing an ability and just leaving the key empty would just be okay?" DONE in 2.6.0: Singularity B, The Dark Awakens N; with the tremor Earthrender B, World's End N (YamiKit, YamiTests.kit,
    TremorTests.kit). STANDING RULE: when a move goes, the keys close up; no key is ever left empty between two others.
102. The laughs (2027-01-02): "if the player is a female, it should be one laugh. If it's a male, it should be another laugh. For now, the laugh of the male sounds like shit ... It doesn't even sound dark at all. It just sounds like a nerd trying to laugh." DONE in 2.6.1: new takes, deepened in the mix, a second voice far beneath, a dark hall
    (tools/fruit_sounds.py: voiced, halled); YamiSounds.laugh/chuckle(woman). Judged by measurement only: HexB1tDev got both as mp3 files and has not said yet whether they are right.
103. Black Hole (2027-01-02): "if the player stops holding X, then the move ends. If it's a tap, it's the one that it stays for like way longer." DONE in 2.6.1: held up to 12 s (YamiClock.SPREAD_MOST) and shut as X is let go; tapped it stays 30 s (PIT_LIFE), one pit an eater.
104. World's End as a cutscene ultimate (2027-01-02): "the M move of the darkness plus Gura Gura no Mi, I think M should be like a cutscene ultimate with spectacle looks. It looks good, sure, but it could use more style, more beauty ... Just better looking. Maybe also a combination like [Bajrang Gun], sort of. Like a really elaborate one though ... imagine like the
    player jumping really high up in the sky, then slowly and then like falling down and while charging the move, and then punching directly ... just try to do as best you can with a cutscene for the ultimate as well. And then do the sweep of the multiplayer". (M is N since 2.6.0.) OPEN, next after 2.6.1. DONE in 2.6.3: TremorScenes.end (beats, flight and cameras), TremorSky (the cracked sky), TremorMoves.End (server), TremorFilm (`sky` runs), clip yami_quake_end
    (tools/tremor_anims.py worlds_end); pressed, not held; the full Hoard and 12 blocks of open sky over the eater needed.
105. The sweep of PvP and multiplayer (2027-01-02): "run a big sweep of PvP and multiplayer interactions because I'm going to open the server today." The first part is in next-ai-2.6.0.md; DONE in 2.6.4. Found and
    fixed there: a body in a clash could be dragged out of it (BossGuard.immovable asks ConquerorClash.busy now) and a clash could begin with a body held in a scene (ConquerorClash.apart); CrowdControl refuses
    every hold on a crewmate or a protected player; the original's bladeSlash, nearestOnSegment and HakiProjection.fire pass them by (PiecePatch.spared); a lent flight is marked and taken away at the next
    login (FlightBack). Read and sound: the theft's own ends, the 45 C2S messages (forged packets were run in 2.3.9), late comers, the saved lists, kills and the ledger of a theft. Known and left: a body
    held by another fruit's cutscene as a theft begins is pulled by both for its rest; the locked Nika fruit's old pushes (GearServerController.shakeGround).
106. Sink makes way for Black Hole (2027-01-02): "[Sink] in the awakened version of the Yami Yami no Mi ... we're gonna replace it with black hole. So [Sink] is gone. In V will be black hole from the Yami." DONE in 2.6.2: with the tremor RMB Black Quake, Z Black Vortex, X Earthrender, C Void Breaker, V Black Hole, B World's End: nothing on N, no key
    left empty (YamiKit.BOTH, YamiKit.both says what a key does there, YamiMoves.State.down which move it was). The darkness alone keeps its own keys, Sink on V among them.
107. The quake, looking ahead, harder, and no spikes (2027-01-02, two pictures): "the right click of the Gura no Mi ... I don't want the player to look to the side. I want it to look forward ... at max charge, I want it to be more violent. And I don't want these spiky rocks, bro. I want the terrain to break and bend in all versions of this quake. But I don't want these
    sharp rocks." DONE in 2.6.2. CAUSE of the look: the clips turn the whole body to wind the blow up, and a head they do not key goes with it. style/Gaze says which clips, client/GazeAhead turns the head back. GROUND: yami/TremorBend (pure: how far each column goes, which pieces are thrown up), server/GroundBend (the real ground, through Scars; the
    Gura's ultimate uses its column too), client/yami/TremorGround (the pieces out of the world's blocks, the dust), yami/TremorSea (crowns where there is water). TremorClock.jabbed, struck, ruined, rent, shaken, ended are the shapes of each blow. STANDING RULE: no spikes of rock in any version of the quake. Full charge: TremorMoves.Charge.strains,
    TremorScenes.AFTER (the ground heaves twice more), TremorArt.ruin's lightning.
108. Black Vortex (2027-01-02): "it should pull entities like slowly, and it only kicks ... if the entity is held for the max amount of time possible on the vortex. Otherwise, just lets them go if the player decides to cancel it early." DONE in 2.6.2: YamiClock.draws, OPEN 100; YamiMoves.shut(takes), Grip.open; YamiTests.hold.
109. The Soul fruit's new looks (2027-01-02), after the cutscene and the sweep: "here's a replacement afterwards for the [Soul] fruit. We're gonna have to enhance the particles of nearly every move, and the homies are gonna replace with these models, including Napoleon's sword. You're gonna have to add the animation of the sword popping out ... But remember, Napoleon is still
    paintable. The abilities stay the same. It's just we're reworking the way it looks." The models: input/homies_v5/HexPiece-Homies-V5.zip (Zeus and Prometheus calm and enraged, Napoleon as the hat and as the sword, with their clips, glow and dye layers; its README inside). This opens the looks of the Soru Soru no Mi, which was locked (the rules of the repository, tools/dev/locked.sh): its rules,
    damage, keys and timing stay as they are, and the Nika fruit stays locked with the art the two share. DONE in 2.6.8: tools/homies_bake.py bakes them into assets/hexhaki/soru/homies.rig and textures/piece/homies (soru/HomieRig reads it, client/soru/HomieDraw draws it); the pop-out is SoulMotes.snap; the particles are soru/SoulMotes, used by SoruArt, MaserMesh, IkokuMesh, ConquestMesh and client/soru/SoruFx.
110. A kiss and a name (2027-01-02): "depending how notorious the pirate is, the more chances of the kiss being accepted by the NPC at any point, it should be increased as well. So if the pirate king kisses a woman, chances are they are gonna, wanna be with them. Or a man that gets kissed by a woman, likewise ... just increase the chances with the bounty." DONE in 2.6.2:
    npc/KissChance.fame, in chance and mine; server/StolenKiss.bounty. KissTests.stolen.
111. Checks (2027-01-02): "why do you check it before ... You take ages to ... give it a green light for everything ... It wastes so much usage and it's just so slow." So a version is checked in full ONCE, by GitHub's build, which publishes nothing that fails: here only quick.sh, static, proofs, locked and the suites of what was changed, then the push. No tests.sh all, no full.sh.
112. The awakened keys (2027-01-02), which replaces what 101 and 106 say of them: "Black hole on X. This is on the awakening ... Z is ... black vortex. X is going to be black hole. C is going to be singularity." "the M move is no longer even on M". "Let me make this very clear for you. Z, X, and C are dark moves. V, B, N, and M are free for the
    [Gura] moves." DONE in 2.6.5: with the tremor Z Black Vortex, X Black Hole, C Singularity; V Void Breaker, B Earthrender, M World's End (the ultimate is always on M), RMB Black Quake; N is free for a quake to come (YamiKit.BOTH, both; TremorTests.kit). Liberation, Sink and The Dark Awakens are the darkness's alone. STANDING RULE: these keys never
    move again unless asked for, move by move.
113. The Black Hole's ground (2027-01-02, a picture): "black hole is still super buggy ... the particles just vanish whenever absorbing some things, and it just leaves these weird ... effects ... We gotta fix the terrain adaptation." DONE in 2.6.6. CAUSE: client/yami/DarkGround read the land
    once as the move began, three blocks up and down: whatever was swallowed after that left the ink at its old height, or a hole in it where a wall had been. Now yami/Underfoot (pure) is read again all the time (a fourth of it a tick) and the ink falls where its ground has gone; DarkSea.side creeps up a wall and hangs over a brink; the surface is one
    painted whirl (tools/ink_art.py whirl, Ink.WHIRL_Y), no longer a strip pinched to a point; YamiHole.Spread.SHORE, Pit.weeds. Preview: HILLS=1 moves.sh VoidShots spread. YamiTests.underfoot.
114. Napoleon's blade (2027-01-02, a picture of the new model): "better the texture of the blade and make it pointier and less square". Goes with 109. DONE in 2.6.8: tools/napoleon_blade.py. Its curve was made flatter once and put back as it was at once ("Re-put it how it was"): the blade's SHAPE is not to be changed again.
115. World's End, higher and longer (2027-01-02): "it looks good, but the punch should last longer ... and the player is punching way too close to the ground. Like, it should jump higher." Then: "the player should like slowly float down to the floor, like from high up. It shouldn't be teleporting
    down to the middle ... of the blast radius ... And check the interaction with the ships too." DONE in 2.6.7. yami/TremorScenes: END_HIGH 100, END_MEETS 36, PRESSES (40 ticks of it), the drift END_FLOATS to END_LANDS (120 ticks); server/TremorMoves.End.turnsHome finds where they come down after the blow
    and sends it (TremorClock.SKY_HOME), no teleport but when the scene is cut short. Ships: the leap met the own ship's yards (363 of 1619 deck spots, TremorTests.rigging); now fleet/DeckState.passes leaves her out on both sides until her deck is right under them; Lines.sky; End.clear, End.openDeck.
116. Napoleon's size (2027-01-02): "we got to reduce the size of Napoleon a little bit. It's too big." DONE in 2.6.8: soru/NapoleonRules WORN_SCALE, SWORD_SCALE, TIP.
117. The Soul fruit in the first person (2027-01-02), which replaces 2.0.4's "no first person": "only specific moves should be in third person, not every single one of them. Like [Maser] Cannon is probably the only one that needs third person ... all the others should be like first person. And also make sure [Maser] Cannon comes off of Napoleon's tip, always."
    DONE in 2.6.8: style/SoulView.behind is soru_maser alone; the hands are soru/SoulArms; the beam's start is soru/MaserRules (HILT_*, TIP_*, measured on the clip with TIP=1 moves.sh SoulShots maser, at a player's own 15/16), server/MaserServer.pour aims from it at what the crosshair is on.
118. Napoleon in one's own hand (2027-01-02, after four tries): the blade must not go off to the left, must not be held by the handle's end, must not lie across the view; "flip Napoleon when the blade comes out forward so that the tip of the blade is facing the player's face". Of four holds shown he picked A, then: "when the blade is being held, it should not appear the handle". DONE in 2.6.8:
    sword/NapoleonView (drawing, holding, Ikoku Sovereignty), sword/SwingView.hooked (the cuts), sword/DrawView HAT_*; the fist is right under the brim and the handle is not drawn in any hand (NapoleonRules.grip own, NapoleonDraw.gripped). SoruTests.own. Preview: tools/preview/SoulEyes. STANDING RULE: this hold stays.
119. A fourth quake move on N (2027-01-02): of three ideas HexB1tDev picked "Build Horizon Breaker". DONE in 2.6.9 as it was proposed: the left hand grabs the air and rips it down; a tap slams everyone flying ahead into the ground, a hold is wider and takes the feet from those on the ground too. server/TremorMoves.Horizon (the key), flies (who counts as
    flying), Hauled (the way down: flight and elytra off, no boss moved, CrowdControl asked); yami/TremorClock "N: Horizon Breaker" (reach 18 to 36, all its numbers), messages SEIZE, SEIZE_OFF, TEAR; yami/TremorHorizon (the sky held and ripped down, no line along the floor); client/yami/TremorFx (Hands.seize, floors, gripped); clips yami_quake_seize,
    yami_quake_tear and both with sky_ (tools/tremor_anims.py horizon, in_the_sky); sounds horizon_seize, horizon_tear out of takes already there. Previews: TremorShots horizon, tug, skyhorizon; QuakeEyes "yami_quake_seize@36+yami_quake_tear". TremorTests.horizon. With it N is taken: none of these keys is free any more.
120. The Phoenix's moves, all of them redone (2027-01-02): "Better the phoenix moves all of them are to be redone yo be more creative, more of them and super fun to use for combos etc". OPEN, begun: the unfinished code is stashed in the working session, after 122 and 123.
121. The Uo Uo no Mi down a rank (2027-01-02): "then uo uo demoted to legendary". OPEN, after 120.
122. World's End's camera (2027-01-02): "the camera should never focus on the player falling down. It should focus down on the damage that the fist did". DONE in 2.7.0: yami/TremorScenes.damage (END_ABOVE, END_EDGE, END_WHOLE), from the blow to the landing on the place alone; TremorTests.fallen holds it there. STANDING RULE.
123. Napoleon's handle and his view (2027-01-02), what 118 meant by it: "I didn't mean delete the ... handle ... the handle should be in the hand", "the hand should be around" it; then "when using Napoleon, just give it a third person like the normal swords ... If you're using Napoleon ... you're going for the third person". DONE in 2.7.1:
    the handle is drawn in every hand, the fist round it (client/sword/NapoleonDraw); client/SoulCamera.blade turns the view to the one from behind while he is a sword in the hand, on his way in or out (X) and through Ikoku Sovereignty; style/SoulView.BLADE (over the LEFT shoulder: over the right he stands before the crosshair).
    Preview: tools/preview/NapoleonShots. STANDING RULE.
124. Maser Cannon again (2027-01-02): "not only does the beam need to be way more destructive and a lot faster, it should be like a really thin beam at first, but then enlarge suddenly ... really, really long and reach ... really, really far. Should take longer to charge ... The user points Napoleon straight forward ... horizontal ...
    Zeus and Prometheus ... each one of them looks at Napoleon. One of them blasts fire into the blade. The other one blasts the lightning. Both of them in the angry state, and then Napoleon fires the beam. But during this beam, the player cannot move or rotate the camera at all. It is meant to be very devastating considering it takes 3 souls."
    Drawn by hand on a picture of the old pose ("I said straightforward, horizontal ... The red is the blade position, and the green is the beam"): the blade runs LEVEL straight ahead out of the
    fist at the chest's height, only its hooked tip curling UP at the far end; the beam goes straight on from there at the same height, thin where it leaves and wider further out.
    Then, on a picture of the new pose with a green circle: "The beam should be coming from where the ... green circle is being highlighted, not the very tip of the sword": the circle is round the
    FRONT of the blade's curve, its outer edge, at the height of the hand. And "look at the pose": no arms flung out, a strong pose.
    DONE in 2.7.2 (soru/MaserRules, MaserMesh, server/MaserServer, tools/maser_clip.py; tools/preview now bends a player at the waist as the game does).
125. CHAPTER 2, version 3.0.0 (2027-01-02), the next big update, ONE release: "Update will be called chapter 2, and we're going to change the version to 3.0.0 and start counting from there. After this update, there will be no more chapters until I say so" (STANDING RULE: 3.0.1 and after carry no chapter's name). OPEN. Its parts:
    a. "where we are going to publicly announce Yami Yami no Mi with all of its traits and powers and perks in Quest": the announcement in the release's notes and the guide.
    b. "achievements for everything in the game, like eat your first devil fruit, kill your first marine, get a bounty of this, and that, whatsoever. Become king of the pirates, being like the final one, like the really hard one, obviously."
    c. "custom books that like tell the story of like the warlords and all".
    d. "more detail to the current warlords of the sea that are currently the NPCs, so they have more meaning aside from just being that one NPC that lives there".
    e. "I want people to comment on your jewels that you're wearing."
    f. "more reactions of you eating a devil fruit in front of them".
    g. "more engaging animations, like with everything ... some people like recoiling when they see like devil fruit power, especially the Yami Yami no Mi. That thing is terrifying."
    h. "better the admirals ... make them taller as well, and just more menacing overall. They're too meh".
    i. "pacifistas, which are basically like robot people that like walk around and like shoot like light beams from their mouths in hands, like basically the same ones as the light right click ... I don't want Kuma. I want like actual like of our NPCs, just like a bunch of big ones, you know, that are clearly robots. You should be able to tell."
