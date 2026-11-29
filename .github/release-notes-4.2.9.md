# HexPiece 4.2.9

**Not tested in game yet:** the build and every test suite pass.

**The wanted level** (the owner: "a wanted system like in GTA with like the stars ... if you get away from the island that you're
currently hunted on, like leave for a while and then come back, it's fine. If not, the marine just appear, not directly in front of the
player, but like they just every time they see the player, they'll go hunt them").

- **Stars on the HUD**, top right, up to five, like GTA's. A new star pops in.
- **Crimes raise them, on the island you commit them on**: striking or killing a Marine (a captain counts most), a townsperson or a
  child. A flurry of blows on one person counts once. Your own crew is no crime.
- **Stay on that island and the Marines keep coming**: a squad every minute at one star, every 18 seconds at five, two to six Marines,
  officers from two stars and a captain leading from four. They come in 30 to 50 blocks off, **behind you, never in front**, each one
  hunting you. And **every Marine that sees you hunts you**, whatever flag you fly.
- **Get away from the island and lie low**: off its shores (or on another island) the stars blink and a bar under them runs out. After
  **three minutes away they are gone**. Come back sooner and they are as they were.
- A new session starts clean.
- **For testing**: `/hexpiece wanted <0-5>` sets your stars on the island you are on (0 clears them everywhere).
