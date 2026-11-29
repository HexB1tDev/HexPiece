# HexPiece 4.2.1

**Not tested in game yet:** the build and every test suite pass.

**Aiming a gun** (the owner: "Holding right click with a gun now focuses in first person and zooms a bit, the crosshair needs to be
fixed its a little broken").

- **Hold right click with a gun to aim**: the view goes to first person and zooms in a little. Let go and the gun comes down, and the
  view goes back to the over-the-shoulder camera.
- **The gun in first person**: the owner's flintlock is held out at arm's length in your right hand, its brass barrel running up to just
  under the crosshair. It is canted a little in the wrist so the lock shows, and it rises into the aim from a muzzle-down hold.
- **Firing while aiming**: the muzzle kicks up with its flash and smoke and settles. The ball leaves the muzzle you see and flies to
  what is under the crosshair.
- **Reloading while aiming**: the barrel tips up and to the left. Your left hand comes up from below with the lead ball, holds it over
  the muzzle, presses it in, and goes. Then the gun comes back into the aim.
- **The crosshair, fixed**: it was a pixel off on every side: a 2 x 2 dot beside one-pixel ticks, the right and lower ticks further out
  than the left and upper ones. Now it is symmetric about the screen's middle pixel (the same pixel the game's own crosshair uses):
  a one-pixel dot and four ticks of the same length, the same gap out, each with a dark outline that never doubles up. While aiming,
  the game's own crosshair is hidden under it.
- Right click with a gun still opens doors and chests and talks to people on the first press. Held down, it no longer flaps doors
  open and shut.
- Other players still see your gun held in its relaxed pose while you aim.
