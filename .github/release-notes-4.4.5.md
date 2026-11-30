# HexPiece 4.4.5

**Not tested in game yet:** the build and every test suite pass (including a new check of which faces of a ship are drawn). Nothing
of it has run in a game yet, so the frame rate gain is worked out, not measured.

**Less lag from ships** (the owner: "THe whole goal of this ship mod, is to avoid as much lag as possible (something Valkirien skies
unfortunatly fails at)").

- **A ship's faces are worked out once, not every frame.** Until now every block of every ship near you was drawn whole every frame:
  its model looked up, all six sides drawn, even the sides pressed against another of her blocks. Now her faces are found once each
  time her blocks change (building, breaking, damage) and drawn straight from that list every frame.
- **Hidden faces are left out**, as the world does it: a side against one of her whole opaque blocks (planks, logs, stone) is never
  drawn. A side next to a slab, a stair, glass or leaves is still drawn, so you never see through her. An 11 by 40 hull with two decks
  now draws about 3,000 faces instead of about 11,400.
- **Her light is kept for fewer blocks**: only her blocks with a face to draw, and a quarter of them each tick (each one five times a
  second) instead of every block of hers every tick.
- She looks exactly as before: each block is drawn the way the game draws a single block (Forge's render types, the same tint and
  the same model variant); chests on her are still drawn by their own renderer.
