# HexPiece: handoff at 5.7.3 (the full review, step 2) (read next-ai-5.7.2.md whole first: it is the full handoff; this adds 5.7.3)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORKED THIS BRANCH AT ONCE (2026-12-11).** This session
pushed 5.7.1; the other session then pushed its own 5.7.2 on top; this session rebuilt its next step on top of that as 5.7.3. So
`git fetch` before every push, and read the newest handoff before starting an item. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 did (below).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.7.1 | The full review, step 1 (this session) | Release green (Build superseded by 5.7.2's push) |
| 5.7.2 | The full review, step 1 finished (the other session) | check |
| 5.7.3 | The full review, step 2: what 5.7.0 left dead (this session) | pushed with this handoff: check |

## 1. What 5.7.3 made (nothing visible)

From next-ai-5.7.2.md's "Look for dead code left by 5.7.0":

- **The Swordsman's mastery gain:** `SwordServer.gain` and its seven calls are removed. Each landed cut had worked out
  `PieceRules.masteryGain` and handed it to `ProfileServer.addMastery`, a no-op since 5.7.0 (a style's mastery is the Combat points).
  All three are gone. `SwordServer.mastery()` stays: the damage reads it.
- **`LogbookView.overview()` and its `HAKI` names:** removed. Nothing has drawn them since the Masteries page took the overview's
  place. `Data.haki`/`hakiRanks` are kept: LogbookData and the tests build Data.
- **`ProfileServer.addRenown`'s empty pirate/Marine if/else:** removed. It was left by 5.7.0's action-bar sweep.
- **`NpcBarks.LAST`:** now lets a player go at logout. Before, it was cleared only when the server stopped.

## 2. Still to do (from next-ai-5.7.2.md, not done here)

- The Style and Haki pages' server senders and packets (5.7.0 removed the pages): check which are still sent or read.
- The client frame cost of the fruits' effects (ItsuFx.emit, PhoenixFx.emit, PikaFx.draw allocate per call).
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
