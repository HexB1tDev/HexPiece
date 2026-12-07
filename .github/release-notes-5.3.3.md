# HexPiece 5.3.3: Soul-Soul fruit fixes (Napoleon, the Blitz, Zeus, the homies)

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Everything on your list for the Soul-Soul fruit, plus a few things I found myself.

## N: Heavenly Feuer Blitz works

"It's not working ... I can't get it to work." N never started anything. The server compared it with a quick slot that N doesn't
have, because N is one of HexPiece's own keys. Now N starts the Blitz and M starts what M will start. Each key goes to its own move.

## Napoleon

**The hat sits round your head, not on top of it** ("around the head and not on top of it"). He comes 4.5 px down over your head, the
part you circled in red. His crown is fitted round the head: no point of him goes into your skin, and your eyes stay clear. The top of
his crown is closed over your head with his own cloth, so you never look up into an empty hat. Judged from the front, the side,
three-quarters, behind and above, looking up and down.

**Armament Haki no longer turns the hat black** ("the fucking hat turns black ... That should not happen"). Only the blade takes the
Haki coat. As a hat, and while he's lifted and turned, he keeps his own colours.

**A very big blade, and no shrinking** ("it shrinks instead of like keeping the size or increasing ... It is a very, very big blade").
He's no longer drawn in when the blade comes out. He stays the worn hat's size the whole way, about 1.25 blocks across at the guard,
and his blade is a lot longer.
- His reach grew with it. It's now longer than Yoru's (about 1.9 against Yoru's 1.55). Yoru still hits the hardest. See question 1.

**Slow swings, even with Haki** ("The swings should be like slow, even in [Haki] mode, because it's a big sword"). With Armament Haki,
Kaido's club still swings fast, as before. Napoleon never does: every cut is the Kanabo's heavy, slow swing, cocked back first.

**His own stance and swings, so he stays out of your head.** At his new size, the Kanabo's stance had his guard 2.6 to 3.7 px inside
your head the whole time. Every Kanabo clip he plays (the stance, the guard, the clash, every cut, the charge and the release) now has
his own version: the same move at the same pace, with the sword arm and wrist eased out just enough to keep him clear. Every one passes
the mod's natural-pose checks: no wrist or elbow past what a body does, and no fist in the face.
- His stance and guard: never in the head or the body.
- His swings: at the fastest moment of a cut his guard grazes the head or body by 1 to 2 px, for at most a tenth of a second. With
  the Kanabo's own clips at his size it was up to 3.8 px, for up to two thirds of a second.
- The X ends on the exact first frame of his stance.

**The one-frame flash when you pull him off your head** ("it flashes forward ... Just one frame"). At the end of the X, the Kanabo
stance now starts under the X's last frame and takes over over a few ticks. Before, the X let go and the stance had to start from
nothing. His wrist now follows every animation playing on you, not just one layer.

**His slash is now a real crescent.** Right click without Haki: I rendered 5.3.2's slash for the first time and it was a soft white
smear, a straight bar across the body. It's now a crescent blade of light cut across the one you hit:
- from high on your right, down through their middle, to low on your left;
- wrapped round them, thickest in the middle and running to points;
- a hot bright edge;
- drawn in a tenth of a second, then it thins and fades;
- as big as the body it cuts;
- white steel without Haki, or with Haki the Haki's colour burning along a black blade.

## B: Thundercloud Rider

**Right click while riding Zeus: his storm** ("a tap right click turns him into the dark variant, and he starts shooting lightning
everywhere, not repeatedly, just occasionally"):
- Tap right click while riding and Zeus darkens into his black thundercloud for 15 seconds.
- Every 0.7 to 1.5 seconds he throws a deep-purple bolt:
  - most of the time at a foe within 16 blocks that he can see (6 damage, more with Armament Haki);
  - otherwise at the ground somewhere around you.
- Then it goes on cooldown (20 seconds).
- Sound: Minecraft's trident thunder, pitched up, with a subtitle ("Zeus darkens into a thundercloud").
- With your Conqueror's Haki and Ryou on, the Conqueror's lightning comes off his bolts, as with every move.

**No more flying after you get off** ("the player even in survival keeps flying ... instead of ... just dropping to the floor"). Getting off
Zeus (B) gives back exactly the flight you had before:
- in survival you drop to the floor;
- creative and spectator flight are kept;
- if another mod let you fly before you got on, you can still fly afterwards (you drop first).

The same goes for the Phoenix, Itsumade and dragon flights.

## The homies

**They protect you** ("They should be protecting the user"):
- Anything that attacks you (a blow, an arrow, a spell) becomes their target for 10 seconds.
- They go for it at once, about every two seconds, taking turns.
- Without a threat, they fight as before.

**They never touch your Soul Pocus target** ("if the user is stealing someone's soul ... the buddies should never attack that entity").
While you're pulling someone's soul out, no homie and no bolt of Zeus's goes for them.

## Right click priority

**Swords win over Zeus's right click** ("If the user is holding Napoleon or another sword that takes priority in the M2"). Holding a sword
(Napoleon or any other), your right click is always the sword's, never Thunder Barrage or Zeus's storm.

## First person

Dropped, as you said ("We're not doing first persons anymore"). The X and Napoleon are made for third person.

## Next

1. **Conquest of the Sea:** Napoleon's right click with your Conqueror's Haki and Ryou on. A slow, thick, horizontal tornado full of
   colours drags everything with it, with your Conqueror's lightning crackling all along it. It ends in a huge explosion with knockback,
   and your recording plays as it's let go.
2. C Ikoku Sovereignty, M Maser Cannon and the soul-infused Block Homies.
3. Then your sea exploration list, in order:
   - natural pirate and marine ships, never rideable, despawning only when every player is far;
   - pirates fighting marines;
   - sea combat;
   - repairs;
   - crates from sunk ships and the crate spear;
   - the treasure maps by tier;
   - one of each devil fruit per world.
4. Then the full review of the whole mod: optimisation, servers, lag, removing what's no longer needed.

## Questions for you (I keep working on the defaults)

1. **New:** Napoleon's reach is now longer than Yoru's, because his blade is so much longer. Keep it, or cap it at Yoru's? Default: keep it.
2. The survey instruments and the folded signals (optional fittings) are hidden for now. Should they go on a shelf instead?
3. Should the evil path's voice lines wait their turn too, one sound at a time?
4. The washstand: keep Minecraft's fill sounds, or make it silent?
5. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
6. Z with a full bar (7 souls): right now the grab still kills and no soul is stored. Should Z refuse to start at 7 instead?
7. Napoleon can't be stored, so every screen with slots gives him back: anvils, enchanting tables, smithing tables too. Is that what you
   want, or should any of those be allowed?
8. The jar's size: I offered ways to make it lighter (mono sounds, halving the oversized textures, packing the meshes tighter). Want them?
