# The fleet: how it works and how to change it

This explains the ship system as of 5.0.1: how to play it, what the game reads from your model pack, how to send me a new ship or a
bigger version of one, and what happens automatically.

## 1. Playing the ships

| What | How |
|---|---|
| Get a ship | Craft her parts (keel, hull frame, hull planking, mast, sail, helm, anchor), put the hull together, then the ship, all at a crafting table; or bring the parts to a shipwright, who puts her together and launches her at the yard. Look at open water and use the ship to launch her. If there is no room she stays in the pack and the chat says why. The recipes are one list: `data/hexhaki/ship_parts.json` (`tools/ship_parts.py`). |
| Steer | Use the ship's wheel to take the helm. **W/S** set and take in sail (backed, furled, then 3 steps of sail), **A/D** turn the rudder, **Space** drops or raises the anchor. She speeds up and slows down gradually and turns faster the faster she goes. At anchor she stops hard. |
| Fire | Use a gun to man it. Look to aim (within each gun's own limits), attack to fire. Shots fall with gravity and burst on blocks, creatures and other ships. Leaving a gun sets you down behind it. |
| Load (5.1.8) | Craft **cannonballs** (1 iron ingot + 1 gunpowder = 4) and right-click a gun with them, one ball a click (manned or not): a deck cannon holds 1, a triple turret 3. A gun fires only what's loaded (an empty one clicks); in creative guns fire unloaded. Loaded balls stay in her guns, go across on a trade-up and come back when a gun is taken off. |
| Walk | Walk anywhere on and in her while she sails and turns: decks, stairs, cabins, the hold (it stays dry). Her rail stops you; jump to get over it. |
| Sleep | Use a bed (the captain's berth or one of 8 crew bunks), like a normal bed: at night or in a thunderstorm, no monsters near. It doesn't set your spawn. |
| Repair | Aboard, sneak and use wooden planks: 25 hull per plank (7 under fire). |
| Damage | Shots, explosions and moves damage her (hull: sloop 450, cutter 520, Emberwake Brig 850, Galeguard 1,000, Vermilion Wyrm 1,400, Breakwater 2,000). Her hull stops moves as rock does. At 0 she sinks, settles on the sea floor as a wreck and leaves a chest of salvage. A huge blow (radius 5+ explosion) blows her up as she goes down. |
| Light (5.2.0) | At night the flagships' eight rail lanterns light their weather deck. Every lamp of her furniture (Oil Lantern, Storm Lamp 15, Reading Lamp 14, Three-Candle Stand 9) lights its room, and a stove lights its galley while it burns. **Right-click a lamp** to put it out or light it again. The light stays in her: through doors, up stairwells, out of hatches, never through her hull or decks. Whoever stands aboard is lit by it. The starters have no lanterns of their own: put a lamp on a lamp place. |
| Chart (5.2.1) | The Navigation Table and the Mapmaker's Desk show **her own chart**, drawn again every few seconds as she sails: her route in red, a ring where she set out, a dark cross where she is, and the land she passed (green land, woods, sand, stone, snow, outlined against the sea). It zooms to fit her whole voyage (at least about 384 blocks across), is saved with her and kept on a trade-up. The flagships come with both tables in the fore cabin; place one on any table place of the other hulls. |
| Remove | `/kill` removes a ship or a wreck. (There's no way yet to put a ship back into its deed. Tell me if you want one.) |

Mobs on board find their way around her decks and stairs, chase you across them, and stroll about when idle. Monsters never spawn
inside her hull.

## 2. What's in your pack and what the game reads

Your zip is `input/fleet/HexPiece_Modular_Fleet.zip`. For each ship (say its id is `vermilion_wyrm`) the game reads four files:

| File in the zip | What the game does with it |
|---|---|
| `HexPiece_Fleet/assets/hexpiece/geo/vermilion_wyrm.geo.json` | The model, drawn by GeckoLib. |
| `HexPiece_Fleet/assets/hexpiece/animations/vermilion_wyrm.animation.json` | The clips (section 3). |
| `HexPiece_Fleet/assets/hexpiece/textures/entity/ship/vermilion_wyrm.png` | The texture. Transparent pixels (window panes) are cut out. |
| `HexPiece_Fleet/definitions/vermilion_wyrm.json` | Gameplay: the collision solids, the guns, the stations and other points. |

**A ship is any id that has all four files.** The id must be lowercase letters, digits and underscores. Everything else in the zip
(docs, CSVs, the brief, customization notes) is ignored by the game.

When you send me a new zip, I put it in place and update the build's pin of it (the build refuses an unknown zip, so nothing changes by
accident). You don't need to touch the code.

## 3. Names the game uses

Keep these names the same in a new or changed model. Anything else in the model is yours to change freely.

**Clips** (in the animation file, `animation.<id>.<name>`):

| Clip | When it plays |
|---|---|
| `idle_float`, `slow_sailing`, `full_sailing` | Her gentle sway, blended by her speed. Kept small so walkers' feet stay on the deck (under a pixel of lift). |
| `deploy_sails` | Sails set (its start is furled, its end fully set). |
| `wind`, ensign clips | The sails and flags in the wind, always. |
| `lower_anchor` | Anchor let go (its end is the anchor fully down). Raising plays it backwards. |
| `turn_port`, `turn_starboard` | The wheel and rudder, held as far as the helm is turned. |
| `<gun id>_fire`, `<gun id>_reload` | A gun firing (the slide runs back) and reloading. |
| `damage` | A short shake when she's hit. |
| `sink` | Her going down (held at its end). |

**Bones:** each gun's yaw, pitch and recoil (slide) bones are named in its record in the definitions (`yaw_bone`, `pitch_bone`,
`recoil_bone`), and its muzzles are points under its barrel. The game turns those bones itself to aim; they must be at zero rotation
at rest (the barrel's rest direction is built into its cubes, as your Coordinates.md says).

**Points** (in the definitions' `points`, positions in blocks in her frame):

| Point | Used for |
|---|---|
| `helm_control` | Where the helmsman stands. |
| each gun's `operator` | Where its gunner stands. |
| each gun's `muzzles` | Where its shots leave from. |
| `anchor_winch` | Where the anchor's sound comes from. |
| any point with `"kind": "bed"` | A bed you can sleep in (section 5). |

## 4. The definitions (gameplay data)

Your definitions have `schema`, `axis`, `points`, `guns` and `solids`. The game reads all of them, plus these **optional** fields
you can add at the top level of a ship's definition:

| Field | Meaning | If missing |
|---|---|---|
| `name` | The ship's name in game | "Vermilion Wyrm", "G-8 Breakwater", or the id in words ("my_ship" becomes "My Ship") |
| `side` | `"pirate"` or `"marine"` (which salvage her wreck leaves) | pirate |
| `hull_strength` | Hull points | 1,400 (the Breakwater 2,000) |
| `rail_bones` | Bones whose solids are rails: never stepped onto, only jumped onto (section 6) | `["railings"]` |
| `line`, `tier`, `upgrade_to` | Sizes of one ship (section 7) | her own id, tier 1, none |

**Collision (`solids`)** is what you walk on and bump into, not the drawn model. Every deck, stair tread, wall, rail and fitting you
want solid needs a solid. The mod works out from them where her weather deck is, where mobs can walk, where rain stops, and her hull's
outline (who counts as aboard).

**Guns:** `forward` and `lateral` are the barrel's rest direction and its elevation axis. They're made exactly unit length on loading,
so 4 decimal places are fine. `yaw_limit` and `pitch_limit` are how far it trains and elevates.

## 5. Beds

A bed is a point with `"kind": "bed"`:

```json
"bed_crew_1": {"kind": "bed", "parent": "crew_quarters", "rest_blocks": [-3.295, 2.71, 10.10], "facing_degrees": 0}
```

- `rest_blocks`: the middle of the mattress, at the mattress's top surface (blocks, her frame, like your other points).
- `facing_degrees`: which way the sleeper's head points: 0 toward the bow, 90 toward starboard, 180 toward the stern, 270 toward port.

Your pack doesn't have bed points yet, so the mod adds them for both ships (the captain's berth on your new `captain_berth` and 8 crew
bunks), in its own file (`src/main/resources/data/hexpiece/ships/extra/<id>.json`). If you add bed points to your definitions, yours
are used instead (same names replace mine).

## 6. Things to keep in mind when modelling

- **Rails:** Minecraft lets anyone step up 0.6 of a block without jumping. Your new rail cap is about half a block above the deck, so
  the mod makes every solid of the `railings` bone a "rail" that can't be stepped onto, only jumped onto. If a new ship's rail is in
  another bone, name it in `rail_bones`.
- **Anything less than 0.6 above a floor can be walked up onto without jumping** (stair treads, low crates; her gun carriages are
  higher, so they can't). That's normal Minecraft, and it's how her stairs work.
- **Hatches and stairwells:** mobs path around them with a margin. Leave at least one block of deck beside an opening if you want mobs
  to walk past it.
- **Her ladders and the rope ladders up her masts are drawn only:** nobody can climb them yet (they aren't Minecraft ladders). The
  Breakwater's bridge is reached by its outside stair (players and mobs).
- **Barrels at zero at rest:** as Coordinates.md says, the gun bones carry no rotation at rest.
- **Lanterns (5.2.0):** a bone named `lantern_N_N` is one of her lanterns: its biggest cube's middle is where her light comes from
  (always alight at night, light level 15). Her light is held by her solids (not her rails), so a deck or wall left out of her
  collision lets light through it.
- **Chart tables (5.2.1):** a piece whose up face uses the chart tile (`dockyard.png` (320,192)-(416,256), as the Navigation Table's and
  the Mapmaker's Desk's do) shows her journey there instead of the painted chart. A new table that uses that tile on an unrotated top
  face gets it by itself.
- **Sway:** the sailing clips can roll and pitch her hull, but the mod caps the visible lift at a pixel so walkers don't float or sink
  into the deck. Bigger sway in the clips just gets scaled down.

## 7. Sizes, fittings and the Shipwright's Hammer (5.0.4)

Built from your HexPiece_Modular_Fleet2 pack:

- **Three sizes a side.** Pirates: Cinderfin Sloop (small) > Emberwake Brig (medium) > Vermilion Wyrm (flagship). Marines: Tern
  Patrol Cutter > Galeguard Patrol Brig > G-8 Breakwater. The order comes from the pack's `shipyard_catalog.json` (its `tiers`), and
  each size is its own ship with its own four files, as before.
- **Every ship starts bare.** Her guns, berths and chests are her definition's `outfit_slots` (each with its `socket`, `kind`, collision
  and its model patch in `resource`); a gun with an `equipment_socket` works only once that slot is fitted. The build merges every slot's model
  into her geo as hidden bones, and the game shows the ones fitted.
- **The Shipwright's Hammer** (Fleet tab): right-click on or near your ship. Tabs: **Fittings** (fit or remove each slot),
  **Hull** (trade up to the next size for its crafted hull and the parts the bigger ship carries more of; the small ships' topsail rig), **Look** (the pack's `customization/<ship>_options.json`: the
  flagships' figurehead, stern, lamp and the rest). Costs are in Minecraft materials (the costs table is in .github/release-notes-5.0.4.md);
  creative is free. Only her owner or an operator can use it on her.
- **A new rig** is a `rigs` entry in the catalog (its own geo and animation; `sail_area_factor`, `mast_mass_factor`,
  `turn_response_factor` change how she sails). **A new look option** is an entry in `customization/<ship>_options.json` (its `slot`,
  `choice`, `operation` and patch `file`): the menu lists it by itself.
- **Paint, flag and name (5.0.5):** the hammer's Paint tab paints each of her parts (the build finds them from the material
  swatches her model uses: `paint_groups` in her definition; her sails' tiles last) any colour, keeping each pixel's light and dark;
  the Flag tab draws a 32 x 16 flag over the ensign (atlas pixels (0,192)-(96,240)); the Hull tab renames her. All saved per ship.
  A new swatch in your atlas is found by itself if her bones use it on enough faces (24 or more).
- **Furniture, Craft & place (5.1.8):** the hammer's Furniture tab lists every piece of the cabin collection with what it's made of
  (its recipe's materials). **Craft & place** makes it from your inventory and sets it at once in her first free place that takes it
  (nobody standing there; wall pieces only on wall places, flush against the wall); **Place** sets one you carry. The kinds are the
  collection's categories. A new piece in the collection is listed by itself.
- **Her model is mended at build time (5.1.8):** tools/ship_fixes.py pulls apart faces that would flicker, seats floating parts, puts
  floating stair treads on stringers and wall boards on posts, and the build fails if anything is left. A part of your model that
  floated and holds a fitting option is hidden (tell me where it should stand instead).
- **The middle floors (5.1.9):** the brigs' lower deck and the flagships' middle deck are rooms of crate stacks and decorations
  (tools/middle_deck.py lays them on her model at build time: her seat rows out, the flagships' fore cabin wall cloned from her own
  partition). A long part of a fitting option that runs from outside her into her rooms is cut where it goes into her (the Breakwater's
  figurehead's struts): model fittings to stay outside her hull, or tell me. **Stores crates** climb in place (sneak + right-click holding
  the next one's materials): Stores Crate 27 slots, Iron-Banded 36, Brass-Bound 45, Strongroom Chest 54, contents kept; a crate place's
  upper half takes a crate only on a crate.
- **Seats (5.1.9):** right-click a thwart, a chair, a stool or a bench to sit (a bench seats two); sneak to stand up in front of it. A
  seat point of kind `seat` in a definition is a seat by itself (its surface the top of the solid under it, facing inboard).

## 8. What happens automatically for a new ship

From the four files alone, without code changes:
- her entity, her deed item and its place in the HexPiece Fleet tab;
- her icon: a simple pixel-art sailing ship coloured from her own hull, rails, sails, masts and flags;
- her name (or `name`);
- walking on her: collision from her solids, her deck, her hull outline, her dry hold, rain stopping under her;
- mobs' walking paths over her decks and stairs;
- her guns, stations, helm, sway, sails, anchor, damage, sinking and wreck;
- her lights at night: her `lantern_N_N` bones and the lamps and stoves of her furniture, held in by her solids;
- her chart: her journey on every chart table she carries.

What needs me: a new kind of station or interaction, a clip with a new name, a different sound, and the upgrade system.

## 9. Sending me a new model

Zip it with the same layout (`HexPiece_Fleet/...`) and send it. Tell me which ships changed and anything new you want them to do. I
check the files, run the walking tests on her collision (players sailing and turning, mobs on 100 random walks), draw her with the
game's own pose code to check her guns, stations and beds, and tell you anything that doesn't fit (like the rail height in 5.0.1).
