# HexPiece 5.4.2: the sea's ships get real crews

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Your notes on 5.3.9, all fixed, for pirate and Marine ships alike.

## Someone drives her now

- **Every sea ship has a helmsman.** He's the first sailor aboard, standing at her wheel and looking over her bow. She sails only
  while he's alive and at the wheel.
- **Kill the driver and she stops.** Her sails come in, her rudder goes straight and she drifts to a stop in a second or two. No one
  else takes the wheel.
- **Knock him off the wheel** (a fruit's grab, a blow that throws him) and she stops too, until he walks back to it.
- **He never leaves the wheel to fight,** but he hits back at anyone who comes within reach.

## The cannons need a gunner

You said: "if they're gonna use a cannon, they have to physically go to the cannon, mount it, and use it to shoot and reload."
That's how it works now.

- **When she spots a foe, she beats to quarters.** Her deckhands walk across her deck to the guns, take their places at them and stand
  there, the way you do at a gun.
- **The guns facing her foe are manned first.** When she comes about and the other side faces the enemy, gunners walk over to those
  guns.
- **A gunner lays his gun, fires it, then reloads it.** You'll see his arm work the reload: sponge, ram, ram.
- **A gun with no one at it is silent.** Kill a gunner and his gun goes quiet until another sailor walks over to it.
- **A boarder at a gunner's elbow** (within 6 blocks, on her deck): he leaves his gun to fight, then goes back to the guns.
- **20 seconds after her last foe,** her gunners leave the guns and go back to walking her deck.
- **The officers** (one on the brigs and the flagships) don't man guns. They fight.
- **Crews:** a starter has a helmsman and 2 deckhands. A brig has 4 deckhands and an officer. A flagship now has 9 deckhands and a
  captain, enough for a whole broadside.

## Kill the whole crew and she goes down

With no one left alive aboard her, she sinks, the same way a ship with no hull left does.

## Slower

- **Cruising: one sail** (2.4 blocks a second, a slow walk). Before it was two sails, nearly a sprint.
- **In a fight: never more than two sails.** Before she chased under every sail she had. Your own ship under full sail outruns her
  now.

## Far fewer ships, and only near islands

You said: "The more stars you got, the more chance it is to spawning. But that's only if you're close to the island."

- **Only near an island:** dry land within 160 blocks of you.
- **Once a minute,** not every 30 seconds.
- **The odds go up with your stars** on that island:

  | Stars | Chance per minute |
  |---|---|
  | 0 | 10% |
  | 1 | 22% |
  | 2 | 34% |
  | 3 | 46% |
  | 4 | 58% |
  | 5 | 70% |

  Before, it was 40% every 30 seconds, anywhere at sea.
- **Stars bring the Marines:** with no stars a ship is half pirate, half Marine. Each star makes Marines likelier, up to 9 in 10 at
  five stars.
- **Still at most 2 around you,** and never near the world's spawn.

## The triangle sail is gone

The jib (the triangle sail in front of the mast) is gone from both small ships, the Marine Tern Patrol Cutter and the pirate Cinderfin
Sloop. That covers both rigs, the sea's ships and yours alike. Only their square sails are left. In the shipwright's paint menu, the
starters' old "Jib" colour is now "Sails (plain cloth)": it paints the square sail when you pick plain cloth.

## Also

The sea ships' crews now chase a boarder across their deck. Before, they only fought someone who came within reach.

## Next

Your sea exploration list goes on:
1. crates from sunk ships and the crate spear;
2. the treasure maps by tier;
3. one of each devil fruit per world.

Then the Navy, the ships' lag, hulls and crews. Then the full review of the whole mod.

## Questions for you (I keep working on the defaults)

1. **Your own ship:** should she also take her sails in when no one is at her wheel? Default: no. Only the sea's ships need a
   helmsman; yours keeps going when you step off.
2. **Sea ships:** should they hunt the ships of players on the other side (a Marine ship after a pirate player's ship), or only fight
   back when shot at? Default: they hunt them.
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
