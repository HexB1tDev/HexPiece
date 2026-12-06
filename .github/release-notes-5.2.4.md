# HexPiece 5.2.4: your grid of squares, furniture that rocks with her, and sleeping on the bed

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

This is the grid you asked for after testing 5.2.2, plus the two bugs you found while testing 5.2.3.

## The grid

You said: "distribute the entire layout of the ship into squares, and each decoration is a square or two or three, depending on their
size. You can put beds next to each other ... No more determined spots ... place every single one of them manually."

- **Every floor of every ship is half-block squares.** That's her hold, middle floor, weather deck and raised decks, read off her own
  model, so a piece stands flush on the planks you see.
- **Each piece takes its own squares by its size.** An oil lantern takes 1 square, a side table or a crate 2 × 2, a bed 3 × 6. A wall piece takes its
  width along a wall.
- **You place everything by hand, anywhere it fits.** Beds go side by side, crates go wall to wall, and a piece slides back flush
  against the wall behind it.
- **The placing squares lie on her floor.** Hold a piece aboard her and the squares it will take light up on the deck under it, with
  its outline. Green means it fits; otherwise the reason is shown ("Too near the Stores Crate", "Her deck above is too low for it
  there"). Nothing floats on a wall any more.
- **Shift + left-click rotates.** It turns the piece in your hand before you set it, or a placed piece in place.
- **No more fixed places and no more auto-place.** The Shipyard's Furniture tab only crafts. The piece goes into your inventory, and each
  row says where it goes ("3 × 6 squares of her floor", "hangs on a wall of hers"). A new ship comes empty, and her joiner's bench and
  stove come to your hands to set where you like.
- Small pieces still go on a side table or crate, and a crate on a crate.
- **Your ship's old furniture isn't lost.** On a ship saved before this version, each piece moves to the nearest square that fits it.
  Anything that fits nowhere comes back to you. A trade-up moves each piece to the same floor of the new hull.

### Nothing set into her walls

- I checked every piece at every square of every floor of all six ships, in every turn. No piece is set into a wall, a strake, a rail or
  a stair.
- Her stairs' feet and heads stay clear, so nothing can block a way up or down.
- A gun's mount is never a floor.

## The furniture rocks with her

You said: "the boat wobbles ... The issue is the furniture isn't wobbling with it ... make sure that things are actually solid once you
place them."

**Cause:** her furniture was drawn on her still frame, while her hull is drawn rocking (her float, sailing, damage and sinking
animations move her hull bone).

**Fix:** every piece is now drawn under her hull bone's own movement, the same way GeckoLib moves her hull. Her furniture rocks, rises
and sinks with her as one, and so do the placing squares and outline. A test pins this to GeckoLib's own order on every hull.

## Sleeping on the bed, not beside it

You said: "you're not sleeping on top of the bed. You're sleeping literally like on the side of it, like on the floor."

**Cause:** Minecraft lays a sleeper in the middle of the block their bed position names. A HexPiece bed is no block, so a correction
from the ship's sync could put you on her floor beside it.

**Fixes:**

- The server keeps you on the bedding.
- Any move it sends while you sleep goes back onto your bed.
- If your game ever loses track of the bed under you, it finds it again within a moment and lays you back on it.

## Next

1. Her deck lanterns crafted and placed (not built in).
2. **Your figureheads.** Thank you for both packs! I have them: 46 carvings plus the 8 colossal ones, for every hull. They'll be bought
   or crafted, swapped on her bow, and upgradable.
3. The sloop's walls.
4. Making the ships lighter so they don't lag.

## Questions for you (I kept working on the defaults meanwhile)

1. The survey instruments and the folded signals (optional fittings) are hidden for now. Should they go on a shelf instead?
2. Should the evil path's voice lines wait their turn too, one sound at a time?
3. The washstand: keep Minecraft's fill sounds, or make it silent?
4. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
