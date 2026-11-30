# HexPiece 4.5.6

**Not tested in game yet:** the build and every test suite pass (a test steers a ship with the same physics and checks she comes
round to her course). Nothing of it has run in a game yet.

**The pirate and marine ships sail.**

- A side's ship now sails slowly on a course of her own (at a little under half her helm's speed, with her sails and the wind).
- When land or shallow water shows about 28 blocks ahead on her course, she turns to the first open way (a quarter turn either side,
  then half, then about).
- She is steered only while a player is within 160 blocks; farther off she lies still with her sails idle (less work for the server).
- If a player takes her helm, she is theirs to sail.
- Still to come: pirate and marine ships fighting each other when they cross.
