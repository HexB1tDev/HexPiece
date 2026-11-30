# HexPiece 4.6.1

**Not tested in game yet:** the build and every test suite pass. Nothing of it has run in a game yet.

**Ships become real Minecraft blocks when they anchor (your choice).**

- **Your ships:** drop anchor at the helm (Space). Once she lies still she swings slowly to the nearest straight heading, and then
  her blocks become real world blocks. A ship lying still with no one at her helm does the same after 20 seconds. From then on it's
  plain Minecraft on her: walking, running, flying, TNT, fruits breaking her, water in a holed hull, all exactly vanilla.
- **Setting sail again:** use her helm block. She lifts back into a sailing ship with everyone standing on her aboard. Crew,
  animals and items lying on her deck now come along too, not only players. Take the helm as before.
- **Pirate and Marine ships no longer sail all the time.** They sail for 1 to 3 minutes, then anchor as real blocks for 2 to 5
  minutes, then sail again. At anchor their crews walk and fight on her deck with their normal AI. They weigh anchor at once when an
  enemy ship comes within 64 blocks, to fight it. If you use the helm of one at anchor, she weighs anchor with you aboard.
- **NPCs fire their cannons when needed:** sailing or at anchor, a side's ship fires at enemy players and enemy ships within 60
  blocks, and at whoever hit her lately, from any cannon that bears on them, every 3 to 5 seconds. She never fires at anyone on her
  own deck or closer than 8 blocks.
- **Sinking at anchor:** an anchored ship that loses enough of her blocks (cannon fire, TNT, fruits) goes down like a sailing one.
- **Flying:** flying or gliding over a sailing ship no longer drops you onto her deck. If you can fly, double-tap jump on her deck
  to take off from her.
- **Test commands:** `/hexpiece ship anchor` and `/hexpiece ship sail` make the nearest pirate or Marine ship anchor or sail now.
- An anchored pirate or Marine ship is taken out of the world (sea put back) when no one has been near for two minutes, or when the
  server stops, so no wrecks pile up. If the game crashes, one may stay behind as plain blocks.
- Still on the sailing ship itself (not at anchor): walking stays the ship's own system, and fruit projectiles that don't explode
  don't hit her yet.
