# HexPiece 5.4.7: Cooking in the World Living (your 500 seafood foods, fishing, recipes, the cookbook, the village cook)

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

You said: "Next patch, welcome to the new Cooking in the World Living expansion. Your first task is going to be to simply add these foods
all to the world. They are different fish that can be gathered from normal Minecraft fishing, and yeah, all the other foods are going to
be needing a recipe and a cookbook ... They're going to be able to be bought from a cook in a village."

## Your 500 foods are in the game

- **Every one of the 500 is a food item** with your own 64 x 64 picture from the pack and its own name. They are all in a new creative
  tab, **HexPiece Seafood**: the cookbook first, then the foods chapter by chapter.
- **The names are your pack's**, with the small words in lower case the way Minecraft writes its own ("Carrot on a Stick"): "Fish and
  Chips with Tartar Sauce", "Fish on a Stick".
- **What each one fills, by chapter:**

  | chapter | dishes | hunger | saturation | how it is made |
  |---|---|---|---|---|
  | The Catch (whole fish) | 46 | 2 (the bigger fish 3) | low | caught on a fishing rod |
  | Cuts | 21 | 2 | low | crafting table |
  | Sushi | 94 | 4, eaten quickly | medium | crafting table |
  | Sashimi & Salads | 27 | 4 | medium | crafting table, 3 cooked |
  | Fried | 70 | 5 | like bread | crafting table |
  | Grilled & Baked | 54 | 6 | high | 20 cooked, 34 crafting table |
  | Rice Bowls | 43 | 8 | high | crafting table |
  | Soups & Stews | 41 | 8 | high | crafting table |
  | Sandwiches & Wraps | 25 | 7 | high | crafting table |
  | From Every Sea | 50 | 9 | high | crafting table, 2 cooked |
  | Preserved | 29 | 4 | medium | crafting table, 1 cooked, 5 smoked |

- **A soup or a rice bowl gives its bowl back** when you finish it, like Minecraft's stews. They stack to 16, not 1.
- **A raw pufferfish, spotted pufferfish or lionfish poisons you and makes you hungry,** as Minecraft's own pufferfish does (without
  its nausea).

## Fishing

- **46 of them are fish you catch with a normal fishing rod,** in any water, beside Minecraft's own cod, salmon, tropical fish and
  pufferfish (Minecraft's own odds between those four are kept).
- **How often each one bites:**
  - 12 are common;
  - 18 are uncommon;
  - 13 are rare (the tunas, lobsters, octopuses, pufferfish, koi, goldfish, halibut, lionfish and mahi-mahi);
  - 3 are prizes: the swordfish, the marlin and the barracuda.
- About 3 fish in 10 are still Minecraft's own. Treasure and junk come up as before.

## Recipes

- **Every one of the 454 dishes has a recipe:**
  - 423 are put together on the crafting table, in any order;
  - 26 cook in a furnace, a smoker or on a campfire;
  - 5 (the smoked and dried ones) only in a smoker or on a campfire.
- **Four cuts can be made two ways,** for example a salmon fillet from your salmon or from Minecraft's.
- **Minecraft's own foods stand in for what Minecraft does not have.** The cookbook names each one for what it stands for:
  - wheat seeds = rice; dried kelp = nori;
  - an apple = avocado; glow berries = lemon;
  - beetroot = tomato or chili; a brown mushroom = miso or soy;
  - wheat = flour; a milk bucket = cream or cheese;
  - and the rest.
- **"Any salmon", "Any fish" and the other groups:** where a recipe asks for one of them, any fish of the kind will do, Minecraft's own
  cod and salmon included.
- **No two dishes' recipes can be mistaken for each other on the crafting table.** A test checks every pair.

## The cookbook

- **Made from a book and any fish,** or bought from a cook for 3 emeralds. Right-click it to read it.
- **It is a leather book lying open,** with a ribbon for each of its eleven chapters hanging from its edge:
  - **the left page** is a chapter's dishes, your own pictures, a page at a time (the mouse wheel turns the pages);
  - **the right page** is the dish you click, large, with:
    - what it fills, and how it is made (caught, crafting table, furnace or smoker) and how many it makes;
    - every ingredient, with how many of it;
    - for a group ("Any salmon"), its fish turning one after another.
  - **Click an ingredient that is itself a dish** to open that dish's page.
- **It opens where you left it.** It fits small screens too.

## The cook

- **A new trade for townsfolk: the cook,** a man and a woman, in a white chef's jacket, a toque and an apron (his checked trousers,
  her red piping). Townsfolk who come by can now be cooks. The ones you have already met keep their trades.
- **Ask a cook "What's cooking?"** and their menu board opens: a chalkboard in a wooden frame. On it:
  - the cookbook and the day's twenty dishes, something from every chapter;
  - each cook's menu is their own, and it changes every day.
- **Click a dish** to see what it fills, how it is made and its price, then **Buy** or **Buy 5**. Your emeralds are counted at the foot
  of the board. If you are short, it says how many emeralds you need. In creative it is all on the house.
- **Prices, in emeralds:**

  | what | price |
  |---|---|
  | a whole fish, a cut | 6 for 1 |
  | sushi | 4 for 1 |
  | sashimi, salads, fried | 3 for 1 |
  | grilled, sandwiches, preserved | 2 for 1 |
  | a rice bowl, a soup | 1 for 1 |
  | a dish from every sea | 1 for 2 |
  | the cookbook | 3 |

- **The server checks every purchase again:** the cook is still there and within 8 blocks, the dish is on today's menu, and you have
  the emeralds. What doesn't fit in your pack is dropped at your feet.
- **Command:** `/hexpiece spawn cook` puts a cook in front of you, who stays there.

## Questions for you (I went with the defaults; tell me if you want them changed)

1. **The Hex School cookbook:** you said this one should be exactly like Hex School's. I can't see the Hex School repository from this
   session, so this cookbook is built new in the mod's own style. Attach Hex School and I'll match it.
2. **Your pack has its own Cod, Salmon and Pufferfish** beside Minecraft's. Both are in the game; Minecraft's work in your recipes as
   "Any cod" and "Any salmon". Should yours replace Minecraft's on the fishing line instead? Default: both.
3. **The prices and what each chapter fills:** stronger, cheaper, dearer? Default: as above.
4. **No cooking station:** everything uses the crafting table, the furnace, the smoker and the campfire. Do you want a cooking pot or
   stove of our own later? Default: none.

## Next

Village 2.0 (real fishing villages on islands, the cook with a kitchen of their own among them), then the Navy's combat and the ships'
crews.
