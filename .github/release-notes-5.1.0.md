# HexPiece 5.1.0

**Not tested in game yet.** The build and every test suite pass. This starts the rest of your pack's prompt for the ships: **her
hull at the top of the screen while you're aboard, and warnings as she gets worse.**

## The hull strip

- While you're on a ship (walking on her deck, at her helm or at a gun) a slim strip sits at the top centre of the screen: her
  name (the one you gave her with the hammer, or her hull's), her hull now and at most (for example "Black Pearl · 300 / 480"),
  and a bar that goes from green through yellow to red.
- If a boss bar is showing, the strip moves down under it instead of covering it.
- It stays for a second after you leave her deck (so a jump doesn't flicker it), then goes. It goes at once if she does.

## The warnings

Shown large in the upper middle of the screen, only to the people aboard her, each once on the way down:
- **Repairs needed** (hull under half): "Sneak with planks to patch her hull".
- **Taking on water** (hull under a quarter): "Patch her now, or she goes down".
- **Ship sinking** (she's going down): "Abandon ship!". This one always wins over the others.
- Patching her back up a little doesn't repeat a warning. She has to be repaired well past the line (10% over it) before that
  warning can show again.
- If you step aboard a ship that is already taking on water or sinking, you get that warning once.

## Next

1. Your test reports of 5.0.4 to 5.1.0 first, whenever you send them.
2. The rest of your pack's prompt for the ships: the shipwright NPC on the docks (buy a starter, refit, commission the next
   hull), and cannons and kits as items you carry aboard and place with a green preview.
