# HexPiece 5.0.5

**Not tested in game yet.** The build and every test suite pass. This adds the customization you asked for to the Shipwright's
Hammer menu: **paint your ship any colour, draw your own flag pixel by pixel, and give her a name.**

## The hammer's menu has two new tabs: Paint and Flag

On these two tabs the menu moves to the left side of the screen, so you can see your actual ship beside it. **Every change shows
on her right away while you try it.** Nothing is kept until you press **Apply**. **Revert** (or closing the menu) puts her back
the way she was. Painting is free: it only changes how she looks. Only her owner, or an operator, can change it (the same rule
as the rest of the hammer).

### Paint

- On the left is the list of her parts you can paint, worked out from your pack's own material swatches on each ship, with
  where each one is mostly used. For example, the Cinderfin Sloop: Gold - bulwarks, Mahogany - hull, Ebony - hull,
  Rope - windlass, Oak - below decks, Crimson - sail, Decking - deck, Iron, Charcoal, Cream - awning, and Sails. Each row shows
  its current colour.
- On the right is a full colour picker: a saturation and brightness square, a hue bar (click or drag on either), 16 quick
  colours, and a hex box (click it, type a code like `#1F2A44`, press Enter). **Original** gives that part back its own colour.
- Any colour works (all 16 million). The wood grain, the planks' seams, the shading and the see-through parts are kept: the new
  colour follows each pixel's light and dark, so a mahogany hull painted blue is still blue planking, not flat blue.

### Flag

- A 32 x 16 canvas that covers your ship's flag, drawn with your flag's own cloth folds under it.
- 16 colours (Minecraft's dye colours), plus the crossed swatch, which rubs back to the original cloth.
- Tools: **Brush**, **Big** (a 2 x 2 brush), **Fill** (fills an area of one colour), **Mirror** (draws both halves at once; a
  gold line marks the middle), **Undo** and **Redo** (also Ctrl+Z / Ctrl+Y), and **Clear** (press it twice: it asks "Sure?").
- You can drag to draw. The flag shows on both sides of the cloth (the far side mirrored, as a real flag is).

### Her name (Hull tab)

- **Rename**, type it, then Enter or **Save** (Escape leaves it as it was). Up to 24 letters; formatting codes are removed.
- Her name shows at the top of the menu (with her hull's name under it) and on the helm's status line while you steer.

## Kept through everything

Her paint, flag and name are saved with her and sent to everyone who sees her. When she is traded up to the next hull, her name
and flag go with her, and so does her paint for every part the bigger hull also has.

## Also

- The Hull tab calls the middle size "Medium" (it said "Brig - Brig" for a renamed brig).

## Next

1. Your test of 5.0.4 and 5.0.5: tell me what is wrong and I'll fix it first.
2. The rest of your pack's prompt, step by step: the shipwright NPC on the docks, cannons and kits as items you carry aboard and
   place with a green preview, her health bar at the top of the screen, and the "Taking on water" / "Ship sinking" alerts.
3. The rework file: the 8 lesser fruits, the new fruit icons, the Mace renamed Kanabo, and better names and descriptions.
