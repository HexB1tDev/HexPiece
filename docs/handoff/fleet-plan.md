# The HexPiece fleet: plan for the next sessions (written at the end of 4.9.4)

The owner's request: docs/handoff/owner-requests-4.8.2.md section 30. Their pack: input/fleet/HexPiece_Modular_Fleet.zip (49 files,
3.6 MB). Its HexPiece_Implementation_Prompt.md is the coding brief the owner pasted, word for word: it is the spec. Read it whole,
then the pack's README.md, docs/Coordinates.md and customization/README.md. NOTHING of the fleet is implemented yet: 4.9.4 ended with the
pack copied in and this plan.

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
6. Then, in the brief's order: roles and cargo (ShipAccess, ShipCargo, ShipMenu); repairs (the Shipwright's Repair Hammer);
   progression; customization (ShipCustomizationScreen with the options catalogs); damage, flooding, sinking and salvage;
   performance.

## Standing rules that still apply

- Render and judge everything yourself, and never claim in-game testing.
- One version per push the owner tests, with release notes.
- A push is done when GitHub's Build (and Release) runs are green.
- POINT ONE: with Conqueror's Haki and Ryou, the gun shots and the explosions throw the Conqueror's lightning, as every other blast
  does.
