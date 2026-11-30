# HexPiece 4.5.7

**Not tested in game yet:** the build and every test suite pass (new tests float both ships and check they stay upright, and
check the crew's places and the closed hold). Nothing of it has run in a game yet.

**Your ship bugs, fixed.**

- **Ships lying over on their side** (your picture): the brig and the frigate were top-heavy (their weight at deck height over a
  hull only 9 wide), so the swell laid them over about 13 to 15 degrees and they stayed there. They now carry stone ballast on
  the floor of their closed hold (never seen) and float upright, righting themselves from a hard roll within seconds. Nothing of
  their look changed; they sit about half a block deeper.
- **Lag standing on a sailing ship**: each tick, your game took the sea out of every block a ship's hold covered and put it back
  as she moved. Every change rebuilt that piece of the world and its light, for water no one could see. A closed hold (no hatch,
  door or window into it) now leaves the sea alone, unless you are inside it. And when the server's update for a tick comes late,
  the ship (and you on her) carries on at her own speed instead of stopping for a tick and then jumping.
- **Hitting the crew from her deck**: everyone aboard rides the ship, and Minecraft's own aim skips anyone riding the same thing
  as you (so you can't hit the horse you're riding with). Your blow went to the ship's block behind them instead. Your swing now
  reaches whoever aboard it crosses (3 blocks, 5 in creative).
- **Your rank over your own head**: your own name tag is no longer drawn on your own screen. Everyone else still sees your
  title before your name. (Minecraft never draws your own tag; another mod you have does. Its blue diamond isn't from HexPiece.)
- **Crew inside the mast**: two of a crew of eight stood inside the aft mast. Each now stands on a free plank of the deck,
  spread out.
- **New test command**: `/hexpiece ship pirate` or `/hexpiece ship marine` puts a crewed ship of that side on the deep sea 36
  to 72 blocks from you, broadside to you.
- Still to come: pirate and marine ships fighting each other when they cross.
