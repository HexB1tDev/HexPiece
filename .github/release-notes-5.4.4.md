# HexPiece 5.4.4: treasure maps, buried gold and diamond chests, and one of each Devil Fruit per world

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Items 9, 10 and 11 of your sea exploration list.

## Treasure maps

You said: "You're gonna get a map. It's a chance. This is a really chance-based thing ... it's gonna signal an island with an X mark,
exactly where the spot that it is ... there's going to be different tiers of maps ... Common, uncommon, rare, legendary, and mythical."

- **A sunk ship of the sea's own may leave a map in one of her floating chests.** The bigger she is, the likelier: 12% from a
  starter, 22% from a brig, 38% from a flagship.
- **Its rank is by chance too, and a flagship's are rarer.** From a starter: common 55%, uncommon 28%, rare 12%, legendary 4%,
  mythical 1%. From a flagship: 25%, 28%, 24%, 16%, 7%.
- **The chest holding the map takes the map's rank,** so a gold or diamond chest bobbing in the sea means a legendary or mythical map.
- **Five maps, one a rank,** each named in its rank's colour, with its stars in the tooltip. In your hotbar you tell them apart by their
  rods (iron, copper, silver, gold, diamond) and their wax seal (red, emerald, sapphire, ruby, pink).
- **Right-click to read it.** A parchment chart opens over the game:
  - the island, its coast and shallows, the X in red and a dotted trail to it from the nearest shore;
  - a compass rose and a scale in blocks;
  - you on it as a blue arrow facing where you face (at the edge, pointing your way, while you're off the chart);
  - "The X: 2,637 blocks east" under it, updating as you sail.
- **The map closes in on the X as you get near** (within 260 blocks). Standing on it, it says "You stand on the X: dig down."
- **The X is always on an island near where the ship sank,** inland on dry ground, never in a river valley or on a beach.
- **Blank maps in the creative tab** (HexPiece Fleet), to test with: read one at sea and its ink comes up for a fruit still free,
  on an island near you.

## The buried chest

You said: "It's a buried chest. And these chests have devil fruits in them ... If it's a mythical, it's a randomly picked mythical
devil fruit."

- **Under the X, three blocks down,** is a chest in its rank's look, the same 3D chests as the sea's: oak, copper, blue, **gold** and
  **diamond**, with the shine sweeping over gold and diamond.
- **It holds one Devil Fruit of the map's rank, picked at random** among those still free. The map doesn't say which one: you find
  out when you open it.
- **Dig down and right-click it:** its lid swings back on its hinge (latch and gem go up with it) and you look into its dark hold. The
  fruit goes straight into your inventory, or at your feet if it's full. Minecraft's chest sound, one sound.
- **It's gone in a puff a few seconds later.** It never falls or moves, however you dig round it.

## One of each Devil Fruit per world

You said: "this is one rule that cannot pass at all ... 1 devil fruit per world. As in, if there's 1 soul fruit ... there's no other
in the entire game, in the entire map ... There's only 1 of each. And that is very, very, very important."

The world keeps a record of every fruit (all 21, Nika's too), saved with the world:

- **A map is only ever drawn for a fruit that's nowhere in the world.** If no fruit of a map's rank is left, it takes one from the
  rank below. With none left at all, no map.
- **The fruit from the chest is the world's one.** Its tooltip says "The world's one: there is no other."
- **Every other copy is hollow and won't be eaten:** one from the creative tab or a command while the real one is buried, out there or
  already in someone. Your bite is refused before it starts, with why ("its power already lives in someone"). Its tooltip says
  "Hollow".
- **A fruit nobody has can still be eaten from the creative tab,** and then it's taken: no map will lead to it while you have it.
- **A fruit comes back to the world** (free for a new map) when:
  - its eater loses its power;
  - the world's one is destroyed (burned, despawned, fallen into the void);
  - its map is lost before its chest is found (the sea takes the floating chest with the map in it, or the map burns);
  - eating it fails (the original tears apart someone who eats a second fruit).
- **Fruits players already ate before 5.4.4 are kept as theirs.**
- **For an operator:** `/hexpiece fruits` lists every fruit and where it is (free, buried at its X, dug up, or whose). If a fruit
  ever gets stuck, `/hexpiece fruits free <fruit>` frees it.

## Next

1. **Cooking in the World Living**, your new expansion, starting with your 500 seafood textures:
   - the 48 fish and shellfish caught by normal fishing;
   - every dish with its recipe and a cookbook;
   - cooks in the villages selling them.
2. **Village 2.0:** real fishing villages built from proper schematics off the web, several kinds, only ever on islands. Booming,
   with NPCs and bars.
3. Then the Navy, the ships' lag, hulls and crews, and the full review.

I can't reach a Hex School repository from here (I only see HexPiece and HexGhoul). To copy that cookbook exactly, attach the repo to
the session. Until then I'll build ours in the same spirit.

## Questions for you (I keep working on the defaults)

1. **Chests from the sea:** should you be able to take one by hand too, without the spear? Default: no, only the spear.
2. **Chests from the sea:** should they float longer than 10 minutes? Default: 10.
3. **Chests from the sea:** they top out at Rare. Should a sunk flagship's chest sometimes be Legendary (gold)? Default: no, that's
   for treasure.
4. **A placed chest from the sea is Minecraft's own chest,** so it loses its colour once placed. Should placed chests keep their rank's
   look? That means new chest blocks. Default: not yet.
5. **Your own ship:** should she also take her sails in when no one is at her wheel? Default: no. Only the sea's ships need a
   helmsman; yours keeps going when you step off.
6. **Sea ships:** should they hunt the ships of players on the other side (a Marine ship after a pirate player's ship), or only fight
   back when shot at? Default: they hunt them.
7. **Sea ships:** should the Marines' flags vary too (a division number, a different field), or stay the Navy's one emblem? Default:
   one emblem.
8. **Block Homies:** is sneak + right-click on a block with Napoleon the gesture you want? Default: yes.
9. **Block Homies:** when one turns back into a block, should its soul come back to your bar? Default: no, it's spent.
10. **Zeus:** I read "the idle animation is gonna play while you're on top of Zeus" as the sword's idle playing over the ride pose. Is
    that right? Default: yes.
11. Napoleon's reach is longer than Yoru's (about 1.9 against 1.55), because his blade is so much longer. Keep it, or cap it at Yoru's?
    Default: keep it.
12. The survey instruments and the folded signals (optional fittings) are hidden for now. Should they go on a shelf instead?
13. Should the evil path's voice lines wait their turn too, one sound at a time?
14. The washstand: keep Minecraft's fill sounds, or make it silent?
15. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
16. Z with a full bar (7 souls): right now the grab still kills and no soul is stored. Should Z refuse to start at 7 instead?
17. Napoleon can't be stored, so every screen with slots gives him back: anvils, enchanting tables, smithing tables too. Is that what
    you want, or should any of those be allowed?
18. The jar's size: I offered ways to make it lighter (mono sounds, halving the oversized textures, packing the meshes tighter). Want
    them?
19. Ikoku Sovereignty with another blade in your hand: it refuses now. Should it draw Napoleon over it instead? (Maser Cannon does the
    same.)
20. Maser Cannon: 45 seconds of cooldown and 3 souls. Too long, or right for an ultimate?
21. **Sea combat:** should a bare fist (no Armament Haki) dent a hull? Default: no, only with Haki.
22. **Sea combat:** fighting on an enemy ship's deck: should sword fights there hurt her too? Default: no, only blows that reach down
    into her deck.
23. **Mending:** a plank mends 10 hull, so mending is cheap (the Wyrm from nothing is 48 planks, 12 logs). Should mending cost more,
    or need iron for nails on the bigger hulls? Default: planks only.
24. **Your own ship sunk:** right now she's lost for good. Should the shipwright be able to raise her again for a price, keeping her
    hull, name and look? Default: not yet; tell me if you want it.
25. **Death:** in the story a fruit comes back into the world when its user dies. Should dying take your fruit's power away and
    free the fruit for a new map? Default: no, death keeps it, as today.
26. **The map:** should it also show the X's coordinates? Default: no, the distance and the way only.
27. **The buried chest:** three blocks deep and gone a few seconds after it's opened. Should it stay as a chest instead? Default: it goes.
