# HexPiece 5.0.4

**Not tested in game yet.** The build and every test suite pass. This is the first part of your ship upgrades and customization:
your new ships, three sizes for each side, every ship starting bare as your pack says, and the **Shipwright's Hammer** with its own
menu to fit her out, change her rig and trade her up. Painting her any colour and drawing your own flag come in the next version
(see "Next" at the end).

## Six ships, three sizes a side

| | Pirates | Marines |
|---|---|---|
| Small (the one you start with) | Cinderfin Sloop | Tern Patrol Cutter |
| Medium | Emberwake Brig | Galeguard Patrol Brig |
| Big (flagship) | Vermilion Wyrm | G-8 Breakwater |

All six are in the HexPiece Fleet creative tab (each one's deed), with your new pack's models. The two flagships are your
replacements from HexPiece_Modular_Fleet2.

## Every ship starts bare

As your pack says: a new ship has no guns, no beds and no chests. You fit them yourself with the hammer, slot by slot. A gun only
works once its cannon is fitted (before this version every gun worked even when the model hid it).

## The Shipwright's Hammer (HexPiece Fleet tab)

Right-click with it while you stand on your ship, or within 12 blocks of her. Her menu opens, in the same style as the start menu.
Only her owner (whoever launched her from her deed), or a server operator, can work on her; a ship launched before this version
has no owner yet, so anyone can. It has three tabs:

- **Fittings:** every slot she has, each with its own colour (iron for guns, red for berths, wood for chests): her deck cannons
  (and the Breakwater's two triple turrets), her berths and her cargo chests. Each row shows what fitting it costs (what you are
  missing is red) and a **Fit** or **Remove** button. Removing gives back half of what it cost; a chest's contents drop at your
  feet. A berth someone is sleeping in can't be removed. The list scrolls (mouse wheel) on the big ships.
- **Hull:** **Trade up** to the next size of her line (Sloop to Brig to Wyrm; Cutter to Brig to Breakwater). She stays
  yours, keeps her chests and their contents and her look choices, and every fitting the new hull has the same slot for moves
  across; the rest give back half their cost. Everyone aboard ends up at the new ship's helm. It is refused while someone is at her helm or a gun,
  while she is sinking, or where the bigger hull would not fit in the water.
  **Rig:** the two small ships can switch to the **topsail rig** (a taller mast with a topsail). It sails about 8% faster and
  picks up speed sooner, and turns a little slower (your pack's numbers: sail area 1.16, mast weight 1.09, turning 0.96).
- **Look:** the flagships' fitting choices from your pack: the figurehead (standard or winged prow), the stern escutcheon, the
  caged lamp, the signal truck, the geared capstan, the survey instruments and the folded signals. The other four ships have none
  in the pack yet.

### What it costs (HexPiece has no money yet, so you pay in Minecraft materials; in creative everything is free)

| | cost |
|---|---|
| Deck cannon | 6 iron ingots, 4 planks, 2 gunpowder |
| Triple turret (Breakwater) | 24 iron ingots, 8 planks, 6 gunpowder |
| Berth | 3 wool, 4 planks |
| Cargo chest | 1 chest, 2 planks |
| Topsail rig | Sloop: 8 wool, 6 planks; Cutter: 9 wool, 7 planks |
| Trade up to a brig | Emberwake: 84 planks, 17 iron ingots, 6 gold ingots; Galeguard: 98 planks, 20 iron ingots, 7 gold ingots |
| Trade up to a flagship | Wyrm: 320 planks, 64 iron ingots, 23 gold ingots; Breakwater: 360 planks, 72 iron ingots, 26 gold ingots |

Any planks and any colour of wool count.

## Chests and berths aboard

- **Cargo chests:** right-click a fitted chest on her to open it (a normal 27-slot chest). What you put in stays with her through
  saving and reloading, and through a trade-up.
- **Berths:** every fitted berth is a bed you can sleep in, as before.

## Walking on the new ships

Every deck test now runs on all six ships, both bare and fully fitted, while they sail and turn: standing, walking and sprinting
every way, every stair (found from each ship's own steps), the cabin doors on the brigs and flagships, jumping, landing,
walking into her rails, logging out and back in aboard, and mobs of every size. Fixed along the way:
- The new ships' rails had no collision in your pack's definitions. The build now makes it from the rail models, so the rails
  hold you on every ship.
- On the two small ships you could step from a seat beside the low rail over the side. A rail now blocks a step even from a
  seat next to it; a jump still takes you over on purpose.

## Next

1. **5.0.5, the rest of the customization in the hammer's menu:** paint her hull, trim and sails any colour (a full colour
   picker), draw your own flag pixel by pixel, more figureheads and fronts, and her name.
2. Then the rest of your pack's prompt, step by step: the shipwright NPC on the docks (buy a starter, refit, commission the next
   hull), cannons and kits as items you carry aboard and place with a green preview, her health bar at the top of the screen and
   the "Taking on water" / "Ship sinking" alerts.
3. Then the rework file: the 8 lesser fruits, the new fruit icons, the Mace renamed Kanabo, and the better names and
   descriptions.
