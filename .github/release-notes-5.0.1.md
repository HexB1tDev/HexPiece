# HexPiece 5.0.1

**Not tested in game yet.** The build and every test suite pass. Walking, mobs and guns were checked in simulation on your new
models, and both ships were drawn with the game's own pose code to check them.

**Your new models are in** (both ships, same sizes as before): the captain's berth, the chart table, the cabin textiles and heraldry,
the capstan fitting, the signal locker, the Wyrm's watch bell and the Breakwater's bridge telegraph, the continuous rail, the window
panes, and the Wyrm's bow chasers turned 12° outboard. Every gun fires from its own barrel's mouth along its barrel, the angled
chasers included.

**The beds are sleepable.** Each ship has 9: the captain's berth in the captain's cabin and 8 crew bunks below deck (4 each side, upper
and lower).
- Look at a bed (the hint says "Sleep") and use it. It works like a bed in the world: only at night or in a thunderstorm, not with
  monsters close by, and one sleeper a bed. You lie along the bed, and it rides with the ship while you sleep.
- Sleeping aboard counts for skipping the night with the other players.
- It does **not** set your spawn point (the ship moves; you'd respawn in the sea).
- When you wake you stand up on the floor beside the bed.

**You can't walk over her rail by accident any more.** Your new rail sits about half a block above the deck. Minecraft lets you step
up anything that low without jumping, so walking into the side would have stepped you onto the rail and over into the sea.
- Walking into her rail now stops you, like a wall.
- Jumping still gets you onto the rail or over the side, so you can leave her on purpose.
- Mobs never walk along her rails or get led over them.
- Mobs on board also keep away from the edges of her hatches, so they don't fall down into the deck below on their way somewhere.
- Mobs now follow you up the Breakwater's outside stair to her bridge. Before, the stair's treads were too close together for their
  paths, so they stopped at its foot.

**A simple icon for each ship.** It's a small sailing ship made automatically from each ship's own colours: the Wyrm red and brown,
the Breakwater white and navy. A new ship gets its own icon the same way.

**Ready for more ships and new sizes.** Every ship in your pack is now picked up automatically: its entity, its deed, its icon, its
name, its walking paths and its collision. `docs/fleet-guide.md` explains the whole system: what's in the pack, which names the game
uses, how to send me a new ship or a bigger version of one, and what happens automatically. Upgrading a ship to a bigger size isn't
built yet. The definitions are ready for it (`line`, `tier`, `upgrade_to`). Send me your list of sizes and how an upgrade should work
(what it costs, where it's done), and I'll build it.

**About the anchor:** your new pack didn't change the anchor. When she's anchored (Space at the helm) the game plays your
`lower_anchor` clip. It lowers the anchor 90 pixels (5.6 blocks), so it ends about 2 blocks under the waterline. From her deck you see
it drop into the sea and disappear under the surface. If you mean it should reach the sea floor, or hang so it stays visible, change
the clip in the model and I'll swap it in. No code change is needed.

Both players and the server need 5.0.1 (the network protocol changed for sleeping aboard).
