# HexPiece 5.1.5

**Not tested in game yet.** The build and every test suite pass. I can't listen to sounds, so everything below was checked from the
files, the code and loudness measurements, not by ear. This version is only the sound fixes from your last message. The working
ship furniture (the crafting bench, the furnaces and the rest) comes next, in 5.1.6.

## One Haki sound at a time

You said: "if a sound is playing, none other will play until this one finishes." The cause of the pile-up: every Haki lightning
storm plays a thunder crack for each bolt that lands. An old gate from 3.6.0 let a "bigger" sound play on top of one still going,
and it guessed when a sound had finished from the old clips' lengths. Your Conqueror's recordings weren't covered by it at all, so
the thunder played right over them.

Now one gate covers every Haki sound: your Conqueror's (letting go of G, the full release, all three paths' explosions), the
clash's opening, Thunder Bagua, the storms' thunder and the little Haki zaps. It asks the game's own sound engine whether the
current sound has really finished, and no lengths are guessed. While one plays:

- **every other Haki sound of the same size or smaller is not played at all.** A whole storm under your Conqueror's is one sound,
  not one per thunder.
- **only a bigger sound can take over**, and only from a smaller one: your Conqueror's replaces a thunder or a zap that is still
  going. The smaller one stops and yours plays, so there are never two at once and your release is never lost under a crackle.

**The clash:** your clash loop now waits for the clash's opening (the wills colliding) to finish, then takes over, instead of both
starting together. When a will wins, your Conqueror's at the burst replaces the loop.

Not touched: the evil path's voice lines still play with their explosion (you asked for them in 2.6.0). Say if they should wait too.

## The ship's sailing sound: louder, and only one

Your two sailing recordings (`Ship_Sailing`, `Ship_Sailing2`) have been the ship's sound since 5.0.2. The two files you sent are
byte-for-byte the ones already in the jar. The problems were how quiet it was and that several could play at once.

- **Louder.** The loop was made far quieter than everything else: its loudest moment was −23.6 LUFS, its average −31.8, against
  −12 to −16 for your Conqueror's and explosions. On top of that, the game played it at 0.9 volume, and at only a third of that
  when the ship was slow. Now:
  - the loop is evened out, so its quiet stretches no longer drop away under its wave swells (its loudness range went from wide
    to 3.3 LU), and raised: average −23.2 LUFS (about 8.6 dB louder), loudest moment −16.1;
  - only a few wave-crash peaks were eased down (0.13% of the sound by more than 1 dB) and the loop's seam is still seamless;
  - the game plays it at full volume at full sail, and at 0.6 when you're slow (was 0.35 of 0.9).
  - It still swells in gently when she starts moving and dies away when she stops, as you asked in 5.0.2.
- **Only one at a time.** Every moving ship used to play its own loop, so two ships meant two loops. Now there is one sound for
  every ship around you. It follows the ship you're aboard; otherwise the one it already follows, otherwise the loudest. To move
  to another ship it dies away from the first and swells in on the next, never two at once and never a jump.

The sailing sound is in the "Friendly Creatures" volume slider, as before. If it's still too quiet, check that slider first.
