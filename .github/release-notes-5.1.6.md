# HexPiece 5.1.6

**Not tested in game yet.** The build and every test suite pass. I rendered the ships' rooms with their furniture from above,
from the sides and through cutaways, and checked each piece's facing and footing myself. Only you can test it in game.

This is the working ship furniture you asked for: "I want a lot of the things in the ships to be usable", the crafting table "should also
be usable as a crafting bench", "the item to be like furnaces to be placeable and craftable as well", "in the bottom lowest floor of the
ship where the cargo is, for every single one of them", "the big ship also needs a crafting table". It uses your cabin collection.

Your note about the sails and the flag comes next, in 5.1.7. The banner sails will be your flag over the whole sail, with no sail colour of
their own, and the flag's black will be pure black.

## Every ship comes with a crafting bench and a furnace

Every ship, the two flagships too, comes with a **Joiner's Bench** (a crafting table) and a **Cast Iron Stove** (a furnace) in her lowest
room, the galley.

## 62 pieces of furniture, craftable and placeable

Every piece of your cabin collection is now an item, crafted at a crafting table: beds, chests, lockers, trunks, bookshelves, stoves,
ovens, the foundry, tables, desks, chairs, lamps, rugs, pictures, plants and the rest. They sit in the ship's rooms, on the places your
collection gives each room.

- **Placing:** hold a piece aboard your ship and look at its rooms. The place it fits glows **green**: right-click to set it there. Where
  another piece already stands, the place is **amber**; where this piece cannot go, it is **red**. The reason shows over your hotbar
  ("Taken: a Cedar Sea Chest stands there", "A Captain's Single Bed does not fit there"). Only you see your own preview.
- **Tabletop pieces** (the tea service, journals, ink and quill and the like) only go on their table, and are taken up with it.
- **Taking up:** sneak and right-click a piece with an empty hand. It comes back as its item, with whatever it held.
- Only the ship's captain can place or take up her furniture. Nobody can place a piece where someone is standing, and a bed someone is
  asleep in cannot be taken up.
- The furniture is solid: you walk around it, and onto a bed, rather than through it. Rugs are walked over. Pieces never reach through a
  wall: you only aim at a piece in plain sight.

## What they do (right-click)

| Piece | What it does |
|---|---|
| Joiner's Bench | a crafting table |
| Cast Iron Stove, Brick Bread Oven | a furnace |
| Tile Galley Range | a smoker |
| Brass Foundry | a blast furnace |
| Apothecary Table | a brewing stand |
| Iron Anvil, Grinding Wheel, Loom | an anvil, a grindstone, a loom |
| Mapmaker's Desk | a cartography table |
| Chests, trunks, toolboxes | 27 slots each |
| Bookshelves | 9 to 27 slots, by their size |
| Naval Lockbox | 27 slots, for the ship's captain alone |
| Captain's Single Bed | sleep in it at night |
| Washstand | fills a glass bottle or an empty bucket with fresh water |
| Navigation Table | tells you her position, heading and speed |

The stoves keep cooking while you're away and glow when lit. They give the experience when you take the cooked things out, like a
furnace. Every menu closes when you walk away from its piece, when she sinks or when the piece is taken up.

Not usable yet: sitting in the chairs, the lamps lighting her up at night, the music box and the writing desk. Those come in later
versions. They can already be placed and taken up.

## Your ships from before

The corrected hulls of your collection have their rooms walled off with doors, and their old berth and chest slots are gone:

- A ship saved before this version keeps everything. Each of her old berths becomes a Captain's Single Bed and each old cargo chest a
  Cedar Sea Chest with its contents, set in her rooms.
- Anything that finds no place is handed to her captain the next time they're aboard.
- Old berth kits and chest kits in your inventory turn into the bed and sea chest items.

## Trading up

When you trade up at the shipwright, her furniture moves to the new hull piece by piece, with what it holds. A piece goes to the room
like the one it came from (her galley to the brig's fore galley). The new hull adds her own bench and stove if you bring none. Anything
the new hull has no place for is given back to you, with its contents.

The shipwright's counter now lists each hull's places for beds and chests ("Rooms: places for 1 bed and 4 chests; a bench and a
stove").

## Fixed while making this

- **Pieces facing walls.** Some places in the collection had their piece facing the wall a few inches away. The sloop's galley stove had
  its firebox door against the bulkhead; a chest, a chair and some side tables on the brigs and flagships were the same. Each place whose
  piece faced a wall close up, with open floor behind it, is now turned round. Wall pieces (charts, clocks, mirrors) stay as hung.
- **Mobs stuck at doorways.** With the new room walls, a mob following a path tried to cut the corner of a doorway and got stuck against
  its frame. Paths now check there is room for the body all the way, not just floor under it.
