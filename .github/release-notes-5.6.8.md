# HexPiece 5.6.8: Pyrrhax back on your own animations

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

5.6.7 broke Pyrrhax's model. Its chest, belly and pelvis are separate bones, and the "breathing" and flinch I added moved them apart: gaps in the body and spikes floating off its back. The roar's extra wing turns fanned the folded wings into spikes. The bite's extra neck bend opened up its neck plates.

## Removed

Every motion I added to Pyrrhax's body:
- breathing;
- tail sway;
- snarl;
- flinch;
- roar;
- wing turns;
- neck bend.

It moves by your clips alone, exactly as in 5.6.6. Proven: its bones come out identical to your clips in every clip it plays (idle, walk, bite, fire breath, flight, glide), whatever it is doing.

## Kept from 5.6.7 (none of it touches the model)

- **Its fire breath is drawn.** It comes from its fire socket, where your clip holds the head, and only the flame turns toward you. Its fire burns along that same line.
- **Its bite lands under its jaws.** It bites when you stand where your bite clip closes its jaws, within 3 blocks, and hits whoever is under them.
- **In water it flies to the nearest dry land at once.** It never walks into the sea.

The Kraken and its tentacles get the same close check next, before anything more of them is shown or pushed.
