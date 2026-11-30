# HexPiece 4.5.4

**Not tested in game yet:** the build and every test suite pass, and the two ships were rendered as blocks and checked. Nothing of
it has run in a game yet.

**Pirate and marine ships at sea** (the owner's "Final dangerous step", its first part: "Pirates and Marines now spawn in their own big
boats in the sea ... Each ship should carry between 2-8 NPCS").

- **Two ships:** a pirate brig with black sails and a Jolly Roger, and a marine frigate with white sails, a blue band and a blue
  pennant. Each is 27 blocks long with a closed hold, a raised quarterdeck with the helm, a forecastle with a bowsprit, two masts and
  four cannons (about 780 blocks).
- They appear in deep open sea, 90 to 128 blocks from a player who has no other ship of theirs near, at most four in the world and
  never within 200 blocks of another ship. Each carries 2 to 8 fighters of its side standing on deck (a captain of the top tier, now
  and then an officer, the rest grunts, with the new ranks).
- **Kept light** (the owner: "this has to be very careful in order to minimize lag and possible bugs"): they are looked at every 20
  seconds, drawn from a cached mesh like every ship, and never saved. A ship no player has been within 320 blocks of for two minutes
  is removed with its crew, and any left from before a restart are removed.
- They are ships like the ones you build. Cannon fire and explosions already break their blocks, and a ship holed under her waterline
  floods and sinks.
- **Still to come**, one version each: sinking when damaged enough by any power (Haki, fruits, cannons) and gone for good, with honor
  or bounty for sinking one; sailing; and pirate and marine ships fighting each other when they cross.
