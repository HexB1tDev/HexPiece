# HexPiece 5.8.7: Pyrrhax reworked, new boss roars, looping boss themes and devil fruits from the creative menu

## Pyrrhax, the Crimson Tyrant, reworked

Pyrrhax has a new model and a full new set of animations: idle, walk, fly, glide, hover, fast flight, dive, takeoff, landing, bite,
fire breath and four look directions.

- **Entrance.** Pyrrhax arrives from the sky about 56 blocks out and 36 blocks up, dives and crash-lands beside the player in a burst
  of dust as the ground shakes. It then rears its head and roars while its title appears. The entrance also plays when it is
  summoned with `/hp dragon`.
- **Head tracking.** Its neck and head turn toward the nearest player, within the range of its look animations, and less while it
  bites or breathes fire.
- **Bite.** Pyrrhax lunges down at its target with its bite animation.
- **Aerial attacks.** Pyrrhax takes off, flies to about 26 blocks from its target and 11 blocks up, hovers, and then either:
  - fires a volley of 5 to 9 slow fireballs at each player's position. They can be sidestepped, and each one bursts on impact with
    fire and splash damage; or
  - breathes fire down from the air while hovering.
  - It then dives back down and lands.
- **Paw-slam earthquake.** When its target is close, Pyrrhax springs up and slams both front paws down. The ground cracks around it,
  everything on the ground within 15 blocks is damaged and thrown, and every camera within 80 blocks shakes.
- **Roars.** Pyrrhax roars now and then during the fight, its head thrown back and its jaws wide open.

## New boss roars

- **The Kraken** has its own roar.
- **Pyrrhax** has two roars, one picked at random each time.
- **The Itsumade** roars as its transformation completes.
- Every roar is levelled to match the mod's explosions.

## Looping boss themes

- **Pyrrhax's theme** plays while Pyrrhax is alive within 128 blocks, and **the Kraken's theme** while the Kraken is.
- The themes are music: they follow the Music volume slider and sound the same everywhere around the fight.
- **Seamless loops:** each theme's ending is blended into its own start, so it repeats with no gap or click (Pyrrhax's every 56 s,
  the Kraken's every 174 s).
- **Fades:** a theme fades in over 2 s as the boss arrives and fades out over 3.5 s once it dies, despawns or is left behind.
- **One theme at a time:** the nearest boss's theme plays. When another boss comes nearer, its theme takes over as the first fades
  out.
- Minecraft's own music pauses while a theme plays, so the two never overlap.
- Every player near a boss hears its theme.

## Devil fruits from the creative menu and commands

- The one-of-each rule now applies only to the devil fruits the world spawns (the treasure maps' fruits). A devil fruit taken from
  the creative menu or given by a command can always be eaten, even while the world's own copy of it is out there.
- A creative or command fruit eaten while that fruit is still free claims it, as before.

## HexPiece's new home page

- A new README with an overview of the mod, a gallery, installation steps and controls.
- **LEGAL.md**, **CREDITS.md** and **LICENSE**: the project's ownership, its disclaimer and the full credits for every openly
  licensed sound, structure and font it uses.
- The game's Mods list now shows HexPiece's author, credits and disclaimer.
