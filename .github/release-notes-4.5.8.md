# HexPiece 4.5.8

**Not tested in game yet:** the build and every test suite pass (a test sails a brig and a frigate against each other for three
minutes and checks their hulls never meet and they end near enough to board). Nothing of it has run in a game yet.

**Pirate and marine ships fight when they cross.**

- When a side's ship comes within 64 blocks of a ship of the other side, they fight. The other ship can be a side's ship, or a
  player's ship with a player of the other side aboard. Only near players (where no one is, nothing fights), and one fight to an
  area.
- **Broadsides:** she turns her side to her foe and draws in slowly under fire, running alongside the way her foe goes. Closer than
  17 blocks she bears off a little, so the two never ram. (In the simulation the hulls never touched.)
- **Cannon fire:** every 3 to 5 seconds, one cannon on the side that faces her foe fires. It's laid by the cannonball's own
  flight on where her foe will be when the shot arrives, with a little scatter, so not every shot strikes. Her shot breaks blocks
  like any cannonball, so a beaten ship floods or loses enough of herself to sink.
- **Boarding:** within 20 blocks, every 3 seconds one of her crew (her captain last) leaps across onto her foe's deck, or onto a
  player's ship beside a player of the other side, and fights there. Crew aboard now chase their foe across the deck (before, they
  stood still and only struck whoever came within reach).
- Her guns on her right side (starboard) now point out over that side. Before, they pointed in across her deck.
- To try it: `/hexpiece ship pirate` and `/hexpiece ship marine` near each other at sea.
