# HexPiece: handoff at 5.4.7 (Cooking in the World Living), then VILLAGE 2.0 (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. Fetch it first: it is the newest. Push to the branch your session
names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.

Read with this file: docs/handoff/next-ai-5.4.6.md (whole), docs/handoff/next-ai-5.4.5.md (whole) and docs/handoff/next-ai-5.4.4.md
(whole: its reading list, the wake-ups, the personality, its section 3b VILLAGE 2.0, its rules in section 7).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS:** as next-ai-5.4.4.md says (list_triggers first, then send_later 305 minutes, human_schedule, "HexPiece wake-up (every
5h05)", the same message). This session's next one: 2026-12-08 03:27 UTC.

**FIRST PERSON IS CANCELLED.**

**THE ORDER, FROM HERE:**
1. Check 5.4.7's runs are green (if not, fix that first).
2. **VILLAGE 2.0: NEXT** (next-ai-5.4.4.md section 3b, the sources found so far in it). The cooks (5.4.7) belong in its villages: a
   kitchen or a tavern of their own.
3. Then the Navy combat, the ships' lag, the hull collection, crews, the waiting questions (section 6), and finally the full review, as
   next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.4.5 | the homies talk back, Block Homies with no Napoleon | green |
| 5.4.6 | the giant sea beasts: the new Lord of the Coast, the Sea Cow, the Sea Lion, the Sea Zebra | green |
| 5.4.7 | Cooking in the World Living: the owner's 500 seafood foods, fishing, recipes, the cookbook, the village cook | this push: check |

## 1. What 5.4.7 made

The owner, verbatim (2026-12-07): "Next patch, welcome to the new Cooking in the World Living expansion. Your first task is going to be
to simply add these foods all to the world. They are different fish that can be gathered from normal Minecraft fishing, and yeah, all the
other foods are going to be needing a recipe and a cookbook, exactly like we got in the Hex School mod. There is a cookbook already in
place there. This cookbook is going to be for later parts of the mod. They're going to be able to be bought from a cook in a village."
Then, while it was being made: "push when these foods and etc are done."

**The generator: tools/cooking_data.py** reads the owner's pack (input/food/Hex_Seafood_500_Named_Textures.zip, never altered) and
makes everything the jar needs. build.py calls `generate()` (seafood_assets) and `names()` (merged into the lang); `python3
tools/cooking_data.py build/cooking` writes the same files to a folder for the previews.
- **The chapters:** the pack's eleven categories, two pictures moved (MOVED: grilled_fish_on_black_plate to grilled_baked,
  peeled_shrimp to raw_cuts). The catch is the 46 whole fish (FISHING: their bite weights 10/5/2/1).
- **The recipes, planned by `plan()`:**
  - CUTS: the cuts from their fish (four cuts two ways, `<cut>_from_<fish>.json`);
  - COOKED: 31 dishes from one raw thing (furnace + smoker + campfire; the smoked and dried ones only smoker + campfire);
  - every other dish crafted shapeless from its words: its protein (PROTEINS, COLOURS, GENERIC, TWICE) and Minecraft's staples standing
    in for what Minecraft lacks (WORDS: wheat seeds = rice, dried kelp = nori, apple = avocado, glow berries = lemon, beetroot =
    tomato/chili, brown mushroom = miso/soy, wheat = flour, milk = cream, and the rest), a chapter's own extras (CATEGORY_STAPLES,
    CHAPTER_EXTRA), at most six things;
  - `conflict()` (a bipartite matching of what each ingredient accepts) keeps any two dishes, and Minecraft's own shapeless food
    recipes (VANILLA_SHAPELESS), from being made from the same things; 88 recipes take a tie-break extra for it.
- **Groups** ("Any salmon", "Any fish": 21 item tags under data/hexhaki/tags/items/seafood/) take Minecraft's own cod and salmon too.
- **The fish table:** data/minecraft/loot_tables/gameplay/fishing/fish.json replaced: Minecraft's four (cod 60, salmon 25, tropical 2,
  pufferfish 13, with their furnace_smelt when the hook is on fire) and the owner's 46. Treasure and junk untouched.
- **The table the game reads:** assets/hexhaki/cooking/seafood.tsv (id, chapter, method, count, ingredients, hunger, saturation,
  cost, lot, bite, flags) and groups.tsv (group, members, name).
- **Names:** the pack's, small words in lower case ("Fish and Chips with Tartar Sauce", Minecraft's "Carrot on a Stick"):
  `title_case` in the tool and Seafood.title in Java, the same for all 500 (CookingTests).

