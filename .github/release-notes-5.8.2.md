# HexPiece 5.8.2: no falling through a ship when she is refitted, and no stuck crew

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

- **Nobody falls through a ship when her hull shape is refitted.** Changing a ship's hull shape at the shipwright changes her planks right where people stand. In some shapes her hold's floor rises by up to 0.4 blocks, a side comes in, or a wider deck's edge goes. Minecraft-style collision only lifts feet out of a floor by 0.3 blocks, and anyone deeper inside a plank passes through it freely. So someone standing in her hold could drop through the floor, someone by a wall could walk out through her side, and someone at a wide deck's edge was left over the sea. Now anyone standing where her new planks go is moved to the nearest clear spot on them, almost always within 2 blocks:
  - a player is moved by their own game the moment it shows her new hull;
  - a mob is moved by the server.

  A new test proves it on all six ships, bare and fully fitted, from every hull shape to every other. 89,852 bodies were in the way; left where they stood, 64,260 of them would have dropped through a floor, been stuck inside her, or fallen in the sea. Moved, every one stands on her new planks.
- **A kit is never fitted where someone is standing.** Fitting a cannon, berth or chest kit into a slot with a player or mob standing in it used to put them inside it. Now it says "Someone is standing there", exactly as furniture already did.
- **Logging back in never puts you inside something.** If, while you were away:
  - a crate was set where you logged out,
  - a kit was fitted there,
  - or her hull was reshaped,

  you are now set on the nearest clear spot instead of inside it. Proved by a new test on all six ships, furnished while you were away.
- **Logging back in after your ship sank no longer freezes you for 10 seconds.** Your game used to hold you still in the air, waiting for a ship that would never come. Now you simply wake where you were.
- **A ship can no longer be traded up or reshaped while someone is asleep aboard her.** You get the same "Someone is asleep aboard her" that fitting or removing a berth already gave.
- **A crash fixed: mobs walking aboard during a refit, or crossing to another ship.** A mob walking a path on a ship kept following that path after the ship changed: a crate set, a kit fitted or her hull reshaped. It kept following it after crossing from one ship onto another, too. The path was made for the old ship's layout. On a smaller layout it pointed past the end of the new one, which could crash the server ("Ticking entity"). On a bigger one it walked the mob somewhere random. Now a mob plans a fresh path whenever the ship under it is not the one its path was made on.
