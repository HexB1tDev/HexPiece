# HexPiece 5.7.9: the full review, step 7: what is saved and what is sent, checked to the last field

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Nothing to see: everything plays as before.

- **The Light fruit's state note loses a line no one reads.** Each second, the server sends every fruit user a small note of their fruit's state. For the Light fruit it also said whether its sword was out, which nothing in the game reads any more (your screen learns of the sword from the move itself). It is gone.
- **A married player's save no longer keeps their partner's sex.** It was written when you wed and read by nothing. Gone.
- **Ships in multiplayer, proved by a new test.** Three players aboard one ship that sails and turns, as another player's game draws them: one walking across her deck, one at the helm, one who boards, sprints along her and steps off, with the network bringing their news late, in bunches and once not at all for six ticks. Each is drawn exactly where the server has them, never leaps, and the one at the helm never drifts. Two players reaching for the same helm or gun can't both take it.
- **Checked and found sound:**
  - **What the world saves.** The four records the mod keeps in the world (the fruits' ledger, the crews, the world events, the ships' berths) are marked for saving only when something in them changes. A ship's chart is capped, so her save can't grow without end.
  - **Every key the mod writes into a save has a reader, and every key it reads has a writer.**
  - **Every field of every message your game sends to the server is read by it, and every setting in the config files is used.**
  - **Single player is safe from the two halves of the game stepping on each other.** In single player, the world and your screen run side by side in one game. Every list the mod keeps that both could touch was checked: each is kept apart per side, locked, filled once at start, or only ever touched by one side.
  - **Every handler that runs on each player's tick checks which half of the tick it is in**, so none does its work twice.

**The whole review in plain words** (steps 1 to 7, 5.7.1 to 5.7.9: what changed, what was checked and left, and the two things only you can decide) is in the repository at `docs/handoff/full-review.md`.
