# HexPiece 5.7.5: the full review, step 3: dead code swept out

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Nothing you can see changes. The Mochi moves were rendered before and after: every picture is the same, pixel for pixel.

- **The Mochi trident is gone for good.** You said "I don't want this trident", and since then the awakened left click has been your own punch. But all of the trident was still in the jar: its five swings, their hits, the trident in the hand, its trails and marks, its five animations and its poses. All of it is removed.
- **Grilled Lance's description** no longer speaks of the trident: "Hold: mochi spins round your fist and your arm swells into a great ball of burning Haki mochi...".
- **The old Ryou colour menu's leftovers** are gone. Your will has decided the Ryou colour since 4.4.9, so the old menu's saved colour, and the line that cleared an even older one, are removed.
- **About 20 methods and 55 values that nothing used anymore**, and 50 unused imports, are gone across the code (the Mochi claw's old shape, the Itsumade's old take-off and gust wing curves, colours, distances and messages that were replaced long ago).
