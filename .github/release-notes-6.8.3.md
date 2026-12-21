# HexPiece 6.8.3: new towns and villages, deeper sounds and a lighter download

## Villages
- The old villages are gone. HexPiece's islands now hold two kinds of settlement, built from kogtyv-Towny and Village (k-TAV) by kogtyv, built with Mr_Divar, used under the MIT License (https://modrinth.com/mod/kogtyv-tav, source https://github.com/kogtyv/kogtyv-WOM):
  - European towns: a market square with a well or a fountain, cobbled streets, rows of furnished townhouses under roofs of twelve colours, parks and shops.
  - Greek villages, on the warm islands (deserts, savannas, badlands, jungles, beaches): a town hall square, gravel lanes, white and sandstone houses, shops and farms.
- One village to an island, at its heart: every village stands on dry island ground all round, never on the sea or across a river, and no island holds two.
- HexPiece's own people live in them: townsfolk of every trade and a few pirates in the houses, a shipwright, a cook and an innkeeper on every square, a cook in every shop with a stove, and an innkeeper with a pirate at a drink in every European shop of barrels.
- Chests hold vanilla village loot.

## Credits
- k-TAV, its author and its licence are named on the home page and in CREDITS.md; its MIT licence and the list of HexPiece's changes ship inside the mod (`data/hexhaki/licenses/village3/`).

## Wildlife
- Every land animal now walks on the ground: the wildlife's models had been drawn half a block above their bodies, so wolves, bears, bulls and the rest seemed to float.

## Sounds
- New Six Powers sounds, deep and bass-heavy: the Finger Pistol's punch of air, Storm Leg's blade of wind, Moon Walk's step off the air and Shave's rush.
- New sword sounds, deep and heavy in place of the old bright, metallic ones: the draw and the hum after it, the guard against the scabbard, the sheathe, light and heavy swings, the clean cut, clashes and cuts. The flying Haki slash carries the new blade of wind. The kanabo keeps its own.

## Size
- The mod is nearly 8 MB lighter (from 67 MB to under 60 MB), with nothing left out that the game uses:
  - Every texture HexPiece adds is stored losslessly recompressed: the same pixels in smaller files.
  - Sounds stored at a needlessly high bitrate are encoded again at Vorbis quality 4 (about 128 kbps in stereo), and only where that saves at least a sixth of the file. Every other sound is kept exactly as it was.
  - Sound files of the original mod that no sound event plays any more (replaced or silenced by HexPiece's own sounds) are no longer packed.
  - The jar is compressed at the highest level.
