# HexPiece 5.8.9: event ships and boss themes fixed

## World events

- A merchant ship sunk during the Merchant Fleet is now lost to the fleet for good. Previously a new ship was launched in its place
  every second it lay sunk, filling the sea with ships and their spilled cargo. Once the last merchant ship is sunk, the fleet's
  market closes a minute later.
- Every event that sails ships now has a firm ceiling on how many it can ever launch (three times its own ships, plus two), so no
  event can ever fill the sea, whatever happens to its ships.

## Boss themes

- Pyrrhax's and the Kraken's themes now play. Each theme fades in from silence, which the game's sound engine refused to start, so
  neither theme was ever heard.
- The Kraken's theme also plays when one of its tentacles is the closest part of it, as it is for most of the fight.
- A theme the sound engine drops (no free channel, the engine reloading) is now requested again a second later.
