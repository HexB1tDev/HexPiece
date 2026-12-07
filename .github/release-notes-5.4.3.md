# HexPiece 5.4.3: sunk ships leave chests, and the crate spear

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Items 7 and 8 of your sea exploration list, with chests coloured by rarity.

## Sink a ship, and her provisions float up

You said: "If you manage to sink a ship, they can leave provisions, like chests floating in the water ... they can have food, ores,
like nothing too valuable. Depending on the size, the better the rewards ... But you do have to sink the ship to get the rewards."

- **A pirate or Marine ship of the sea throws her chests over her sides as she goes down,** a moment after she starts to sink. They
  land in the sea clear of her and never on her deck. Every hull was tested for that.
- **The bigger she is, the more she leaves:** a starter 2 chests, a brig 3, a flagship 4 or 5. Bigger ships also fill each chest with
  more stacks (3 or 4 from a starter, up to 6 from a flagship) and bigger ones.
- **What's inside:** food (bread, fish, apples, potatoes, beef, pie), ores and metal (coal, iron, copper, gold nuggets, redstone, lapis),
  and her own stores (planks, string, gunpowder, cannonballs, paper). Gold ingots come from brigs and flagships only, and an emerald
  only seldom from a flagship. Never diamonds, gear or anything from the Nether or the End: "nothing too valuable".
- **They float a third under, rock on the swell and drift slowly.** They bump against hulls and shores. The sea takes them after 10
  minutes.
- **Only the sea's own ships leave chests.** Your own ship sunk still leaves her salvage chest on the sea floor, as before.

## The chest's colour tells you what's inside

You said: "make sure that the chest models, like depending on their rarity, the stuff that is inside, they have a different color.
Like make them like legendaries ... golden, or like the mythical being like diamond."

Every chest is a 3D model now, in the fruits' own ranks and colours. You can tell them apart at a glance, even in a hotbar slot:

| Rank | Looks like | Holds |
|---|---|---|
| Common | plain oak, bound in dark iron | plain provisions |
| Uncommon | painted sea green, bound in copper, an emerald on the latch | iron ingots, gold nuggets, redstone, lapis or cannonballs |
| Rare | painted royal blue, silver bands and corners, a sapphire on the latch | gold ingots or an emerald |
| Legendary | solid gold, gold corners, a ruby on the latch, a shine sweeping over it | treasure (the maps, next) |
| Mythical | diamond, white silver bands and corners, a pink gem, a quicker, brighter shine | treasure (the maps, next) |

- **A chest's rank comes from the best thing inside it.**
- **The colour shows everywhere:** floating in the sea, in your inventory, in your hand, dropped and in an item frame.
- **Its name is in its rank's colour** and its tooltip starts with its rank's stars, the way the fruits' tooltips do.
- **A sunk ship's chests go up to Rare,** because you said "nothing too valuable". Gold Legendary and diamond Mythical are kept for
  the treasure maps' buried chests, which come next.

## The crate spear

You said: "an item that is like a spear ... that acts like a fishing rod, sort of. But like you can grab these crates and they are
transferred to your inventory. Upon placing them, they're going to see the items that you have inside."

- **Right-click to throw it.** It flies on its line like a harpoon (a 3D iron barbed head, an ash shaft, a hemp lashing), and its line
  runs back to your hand.
- **It hooks a chest** it hits or lands near. **Right-click again** to reel the chest in, up out of the sea and over your rail, into
  your inventory. With your inventory full, the chest drops at your feet.
- **Up close, right-click a chest** with the spear to spear it straight into your inventory.
- **A miss:** right-click to pull the spear back. The line parts if you put the spear away, go too far (36 blocks) or wait a minute.
- **It wears:** 64 catches. Craft it from an iron ingot, two sticks and two string.
- **A chest from the sea is a real chest:** place it and it opens with its provisions inside. Its tooltip lists them before you place
  it.
- **By hand you can't lift a chest out of the sea.** A hint tells you to use the spear.
- **One sound a moment:** the throw, the splash or the bite, the reel and the catch, never two at once.

## Next

Your sea exploration list goes on:
1. the treasure maps by tier (common to mythical), with the gold and diamond chests buried at the end of them;
2. one of each devil fruit per world.

Then the Navy, the ships' lag, hulls and crews. Then the full review of the whole mod.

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
