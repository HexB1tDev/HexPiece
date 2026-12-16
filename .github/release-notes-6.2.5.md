# HexPiece 6.2.5: the Will of Battle, part one

The first part of HexPiece's PvP and combat overhaul: hybrid combat between a fighting style and a Devil Fruit, a PvP damage layer of
its own, and a shared resistance to crowd control.

## Hybrid combat: the secondary preset

- Holding the secondary-preset key (Left Alt by default; any key or mouse button in Controls) turns the move keys over to the other
  preset for as long as it is held: the Devil Fruit's moves from the Style preset, the fighting style's from the Fruit preset. R still
  changes the primary preset with a tap and turns the powers off and on when held.
- Every key belongs to the preset it reached when it was pressed until it is let go: a charge started on the other preset keeps
  charging and is released as itself, whatever the modifier or R does meanwhile. A screen, lost focus, death or a disconnect lets every
  key go cleanly.
- The ability panel shows the preset the keys reach, with its moves, recharges and locks, while the key is held, and the primary one
  again the moment it is let go.
- A shared combat-action state keeps the two presets from firing at once: a fruit move waits for a style move's recovery and a style
  move for a fruit move's startup; quick blows recover fast, committed ones longer. Cooldowns, energy and recovery are never reset by a
  preset change.
- The Gomu Gomu no Mi keeps R alone (its Devil Fruit mode is a mode of its own).

## PvP damage

- Damage one player deals another passes one PvP layer, once, however it is dealt (blows, moves, projectiles, beams, explosions,
  summons, burns): its base, the attacker's progression on one diminishing curve, active Haki as a single multiplier (Armament 120%,
  Ryou 135%, Ryou with the Conqueror's infusion 150%, never multiplied together), then the target's defenses on one diminishing curve.
- High-level players keep clear advantages, but no build is immune and no single ability decides a duel. Every curve is configurable in
  the server's configuration.
- Damage against mobs, bosses, NPCs and wildlife is unchanged.

## Crowd control

- Repeated hard crowd control from players in one fight has diminishing effect: full, then 65%, 35% and 10%, then a short immunity,
  recovering after a few seconds free of it. No hard control from a player lasts more than five seconds.
- Iron Body guards best from the front, and a well-timed guard against a close frontal blow is a perfect guard.
- Bosses keep their immunity to every grab, stun and push.
