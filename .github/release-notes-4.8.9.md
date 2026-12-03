# HexPiece 4.8.9

**Not tested in game yet:** the build and every test suite pass, and the new camera view was rendered off-game and checked. Only you
can test it in game.

**Easier to aim the right click with swords and maces.**

**Why it was hard:** with a blade out, the camera sits over your right shoulder, so the middle of the screen was about a block to the
right of the line your right click actually travels along. Up close, whatever was in the middle of the screen wasn't what you would
hit.

**What changes while you hold right click, and while the move plays:**
- The camera glides from the shoulder to straight behind you and a little above your head. The line your move runs along now goes
  straight up the middle of the screen, and what it will reach shows just above your head.
- This covers the iai, Yoru's charged slash, the mace's slam and Thunder Bagua. The quick draw (Ctrl + left click) uses it too.
- A small sight (the same one the guns use) marks the middle of the screen while you aim. The game draws no crosshair in third person.
- When the move is over, the camera glides back to the shoulder.
- If you were in first person, it switches to this view as soon as you start holding, even with the katana still in its sheath. It
  goes back to first person once the blade is put away.
