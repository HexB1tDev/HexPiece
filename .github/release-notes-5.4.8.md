# HexPiece 5.4.8: your list, part one (the Soul fruit's empty hand, clearer treasure maps, bigger and slower sea beasts, your ship safe while you're away, more homie talk)

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Your list after 5.4.7 is saved word for word in the repository (docs/handoff/owner-requests-5.4.8.md), so nothing on it is lost. This
version does the parts below; the rest is next (the end of these notes).

## The Soul fruit: Shift + right-click with an EMPTY hand

You said: "You can do it without anything in your hand ... just shift right click on any block, it'll give it a soul."

- **The cause:** in fruit mode, with an empty hand, the original mod takes the right click for the fruit's own moves before Minecraft
  ever sees the block. So the click never reached the block, and only a click with something in the hand did.
- **Now:** in fruit mode, **sneak and right-click any block with an empty hand**, and it gets a soul and becomes a Block Homie.
  - Something in the hand still works too (but a block, which is placed as ever).
  - Zeus's right-click move is not used while you sneak at a block.
  - Same checks as before: a soul to give, fewer than the most homies, a block you could break there.

## Treasure maps you can follow

You said: "It should be more zoomed out ... the little arrow where it is, like it should tell them like kind of like go east, go north."

- **The map zooms out** to show you and the island together, up to 4,000 blocks across. From farther away, the island sits at the
  map's far edge and your arrow waits at the near edge, pointing out toward where you are.
- **Your arrow says "You"** on a little tag above it.
- **A dotted line** runs from you to the X.
- **A small island is ringed in red** so you can't miss it.
- **Under the map, which way to go** in blue, and where the X is from the way you face:
  - "Go east: 2,738 blocks"
  - "The X is behind you." (or "straight ahead of you", "ahead, on your left", "on your right"...)
- Close to the X the map still closes in on it, exact to the block, as before.

## Sea beasts: bigger, slower, a catch when they die, and no camping on your ship

You said: "I want [sea beasts] to be bigger ... they should swim way slower ... they should drop ... some of our food ... they're
staying on the ship, like they're camping the player."

- **1.4 times bigger**, all four. Their model, the body you hit, their bite reach and how they lie at the surface all grow together.
  - The Lord is about 49 blocks long now.
  - The Sea Cow and the Sea Lion are about 33 blocks; the Sea Zebra about 34.
- **About half as fast** roaming, hunting and fleeing. The Lord hunts at 10 blocks a second.
- **A catch when they die:** their spoils float up to the surface above them, from your foods:
  - 5 to 10 whole fish of The Catch;
  - 1 to 4 of the cookbook's dishes;
  - the Lord gives twice as much, and Looting adds a fish a level.
- **No more camping your ship:** a beast still bites through the hull if you hide aboard (as you said, that's fine). But after 12
  seconds hunting someone aboard a ship it gives up: it lets go, dives and swims off the other way, and leaves everyone aboard ships
  alone for 2 minutes.

## Your ship is your base: kept safe

You said: "if the player that owns the ship is offline, their ship should be completely permanently immortal until they join back ...
even if the ship was moved, that the ship does not disappear or the player spawns on it."

- **While you are offline, your ship takes no harm at all:** no cannonball, explosion, fruit, beast, nothing. She cannot sink, so
  nothing in her is ever lost while you're away.
- **Fruits never hurt a player's ship any more**, anyone's. Only the sea's own pirate and Marine ships take a fruit's blow, still cut
  down to a share of it as before. (A flying move still bursts against a player's hull, as against a wall, but does it no harm.)
- **Logging back in aboard:** the world now remembers where every player's ship last was, even over a server restart. If you logged out
  aboard and she has moved since (a crewmate sailed her off), you are brought back to your place on her deck where she is now. A ship
  that sank is crossed off, and you wake where you were.

## The homies talk more

You said: "add more interactions with the Prometheus, Napoleon, and Zeus ... about [Haki], the like dad's or mom's strength ... the
progress they make ... whenever they combine into different moves."

- **20 new conversations** among the three of them: about how strong their mama or papa is getting, the souls taken, who's strongest,
  their moves together, and their squabbles.
- **After a move they make together** (Maser Cannon, Heavenly Fire, Heavenly Feuer Blitz, Ikoku Sovereignty, Zeus's storm, a soul
  taken), 4 times in 10 they talk it over between them instead of one line. 20 of those conversations.
- **Once your Conqueror's Haki has awakened,** 10 conversations about it: the weight of your will, your colour, foes dropping, the sea
  kings running.
- Napoleon only joins in when he is with you. The Maser Cannon talk is always the three of them (he's the barrel).

## Next, from your list (in this order)

1. **Your ship as your one base:** its bed your spawn point from the moment it's made until it sinks, one ship per player, safe
   upgrades to the bigger ship, a check of how she treats other creatures.
2. **A boarding rope:** a grappling hook only for climbing aboard a ship.
3. **Robbing townsfolk:**
   - better words and real loot, and only once each;
   - a chance they run for a Marine, or fight back, unless your bounty is an Emperor's;
   - Marines can't rob, but get ores for sinking pirate ships.
4. **Village 2.0:** real fishing villages on the islands, with a bar and the cook's kitchen. The research is done: the Fisherman's Coast
   pack's buildings are read and checked.
5. **More ships at sea:**
   - pirates more often, some just passing by;
   - civilian passenger ships with townsfolk aboard, to rob or sink, gone when you sail far off;
   - sea beasts that attack ships.
