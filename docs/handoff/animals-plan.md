# HexPiece: the new animals (HexB1tDev's request, after the fruit reworks)

HexB1tDev's words: "NEW ANIMALS! Add them to the appropriate places (they spawn in any biome both default biomes and terrablender/biomes o
plenty, doesnt matter.) (Get appropriate sonds from ElvenLabs, I can give you my API KEY to generate amazing sounds, construct beautiful
prompts for the sounds for each animal)." and "Make sure to make the spawns balances so they dont swarm the servers and avoid lag."

The packs, kept unaltered: input/animals/HexPiece_Wildlife.zip (10 Blockbench projects + Field_Guide.txt) and
input/animals/HexPiece_Giants.zip (31 projects in Giant fish / Giant bears / Island animals + Field_Guide.txt). Every project: Bedrock
format, cubes only (20 to 44), one embedded 256 x 256 texture, linear keyframes, its clips named in the field guides.

## 1. The bake (DONE, scratch: tools/animals_bake.py goes in with 6.1.9)

tools/animals_bake.py turns each project into GeckoLib's files exactly as Blockbench's Bedrock export does (its source read:
js/formats/bedrock/bedrock.js compileCube/compileGroup): assets/hexhaki/geo/wild/<id>.geo.json, animations/wild/<id>.animation.json
(clips renamed animation.<id>.<clip>), textures/entity/wild/<id>.png. **The keyframes are written as stored**: these projects keep
their keyframes in the Bedrock file's sense already (flipped the Blockbench way, the grizzly's upright_roar stood on its head and the
whale shark's bank_left turned its head right while rolling left; as stored both are right). Cube rotations ARE converted the
Blockbench way (checked: the Crownwood Elk's antler tines rise as they should; flipped they hang like a fishbone). A viewer
(scratch animals_view.py: fleet_view/beast_view's renderer, the pose sampled from the clip as GeckoLib plays it: radians(-x), -y, z)
rendered the wolf idle and gallop, the bear's roar, the lion, the elk, the whale shark: all right.

Ids: wildlife by file (frostfang, ironhorn, crownstag, mossback, sunmane, cragram, riptide, bluefin, grouper, manta); giants by name
slug (starwake_whale_shark, honeypeak_grizzly, ...). Sizes (blocks, length): wolf 6, bull 6.1, elk 4.9, boar 4.8, lion 6.6, ram 4.3,
reef shark 10, bluefin 8.5, grouper 9.1, manta 8.5 x 10.9 wide; bears 5.9 to 8.8; rhino 8, hippo 8.5, mammoth 11, bison 8, tapir 5.8,
anteater 7, pangolin 6.4, tortoise 11.5, crocodile 13.5, moose 8.4 (8.7 tall), hyena 5.6, red panda 5.7; giant fish 19 to 54.

## 2. The design

- **Versions**: 6.1.9 the framework + the Wildlife pack (10); 6.2.0 the giant bears and island animals (17); 6.2.1 the giant fish (14).
- **Entities** (package wild/): WildKind (one per species: id, name, LAND or SEA, temperament PASSIVE/DEFENSIVE/HOSTILE, health,
  damage, speed, hitbox, its clips by role: idle, walk, run, attack, hurt, death or recoil, special; its habitats as biome tags; its
  spawn weight and group; its sounds); WildAnimal (land, PathfinderMob + GeoAnimatable as npc/SeaBeast is) and WildFish (sea).
  Temperament: passive flees when hurt; defensive fights back what hurts it (and warns with its threat clip when a player comes
  close); hostile hunts players and passive animals near it. Every attack is the bosses' guard's business: none of them is a boss;
  fruit moves treat them as any mob.
- **Hitboxes**: square in XZ, so the body's middle: width about the model's width (not its length), height its standing height; the
  giants' long bodies (fish 19 to 54 blocks) may need parts (npc/SeaBeastPart's way) so a hit on the tail lands.
- **Spawns** (balanced, never a swarm): Forge biome modifiers (data/hexhaki/forge/biome_modifier/*.json, forge:add_spawns) by biome
  TAGS, so every biome of Biomes O' Plenty / TerraBlender mods tagged as forest, snowy, savanna, swamp, mountain, ocean ... gets them:
  frostfang #forge:is_snowy + taiga; ironhorn plains + #minecraft:is_hill; crownstag #minecraft:is_forest; mossback #forge:is_swamp;
  sunmane #minecraft:is_savanna + #minecraft:is_badlands; cragram #minecraft:is_mountain; riptide/grouper/manta warm and lukewarm
  oceans; bluefin #minecraft:is_ocean. Low weights (wildlife 4 to 8, giants 1 to 2), groups of 1 to 3 (giants 1), and a spawn
  predicate of our own (SpawnPlacementRegisterEvent): no more than 2 of a species and 6 wild animals within 96 blocks, giants 1 within
  160. They despawn far from players (unlike vanilla animals they are not kept forever), so the world never fills up as it is
  explored. The game's own mob caps (creature 10, water_creature 5 per player area) still apply on top.
- **Sounds** (generated with the sound-effect generator on the "HexPiece" environment: the key for api.elevenlabs.io is saved there
  as a network secret; never ask for it in chat; never name the service in anything published; credit as HexPiece's own sound effect,
  created for HexPiece by HexB1tDev): per land species ambient (2 takes), hurt, death, attack (hostile and defensive); the fish share
  splash, swish, snap, thrash. Prompts written with care for each animal (its size, its voice, a giant's weight, close-miked, no
  music, no human voice). Several takes, tools/sound_mix.py, judge the sheets, as next-ai-6.0.5.md section 3 says.
- **Items**: a spawn egg per species (creative tab), named, coloured from its texture.
- **Renders judged** in the game's own renderer path before shipping; a test (WildTests): every species' clips exist for every role,
  its biome modifier names real tags, the spawn caps hold, every sound event defined and credited.

## 3. Progress (6.1.6's session)

- **6.1.9, the Wildlife pack: READY** (the wild worktree's first commit, parked as docs/handoff/wild-6.1.9.patch when the session
  ends): wild/WildKind (10 species), WildRules (the numbers, the crowd rule), WildBrain (wander, rest, warn, flee, hunt, the strike on
  its clip's moment; land by path finding, sea by steering), WildAnimal (PathfinderMob, CREATURE) and WildFish (WaterAnimal,
  WATER_CREATURE), WildClips (reads the baked clips on either side), WildSounds; client/wild/WildPose (the clips blended by speed, the
  action, hurt and death over them) and WildRenderer (GeckoLib's object renderer posed by hand, as SeaBeastRenderer); PieceEntities
  WILD / WILD_FISH, PieceItems WILD_EGGS (Forge's own spawn egg) in the food tab, "HexPiece Seafood" (HexB1tDev: "wild life goes to the food tab"); PieceSounds registers
  WildSounds.events(); build.py wild_assets() (the packs pinned by SHA-256); tools/wild_data.py writes sounds.json, the lang entries,
  the egg models, the biome modifiers and the loot tables; 48 generated clips in sounds/piece/wild (SwordTests.ownSounds "wild");
  WildTests; release notes. New references proven: Mob.m_5545_ checkSpawnRules, LevelAccessor.m_46791_ getDifficulty,
  Difficulty.PEACEFUL, ForgeSpawnEggItem (stubs, api-allowlist, srg-shapes).
- **6.2.0, the giant bears and island animals: IN PROGRESS** (the wild worktree, after the first commit): WildKind has the 17,
  the bears' attack and warning are chains of clips ("rise+upright_swipe+lower": WildClips.length, WildPose), animals with no death
  clip fall on their side (WildRenderer), giants (2.4 blocks wide and more) spawn only where none of their species is near
  (WildRules.crowded(kind, ...)); wild_data.py has their habitats, drops and subtitles; their takes generated by
  scratch snd/gen_giants.py (about 70); still to do: mix them (sound_mix kinds voice, voice_loud), copy to sounds/piece/wild, run
  tools/wild_data.py, render and judge, the full build.
- **6.2.1, the giant fish: TO DO.** 14 species, 19 to 54 blocks long, clips hover, cruise, fast_swim, bank_left, bank_right, feed,
  their special, recoil (the specials 2.15 s, no position keys; strike about 0.9 s in). Hostile: hammerhead (hammer_sweep), angler,
  gar (side_snap), moray (ambush_snap); defensive: sailfish (bill_thrust), sturgeon, lionfish (spine_display as a warning), catfish;
  passive: whale shark, oarfish, mola, arowana, koi, coelacanth. Deep oceans only (#minecraft:is_deep_ocean), weight 1, one at a time.
  They need parts (npc/SeaBeastPart's way) so a blow on the tail lands, and no culling by their box (f_19811_, as SeaBeast).
