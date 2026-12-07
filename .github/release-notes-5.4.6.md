# HexPiece 5.4.6: the giant sea beasts (your new Lord of the Coast, the Sea Cow, the Sea Lion, the Sea Zebra)

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

You said: "Delete entirely the old Lord of the coast and add this one", then "heres a bunch of new sea beasts".

## The old Lord is gone

- **Every trace of the old Lord of the Coast is deleted:** its model, textures, baked animations, code, tools and tests. A check in the
  build now fails if any of it comes back.
- **The new Lord keeps the old one's id** (`hexhaki:lordofthecoast`), so `/hexpiece spawn lordofthecoast` and anything that names it
  still work.

## Four sea kings, your models exactly

- **The Lord of the Coast (34.7 blocks), the Sea Cow (23.4), the Sea Lion (23.4) and the Sea Zebra (24.6),** each your GeckoLib model,
  texture and every clip from the pack, at the size the pack gives. Your Giant Sea Beasts pack's Lord is the one used (the later,
  bigger one, with the same texture as the Lite's).
- **Their bodies are as long as they look.** Every part of the body, nose to tail, can be hit: a sword, an arrow or a fruit lands
  where it touches. The red flash plays when one is hurt.
- **They swim in an S-wave,** idle in the deep, and chase faster when they hunt. They turn in wide curves (the longer the beast, the
  wider), never folding on themselves, and lean into their turns with your turn_left and turn_right clips.

## How they come up

- **Surfacing:** when one finds you, it sometimes rises to show itself first: up from below the water, its surface clip, then lying at
  the surface with its head and shoulders out. The Lord and the Sea Lion roar there. Then it dives and comes for you.
- **The bite and the lunge land exactly at jaw contact**, the timings your pack gives:
  - the Lord's bite at 0.83 s, its lunge at 1.15 s;
  - the Sea Cow's bite at 0.88 s, its lunge at 1.21 s;
  - the Sea Lion's bite at 0.76 s, its lunge at 0.96 s;
  - the Sea Zebra's bite at 0.63 s, its lunge at 0.86 s.
  The hit is checked at the mouth itself, on the server, so what you see is what hurts.
- **The breach:** standing on a ship's deck or a rock over the water won't save you. It rears out of the sea at you, mouth wide.
- **Each one's own move:**
  - the Sea Cow's horn ram throws you along its charge;
  - the Sea Zebra's head toss throws you up;
  - the Lord's and the Sea Lion's roar.
- **Hurt, it flinches.** **Killed, it rolls belly-up and sinks** with its death clip held, then goes.

## The Lord's old rules, kept for all four

- **The Lord:** 750 HP, a bite of 15 hearts, only one in the world at a time. A Conqueror's Haki of mastery 600 or more spooks it off.
- **The others are a little weaker:**

  | beast | HP | bite | spooked at mastery |
  |---|---|---|---|
  | Sea Cow | 450 | 11 hearts | 450 |
  | Sea Lion | 400 | 12 hearts | 450 |
  | Sea Zebra | 350 | 10 hearts | 400 |

  At most two of each are in the world at once.
- **Nothing stuns them.** A strong Conqueror's Haki sends them fleeing; a weak one does nothing.
- **They only attack people in or near the water.** Other mobs keep away from them, and the sea's people panic and run when one is near.
- **One comes up now and then near a player at sea,** in deep water, 96 to 160 blocks off, never while another is already about that
  player. They leave when no one is near for a minute, or when stranded ashore.
- **Commands:** `/hexpiece spawn lordofthecoast`, `sea_cow`, `sea_lion` or `sea_zebra` put one in the water in front of you.

## Their sounds

Minecraft's own sounds, picked and pitched for each one:
- the Lord keeps its old voice;
- the Sea Cow lows like a huge cow;
- the Sea Lion growls like a polar bear;
- the Sea Zebra neighs like a horse;
- all four bite with a ravager's snap.

## Questions for you (I went with the defaults; tell me if you want them changed)

1. The pack's Lord (34.7 blocks) is used, not the Lite's. Right?
2. Should the new beasts come in colour or size variants? Default: none, your models exactly.
3. The Sea Cow, Sea Lion and Sea Zebra's health and bites are set a little under the Lord's. Stronger, weaker? Default: as above.
4. Should they drop anything (sea king meat for the cooking expansion?). Default: nothing yet.

## Next

Cooking in the World Living (your 500 seafood foods, fishing, recipes, the cookbook, a village cook), then Village 2.0.
