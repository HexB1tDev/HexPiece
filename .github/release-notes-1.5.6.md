# HexPiece 1.5.6 Experimental: Travelling Light

A second sweep through the whole mod: for lag, for what looks or sounds wrong, for bugs, and for the size of the download.

**Smaller**
- The download is about 56 MB instead of 65. The models of the blades, guns, forms and homies are packed in a tighter way, ships that
  carried the same paint twice share it, and the whole file is compressed further. Nothing that can be seen or heard lost any quality.

**Smoother**
- The first transformation no longer makes the game stutter. The Leopard's forms, the Allosaurus, the Azure Dragon, the homies and the
  scrap arm are large models that were read at the very moment they were first drawn, up to an eighth of a second in the middle of the
  change. They are read in the background now, as soon as a player nearby has the fruit.
- The first sight of a blade or a gun no longer holds the picture up either: it is drawn at once with its lighter model, and the full one
  takes its place as soon as it has been read.
- A server reads the Allosaurus's and the Leopard's staged moves in the background as well, so that the first of them no longer holds
  everyone up.

**Fixed**
- Ten sounds of Haki and Gear 5 (the Dawn Pistol, Armament's crackle, Observation waking, Dominion rising and falling, the Sovereign's
  strike and others) were heard at full strength from any distance, as if they were right beside the listener. They come from where they
  happen now and fade with the distance.
- What fails while a message between the game and the server is being carried out is written in the log with the name of that message,
  instead of being lost without a word.
