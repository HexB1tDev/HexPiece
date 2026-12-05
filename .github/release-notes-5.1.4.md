# HexPiece 5.1.4

**Not tested in game yet.** The build and every test suite pass. First round of fixes from your test of the ships. The rest of
your list (the working crafting bench and furnaces, cannonballs, lamps, the map) comes in the next versions, see the end.

## The sloop's sails and flags

- **The jib and the topsail (the red triangle) were mirrored**, with their straight edge at the wrong end. Both now stand as
  your fleet pack's own check picture shows them: the straight edge on the mast, the jib's long edge running down the forestay to
  the bow. (The cause: their two faces' textures were laid in reverse for how GeckoLib draws them.) The cutter's jib had the same
  fault and is fixed too.
- **Furling.** Before, the sails shrank toward a point: the jib became a plank sticking out at the masthead, and the mainsail a
  wedge hanging under its yard. Now:
  - the mainsail lowers onto its boom and lies along it;
  - the jib rolls into its corner at the bow and is stowed away;
  - the topsail folds against the mast.

  The big ships' square sails keep their own furl (you said those are fine).
- The sloop's masthead flag and mainsail use your cabin collection's corrected pieces. Every flag on every ship now reads the
  right way from both sides.

## Your drawn flag, everywhere

- **No more skull in the back.** As soon as you draw anything, the whole flag is your drawing. Every cell you didn't paint is
  plain cloth in the flag's own colour, with no old emblem showing through. The Flag tab's canvas shows the same plain cloth.
- **The sails carry your flag.** On every ship, the big sails that had the skull (or the Marine emblem) now show your drawn flag
  in its place. The sail's seams run through it. If you choose plain sail cloth (Look tab), they stay plain.
- **The name on the stern.** The sloop's and the cutter's stern plate ("CINDERFIN", "PATROL 07") now shows your ship's own name
  as soon as you name her, in the plate's own colours. The brigs and flagships have no name plate in the pack.

## Beds

- **You sleep on the bed, not in it.** The bed's top was taken from its frame, under the mattress and blanket, so you sank into the
  bedding. You now lie on the blanket, as in Minecraft's own beds, on every ship.
- **You stay in the bed while she sails.** Your client could forget the bed if the server's word "you are asleep" came a moment
  after the bed's, and then left you behind as the ship moved. It now keeps you in the bed until you are seen asleep.

## The lowest deck

**No more water particles down in the hold.** Splashes and bubbles were set off again and again as the game's "dry hold" check
flickered near the hull's narrow bottom. That check now takes your feet, middle and eyes. Splashes never happen aboard, and the
sea's own drifting specks aren't made inside a ship's hold.

## Sailing

- **Your sailing sound plays.** Your two sailing recordings, blended into one loop, never started: the sound began at volume zero
  to swell in, and Minecraft skips a sound that starts at zero. It now starts at a whisper and swells in as she gathers way.
- **A wake.** Under way she leaves foam and bubbles astern, more the faster she goes. When she's fast, spray comes off both bows.

## Next

Your two new collections are in the repository. The cabin collection's rooms and furniture will make the things in the ships
usable, as you asked. In order:

1. **5.1.5, working furniture.** The cabin collection's 62 items, each craftable and placed with the green preview in each ship's
   rooms. Every working item does its job: crafting bench, furnace/smoker/blast stove, beds, chests and lockers, seats,
   anvil, grindstone, loom and the rest. Every ship gets room for a crafting bench and a stove down in her hold, the big ones
   too. The cabin collection's corrected hulls (room walls and doors) come with it.
2. **5.1.6.** Craftable cannonballs, loaded by right-clicking a gun with one (three for a triple turret), and lanterns that light
   the ship at night.
3. **5.1.7.** The chart table's map, updating itself with your journey.
4. **5.1.8.** The hull collection's four hull shapes for each ship, at the shipwright.
