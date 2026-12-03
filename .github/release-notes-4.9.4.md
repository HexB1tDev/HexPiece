# HexPiece 4.9.4

**Not tested in game yet:** the build and every test suite pass, and the rifle, its holds and its first-person aim were rendered
off-game and checked. Only you can test this in game.

**New gun: the Marine Longarm** (your Marine_Longarm.blend). Find it in the HexPiece Weapons creative tab, next to the Flintlock Pistol.
- **The model is yours, part for part.** Blender can't run in my sessions, so I read the .blend directly and baked it the way Blender
  would: the stock's Subdivision Surface, the curves' round bevels (guard, trigger, curl, accent) and your colours as cel ramps on the
  guns' atlas. The engraved plate border is left out: it's a hairline, thinner than a pixel in the hand.
  - It's about 1.55 blocks long.
  - Its inventory icon is rendered from the same mesh.
- **It's held like a big rifle, same idea as the pistol:**
  - Standing, walking and running, it's carried on the right shoulder, barrel up and back.
  - Now and then, standing still, it's swung down into both hands across the chest. The lock is tipped up and looked over, then it
    goes back onto the shoulder.
  - Taken in hand, it's swung up onto the shoulder.
- **M1 shoulders it and fires.** The butt goes in the right shoulder, the left hand under the fore-end, and the barrel follows your look
  (seven aims, from 60° up to 60° down). The kick rocks the body back. The report is louder and deeper than the pistol's, with a
  bigger muzzle flash.
- **It takes longer to load:** about 2.8 seconds against the pistol's 1.3.
  1. The rifle is stood up before the body.
  2. A ball comes from the belt and is pressed into the muzzle.
  3. The rifle is knocked down once to seat it.
  4. The hammer is drawn back with the left thumb.
  5. The rifle goes back onto the shoulder.
- **Right click goes to first person, like the pistol.** You aim down the barrel with both hands on the rifle, and the zoom is a bit
  closer than the pistol's. The reload plays in first person too.

|  | Damage | Goes through | Ball speed |
|---|---|---|---|
| Rifle, no Haki | 12 (pistol: 7) | up to 2 blocks | faster and flatter than the pistol's |
| Rifle, with Haki | 17.5 (pistol: 10.5) | up to 20 blocks | 22 blocks a tick (the pistol's Haki ball: 9.5) |

- With Haki the ball is pure black, and crosses its whole 170-block range in about 8 ticks.
- Blocks the ball goes through are torn out the way the Haki pistol's are, and grow back the same way.

**Every bullet can be dodged with Observation Haki (J held), the pistol's too.** The chance is your Observation mastery's, as for every
other dodge. A dodged ball flies on past you (before, it vanished in you even when you dodged). Even the rifle's Haki ball can be dodged.
