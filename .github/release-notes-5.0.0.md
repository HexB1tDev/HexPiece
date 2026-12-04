# HexPiece 5.0.0

**Not tested in game yet.** The build and every test suite pass. Mobs' walking on her decks was checked in simulation: 100 walks on
each ship, over her own collision, every one arriving without getting stuck or going into a wall.

**The old ships can't spawn any more.** Their code, NPC ship spawning, blocks, items and commands have all been gone since 4.9.5, and
the build fails if any of it comes back.
- Old NPC ships that spawned in a world before 4.9.5 were laid into the world as ordinary blocks. Those stay where they are as plain
  blocks: the mod can't tell them apart from your own builds, so they can't be cleared safely. A new world has none.

**Mobs now find their way around her decks.**
- Each ship knows where a mob can walk on her: her hold, her lower deck and her main deck, joined by her stairs (on the Breakwater too).
  This is worked out from her own shapes, so a mob never walks a way the ship's collision wouldn't allow.
- A hostile mob on board finds its way to you around walls, up and down her stairs and between her decks, and strikes when it reaches
  you.
- Mobs on board with nothing to do take a short stroll about her decks now and then. A pet told to sit stays put.
- Minecraft's own pathfinding is switched off for mobs while they're on a ship. It only sees the sea under her and would walk them into
  her walls.

**Rain and snow now stop at the highest part of her over each spot.** Her cabins stay dry, not just her hold.

**Wrecks:**
- **A sunk ship now settles on the sea floor and stays there as a wreck.** Next to her keel is a chest with what's left of her stores:
  planks, iron, gunpowder, string and gold nuggets (the Breakwater carries more iron, the Wyrm more gold). In shallow water her masts
  may stick out above the surface.
- **Sunk by a really destructive blow** (an explosion of radius 5 or more against her hull, like the dragon's, the Itsumade's or the
  Gura fruit's), she blows up as she goes: bursts go off along her hull, quicker and quicker, for about 10 seconds. The bursts hurt
  whoever is near and can damage other ships close by, but break no blocks.
- A wreck can still be removed with `/kill`.
- Hits on ships now count for the Itsumade will's "destroying ships".
