# HexPiece 6.6.8: move effects drawn after water and ice, the Allosaurus redrawn

## Water, ice and overlapping moves
- Glowing move effects no longer cut through water and ice. A glow seen over the sea or a frozen lake used to hide the water behind it, so the sea bed showed through as a pale patch that looked like a reflection; the water and ice now stay in place behind every effect.
- Moves no longer clip one another. When two effects overlapped, the one drawn second could be cut out where it passed behind the first; every move's effect is now drawn together in one pass, nearest last, so overlapping moves blend into each other.
- The pass follows the game's own order in every graphics mode: after the water and ice, in front of the clouds and rain they stand before. With Fabulous graphics the effects are blended with water, glass and clouds by depth, so an effect under the sea reads under the water and one above it over it.
- The effects use one plain translucent render type, so shader packs draw them like any other translucent geometry.

## Ryu Ryu no Mi, Model: Allosaurus
- Every move's effect is redrawn in the same solid 3D style as the Gura, Magu and Pika fruits.
- Claws: three solid blades of amber light are raked through the air, drawn in from the hand and closing up behind their heads, with a burst of torn air and sparks off their end. X Calibur crosses two of them.
- Bites: spectral jaws of light with bared fangs snap shut ahead of the snout and end in a burst of shock and sparks.
- Tail sweep: an upright wall of wind is thrown round the body at the tail's reach, with streaks of wind riding in it and gusts torn off its front. The return swings a crescent of wind up through the front and over the head.
- Hybrid roar: rings of shock roll out of the jaws for as long as the roar sounds, widening with its cone, with white breath and streaks of shock racing through them.
- Beast roar: walls of shock roll out over the ground with dust billowing at their foot. The first one breaks the ground, throws rock and shoots rays of light.
- X Calibur's mark: the crossed fissures blaze with sheets of amber light as they open, then cool dark, with rock erupting from the crossing and dust round it.
- Extinction Event: a great cloud of dust, rock thrown high, rings and a dome of shock and rays of light rise over the crater, and the last roar throws three great rings of shock.
- Slams and heavy footfalls throw rock and solid dust with a ring of shock; blows landing on a body flash with rings and sparks.

## Fixes
- Several bullets in flight at once no longer vanish in mid-air before they land.
