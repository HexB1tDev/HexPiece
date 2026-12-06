# HexPiece 5.2.1

**Not tested in game yet.** The build and every test suite pass. I rendered the chart on both chart tables (the Vermilion Wyrm's fore
cabin) and drew charts of long and short voyages, and looked at each picture myself. Only you can test it in game.

This is the next item on your list: "the chart table's self-updating journey map".

## Her chart

- **The chart tables now show her own journey.** The Navigation Table and the Mapmaker's Desk show a chart of where *this* ship has
  sailed instead of their painted one. It's drawn in the tables' own style: the same paper, grid and inks.
- **It updates by itself as she sails.** Every few seconds while she moves, the chart is drawn again. Nobody has to touch it.
- **What's on it:**
  - **her route** as a red line;
  - **a ring** where she set out;
  - **a dark cross** where she is now;
  - **the land she passed**, read off the world the way a Minecraft map reads it: green land, darker woods, sandy shores, grey stone
    and white snow. Each kind of land is outlined where it meets the sea.
- **It zooms itself.** The chart always fits her whole voyage, with her and her starting ring inside the edges. A short trip shows at
  least about 384 blocks across. A long voyage zooms out to fit, so a thousand-block crossing still fits on the table.
- **A jump isn't a line.** If she's moved a long way at once (more than 256 blocks, for example by a command), the route starts a new
  line instead of drawing a straight line across the sea.
- **It's hers to keep.** The chart is saved with the ship and carried over when you trade her up at the shipwright. Every ship has her
  own chart, and everyone aboard sees the same one.
- **At night her lamps light it** like the rest of the cabin.

## Where to see it

- **The flagships** (Vermilion Wyrm, G-8 Breakwater) come with both chart tables in their fore cabin.
- **Every other hull** has table places that take one. Craft a Navigation Table or a Mapmaker's Desk and place it with the hammer's
  Furniture tab ("Craft & place"):
  - Cinderfin Sloop: the galley, the fore stores, or either side of the weather deck;
  - Tern Patrol Cutter: the aft salon, the galley, the fore stores, or the weather deck;
  - the two brigs: the captain's cabin, the aft salon, the fore galley, or the weather deck.
- A chart table still opens its own menu (navigation or cartography) as before.

## Limits (honest)

- The chart starts the first time a ship is loaded with this version. A ship already afloat starts her chart from where she is.
- It remembers about a million square blocks of land (oldest forgotten first) and a few hundred points of her route. A very long route
  is thinned evenly, always keeping where she set out and where she is.
- Land is charted within about 64 blocks of her as she passes, from the chunks that are loaded. Land she never sailed near stays
  blank.
- It's a picture on the table, not a map item. You can't take it off the table (yet). You said you'll build on this map later; it's
  made so that's easy (see the handoff).

## Questions for you (I kept working on the defaults meanwhile)

1. The survey instruments and the folded signals (optional fittings) floated where the old cabin table was, so they're hidden for now.
   Should they go on a shelf instead?
2. Should the evil path's voice lines wait their turn too, one sound at a time? Right now they don't.
3. The washstand: keep Minecraft's fill sounds, or make it silent?
4. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
