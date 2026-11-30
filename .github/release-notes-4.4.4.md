# HexPiece 4.4.4

**Not tested in game yet:** the build and every test suite pass (ramming the shore, two ships meeting and bouncing apart, the
shot straight out of the barrel, her hold kept dry with less work). Nothing of it has run in a game yet.

**The ship bugs you found** (the owner: "after riding a ship I cannot unmount it, the cannons should shoot forward from the barrel,
not where the player is looking ... avoid as much lag as possible ... bring animals and npcs without bugs/glitches like them falling
through the ship or being teleported behind/forward up or down").

- **Getting off her**: hold Shift for about a second and you step off over her side nearest you (into the sea, or onto the pier or
  shore she lies at). A tap of Shift still crouches on her deck; Shift at her helm leaves the helm first. You are told this when you
  come aboard.
- **Cannons fire straight out of their barrel** (raised a touch for reach), whatever you look at: aim by turning her.
- **Animals and NPCs aboard without glitches**:
  - a mob that lands on her deck is caught however fast it falls (it could fall through between two ticks);
  - an ally or your child following you, when they catch up with you aboard, now comes aboard beside you on her deck instead of being
    put at your feet in the world (where they fell through her);
  - aboard with you they walk her deck after you instead of being teleported about;
  - when her blocks change (building, breaking, damage) nothing aboard jumps: the waiting updates from before the change are dropped,
    and your own steps from before it are ignored.
- **Less lag**: her dry hold is kept clear of the sea only inside her (not inside her walls, which hide it), so an open boat costs
  nothing as she sails and a hull only her hold.
- **Ramming**: running her hard ashore breaks the blocks of hers that struck (wood gives way, iron holds longer); two ships that meet
  bounce apart instead of passing through each other, and meeting fast both break where they struck.
