# HexPiece 4.3.9

**Not tested in game yet:** the build and every test suite pass; which blocks of sea are taken out under a ship was checked at many
headings (docs/images/ship-dry-hold-4.3.9.png).

**A ship's hold is dry** (the owner, of 4.3.8's "underwater fog in a deep hold": "fucking fix it").

- A ship is not part of the world, so the world's sea was standing inside her hull wherever she floated: from her hold you saw the
  sea's surface cutting through it and, with your eyes under it, the underwater fog, the water overlay, the air bubbles and the
  underwater sounds.
- Now every client takes the world's sea out of her hull as she sails (her blocks and every part of her hold the sea outside has not
  reached), and puts it back behind her. Her hold is dry and clear to stand in, whatever way she is turned. You keep your breath
  there too.
- A hull holed under the waterline floods as it should: nothing of its inside is kept dry.
- Docking keeps her hold dry in the world itself, as in 4.3.8.
- Seen from outside at the waterline: the sea is taken out a block at a time, so a ship turned at an angle shows small steps of
  missing water right along her side.
