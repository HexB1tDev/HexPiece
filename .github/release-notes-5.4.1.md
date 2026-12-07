# HexPiece 5.4.1: mending your ship

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Point 6 of your sea exploration list: "A way to repair our ship." There are two ways now.

## By hand, a plank at a time

- **Sneak and use planks while you're aboard.** Each plank mends 10 hull (a quarter of a cannonball), one every quarter of a second.
  Anyone aboard can help, each at their own pace.
- **Under fire it's slow work.** For 10 seconds after a ball or a blow hits her:
  - a plank mends only 5;
  - her whole crew together gets one plank in a second;
  - the line over your hotbar says "Under fire: slow work".
  That's less than one enemy gun's balls take off her, so a ship in a fight can't be kept afloat on planks alone. Win the fight, or
  run.
- **The sea's own ships can't be mended by you.** They're not yours.

## With the shipwright's hammer, all at once

- **The Hull tab has a new row under her name:** "Hull 62%: mend her for 8 planks", with a **Mend** button. One press mends her whole
  hull, for the same planks it would take by hand.
- **The row shows her state:**
  - the cost turns red when you don't have the planks;
  - the hull turns red below 35%;
  - a whole ship just reads "Her hull is whole (100%)".
- **Not under fire.** In a fight, the hammer tells you to mend her by hand. Not while she's sinking either.
- **The shipwright's counter at the dock opens the same menu,** so you can mend her there too.

## What it costs

A plank mends 10 hull:
- the starter sloop (200) needs 20 planks from nothing;
- the Wyrm (480) needs 48;
- the G-8 Breakwater (720) needs 72.

## Also

- The hull warning now tells you both ways: "Sneak + use planks, or mend her with the hammer".

## Next

Your sea exploration list goes on:
1. crates from sunk ships and the crate spear;
2. the treasure maps by tier;
3. one of each devil fruit per world.

Then the Navy, the ships' lag, hulls and crews. Then the full review of the whole mod.

## Questions for you (I keep working on the defaults)

1. **Sea ships:** should they hunt the ships of players on the other side (a Marine ship after a pirate player's ship), or only fight
   back when shot at? Default: they hunt them.
2. **Sea ships:** how often? Default: a 40% chance every 30 seconds at sea, at most 2 around you.
3. **Sea ships:** should the Marines' flags vary too (a division number, a different field), or stay the Navy's one emblem? Default:
   one emblem.
4. **Block Homies:** is sneak + right-click on a block with Napoleon the gesture you want? Default: yes.
5. **Block Homies:** when one turns back into a block, should its soul come back to your bar? Default: no, it's spent.
6. **Zeus:** I read "the idle animation is gonna play while you're on top of Zeus" as the sword's idle playing over the ride pose. Is
   that right? Default: yes.
7. Napoleon's reach is longer than Yoru's (about 1.9 against 1.55), because his blade is so much longer. Keep it, or cap it at Yoru's?
   Default: keep it.
8. The survey instruments and the folded signals (optional fittings) are hidden for now. Should they go on a shelf instead?
9. Should the evil path's voice lines wait their turn too, one sound at a time?
10. The washstand: keep Minecraft's fill sounds, or make it silent?
11. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
12. Z with a full bar (7 souls): right now the grab still kills and no soul is stored. Should Z refuse to start at 7 instead?
13. Napoleon can't be stored, so every screen with slots gives him back: anvils, enchanting tables, smithing tables too. Is that what
    you want, or should any of those be allowed?
14. The jar's size: I offered ways to make it lighter (mono sounds, halving the oversized textures, packing the meshes tighter). Want
    them?
15. Ikoku Sovereignty with another blade in your hand: it refuses now. Should it draw Napoleon over it instead? (Maser Cannon does the
    same.)
16. Maser Cannon: 45 seconds of cooldown and 3 souls. Too long, or right for an ultimate?
17. **Sea combat:** should a bare fist (no Armament Haki) dent a hull? Default: no, only with Haki.
18. **Sea combat:** fighting on an enemy ship's deck: should sword fights there hurt her too? Default: no, only blows that reach down
    into her deck.
19. **Mending:** a plank mends 10 hull, so mending is cheap (the Wyrm from nothing is 48 planks, 12 logs). Should mending cost more,
    or need iron for nails on the bigger hulls? Default: planks only.
20. **Your own ship sunk:** right now she's lost for good. Should the shipwright be able to raise her again for a price, keeping her
    hull, name and look? Default: not yet; tell me if you want it.
