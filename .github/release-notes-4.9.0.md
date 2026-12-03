# HexPiece 4.9.0

**Not tested in game yet:** the build and every test suite pass, and the wrecks were rendered off-game and checked. Only you can test
this in game.

**Pirate and Marine ships are now structures.** They're laid as real blocks on the open sea near players, and they never sail.
- They appear where ships appeared before, with the same crews standing on deck, and are removed when nobody has been near for a while.
- You walk, build, burn and fight on them exactly as anywhere in Minecraft.
- The crew stay on deck when they wander.
- `/hexpiece ship pirate` or `/hexpiece ship marine` places one 36 to 72 blocks from you, its cannons facing you.

**When the crew spot an enemy (up to 80 blocks away):**
- **If a cannon is lined up on them** (they're off her side within the cannon's swing, in range, with no land in the way), the nearest
  crew member walks to that cannon, stands behind it, aims for a moment and fires. He keeps firing every 3 to 5 seconds while it bears.
  Enemies include players of the other side, anyone who attacked her lately, fighters of the other side, and an enemy ship in range.
- **If no cannon can hit them** and they stand on land, the crew leap over the side one after another. A small boat appears under
  each one in the water, and they row for the shore at the enemy. When they run aground they jump out and attack. The empty boats
  stay on the beach for about 10 seconds, then disappear.

**How a ship goes down.** She's done for when fewer than 60% of her blocks are left, or when she's cut in two, for example by a big
slash through her hull.
- **She explodes** if the blow that finished her came from a Dragon (Uo Uo), Itsumade or Gura Gura no Mi user. Five explosions run
  along her length, and her blocks are blown away, some flung into the sea where they come down as debris. With the Conqueror's
  Haki and Ryou, the last explosion throws the Conqueror's lightning.
- **Otherwise she sinks.** Each big piece of her (two if she was cut in half) lists to a side and goes down by the bow to the sea
  floor. There she becomes a wreck: a broken hull lying on its side, tilted masts with torn sails, planks strewn about. The wreck stays.
  Crew still aboard go down with her.
- Dragon, Itsumade and Gura blows now break the blocks of a ship they land on. Every other fruit's blasts tear her blocks where they
  burst, as before.
