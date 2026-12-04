# HexPiece: handoff after 5.0.3 (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.0.3; it continues `claude/nice-bell-gam7qf`, which ends at 5.0.0; fetch it first, it is the newest; push to the branch your session names; no pull requests). Answer
the owner in English. Read with it: docs/handoff/fleet-plan.md (the fleet's plan, the owner's bar, the order of work) and
docs/handoff/next-ai-4.4.9.md section 5 (building and proving names). Older handoffs only when a section points to them.

## 0. THE MISSION: THE FLEET (the owner's section 30, docs/handoff/owner-requests-4.8.2.md)

The owner's two GeckoLib ships (Vermilion Wyrm, pirate; G-8 Breakwater, Marine; input/fleet/HexPiece_Modular_Fleet.zip) replace the old
block-built ships ENTIRELY. The owner: "this is like one of the main points of the entire mod. So this AI cannot rest until it's
perfectly playable and good to use. No glitches, no mobs flying on top of the ship. No, normal walking on top of the ship at all
times." The brief inside the zip is NOT the spec ("the only thing I ... use that shit for is for models"): the models' contract
(Coordinates.md, the definitions) and the owner's bar are.

**4.9.5 to 5.0.3 are the fleet so far (5.0.2 and 5.0.3 the owner's sounds), NOT TESTED IN GAME.** The owner (after 4.9.9): do everything not done, then make sure the old ships never spawn (done: see section 3).
**4.9.5 is the first playable milestone** (Minecraft can't run in these sessions; say so). The owner's first test:
two players board one moving ship; one steers at the helm; the other walks down the hatch, comes back and fires a gun. Wait for their
report and fix what they find FIRST, before anything new.

## 1. Where things stand

| version | what | runs |
|---|---|---|
| 4.9.4 | the Marine Longarm rifle | green |
| (unversioned) | the old ships removed entirely (b1c27e6, build.py check_old_ships); the deck solver and DeckTests (e497de8) | pushed with 4.9.5 |
| 4.9.5 | the fleet's first playable milestone (section 2) | Build #47323371962, Release #47323371925: GREEN |
| 4.9.6 | mobs aboard chase a target aboard across her decks (FleetShip.chase: MoveControl straight at it while their pathfinder has no way); rain and snow stop on her weather deck (mixin/client/WeatherDeckMixin, require = 0); placed creatures' body yaw un-carried by her turn only | Build #47324754456, Release #47324754437: GREEN |
| 4.9.7 | damage and sinking: FleetShip.health (Wyrm 480, Breakwater 720; a shot's burst on her hull 40, FleetShot.HULL_DAMAGE), hits told in S2CFleet (the damage clip's pulse), at 0 she sinks: stations ejected, `solid()` false (no support, her hold floods, no mask, not hit, not blocking), the sink clip 12 s on her visual bone then her frame dives 0.2 a tick till her mast tops are under, then discarded; hull % on the helm's and the gunners' status lines; sounds Minecraft's own (piece.fleet.hit, piece.fleet.sink) | Build #47325705972, Release #47325705955: GREEN |
| 4.9.8 | explosions damage ships (FleetServer.exploded on Forge's ExplosionEvent.Detonate: 10 a block of the explosion's radius at her hull, less with distance up to its radius; her own guns' FleetShot not counted twice); the radius read through mixin/ExplosionAccessor (@Accessor f_46017_; tools/srg_shapes.py now proves accessor field targets too) | Build #47326332582, Release #47326332462: GREEN |
| 4.9.9 | repairs: sneaking aboard with wooden planks (#minecraft:planks via Forge's ItemTags.create), C2SFleet REPAIR (FleetServer.repair: 10 hull a plank, a plank every 5 ticks, spent unless creative; not while sinking); PROTOCOL "40" (4.9.7 changed S2CFleet without a new number) | Build #47326982220, Release #47326982244: GREEN |
| 5.0.0 | mobs find their way on her decks: fleet/DeckNav (her walking graph from her solids: 0.25 grid, nodes where a mob's footprint is held and a body 0.02 wider fits, links only where DeckSolver walks it, steps 0.6, drops 1.5, no corner cut; A*; follow/aim rules), FleetShip.steer (chase a target aboard, strolls, sitting pets stay), mixin/PathNavigationMixin (createPath m_148222_ gives no path to a ground walker aboard); rain/snow stop at the highest of her solids per column (Decks.deckTop); wrecks (she settles on the sea floor, `wreck`, a salvage chest; blown up by a blow of 50+: bursts along her hull for 10 s); WillDeeds.shipBroken on hits; FleetTests: 100 simulated walks a ship | Build #47332962842, Release #47332962880: GREEN |
| 5.0.1 | THE OWNER'S NEW MODELS (input/fleet/HexPiece_Modular_Fleet.zip replaced verbatim by their HexPiece_Modular_Fleet1.zip, SHA pinned in build.py): captain_berth, chart_table, cabin_textiles, cabin_heraldry, capstan_fitting, signal_locker, watch_bell (Wyrm), bridge_telegraph (Breakwater), the continuous rail, window panes (alpha cutout: GeckoLib's default entityCutoutNoCull), the Wyrm's chasers 12 degrees outboard (gun vectors normalised on load). BEDS SLEEPABLE (fleet/Beds; data/hexpiece/ships/extra/<id>.json adds 9 beds a ship: captain's berth + 8 crew bunks; C2SFleet SLEEP; FleetServer.sleep/bedHolds/woke; mixin/PlayerAccessor sleep counter; mixin/client/SleepAboardMixin; PROTOCOL "41"). RAILS NEVER STEPPED ONTO (Prism.rail from the definition's rail_bones, default railings; DeckSolver's step treats a rail above the feet as a wall: the new rail cap is 0.52 over the deck and walking into it went overboard 18 of 64 ways). Mob paths: no nodes on rail tops, firm nodes (DeckNav.FIRM, EDGE_COST: no tightrope along a hatch's edge), aim(path, index, x, y, z) cuts a corner only where the way is floored, the bridge stair joined (DeckSolver.penetrationAbove; links walked with the mob's own box). DATA-DRIVEN FLEET: build.py finds every ship in the pack (fleet_ships), generates its deed model, its simple 16x16 icon (tools/fleet_icon.py, from her own colours) and names, data/hexpiece/ships/index.json; ShipTypes.IDS; definitions may add name, side, hull_strength, rail_bones, line, tier, upgrade_to. docs/fleet-guide.md: THE OWNER'S GUIDE to the system. tools/fleet_view.py refreshes its cached pack files (it drew the new model with the old guns) | Build #47375507965, Release #47375507960: GREEN |
| 5.0.2 | THE OWNER'S OWN SOUNDS (input/sounds/NewSounds.zip, all 33): tools/owner_sounds.py cuts, fades, loops (equal-power crossfades) and levels them by maximum momentary loudness (BLAST -12 LUFS / peak -1 dB, MOVE -15 / -2, SMALL -17 / -3, loops -18, the clash's bed -16, the ship's -23; a clip held under its loudness by sharp peaks raised a few dB more under a gentle look-ahead limiter) into sounds/piece/owner and points the events at them (its EVENTS table: which recording plays where), deleting the replaced clips; tools/vanilla_sounds.py leaves those events alone. New events (OwnerSounds: piece.fist.hit/haki_hit/miss from StyleCombat.blow, piece.sword.hit / piece.mace.hit from SwordServer.strike, piece.sword.armament on Armament over a drawn blade, piece.mace.thunder_bagua, piece.ito.charge / cage_charge as client LoopSounds in ItoFx that fade out on release, piece.tori.transform / detransform; FleetSounds.SAILING). THE SHIP'S WAY: the owner's two sailing recordings joined into one 44 s seamless loop, client/fleet/SailingSound (one a ship, started when she moves, its loudness eased by fleet/Sailing: none still or sinking, 0.35 at a crawl to 1 at full sail, up at most 1/80 a tick, down 1/50; heard from her keel line's nearest point; FleetTests.sailing). build.py RENAMED: armament_on, haki_punch (the original's) | Build #47378796292, Release #47378796086: GREEN |
| 5.0.3 | THE OWNER, testing 5.0.2: "there's a lot of things missing ... why does the right-click still have the old one?", "remove the fucking old ones", "I just want the thunder sounding", "I'm trying to get rid of as many sounds as possible". Every event of the fruits the owner recorded for (Light, String, Magma, Quake) on their recordings (tools/owner_sounds.py: new cuts glint_charge/beam/dash/fade/pop, ito_slice/cage, magma_bubble/burst/sizzle, quake_crack/tail; every other fruit's explosion, the Haki slash, the mace's slam and iron); G: the owner's Conqueror's alone (ConquerorSounds.pos drops every original Conqueror sound and the original's late Armament on/off; the held charge silent; the original's release/blast events, where anything else plays them, the owner's Conqueror's; rumble/snap silent); the clash: the owner's two clash recordings alternating in one loop (haki_clash: both whole, 29 s), its opening the wills' collision (clash_impact), one owner Conqueror's at the burst, no crackle/bangs/blasts/borrowed Gura sounds/tap click; Thunder Bagua: the owner's alone; ONE SOUND A MOMENT: the stacked sounds of Gura, Light, String, Magma and Phoenix moves cut to one, GuraMoves.sound skips the same sound of a user within 12 ticks; Island Breaker: no crack in the air at full charge while held (GuraUltimate.tick), no boom at its press; Armament on/off (OwnerSounds.ARMAMENT_ON/OFF) played by SwordServer.playerTick the moment it turns (the original's came a second late and never with Ryou on), the blade's coating instead with a blade out | Build #47384475322, Release #47384475403: GREEN |

## 2. The fleet as built (4.9.5)

### Files (all new unless said)

| Where | What |
|---|---|
| fleet/ShipType, ShipTypes, Prism, MiniJson | the definitions (data/hexpiece/ships/<id>.json in the jar) parsed: solids (prisms), points, guns, the hull outline (`inside`, `halfWidth`), probes of her skin; ShipTypes.bones reads the geo's bone pivots (gameplay frame: (-px/16, py/16, pz/16)) |
| fleet/Frame | her frame: x, y, z (waterline amidships), yaw (Minecraft's, radians); toWorld/toLocal; carry(from, to) |
| fleet/DeckSolver, DeckMover, Aboard | THE WALKING (e497de8): an entity box moved against her solids in her frame (sweep, slide, step-up, snap-down), who is aboard, her deck's velocity at a point. DeckTests: 65,907 checks, both ships sailing and turning |
| fleet/Decks | the game side of the walking, both sides: per-level registries of ships; `collide` (Entity.collide's movement through her solids first, then Minecraft's blocks), `afterMove` (slide along her walls; her plank steps heard), `inHold`/`dry`/`dryEyes` (her hold dry), `inHull`, `backOff` (sneaking keeps to her edges), `aboard`, `onShip`, `placed` |
| fleet/DeckBody, DeckState | each entity's own state for the ships (on the entity through mixin/EntityMixin) |
| mixin/ (HexPiece's own Mixin config, src/main/resources/hexpiece.mixins.json, added to the manifest's MixinConfigs by PiecePatch.manifest; no refmap: SRG names, remap = false) | EntityMixin (collide m_20272_ HEAD arg + RETURN; move m_6478_ RETURN; updateInWaterStateAndDoFluidPushing m_20073_ and updateFluidOnEyes m_20323_ cancelled in her hold; lerpTo m_6453_, lerpHeadTo m_6541_ cancelled for entities a ship places on the client); LivingEntityMixin (LivingEntity's own lerpTo/lerpHeadTo); PlayerMixin (maybeBackOffFromEdge m_5763_); ServerPacketMixin (handleMovePlayer m_7185_: getX/getY/getZ/getYRot redirected to the player's word in the server's frame of her ship; noBlocksAround m_9793_ false aboard; teleport m_9780_ HEAD); mixin/client/CameraDryMixin (getFluidInCamera m_167685_ NONE in her hold) |
| fleet/FleetShip | the ship entity (one per vessel, GeoAnimatable). Server: helm (W/S sail steps, A/D rudder from the helmsman's xxa/zza), ShipMotion, aground/ship-collision stop (`blocked`: her skin's probes in solid blocks or unloaded chunks, other hulls), carrying everyone aboard (non-players by her frame, players by their word: `putSaid`), guns slewing to their gunners' look, `fire`. Client: played from FleetPlayback (`clientTick`), her entity drawn between `before` and `frame`. Stations: 0 the helm, 1.. her guns (riders: Minecraft's riding, positionRider at the station point, dismount there). Never "one player's vehicle" (m_146898_ false: a lone helmsman logging out would take her with him) |
| fleet/ShipMotion | her way: sail steps (-1..3), accel/decel, the anchor brings her up hard (way and turn), rudder and turn by speed. FleetTests |
| fleet/GunAim | the definitions' gun chain (Coordinates.md): muzzle and bore for a traverse/elevation; aim from a direction; recoil. FleetTests: Coordinates.md's worked example and every gun of both ships |
| fleet/ShipClips, ShipPose | the pack's clips sampled by hand (no GeckoLib controllers): hull sway by her way, sails deploy/wind, ensigns, anchor, helm/rudder (turn clips), guns trained/laid/run back (fire then reload clips). Her sway is capped so no deck rises or falls more than a pixel off the walking frame (the Breakwater's full sail drawn about 11% smaller; release notes say so) |
| fleet/FleetPlayback | the client's clock: 2 ticks behind the newest state, leaning to it, snapping after 20, coasting 4; her frame and her riders interpolated |
| fleet/FleetServer | the players' word (C2SFleetMove: her place and look in the ship's frame), `word` (the packet redirect), `teleported` (a teleport off her ends the word; one onto her sends S2CFleetPlace), stations/fire/anchor (C2SFleet), every tick each ship's state to her trackers (S2CFleet), logout/login aboard (persistent data `hexpiece_fleet`: ship UUID + local pose), natural spawns cancelled inside hulls (MobSpawnEvent.FinalizeSpawn) |
| fleet/FleetShot, FleetSounds, FleetItem, HullRay | the shot (gravity, drag, bursts on blocks/creatures/hulls with Level.explode NONE, splash in water, Conqueror lightning via ConquerorAura.exploded; smoke trail); sounds (cannon: CC0 qubodup 187767, tools/fleet_sounds.py; step/splash/sails/anchor: Minecraft's own); the deed items (launch on open water, refused where blocked); HullRay (no block reached through her planks) |
| client/fleet/FleetClient | at the client tick's START every ship plays on and everyone aboard goes with her: this client's player carried (place in her frame kept, turned with her; drawn from before the carry: xo/xOld/yRotO un-carried at PlayerTickEvent END), others placed from the server's riders (lerp of 1 tick from where they stood a tick ago on her); her player's word sent each tick (C2SFleetMove before Minecraft's own move packet); S2CFleetPlace held still until her ship is there; right-click a free station (its wheel/gun or the spot), attack at a gun fires, jump at the helm toggles the anchor; a hint over the hotbar when looking at a station; interactions through her hull cancelled (HullRay) |
| client/fleet/FleetModel, FleetRenderer, ShotRenderer | GeckoLib GeoModel driven by ShipPose every frame (getTick includes the partial tick so GeckoLib re-lays the bones each frame); GeoObjectRenderer wrapped in an EntityRenderer: Axis.YP 180 - heading, GeckoLib's (0.5, 0.51, 0.5) undone; Minecraft's waterMask planes at the waterline +-0.03 inside her outline (both faces); the shot an iron ball |
| network/S2CFleet (49), C2SFleetMove (50), C2SFleet (51), S2CFleetPlace (52) | PROTOCOL "41" (5.0.1: sleeping aboard) |
| PieceItems FLEET_DEEDS ("fleet_<id>", one a ship) and the HexPiece Fleet tab; PieceEntities FLEET (one entity type a ship, id = ship id), FLEET_SHOT; PieceSounds | registries (5.0.1: a loop over ShipTypes.IDS, from data/hexpiece/ships/index.json) |
| build.py fleet_assets() | the pack's geo, clips, atlases (assets/hexpiece/...) and definitions (data/hexpiece/ships/) into the jar (zip SHA-256 pinned) |
| tools/fleet_view.py + tools/preview/FleetDump.java | THE SHIP PREVIEW: the owner's geo drawn with GeckoLib's exact bake/bone math, bones from the game's own ShipPose, the game's muzzles (red) and stations (cyan). `python3 tools/fleet_view.py OUT.png vermilion_wyrm [seconds way sail anchor rudder gunYaw gunPitch sinceFired [sinceHurt sinking]] --views=port,three,bow,top --zoom=port_2 --sea=1` (the sea a translucent sheet at her waterline) |
| tools/fleet_icon.py | 5.0.1: each deed's simple 16x16 icon (one pixel-art ship in her own colours: her bones' texture means), made by build.py for every ship in the pack |
| tools/srg_shapes.py | now also proves mixin target strings, @Shadow members and every SRG-named override HexPiece declares |

### The sync (why nobody slides on her decks)

- A player aboard is CLIENT-AUTHORITATIVE IN HER FRAME: each tick her client sends where she stands in the ship's frame
  (C2SFleetMove), and the server reads Minecraft's own move packet as that place in the SERVER's frame of the ship (the redirect), so
  Minecraft's movement checks pass while the client plays the ship 2 ticks behind. The ship's tick then puts her there again (putSaid).
- Mobs and items aboard are server-carried (FleetShip.carry) and placed on the clients from the riders in S2CFleet (local poses),
  never from Minecraft's own position updates (cancelled while a ship places them).
- Everything on the client is drawn from where it was a tick ago on the ship, so the ship and her people interpolate together.

### Verified off-game this session (renders in the scratchpad; regenerate with tools/fleet_view.py)

- Both ships drawn from the jar's data with the game's pose code: hull, sails set and furled (furled = deploy_sails' start), anchor let
  go hanging at the keel, every gun's muzzle (the game's GunAim) in its rendered bore mouth at rest and at 20 degrees trained / 30 laid,
  the Breakwater's triple turrets included.
- FleetTests (26,943 checks), DeckTests, the whole build (every reference proven, every mixin target and shadow declared where named).

## 3. OPEN (in order)

0. **THE OWNER'S MASSIVE TO-DO LIST** (announced after 5.0.2: "This is gonna be a massive to-do list ... gigantic ... you have to be
   really careful with every detail. Nothing can be overlooked. We're reaching a state in the mod where things are really critical").
   Do it item by item, carefully, one version per push. THE WAKE-UPS (the owner's request): a scheduled message wakes this session at
   20:52 Lisbon on 2026-12-04 (send_later, trig_01GohbGcn1DAqAvdueJiKLWo); the first thing on waking is to set another 5 h 05 min
   later, then keep working.
1. **The owner's test of the fleet and of their sounds (5.0.3).** Fix what they report first. A sound too loud or too quiet: its level
   (or its clip's crop) in tools/owner_sounds.py CLIPS, run it again; a sound on the wrong move: its EVENTS entry. Where each plays:
   .github/release-notes-5.0.2.md and 5.0.3.md. What still plays older sounds is listed at the end of 5.0.3's notes.
2. **Upgrades in size:** the owner will send a list of sizes. Each size is its own ship in the pack (line, tier, upgrade_to are read
   already: docs/fleet-guide.md section 7). Ask how an upgrade is done (cost, where, what carries over) before building it.
3. **The old ships:** cannot spawn (their code and spawning gone since 4.9.5, build.py check_old_ships). Old NPC ships laid into a world
   before 4.9.5 are plain blocks now and are left (they cannot be told from builds); said in 5.0.0's notes.
4. Ask the owner: NPC crews on the fleet (Wyrm pirates, Breakwater Marines)? A way to put a ship back into her deed?
5. Known limits: no one climbs ladders or ratlines (drawn only); the Wyrm's cabin roof (9.06) has no way up; a wreck in shallow water
   lies with her drawing partly in the sea floor; rain's splashes and sounds still use the world's blocks; a ship's light is the light
   at her origin; a ship stops at unloaded chunks; `/kill` removes a ship or a wreck. The anchor: the game plays the owner's lower_anchor
   (90 px down, ending about 2 blocks under the waterline); the owner said they would send a fixed anchor, the new pack did not change it
   (said in 5.0.1's notes). Plain left-click punches keep Minecraft's sounds (only the fighting styles' blows play the owner's).
6. Then only what makes the ships good to use (cargo, the pack's customization options), asking the owner where the brief overreaches.
   Section 28 (villages, civilians, lag and jar size, shaders, multiplayer) waits after the fleet.

THE SOUND RULE (5.0.3, the owner): one sound a moment (never stack two or more at once); the owner's recordings replace the old ones
wherever they fit and the old layers are removed, not left under them.

## 4. THE STANDING RULE (copy into every handoff)

The owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every handoff": every weapon comes
with a category, made with its category's animations: Katana (as the katanas are now), Saber (more aggressive than the katanas; idle
and draw as they are: Gryphon), Mace (right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach, ragdolling
hits, slow to cock, fast swing), Yoru (Yoru alone, the strongest blade ever), Gun (one-handed, badass pose, one bullet a shot, reload
one bullet into the barrel, the owner's bullet model, Haki on: pure black faster bullets through up to 10 blocks, relaxed lowered poses,
spun on the hand, a running animation; 4.9.4: a long gun, the Marine Longarm, is held in both hands with its own clips,
gun/GunRules.Spec per gun).

## 5. POINT ONE (never drop it, pass it on)

Every fruit in the style of the Light, Gura and Magma fruits (3D meshes, clips without the head or unused limbs, a first-person hand
move per move); with the Conqueror's Haki and Ryou on every move of every fruit throws the Conqueror's lightning, out of its end
explosion when it has one; ONE Haki lightning in the game, the Conqueror's release's (3D tubes with needle tips): a bolt between two
points is ConquerorStorm.between. Never add another lightning look. Fruit sounds are Minecraft's own (tools/vanilla_sounds.py), except
explosions and Haki (CC0 from the web), and except the owner's own recordings (5.0.2, tools/owner_sounds.py, input/sounds/NewSounds.zip),
which win wherever they fit. The Conqueror's Haki colour is the player's WILL's (CLAUDE.md). The fleet keeps it: a gun fired
with Haki and Ryou throws the lightning at the muzzle (ConquerorAura.mixed) and out of the shot's burst (ConquerorAura.exploded).

## 6. The rules that matter most

- Answer in English; do exactly what the owner asks, nothing unasked. Never claim in-game testing.
- Render and judge every animation, effect, model and menu yourself (tools/fleet_view.py for the ships) and NAME EVERY DEFECT before
  calling it done. Never key the head or legs in a clip.
- One version per push the owner should test (versions roll at 9: tools/next_version.py), with .github/release-notes-<version>.md. A
  push is done only when GitHub's "Build HexPiece" (and "Release HexPiece" when release notes change) runs are green.
- THE USAGE RULE (CLAUDE.md): never stop for the 5-hour usage; at 99% of the WEEKLY usage stop at once: this handoff and
  docs/handoff/next-prompt.md first, unfinished work parked as a patch in docs/handoff/, commit, push. The same when the owner says stop.
- The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
- Building and proving names: next-ai-4.4.9.md section 5. New in 4.9.5: Mixin targets are SRG strings (remap = false); after adding
  one, run `python3 tools/srg_shapes.py <joined.tsrg>` (it now reads the mixins' targets and shadows and every SRG-named override) and
  check the target method is DECLARED in the target class in joined.tsrg (an inject into an inherited method fails the game's start).
