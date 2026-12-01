# HexPiece 4.7.0

**Not tested in game yet:** the build and every test suite pass, including a new test that runs a whole clash through the server's
own tap rule. Nothing of it has run in a game yet.

**Your clash taps finally count.** Since the clash was added (3.8.2), the server threw away every player's M1 tap. It compared each
tap to the time of your last one, and before your first tap that time started at the smallest possible number, so the subtraction
overflowed and every tap failed the check. Shanks's taps were counted directly, so he always won, however fast you clicked. Player
against player, the clash was decided by mastery alone. Now every click counts (one a tick at most, as it was meant to). Against
Shanks a maxed Conqueror wins at about 4 clicks a second.

**The same bug in fruit energy:** a new player's fruit energy didn't come back until they spent some once, and the out-of-energy
notice never showed. Both fixed.
