# HexPiece 5.3.8: pirate and Marine ships out at sea

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

The first three points of your sea exploration list: ships that come up on their own, ships no player can ever take, and ships that go
once everyone has sailed off.

## Ships at sea

Out on open water, pirate crews and Marine ships now come up over the horizon around you.
- **Where:** only out at sea (at least 4 blocks of water under you, or aboard a ship), more than 320 blocks from the world's spawn (the
  harbour stays for your own ships), 72 to 112 blocks from you. Never right under anyone's nose, and only on open water deep and wide
  enough for her whole hull.
- **How often:** every 30 seconds at sea there's a 40% chance of one. At most 2 within 192 blocks of you, and at most 16 in the whole
  world. Only in the overworld, and only with mob spawning on (`doMobSpawning`).
- **Half pirates, half Marines.**
- **The biggest the rarest**, for both sides:

  | Size | Pirates | Marines | Chance | Crew |
  |---|---|---|---|---|
  | Small | Cinderfin Sloop | Tern Patrol Cutter | 62% | 3 |
  | Middle | Emberwake Brig | Galeguard Patrol Brig | 30% | 5 and an officer |
  | Biggest | Vermilion Wyrm | G-8 Breakwater | 8% | 8 and a captain |

## Every one different

- **Fully fitted:** every gun and fitting her hull takes.
- **Random rig and livery.**
- **Her crew's flag on her sails** 7 times in 10. Otherwise plain canvas, where her hull has it.
- **A random figurehead** half the time. The colossal carvings only on the biggest.
- **Her own flag:**
  - **Pirates:** every crew draws its own. The field is black, red, purple, green or brown; the ink white or yellow. One of three
    skulls, over crossed bones, crossed swords or a single bone. It might wear a tricorne, a bandana, horns, a straw hat or an eye
    patch, and some carry a scar. Hundreds of different flags.
  - **Marines:** the Navy's one emblem, the gull over the word MARINE, blue on white (sometimes white on blue).
- **Her own name:** pirates' like *Crimson Widow* or *Rotten Revenge*; Marines' like *Justice H-74* or *Constant D-25*.
- **Her crew aboard:** the pirates' or Marines' own fighters standing about her deck. They walk her decks the way every mob aboard a
  ship does, never off into the sea. They fight whoever they would anywhere: Marines go after pirates and wanted players, and pirates
  go after Marines.

## She sails herself

- She cruises at two thirds sail. She holds a course for 20 to 45 seconds, then bears off up to 70° either way.
- She watches 18 blocks ahead. Land, shallows, unloaded water or another ship there, she turns away to the nearest clear course (45°,
  90°, 135°, then about). Boxed in, she heaves to.

## Never yours: no player can ever take her

You can board her, walk her decks, fight her crew, sit on her benches and sink her. But **no player, not even an operator, can:**
- take her helm;
- man her guns or load them;
- open her chests or sleep in her beds;
- mend her;
- refit, repaint, rename or re-flag her with the shipwright's hammer;
- set down or move furniture on her.

Try, and she tells you: *"She sails under her own flag: she is no one's to take."* The "[Right-click] Take the helm / Man the gun /
Open the chest / Sleep" hints don't show on her at all.

## She goes when everyone's gone

- **She is never saved.** When the world lets go of her waters (every player far beyond them, or gone from the game), she goes with
  them, with her whole crew.
- If the world still has her ticking with no player within 192 blocks for 30 seconds, she goes too, crew and all.
- **Your own ships never go.** Nothing changed for them.

## For testing

`/hexpiece seaship pirate` or `/hexpiece seaship marine` (operators) puts one out on open water ahead of you, 28 to 76 blocks off, broadside
on. Add `1`, `2` or `3` for her size; leave it off and the sea's odds pick.

## Things I know aren't perfect yet

- Her guns don't fire yet, and two ships don't go after each other yet. Their crews only fight when they come within reach. That's the
  next points on your list: pirates against Marines, then sea combat.
- A ship that comes up where the world isn't ticking yet (a very short simulation distance) lies still until you sail closer.
- Log out sitting on one of her benches and you're stood up first, so she can't come back with you. You log back in where you sat,
  and she's gone, so that may be in the water.

## Next

Your sea exploration list goes on:
1. pirates fighting Marines;
2. sea combat (Haki, fruits, swords, the Conqueror's Haki: reduced damage to ships);
3. repairs;
4. crates from sunk ships and the crate spear;
5. the treasure maps by tier;
6. one of each devil fruit per world.

Then the Navy, the ships' lag, hulls and crews. Then the full review of the whole mod.

## Questions for you (I keep working on the defaults)

1. **Sea ships:** how often? Default: a 40% chance every 30 seconds at sea, at most 2 around you.
2. **Sea ships:** should the Marines' flags vary too (a division number, a different field), or stay the Navy's one emblem? Default:
   one emblem.
3. **Block Homies:** is sneak + right-click on a block with Napoleon the gesture you want? Default: yes.
4. **Block Homies:** when one turns back into a block, should its soul come back to your bar? Default: no, it's spent.
5. **Zeus:** I read "the idle animation is gonna play while you're on top of Zeus" as the sword's idle playing over the ride pose. Is
   that right? Default: yes.
6. Napoleon's reach is longer than Yoru's (about 1.9 against 1.55), because his blade is so much longer. Keep it, or cap it at Yoru's?
   Default: keep it.
7. The survey instruments and the folded signals (optional fittings) are hidden for now. Should they go on a shelf instead?
8. Should the evil path's voice lines wait their turn too, one sound at a time?
9. The washstand: keep Minecraft's fill sounds, or make it silent?
10. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
11. Z with a full bar (7 souls): right now the grab still kills and no soul is stored. Should Z refuse to start at 7 instead?
12. Napoleon can't be stored, so every screen with slots gives him back: anvils, enchanting tables, smithing tables too. Is that what
    you want, or should any of those be allowed?
13. The jar's size: I offered ways to make it lighter (mono sounds, halving the oversized textures, packing the meshes tighter). Want
    them?
14. Ikoku Sovereignty with another blade in your hand: it refuses now. Should it draw Napoleon over it instead? (Maser Cannon does the
    same.)
15. Maser Cannon: 45 seconds of cooldown and 3 souls. Too long, or right for an ultimate?