**The game side** (package `cooking/`, pure where it can be):
- **cooking/Seafood**: the table read from the jar (lazy, chapter-ordered), its groups and names.
- **cooking/SeafoodItem**: every food an item (PieceItems.SEAFOOD, the "HexPiece Seafood" creative tab, the cookbook first). Food
  values by chapter (the tool's FOOD); sushi eaten quickly; a bowl food gives its bowl back (finishUsingItem, m_5922_) and stacks to
  16; the raw pufferfish, spotted pufferfish and lionfish give poison II for 60 s and hunger III for 15 s (Minecraft's pufferfish
  without its nausea).
- **cooking/CookbookItem** (hexhaki:cookbook, made from a book and any fish): right-click opens client/cooking/CookbookScreen, drawn by
  **ui/CookbookView**: a leather book open, the chapter's dishes on the left page (a page at a time, the wheel turns it), the dish
  picked on the right (large; what it fills; how it is made and how many; every ingredient line with its count, "Salmon ×2"; a group's
  fish turning; an ingredient that is a dish opens its page), a ribbon per chapter. It flows to fit the screen (Layout.flow: the
  picture 48, 32 or 24 by the page's height) and opens where it was left. Its icon: tools/cookbook_icon.py (32 x 32).
- **The cook:** SeaTalk.Trade.COOK, CivilianRules.LOOKS 12 (a man) and 13 (a woman), painted by tools/npc_skins.py (`chef`, `toque`,
  `checks`). New looks go after the first twelve: a townsperson keeps its saved look, so nobody met before changes trade. "What's
  cooking?" (SeaTalk.Choice.GALLEY, Effect.GALLEY) opens the menu (server/SeaTalkServer).
- **cooking/Galley** (pure): a cook's day's menu (`menu(seed, day)`: the cookbook, then PER_CHAPTER dishes of each chapter picked by the
  cook's seed and the day), prices (the tool's PRICE by chapter; the cookbook 3 emeralds), `times` (1 to 8 lots, the cookbook one).
- **server/GalleyServer**: opens the menu (network/S2CGalley, id 60) and answers it (network/C2SGalley, id 61; PROTOCOL 51): the same
  cook alive within 8 blocks, the menu found again for today, the dish on it, the emeralds taken by ShipyardServer.pay (creative
  free), the food into the pack or dropped. **ui/GalleyView** + client/cooking/GalleyScreen: a chalkboard in a wooden frame,
  "Today's Menu", the grid, the dish picked with its price, Buy and Buy 5 (or why not), one's emeralds.
- `/hexpiece spawn cook`.
- **New proven names** (verify/api-allowlist.txt, the stubs): Item.m_5922_ (finishUsingItem), FoodProperties.Builder.m_38762_
  (effect) and m_38766_ (fast).
- **Tests: CookingTests**: the table (500, 46 caught, the chapters, the poison three), every ingredient known, the jar (every icon,
  model, name and recipe as the table says), no two crafted dishes' recipes clash (every pair, by matching), the fish table, the
  galley, and both screens at five screen sizes with every food and menu entry (no line over another, nothing off the page).

**Judged in renders** (tools/preview/UiPreview `cookbook`, which draws the galley shots too; tools/cookbook_icon.py; the cooks on
tools/belly_preview.py's body): the cookbook's pages at 480x270, 427x240 and 320x200 (it spilled at 320x200 before the flow; fixed);
the galley's board with the cookbook, a dish, too poor, creative, small and tiny; the cookbook icon at 16, 32 and 48; the two cooks
front, back and side (the grey band across the chest in that tool is its bust shading, on every townsperson, not the skin).

## 2. Defects I named and left

- Only the owner can see it in the game: the 500 icons in the inventory, the cookbook's and the menu's look in the real font, the
  fishing odds in play.
- The cookbook shows one recipe for each of the four cuts that can be made two ways.
- The cooks have no kitchen or stall of their own yet: they wander like any townsperson (Village 2.0).
- No sounds of their own for buying or for the cookbook's pages (Minecraft's own could go there: the sound rule).
- next-ai-5.4.4.md section 2 and next-ai-5.4.6.md section 2 stand.

## 3. NEXT: VILLAGE 2.0

next-ai-5.4.4.md section 3b, whole. Put a cook's kitchen or a tavern in the villages (the owner: "There should be bars and whatever").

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

1 to 29 as next-ai-5.4.5.md section 6 lists them (8 answered), 30 to 33 as next-ai-5.4.6.md section 6 lists them. Then:
34. (5.4.7) The Hex School cookbook: attach the Hex School repository if the cookbook is to be copied exactly. Default: our own.
35. (5.4.7) The pack's own Cod, Salmon and Pufferfish sit beside Minecraft's (Minecraft's work in "Any cod"/"Any salmon"). Replace
    Minecraft's on the fishing line? Default: both.
36. (5.4.7) Prices and food values by chapter (release notes 5.4.7). Default: as they are.
37. (5.4.7) A cooking station of our own (a pot, a stove)? Default: none, Minecraft's crafting table, furnace, smoker and campfire.

## 7. The rules that matter most

next-ai-5.4.4.md section 7 and next-ai-5.4.6.md section 7, all of them, plus:
- (5.4.7) The cooking data is generated, never hand-written: change tools/cooking_data.py, run it into build/cooking for the previews,
  and let build.py pack it. CookingTests reads the built jar's resources (the jar is last on the tests' classpath).
- (5.4.7) A new townsperson trade goes at the end of SeaTalk.Trade and its looks after the last of CivilianRules.LOOKS; tools/npc_skins.py
  repaints every skin, and the old ones must come out byte-identical (check `git status` on textures/piece/npc).
- (5.4.7) A new talk choice goes at the end of SeaTalk.Choice (they are sent by ordinal).
