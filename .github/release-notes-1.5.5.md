# HexPiece 1.5.5 Experimental: Clear Water

A sweep through the whole mod for lag and for bugs. It runs lighter, and what flickered lies still.

**Smoother**
- Ships by lamplight: a ship near her lanterns worked out the light on thousands of planks again at every frame, because she rocks. Her
  light is worked out once now and rocks with her, a small part of the work it was, the more so the larger she is.
- The meshes of the moves cost less to draw: fire, mochi, Gear 5's fists, lances, claws, whirlpools and storms, with the very same
  picture. The heaviest take between a third and two thirds of the time they took.
- Everything that glows is put in order faster at every frame and leaves nothing behind to clean up, and what lies behind the camera is
  no longer sent to the graphics card.
- The Kraken's arms are posed without writing out their names at every frame.

**Fixed**
- Lamplight aboard a ship flickered from plank to plank as she rocked. It lies still on her now.
- The Phoenix, the Giraffe and the giant fist could flicker out of shape for a moment in single player, when the game and
  the picture worked on them at the same instant.
- Leaving a world and entering another kept the whole old world in memory in four places (the cookbook, the giant fist, Gear 5's skin and
  the boss music). All of it is let go now, and so are the smaller things remembered about players and crews.
- The rest a Kraken or the red dragon takes after its defeat no longer carries over into another world.
- A move or effect that fails is written in the game's log with its name instead of quietly stopping, and a drawing that fails is
  written once a minute instead of at every frame, which could bring the game to a crawl by itself. A report with the log attached now
  says what went wrong.
