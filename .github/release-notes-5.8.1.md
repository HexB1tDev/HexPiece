# HexPiece 5.8.1: cargo chests stay open, and no spin when a ship comes into view

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

- **A ship's cargo chests open and stay open.** Opening a cargo chest you fitted to your ship shut its screen at once, the same tick it opened (true since at least 5.3.9). So you could never put anything in it or take anything out. Its contents were never lost: you just could not reach them. Your ship's furniture lockers, stoves and brewing tables always had a rule for who may keep their screen open. The cargo chests were the only ones missing it. Now a cargo chest stays open while all of these hold:
  - your ship is afloat;
  - the chest is still fitted;
  - you are within 8 blocks of it, the reach of Minecraft's own chests.

  Take the chest off, sink her, or walk away, and its screen closes. Two players can use one chest at once, as with any Minecraft chest.
- **A ship no longer spins round when she first comes into view.** Your game is told which way a ship faces as a single turn at most. The server counts every turn she has made since she was launched. So the first moment you saw a ship that had sailed a full circle or more in one direction, she spun round that many whole turns in a twentieth of a second. That happened when you came within range of her, logged in on her, or came back through a portal. Her heading is now carried over by whole turns, so she simply appears as she is.
- **A ship seen first in the middle of her voyage is proved by a new test.** She is sailing and turning, with people aboard. From her very first moment on your screen:
  - she is drawn exactly where the server has her, with everyone aboard in their places at once;
  - she waits on her first position no more than three ticks;
  - she never jumps, and nobody aboard jumps;
  - she then plays two ticks behind the server, as always.

  The test runs 60 different starts, on a network that delivers late, bunches states together and sometimes stalls.
- **Two players at one seat, bed or chest: checked.** A seat or a helm someone holds turns the second player away. So does a bed someone sleeps in. A chest is shared, as in Minecraft.
