# The HexPiece fleet: plan for the next sessions (written at the end of 4.9.4)

The owner's request: docs/handoff/owner-requests-4.8.2.md section 30. Their pack: input/fleet/HexPiece_Modular_Fleet.zip (49 files,
3.6 MB). Its HexPiece_Implementation_Prompt.md is the brief the owner pasted, word for word. It is NOT the spec (the owner, below):
read it for its ideas, then follow the models' contract (the pack's README.md, docs/Coordinates.md, customization/README.md) and the
owner's bar. STATUS (4.9.5): steps 1, 2, 4 and 5 below are built (the first playable milestone, not tested in game); step 3 is built
simply (helm, sail steps, rudder, anchor, aground; no buoyancy or wind field: she lies on the sea's surface). The state, the files and
the OPEN list: docs/handoff/next-ai-4.9.7.md. One deviation from this plan: the walking-on-decks hook is a Mixin (HexPiece's own
config, mixin/), not an ASM patch.

## READ THIS FIRST: what matters, in the owner's words (said at the handoff)

> "please specify the next AI that this has to be really, really careful ... it does not have to listen to the entire prompt since it's
> pretty much just OpenAI garbage. Um, the only thing I fucking use that shit for is for models. Um, just specify that this is like one
> of the main points of the entire mod. So this AI cannot rest until it's perfectly playable and good to use. No glitches, no mobs flying
> on top of the ship. No, normal walking on top of the ship at all times."

What that means for you:

1. **The fleet is one of the main points of the whole mod.** Be really, really careful. Don't rush it and don't call it done early. You
   cannot rest until the ships are perfectly playable and good to use.
2. **The brief is not your spec.** The owner uses that kind of text "for models". Keep what the models need:
   - the frame and scale contract (docs/Coordinates.md);
   - the definitions: decks, seats, helm and gun stations, sockets, solids;
   - the muzzle chain;
   - the clips.

   Treat the brief's long lists as a menu of ideas, not orders: role matrices, salvage ledgers, emblem caches, latency budgets,
   48-point delivery gates and so on. Build only what makes the ships play well, and keep it as simple as it can be while staying
   correct. When the brief and the owner differ, the owner wins.
3. **The bar is three things, all of them always:**
   - **No glitches.** Nobody jitters, rubber-bands, slides off, falls through a deck, gets stuck in a wall or is flung.
   - **No mobs flying on top of the ship.** Mobs and NPCs on deck stand on it, walk on it, are carried with it and collide with its
     walls, the same as players.
   - **Normal walking on top of the ship at all times.** Moving, turning, at anchor, in a turn while climbing the stairs: walking on
     the deck feels exactly like walking on the ground.
4. **"No blocks to be placed, so no issue, right?"** Not quite, and this is the trap.
   - No block copies does remove the old problems: no voxel hull to build, no blocks to break or keep in sync.
   - But Minecraft can only stand an entity on blocks, or on an entity's single axis-aligned box. A ship that is one entity model,
     sailing and turning, has decks, stairs, walls and hatches that Minecraft cannot see at all. Every person and mob on board would
     fall through it, or would stand on one big invisible box around the whole ship. That big box is exactly the "mobs flying on top
     of the ship" the owner hates.
   - So the walking on decks must be written by hand: the ship's own shapes (the definitions' solids) given to Minecraft's collision
     step, and everyone on deck carried by the ship's movement and turning every tick, on the server and the client alike.
   - Done right, it feels like ground. Done halfway, it is every glitch the owner listed. This is the main work. Do it first, test it
     hardest, and render and simulate it off-game until it holds in every case below.

### The deck tests that must pass before anything else

Write these as pure tests: a simulated player box and a mob box against a ship that moves and turns. Each one must hold:

- standing still on a ship sailing straight, turning at full rate, and at anchor;
- walking and sprinting in every direction on each deck while the ship turns;
- climbing and descending the central stairs mid-turn;
- passing the hatch and the cabin door;
- jumping on deck, landing back on it, and landing on it from the shore or from another ship;
- walking off the edge into the water;
- two ships side by side;
- logging out on board and in again;
- a mob standing, walking and being pushed on deck.

None may jitter, sink into the deck, be flung, end up inside a wall, or end up standing on air above the hull. Show the owner renders
or traces of these before you push.

## What the owner wants, in their words

- "This is going to replace the ships we got in the game entirely. I mean, all of it. No traces are to be left of the current ones."
- "I don't want any bugging. I don't want any NPCs bugging or players bugging on top of the ship. I want this to be perfect."
- "You don't have to create any copies of blocks this time. I made sure to create a fucking ship for everything." Each ship is ONE
  GeckoLib entity model. There are no ship structures, no block copies and no voxel hulls any more.
- The brief's first playable milestone comes first: one Vermilion Wyrm and one G-8 Breakwater, spawned from items or an admin command.
  Two players board the same moving ship. One steers at the helm while the other walks down through the open hatch, comes back up and
  fires a gun. "Do this before adding progression."
