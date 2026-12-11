# HexPiece 5.7.2: the full review, step 1, finished

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Nothing you can see changes. This finishes the first step of the full review that 5.7.1 started.

- **The ships no longer keep old worlds in memory.** Each side kept a list of the ships in every level it had seen. When a level unloaded (leaving a world, or on your own game every dimension change), its list stayed, and through it the whole old level. Now the list goes with the level.
- **The ships' old-save code is removed** (you said there are no old worlds to keep):
  - the 5.1.5 conversion of old bunks and cargo chests into beds and sea chests;
  - the 5.2.4 re-placing of furniture for ships saved before their deck grid.
