# HexPiece 5.7.6: the full review, step 4: values kept for nothing, and what the server says twice

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

One thing you can see changes: a world event's result now leaves the HUD after 20 seconds, as it was always meant to.

- **A finished world event's result no longer sticks on the HUD.** The card is meant to show for 20 seconds. The server re-sent it every 5 seconds, which restarted that clock, so it stayed up for everyone who took part until the next event began. The server now tells each player about the event only when something has changed. When nothing is happening, that's nothing at all, where before it was a message every 5 seconds to every player online.
- **No more searching for bosses when there are none.** Every frame, the Kraken's bubbles and ink and the boss bars searched the world around you for a boss: two searches 160 blocks out and one 96 blocks out, even with no boss anywhere. Your game now notes when a boss or bubble comes into range and leaves it, and only searches while one is there.
- **The Conqueror's clash message is smaller.** It carried both players' Conqueror masteries to everyone nearby on every tick of the clash. Only the server uses them (for the tug), so they're no longer sent.
- **Eight values the mod kept but never looked at are gone.** Each was set again and again and never read. Among them, the server rebuilt a ship's whole fact sheet every time the shipwright's counter was refreshed, only to throw it away.
- **The message a player's game sends every tick while standing on a ship is smaller.** It carried which way she looked up or down, and the server never used it.
