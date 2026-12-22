# HexPiece 7.1.7: performance, multiplayer and compatibility

**Performance**
- Ships draw only what can be seen of them. The parts behind the view and the faces turned away are skipped: about a third of a ship's
  faces are left to draw, on every ship of the fleet, with the same picture.
- World generation remembers where the islands and rivers lie instead of working them out again for every column of every chunk. The land
  is exactly the same.
- NPCs find their way about a ship's decks with less than two thirds of the work, along the same routes.
- Pyrrhax's breath is looked for only while a boss is near, no longer at every frame.

**Multiplayer**
- One player leaving a talk, a shop or a mayor's desk no longer ends the talk of another player with the same NPC.
- A flintlock ball always hits within the gun's rules, whatever aim a client sends.

**Compatibility**
- Shader packs: glowing effects in the first person stay on the hand, and no longer cast shadows.
- The Photon shader pack: beams, lightning and glows keep their full colour and strength. They were almost invisible under it.
- The Photon mod: an effect that fails once no longer switches off the Goro, Suna and Jiki fruits' Photon particles until the next start.
- Biomes O' Plenty: nine of its biomes had none of HexPiece's animals and now have them, and towns can grow on its ground and plants.

HexPiece 7.1.7 must be installed on both the server and every client.