- Usage rule (new): at 99% of the WEEKLY usage, stop at once and write the handoff (CLAUDE.md).

## What the pack holds (checked in 4.9.4)

| Path | Contents |
|---|---|
| assets/hexpiece/geo, animations, textures | Two GeckoLib entity models (`vermilion_wyrm`, `g8_breakwater`), their clips, 512x512 atlases |
| definitions/<ship>.json | schema 1. Wyrm: 43 points, 12 guns, 511 solids. Breakwater: 16 guns (20 barrels) |
| definitions/<ship>_sockets.csv | The same sockets, readable |
| customization/ | Alternate atlases, sails, ensigns, `<ship>_options.json` (the attachment catalog), 8 module geos (lamp, signal truck, stern escutcheon, winged prow, per ship) |
| docs/Coordinates.md | The frame contract: origin amidships at the waterline, +X starboard, +Y up, -Z bow, 16 model units a block. The heading basis, deck heights, the muzzle chain, the collision box convention, animation playback |
| docs/validate.py, validation.json | The author's offline checks and measured bounds |
| editable/*.bbmodel | The Blockbench masters |
| previews/*.jpg | Bow, stern, profile, deck, cargo and cabin views |

- **Vermilion Wyrm (the pirate ship):** 3 decks, 12 seats, 12 guns, 45.3 x 16.7 x 35.5 blocks.
- **G-8 Breakwater (the Marine ship, with a bridge):** 4 decks, 16 seats, 16 gun stations, 20 barrels including a fore and an aft
  triple turret, 49.4 x 19.9 x 36.5 blocks.

## How this repository changes the brief (read before planning)

- **No Minecraft here.** The mod is the owner's hexhaki jar patched with ASM, plus new code compiled against stubs (CLAUDE.md).
  - Minecraft, Forge and their mavens cannot be downloaded, so "build and launch a client and a dedicated server" cannot be done in
    these sessions. Say so to the owner; their own test is the launch.
  - Every new Minecraft, Forge or GeckoLib name must be proven (PieceVerify, verify/api-allowlist.txt, verify/srg-shapes.txt;
    next-ai-4.4.9.md section 5).
  - GeckoLib is already a dependency of the original jar (mods.toml modId geckolib), and stubs/software/bernie has 15 stubs. Only the
    sister repo's allowlist (verify/hexghoul-allowlist.txt) names GeckoLib so far. Prove new GeckoLib names from its 1.20.1 Forge
    sources on GitHub raw (bernie-g/geckolib, branch 1.20.1): GeoEntity, AnimatableInstanceCache, AnimationController, RawAnimation,
    GeoEntityRenderer, GeoModel and the rest. Add stubs for each.
- **Namespaces.** The mod id stays hexhaki. The brief's `assets/hexpiece` and `data/hexpiece/ships` are only resource namespaces: a jar
  may carry them, and they load like any datapack data through a reload listener (Forge's AddReloadListenerEvent). Put them under
  src/main/resources/assets/hexpiece and src/main/resources/data/hexpiece/ships.
- **Networking.** Use the existing channel, network/PieceNetwork. Register the brief's C2S and S2C messages there (versioned, both
  directions).
- **Client code** goes in client packages only (PieceVerify fails otherwise). The renderer and the customization screen go in
  client/fleet. Register them from client-only subscribers.
- **Crew and faction.** HexPiece's pirate crews and Marines live in npc/ and the family/crew data (FamilyTests, npc/SeaFighter,
  npc/CrewOrders). The brief's ShipAccess adapter resolves them. Find the authoritative crew id before writing it.
- **Walking on decks: the hook.** There are no Mixins here. The repo patches the jar with ASM (patch/PiecePatch.java), and
  `Entity.move`'s collision step (`Entity.collide`, srg m_20272_: prove the shape) is where deck shapes must enter.
  - The plan: an ASM patch wraps that call with a static `client/server-neutral` hook (fleet/Decks.collide(entity, motion, vanilla)).
    For an entity with a deck contact or near a hull, it moves the motion into the ship's local frame. There the hull's solids are
    axis-aligned boxes (or the pack's oriented boxes). It sweeps, slides, steps up and snaps down there, and turns the result back.
  - The carry (the deck's displacement of the support point) is applied once per tick, before the player's own move, on BOTH sides,
    from the same timestamped ship transform. The server's movement check (ServerGamePacketListenerImpl.handleMovePlayer) then sees
    the same delta the client sent.
  - Write and prove this hook FIRST, on a test ship that only turns in place. Everything else rests on it.
- **Previews before claims.** Render the geo models off-game the way tools/ renders the bbmodels (tools/sword_view.py,
  tools/rifle_bake.py's geometry helpers). Compare them with the pack's previews/*.jpg, and with a player and a 1-block grid for scale
  (delivery gate 1).

## The old ships to remove ("no traces")

Remove all of it, and add a build.py check like check_leopard that fails if any of it comes back.

| Where | What |
|---|---|
| src/main/java/com/hexhaki/piece/ship/ | CannonAim, Cannonball, Cannons, Crew, Mooring, NpcShips, RiderLegs, ShipAssembly, ShipBlocks, ShipCannonBlock, ShipCrew, ShipCrowd, ShipDamage, ShipDry, ShipDuel, ShipEdit, ShipEntity, ShipGrid, ShipHelmBlock, ShipPhysics, ShipPlans, ShipRider, ShipServer, ShipWreck, Wind, WreckRules |
| src/main/java/com/hexhaki/piece/client/ship/ | ShipClient, CannonballRenderer, ShipMesh, ShipHold, ShipRenderer |
| Network | network/C2SShip, network/C2SShipUse |
| Registries | the SHIP_HELM, SHIP_CANNON and CANNONBALL items and blocks (PieceItems, PieceBlocks), the ship entities (PieceEntities), ship sounds (PieceSounds) |
| References elsewhere | server/ConquerorAura and server/ConquerorRelease (NpcShips.struck, ruinousBlow), server/PieceCommands (`/hexpiece ship`), npc/SeaFighter, npc/Child, npc/CrewOrders (crews on ships) |
| Tests | ShipTests, the ship parts of SwordTests |
| Tools | tools/preview ShipPlanShots, WreckShots, ShipHeelShots, ShipDump, DuelTracks; tools/vanilla_sounds.py's ship sounds |
| Docs | docs/images ship-wrecks-4.9.0.png and ship-sizes-4.9.1.png, and the release notes stay as history |

The NPC ships (sections 24 and 27: crews manning cannons, boats ashore, explosions, sinking into wrecks, the flagships) go too.
- Ask the owner whether the new fleet should later carry NPC crews, the Wyrm for pirates and the Breakwater for Marines. The brief
  covers players only.
- Dropping the old ship blocks from existing worlds leaves unknown blocks, which Minecraft removes. Say so in the release notes.
- The cannonball item is gone too: the brief's ammunition is the new cargo's own.

## Order of work (each step a version the owner can test, CI green each time)

1. **Removal, plus assets and data in (the brief's gate 1, part one).**
   - Remove the old ships.
   - Install assets/hexpiece.
   - Move definitions to data/hexpiece/ships and load them with a validated reload listener: parent trees, angle limits, sockets,
     collision sizes and resource ids; an invalid reload keeps the previous definitions. Keep the definitions hash for the tracking
     snapshot.
   - Write ShipTypeDefinition (immutable, with local spatial indices) and pure tests against the pack's own validation.json numbers.
2. **One persistent ship entity per vessel.**
   - FleetShip: a GeoEntity. Persistent UUID, versioned NBT, never despawned by mob rules, wide render and tracking bounds.
   - Spawn items and `/hexpiece fleet spawn <type>`.
   - The GeckoLib renderer drives the sail, idle and gun clips as Coordinates.md says.
   - Render it off-game and compare it with the pack's previews.
3. **The helm and the sea.**
   - ShipKinematics: fixed tick, signed thrust, drag, turn rate, and clamps for reverse, acceleration and yaw acceleration.
   - Buoyancy sampled along the keel and both sides; grounding on shallows; the deterministic wind field; the anchor's four states.
   - The helm seat with its control lease; C2S HelmInput and S2C ShipMotion, interpolated on the client.
4. **Walking on decks (the hard part; the owner's "no bugging").**
   - The ASM collide hook above, the carry, the support contact, step-up, edges, jumping (inherit the deck velocity once) and swept
     landing.
   - Logout and login on a ship; recovery when pushed into a block.
   - Off-game tests: a box player walking the stairs of a ship turning at full rate, two decks touching, and a ship spanning chunk
     borders.
5. **Gunnery.**
   - The per-gun state machine and the muzzle chain from the definitions (Coordinates.md's formulas; its worked example is a test).
   - The three separate barrels of a triple turret, the clearance trace, and a swept projectile entity.
   - C2S GunAim and Fire with action ids; the captain's broadside. This completes the first playable milestone: push it and ask the
     owner to try it with two players.
6. Then only what makes the ships good to use, simplest first, asking the owner where the brief overreaches:
   - damage and sinking (the old ships' explosions and sinking were liked);
   - cargo;
   - repairs;
   - the customization options the pack ships with;
   - performance.

   Progression and the brief's bureaucracy come only if the owner wants them.

## Standing rules that still apply

- Render and judge everything yourself, and never claim in-game testing.
- One version per push the owner tests, with release notes.
- A push is done when GitHub's Build (and Release) runs are green.
- POINT ONE: with Conqueror's Haki and Ryou, the gun shots and the explosions throw the Conqueror's lightning, as every other blast
  does.
