# HexPiece 4.9.7

**Not tested in game yet.** The build and every test suite pass. Her damage shudder and her sinking were drawn off-game from your
models and checked.

**Ships can now be damaged and sunk by ship's guns.**
- A shot that bursts on a ship's hull damages her. Each hit splinters her planks (a crunch you can hear) and makes her shudder (your
  `damage` clip).
- **The Vermilion Wyrm goes down after 12 hits, the G-8 Breakwater after 18.**
- **The helmsman and the gunners see her hull's strength** over the hotbar ("Hull 75%").
- Gunners also see whether their gun is ready or reloading.
- Only ship's guns hurt her for now. TNT, fruit moves and swords don't.
- There's no way to repair her yet.

**When she sinks:**
- Everyone at her helm and guns is let go.
- Her decks no longer hold anyone, and her hold floods: whoever is on or in her ends up in the sea and swims. That's what your
  pack's notes ask for ("hand off support"), and it means no one is left standing on a deck that is going down.
- She loses her way, her timbers break and the sea rushes in along her waterline.
- She plays your `sink` clip: over 12 seconds she heels, her bow lifts and she settles.
- Then she keeps going down until even her mast tops are under, and she's gone.
