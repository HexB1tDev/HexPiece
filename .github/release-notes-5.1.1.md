# HexPiece 5.1.1

**Not tested in game yet.** The build and every test suite pass. Next part of your pack's prompt: **fittings are now things you
carry and place yourself**, as the prompt describes ("They purchase a cannon as an inventory item, walk it to an empty mount,
preview it and right-click to install it").

## Kits

- Four new items in the HexPiece Fleet tab: **Deck Cannon Kit, Triple Turret Kit, Berth Kit, Cargo Chest Kit** (each with its
  own pixel-art icon).
- In the Shipwright's Hammer menu, the Fittings tab's button is now **Make kit**: it takes the same materials as before and
  puts the kit in your inventory. It no longer fits anything by itself; the prompt says buying must never install. In creative
  it's free.
- **Remove** now gives you the kit back (before, it gave half the materials), so you can fit it again or carry it to another
  ship. A trade-up gives back the kits of fittings the new hull has no slot for.

## Fitting one

- Hold a kit (in either hand) on or near your ship and look at her slots. The slot you're pointing at is outlined and softly
  pulsing, and only you see it:
  - **green**: the kit fits there. The prompt over your hotbar says "[Right-click] Install deck cannon (Port 2)";
  - **amber**: that slot is already fitted ("Taken: a deck cannon is fitted there");
  - **red**: that slot is for another kind ("That is a berth slot: this kit fits a deck cannon slot").
- Right-click a green slot to fit it there. The kit is used up (not in creative), the fitting appears on her, and the server
  checks everything again: her owner, reach, the slot and the kit in your hand.

## Fixed: the ship deeds' and the hammer's icons

Their textures were in a folder Minecraft doesn't put in the item atlas, so in the inventory they most likely showed the
purple-and-black "missing texture". They're moved to the right place now. A new build check makes sure no item icon can end up
outside the atlas again.

## Next

1. Your test reports of 5.0.4 to 5.1.1 first, whenever you send them.
2. The shipwright NPC on the docks: buy a starter ship, refit it, commission the next hull.
