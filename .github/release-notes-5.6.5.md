# HexPiece 5.6.5: the new Phoenix, moved by your own 19 animations

The full phoenix (Marco's, transformed) is your new model (`Marco_-_Phoenix_Rebuilt.blend`) and is now moved by your animation library
(`Marco_-_Phoenix_Animation_Library.blend`). Every one of the 19 clips is baked into the jar and plays where it belongs. The half form (the
human with phoenix arm-wings) is unchanged.

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

## Where each of your clips plays

| Your clip | In game |
|---|---|
| 01 Ground Idle | Standing on the ground |
| 02 Ground Walk | Walking: one cycle every 2.6 blocks, so its feet keep pace with the ground |
| 03 Takeoff | Leaving the ground (crouch, push off, wings catch the air), and the climb of **V, the Phoenix Brand** |
| 04 Hover / 05 Slow Flight / 06 Fast Flight | Flying, blended by speed: hovering when still, slow flight, fast flight when sprinting. All three keep one wingbeat, so changing speed never jerks the wings |
| 07 Glide | Soaring |
| 08 Bank Left / 09 Bank Right | Turning in the air, deeper the sharper the turn |
| 10 Dive and Pullout | Dropping fast, and the dive of **V** |
| 11 Landing | Coming in to land, timed by height above the ground so "Feet down" lands on the touchdown |
| 12 Phoenix Kick | **V's impact**, talons first; its contact lands on the blow |
| 13 Talon Snatch | **C, Hawk Rush**: reaching as it rushes, claws closing on the grab, letting go at the throw |
| 14 Air Bite | **M1 held, the flamethrower**: the lunge held, beak open, the blue fire pouring from the beak |
| 15 Wing Slash | **X, the Fire Tornado**: its contact as the tornado rises |
| 16 Beam Charge | **B, the Phoenix Cannon**: held while it charges, the beam cue on the shot |
| 17 Hit Recoil | Taking a hit |
| 18 Phoenix Cry | **At the top of V's climb**, before the dive |
| 19 Healing Flare | **The transformation**: the bird bursting out of the human's shape and spreading its wings wide |

Each move's clip is timed by the server's own move, so the clip's contact frame lands on the exact tick its blow lands.

## Also

- The beak is its own piece on the jaw bone and opens with the flamethrower; the flame leaves from between the beak's hinge and its tip.
- The glow on the bird's bones follows the new model's bones (it read the old model's bone numbers before).
