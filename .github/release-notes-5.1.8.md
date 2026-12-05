# HexPiece 5.1.8

**Not tested in game yet.** The build and every test suite pass. I rendered the menus and the ships' lower decks before and after, and
looked at each picture myself. Only you can test it in game.

This is your test of 5.1.7: "some textures in the ship are a little glitchy. Some of the furniture is not attaching correctly to the
walls ... There's just like floating blocks everywhere, and like walls that end with holes ... scour the mod for any possible gaps and
glitches everywhere", "a button like craft and auto attach. It's instantly put where it should go", "I want the menu more interactive",
the Wyrm's sails, leaving a cannon, the watery steps, and your two new Haki sounds. It also has the cannonballs from your list.

## The glitch sweep: every ship, every part

A new check reads every ship's model the way the game draws it. The build mends what it finds and fails if anything is left.

- **Flickering textures.** These were two faces drawn in the same place, fighting over which one shows. That's what you saw on the
  Wyrm's floors and walls. Every such pair on all six ships is fixed: one face is pulled back a hair, or a thin part moves a hair (on
  the brigs and starters, that includes the masthead caps under their flags). None are left.
- **Walls that end with holes.** Where two boards of a wall meet at an angle, many stopped a hair short of each other. On the Wyrm's
  lower deck, at the bow, the two runs of her side met with a slit from floor to ceiling you could see the sea and sky through. Every
  such joint on every ship now closes: the boards reach past each other, on the hull, the cabins, the rails and the armour plates.
  That's 74 to 140 joints a ship, most under a pixel, the Wyrm's bow slit the widest.
- **Floating blocks.** Every part that touched nothing is fixed:
  - Small gaps (a yard just off its mast, gun barrels, stern galleries, rigging blocks, hold planks, sail ties, signals): the part is
    moved onto what it should rest on.
  - The knees with nothing under them are removed.
  - The Wyrm's forecastle gun shoes stood only on the gun, so they floated half a pixel over her deck while she was bare. They now
    reach down to the deck and still carry the gun when it's fitted.
  - Two optional fittings (the survey instruments and the folded signals) stood on the old cabin table and now floated in the air. They
    are hidden for now (see the question at the end).
  - None are left on any ship.
- **Stairs in the air.** Staircases whose steps hung in mid-air now stand on two stringers, from the floor below up under the top step.
- **Wall boards.** The boards your pictures hang on floated off the wall. Each one now stands between two posts that run from the floor
  to the ceiling.
- **Furniture on the walls.** Wall pieces (charts, frames, clocks, life rings, pan racks...) now hang flat against their wall, with no
  gap and no part inside it. They go only on wall places, never on a floor or a table. A wall piece set somewhere else before 5.1.8
  moves to a free wall place when the ship loads. If there's no free wall place, it comes back to you.
- **Watery steps.** On the lowest floor your feet no longer sound like water. Nobody swims on her planks, whatever the sea under her
  does.

## Furniture: Craft & place

The shipwright's hammer has a new **Furniture** tab:

- **Every piece** of furniture is listed, with what it's made of. What you're missing shows in red.
- **Chips** at the top pick a kind (Deck, Galley, Library, Lighting, Sleeping, Storage, Wall...) or All. On a small screen they sit on
  one line with arrows.
- **Craft & place** makes the piece from your inventory and sets it **at once** in the first free place on the ship that takes it.
  No walking around. The piece is set where nobody is standing, and a wall piece goes on a wall.
- **Place** shows next to it when you already carry that piece ("you carry 2"). It sets the one you carry, for free.
- Point at a piece and the bottom line tells you where it will go ("Goes to her galley (4 free places take it)"). If the ship has no
  free place for it, it says so.
- In creative, everything is made and set for free.

The menu is more interactive too:
- Every button you press clicks, on every tab.
- The button you press lights up for a moment.
- The mouse wheel scrolls the furniture list.

## The Wyrm's sails (and the brigs')

Once you draw a flag, it now fills every square sail on the brigs and the flagships, not just the banner sails. Your Wyrm's crimson
topsail now wears the flag like the sail below it. Jibs and triangular sails keep the ship's own cloth.

## Leaving a cannon

When you leave a gun, you're put back **behind that gun**, where you stood to man it, not at the helm.

## Cannonballs

- Craft them from **1 iron ingot + 1 gunpowder = 4 cannonballs** (any crafting grid).
- **Right-click a ship's gun** with them in your hand to load it, one ball a click. You don't need to man the gun. A deck cannon holds
  one, a triple turret three.
- A gun fires only what's loaded (the triple's middle barrel first). An empty gun clicks. The gunner's line shows how much is loaded.
- In creative, guns fire without balls, as before.
- Loaded balls stay in the gun when the ship is saved and when you trade her up. A gun you take off gives its balls back.

## Your two new Haki sounds

- **The clash:** your recording plays the moment two Conqueror's Hakis clash. If the clash lasts long enough, the old clash sound
  follows it. If not, yours is the only one.
- **The charge:** your recording plays while G is held, not on a tap and not on the release. It's the same for players and every NPC
  that charges the Conqueror's.
- Both follow the one-sound-at-a-time rule, and both were measured against the other sounds so neither is too quiet.

## Questions for you (I kept working on the defaults meanwhile)

1. The survey instruments and the folded signals (optional fittings) floated where the old cabin table was, so they're hidden for now.
   Should they go on a shelf instead?
2. Should the evil path's voice lines wait their turn too, one sound at a time? Right now they don't.
3. The washstand: keep Minecraft's fill sounds, or make it silent?
4. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
