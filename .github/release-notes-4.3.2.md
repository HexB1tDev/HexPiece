# HexPiece 4.3.2

**Not tested in game yet:** the build and every test suite pass.

**The Lord of the Coast, fixed** (the owner, with a screenshot of its body standing straight up out of the sea: "what the fuck is this",
"its too slow, super buggy, hardly turns, horrible shit attack animation").

- **The body never stands up out of the sea any more.** Its body follows the way its head swam, and that way is now kept only while the
  head is in the water. In a breach or a fall the head comes up out of the water, the neck slopes back down, and the body stays in the
  sea. That screenshot came from the body following a leap through the air.
- **The attacks, redone.** Your bite and lunge animations move only the skull and the jaw. Before, every strike also curled the whole
  130-block body into its resting coil, which is what looked so bad. Now it **strikes as it swims**: your head and jaw motion plays over
  the swim, the head rears back with the jaws open, then snaps forward and down as they close, the front of the body bending with it.
  It never stops to coil. The lunge is a dash at its prey, and the breach is a leap with the head leading.
- **Faster**: it roams at 0.4 and hunts at 0.9 blocks a tick (before 0.25 and 0.55), and its swim wave runs livelier.
- **Turns far more readily**: up to 8 degrees a tick, its tightest circle a little over its own head's length (before, three times
  wider). At a shore it slows and turns hard instead of stopping.
