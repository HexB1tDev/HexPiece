# HexPiece 4.5.9

**Not tested in game yet:** the build and every test suite pass. Nothing of it has run in a game yet.

**Boarding fixed (found by going over 4.5.8's code again before you tried it).**

- In 4.5.8 a crew member about to leap across was let go while still standing on their own deck, and their own ship took them
  straight back aboard the next moment. The leap never happened. They now spring up off the deck at once and fly the hop.
- A boarder caught by the enemy deck as they came down now joins that ship's crew properly (before, they stayed on their old
  ship's list and would vanish if their old ship sank).
- Only a ship's own side leaps from her. A boarder from the other side who came over can't be sent leaping "back" as one of her
  crew.
- Everything else is as in 4.5.8: the sides' ships fight when they cross (broadsides, laid cannon fire, boarding). To try it:
  `/hexpiece ship pirate` and `/hexpiece ship marine` near each other at sea.
