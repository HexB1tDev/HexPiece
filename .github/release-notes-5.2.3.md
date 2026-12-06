# HexPiece 5.2.3: your flag on the sails, and sleeping aboard held still

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Two of your bugs from testing 5.2.2. Your grid of squares for the furniture is the next version, and I'm on it now (see below).

## Your flag on the sails

You said: "flags are still bugged, I made the banner but the sails are still plain colors."

**Cause:** your three-master was in **Plain** sail cloth (Shipyard → Look → Sail cloth). Since 5.1.7, plain cloth meant "no banner
on the sails", so your drawn flag went only to the mastheads' pennants and every sail took your teal paint.

**Fix:** once you draw a flag, it fills her banner sails and her other square sails **whatever her cloth**, like on heraldic cloth.
Your sail paint never covers them. Plain cloth with no flag drawn is still plain canvas, painted like her other sails.

## Sleeping aboard, held still

You said: "You're glitching in and out of the ship like continuously. You can't properly lay in bed without your body moving."

**Cause:** HexPiece held you in the bed only at the start of each tick. Minecraft's own tick then let you fall onto the mattress and
turned your body toward that little fall. So you were drawn sinking and snapping back 20 times a second, moving in steps while the ship
moved smoothly. Your view also faced one fixed direction of the world whatever the ship's heading, so it swung through her side as she
turned.

**Fix:**

- You're held in the bed again after Minecraft's tick, from where the bed was a tick ago to where it is now, the same way the ship
  herself is drawn. You lie still on the mattress.
- Your view lies level and looks along the bed toward your feet, like in Minecraft's own beds, and turns with the ship.

## Next: your grid (in progress)

Exactly what you asked for:

- Every floor of every ship is a grid of squares. Each piece takes its own number of squares by its size.
- You place everything by hand, anywhere, beds side by side.
- The placing square is on the floor itself, and **Shift + left-click** rotates.
- The menu crafts, and you place. No more fixed places and no more auto-place.
- Her deck lanterns become something you craft and place, not built in.

After that comes the sloop's walls (the holes, the boards sticking out, the sign, the partition at the front of her stairs), then
making the ships lighter so they don't lag. The hull collection waits until those are done.

## Questions for you (I kept working on the defaults meanwhile)

1. The survey instruments and the folded signals (optional fittings) floated where the old cabin table was, so they're hidden for now.
   Should they go on a shelf instead?
2. Should the evil path's voice lines wait their turn too, one sound at a time? Right now they don't.
3. The washstand: keep Minecraft's fill sounds, or make it silent?
4. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
