# HexPiece 5.5.6: lighter ships at night (her lanterns' light drawn in half the pieces, worked out once)

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

From the list: the rest of the ships' lag (your "optimize the ships to make sure they don't lag"). 5.5.2 already stopped drawing a
ship's furniture and lantern light from far away. This is the other half: the lantern light up close.

## What changed

- **Before:** at night, within 56 blocks of a ship, her lanterns, lamps and stoves light her planks the way Minecraft lights blocks. To do
  that, every face her light reached was cut into squares about a block wide, and her light was read at each corner, **on every frame**.
- **Now each face is worked out once and kept.** It is only redone when:
  - her lights change (a lamp lit or put out);
  - the light around her changes;
  - the face itself moves (a sail in the wind).

  Her hull, decks, cabins and furniture stop being recalculated 60 times a second.
- **Each face is drawn in as few pieces as its light needs.** Light fades one level per block, so most of a lit plank is a plain slope.
  A run of squares that one piece can show within a quarter of a light level is drawn as that one piece.
- **On the Wyrm's weather deck under her 8 lanterns:** 60,465 squares became 30,084 pieces, half of what is drawn.
- **It looks the same:** in the render, the new drawing is at most 3/255 off the old, on 17 pixels out of 576,000.

## Still on the list (in this order)

1. The waiting questions.
2. Your Progression, Masteries & Quest overhaul (with the one /hp command and fruits only weak when FULLY under water).
3. The full review.
