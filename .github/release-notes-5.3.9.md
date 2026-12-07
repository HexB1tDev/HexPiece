# HexPiece 5.3.9: pirates and Marines fight at sea

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Point 4 of your sea exploration list: when a pirate ship and a Marine ship meet, they fight, guns and all.

## Ship against ship

- **They find each other.** Every 2 seconds, each of the sea's own ships looks for an enemy ship within 112 blocks: pirates for Marines,
  Marines for pirates. She keeps after her foe until one of them sinks or they're more than 160 blocks apart, then goes back to cruising.
- **They sail to fight:**
  - **Far off,** she makes straight for her foe under full sail.
  - **In close,** she turns her side to her foe so her whole broadside bears, and fights at two thirds sail. When two broadside ships
    meet, they end up running side by side, trading broadsides.
  - **Too close,** she bears away a little. Ships never ram each other: in every test duel, the hulls never touched.
  - **The Tern Patrol Cutter has only a bow gun,** so she fights bow-on. She closes in, heaves to with her bow on her foe and swings
    round to keep it there, then turns away and comes round again if she gets too close.
  - Land and shallows still come first. If the way to her foe is blocked, she turns clear as she always does.
- **Their guns fire.** Every gun that can bear is laid and fired by its crew:
  - they aim where the ball will actually fly (its real speed, drag and drop), lead a moving target, and account for their own ship's
    motion;
  - each shot has a little spread, because a gun crew isn't a sniper, so not every ball hits;
  - each gun fires every 5 seconds, every barrel at once (the G-8's turrets all three), and never runs out of balls;
  - their guns fire the same cannonballs as yours: same damage, same blast (no blocks broken), same hit on the hull (40 a ball).
- **A battle ends with a sinking.** A sloop takes 5 hits, the G-8 Breakwater 18.

## They fight you too

- **Fire on one of the sea's ships and she fights back.** Whoever's ship fired the ball becomes her foe, pirate or Marine, friend or not.
- **She hunts your ship if you're her enemy.** A Marine ship comes after a pirate player's ship, and after any player wanted where they
  are. A pirate ship comes after a Marine player's ship. Only while you're aboard your ship or within 32 blocks of it, and never in
  creative or spectator. Players without a side are left alone unless they shoot first.

## Things I know aren't perfect yet

- Their crews only fight each other when they come within reach. Ships fighting at gun range keep the crews apart.
- Two broadside ships on a running fight can sail a long way together. They turn away from land as always, and they break off past
  160 blocks.
- Fruits, swords and Haki don't hurt ships yet. That's the next point on your list (sea combat).

## Next

Your sea exploration list goes on:
1. sea combat (Haki, fruits, swords, the Conqueror's Haki: reduced damage to ships);
2. repairs;
3. crates from sunk ships and the crate spear;
4. the treasure maps by tier;
5. one of each devil fruit per world.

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
