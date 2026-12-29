# HexPiece 2.3.9 Experimental: Unsinkable

A failure inside the mod no longer stops the game, and a world's records survive a crash, a power cut or a damaged file.

## No crash out of a failure
- **Everything HexPiece draws is now guarded.** Every model, layer, screen, overlay and first-person view runs behind a catch. One that fails is missing for that frame and named in the log, and the game goes on. Before, it closed the game.
- **So is everything else the game asks of the mod**: saving and loading creatures and ships, blows, deaths, menus, sounds and animations. 1,521 places are guarded in all, up from 1,048, and the build refuses a new one that is not.
- A ship or a person that failed while being saved could be dropped from the world. They stay now.

## Worlds that keep what they hold
- **Purses, crews, families, ships, islands, vaults and the rest are written safely.** Each file is written beside the old one and only then takes its place, with the one before it kept.
- **A damaged file is taken back from the save before it** as the server starts, and the damaged one is kept beside it. One bad entry no longer costs the whole file.
- **The records of the last three starts are kept** in the world's `data` folder, as `hexpiece_start_1` to `hexpiece_start_3`.

## Servers left running for weeks
- What the server remembers of people long gone is let go of every few minutes, so its memory no longer grows with the days.
- A bounty poster still in the air as its player leaves with a full pack falls at their feet. It was lost before.

HexPiece 2.3.9 is needed on the server and on every player's side.
