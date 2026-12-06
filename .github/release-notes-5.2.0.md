# HexPiece 5.2.0

**Not tested in game yet.** The build and every test suite pass. I rendered the ships at night (decks, cabins, galleys, holds, lamps
lit and put out) and looked at each picture myself. Only you can test it in game.

This is the next item on your list: "lanterns lighting the ship at night (no particles)".

## Her lights

- **The flagships' own lanterns** (the eight brass lanterns on the Vermilion Wyrm's and the G-8 Breakwater's rails) are always alight
  and light their weather deck. It's brightest under each lantern and dimmer toward the middle of the deck, as Minecraft light fades:
  one level a block.
- **Every lamp of the furniture** lights the room it stands in: Oil Lantern and Storm Lamp (light level 15, like Minecraft's lantern),
  Reading Lamp (14), Three-Candle Stand (9). The lamps the middle floors come with are lit too.
- **The stoves** (Cast Iron Stove, Tile Galley Range, Brick Bread Oven, Brass Foundry) light their galley **only while they burn**,
  with a warm glow (13).
- **Right-click a lamp to put it out, right-click again to light it.** The hint over the hotbar says "Put out the ..." or "Light the
  ...". It plays Minecraft's flint-and-steel sound when lit and its candle snuff when put out. A lamp put out stays out (it's saved
  with the ship), and the lamp stops glowing.
- **No particles.** The light is drawn on the ship herself.

## How the light behaves

- **It stays inside her.** Her hull, decks and walls hold the light: a lamp in a cabin lights that cabin, not the deck above it nor the
  sea outside. It goes where light would go: through open doors, up stairwells, out through her hatches and companionways.
- **It fades smoothly.** Every face of the ship is lit piece by piece, about a block at a time, so a lamp throws a pool of light
  that fades into the dark across the planks and walls. There's no hard square edge.
- **People aboard are lit too.** You, other players and mobs standing near a lamp are lit by it, like standing by a torch.
- **By day nothing changes**: daylight is brighter than any lamp.
- **The starters** (Cinderfin Sloop, Tern Patrol Cutter) have no lanterns in their model. Put a lamp on one of their lamp places to
  light them: two on the weather deck and two in the galley (the cutter also has three more in her salon and fore stores).

## Limits (honest)

- The light is the ship's alone: it lights her and whoever stands aboard, not the water around her nor the blocks of a dock beside
  her.
- Below decks still gets the same moonlight as her deck (Minecraft lights a ship by where she floats); the lamps add their warm light
  over it.
- The light is worked out when a lamp is lit, put out or moved, away from the game's main thread (about a twentieth of a second for
  the flagships), never every frame.

## Questions for you (I kept working on the defaults meanwhile)

1. The survey instruments and the folded signals (optional fittings) floated where the old cabin table was, so they're hidden for now.
   Should they go on a shelf instead?
2. Should the evil path's voice lines wait their turn too, one sound at a time? Right now they don't.
3. The washstand: keep Minecraft's fill sounds, or make it silent?
4. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
