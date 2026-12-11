# HexPiece 5.7.1: the full review, step 1

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Nothing you can see changes. This is cleanup under the hood, the first step of the full review you asked for ("Remove redundant stuff that is not needed anymore").

- **Memory a server never gave back:** three per-player tables now let a player go when they log out. They hold when you last looked for a boss, your last island event, and your last helping a townsperson. Before, every player who ever joined stayed in them until the server stopped.
- **Old-save code removed** (you said there are no old worlds to keep):
  - the 4.5.1 conversion of a Marine's old merit into honor;
  - the 3.5.7 reset for players whose style was Fishman Karate.
