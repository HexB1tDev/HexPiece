# HexPiece: handoff after 5.0.8 (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.0.8; it continues `claude/nice-bell-gam7qf`, which ends at 5.0.0; fetch it first, it is the newest; push to the branch your session names; no pull requests). Answer
the owner in English. Read with it: docs/handoff/fleet-plan.md (the fleet's plan, the owner's bar, the order of work) and
docs/handoff/next-ai-4.4.9.md section 5 (building and proving names). Older handoffs only when a section points to them.

## 0. THE MISSION: THE FLEET (the owner's section 30, docs/handoff/owner-requests-4.8.2.md)

The owner's GeckoLib fleet (input/fleet/HexPiece_Modular_Fleet.zip, now their HexPiece_Modular_Fleet2 pack, SHA pinned in build.py:
six hulls, three sizes a side: Cinderfin Sloop > Emberwake Brig > Vermilion Wyrm for the pirates, Tern Patrol Cutter > Galeguard
Patrol Brig > G-8 Breakwater for the Marines) replaces the old block-built ships ENTIRELY. The owner: "this is like one of the main points of the entire mod. So this AI cannot rest until it's
perfectly playable and good to use. No glitches, no mobs flying on top of the ship. No, normal walking on top of the ship at all
times." THE OWNER CHANGED THIS (with the Fleet2 pack, before 5.0.4): "you got to follow the original prompt. Like there should be like
customization of the ship ... make at least like a hammer to like change the upgrades like with a custom menu like in the same style
as the others menus we got, like painting the ship like different colors, the changing the flag, like being able to draw the flag
yourself, ... the front of the ship, the design ... picking different types of like fronts ... The entire ship should be entirely
customizable." So the pack's HexPiece_Implementation_Prompt.md (in the zip) IS now the spec, built step by step (section 3), with the
owner's own words winning where they differ (the hammer and its menu are the owner's; the prompt's shipwright NPC comes after).

**4.9.5 to 5.0.5 are the fleet so far (5.0.2 and 5.0.3 the owner's sounds), NOT TESTED IN GAME.** The owner (after 4.9.9): do everything not done, then make sure the old ships never spawn (done: see section 3).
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
| 5.0.4 | THE OWNER'S FLEET2 PACK AND THE SHIPWRIGHT'S HAMMER (section 2b): six hulls (build.py FLEET_NAMES/FLEET_STRENGTH/FLEET_FIRST; the catalog's tiers give line/tier/upgrade_to/price); every ship BARE as bought (the bare type has only the guns with no equipment_socket: ShipType.allGuns keeps all; ShipTypes.fitted adds each installed slot's solids, its berth's bed, its gun); outfit and option models merged into each hull's geo as hidden bones (tools/fleet_merge.py; FleetModel shows what is fitted/chosen); rail collision generated for the hulls whose definitions lack it (build.py rail_solids); a low rail blocks a step even from a seat beside it (DeckSolver railAbove - RAIL_HEAD); the hammer's menu (Fittings / Hull: trade up and rigs / Look), paid in materials, refunds half; cargo chests (27 slots, saved, opened by right-click, kept through a trade-up); the topsail's handling (ShipMotion.rig: speed x sqrt(sail area), accel x sail/mass, turn x response); DeckTests on all six hulls bare and fully fitted (generic stair flights, doors, spots), FleetTests.outfits against the pack's outfit_validation.json, FleetTests.rigs; PROTOCOL "42" (C2SShipyard 53, C2SFleet CHEST 5) | Build #47429864049, Release #47429864052: GREEN |
| 5.0.5 | HER LOOK (the owner: "painting the ship like different colors ... being able to draw the flag yourself"): fleet/ShipLook (pure: paint groups recoloured by each pixel's brightness over the region's mean, alpha kept; the 32x16 flag over the ensign (0,192)-(96,240), cells 3x3, palette = the 16 dyes, shaded half by the cloth; fill, brush, mirror; HSV/hex; validation; names cleaned, 24 max); build.py paint_groups (each hull's swatches used on 24+ faces of her own bones, most first, at most 10, named material + where; her sail tiles last); ShipType.PaintGroup; FleetShip paint/flag/name (in her outfit tag: flag packed 4 cells an int; preview fields for the menu's trial); C2SShipLook (54, PROTOCOL 43); ShipyardServer.look (owner/reach/state, free) and the trade-up carries name, flag and paint by group id; client/fleet/ShipTextures (her own DynamicTexture, remade at most every 60 ms while dragged, released when replaced/gone; FleetModel.getTextureResource); the menu: Paint (group list, SV square + hue bar drag, 16 presets, hex typing, Original) and Flag (canvas, palette + cloth eraser, Brush/Big/Fill/Mirror/Undo/Redo/Clear twice, Ctrl+Z/Y) tabs docked left so the world shows her trying it, Apply/Revert in the footer, Rename on the Hull tab (typing: Screen charTyped m_5534_, keyPressed; removed m_7861_ drops the trial; mouseDragged m_7979_/mouseReleased m_6348_ proven in verify/srg-shapes.txt); her name on the helm's line; FleetTests.look (every hull: only the part painted, alpha and grain kept, colour near the asked; a flag cell red and only itself) and lookRules; UiPreview "shipyard" paint/flag/rename shots and the painted atlases; tools/fleet_view.py --atlas | Build #47464897879, Release #47464897851: GREEN |
| 5.0.6 | THE OWNER'S REWORK FILE, PART 1 (input/rework/REWORK.zip, SHA pinned: build.py EXPECTED_REWORK_SHA256): their 64x64 logos in place of the icons they name (build.py OWNER_LOGOS: the only original entries the build may replace, check_archive_scope allows exactly them; Gura, Hie, Horo had none and keep theirs; the 8 new fruits' logos wait for their fruits); the Mace renamed Kanabo (Katana.IRON_MACE name/kind, Category.MACE label "Kanabo", subtitles; ids and clips stay "mace"); FruitLore (each fruit's own colour, kind, English name, description; NIKA for the original's Nika fruit), names in the lang file bold in that colour with "no Mi" grey (HudTests.ranks checks it), client/FruitTooltip adds the kind line and the wrapped description under the rank; UiPreview "tooltips" | Build #47466529625, Release #47466529619: GREEN |
| 5.0.7 | THE LESSER FRUITS, PART 1 (the rework file): Kiro Kiro (Common), Sube Sube (Common), Bane Bane (Uncommon), Bomu Bomu (Uncommon): PiecePatch KIRO/SUBE/BANE/BOMU in the fruit enum (ordinals 13-16); server/KiroKit, SubeKit, BaneKit, BomuKit (moves, numbers, existing clips: magu_erupt both arms up, haki_leap_charge/release, gura_leap/gura_slam, hie_road_slide, light_dash_kick, gear5_pistol/bounce/rocket, magu_punch, light_laser, hie_partisan_launch); server/Lesser (each user's moves under way, the passives on LivingHurtEvent: fall x0.4 Kiro/Bane, Sube physical x0.75 / x0.3 defending unless the striker has Armament, Bomu own blasts 0 others x0.5; Kiro Heavy Body cancels LivingKnockBackEvent (stub + allowlist); a move's own landing no fall damage; Bomu's bombs ticked by their user; blasts Level.explode NONE + ConquerorAura.exploded; blows PikaMoves.hit + ConquerorAura.mixed); LesserSounds (Minecraft's own sound events in sounds.json, subtitles); client/lesser/LesserClient (their ClientKits); FruitRanks, FruitLore, lang names, item models, the owner's logos (build.py NEW_LOGOS, NEW_PREFIXES); HudTests.lesser (ranks, keys, passives, sounds) | Build #47471185339, Release #47471185311: GREEN |
| 5.0.8 | THE LESSER FRUITS, PART 2: Shari Shari, Beri Beri, Kuku Kuku (Common all): PiecePatch SHARI/BERI/KUKU (ordinals 17-19); server/ShariKit (Wheel Drive, Wheel Strike, Wheel Charge), BeriKit (Spherical Body passive through Lesser.kept's sharp/split, Body Separation, Scatter Dodge (m_6021_ teleport after 6 ticks), Sphere Strike), KukuKit (Food Conversion: blocks and a few materials to bread through ForgeRegistries.ITEMS ids; Emergency Meal FoodData.eat; Quick Feast drops food); THE FIRST LESSER DRAWINGS: lesser/LesserArt (lit berry spheres, the body's 11 spheres together or apart, spinning wheels; tools/preview/LesserShots renders them), client/lesser/LesserFx (S2CUoFx 480-499 via UoFx: the body hidden by RenderPlayerEvent.Pre while apart or scattering, spheres and wheels drawn AFTER_PARTICLES); LesserSounds +7 (Minecraft's own); FoodData.eat proven (allowlist, srg-shapes) | Build #47472991438, Release #47472991408: GREEN |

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

### 2b. 5.0.4: the six hulls, outfitting and the Shipwright's Hammer

| Where | What |
|---|---|
| build.py fleet_assets | the pack's catalog (definitions/shipyard_catalog.json) into data/hexpiece/ships/catalog.json; each hull's definition augmented (name, side, line, tier, price, upgrade_to, hull_strength, rigs with their factors, outfit_bones, option_bones, rail solids where missing); each hull's geo per rig (assets/hexpiece/geo/<id>.geo.json, geo/rigs/<id>_topsail.geo.json) MERGED with every outfit slot's patch (`outfit__<socket>__<bone>`) and every look choice (`option__<slot>__<choice>__<bone>`; a replacing choice moves the default cubes into `option__<slot>__default__<bone>`) by tools/fleet_merge.py |
| fleet/ShipType (Slot, Rig, allGuns, installed, bare, slots, rigs, optionBones, price, tier, upgradeTo), ShipTypes.fitted | the bare hull and its fitted types (cached by modules); a gun with an equipment_socket only on a type with that socket installed |
| fleet/FleetShip | `type` is her fitted type; `rig`, `installed`, `options`, `owner`, `chests` (SimpleContainer per chest socket); OUTFIT synced (EntityDataSerializers COMPOUND_TAG); `refit()` (riders off removed guns, gun arrays remapped by gun, hull rebuilt, the rig's handling into her ShipMotion); saved as "fleet_outfit" and "fleet_chests" |
| fleet/Shipwright (pure) | costs (kits, rigs, trade-ups: planks price/50, iron /250, gold /700), refunds (half), names, `upgradeBlocked`, REACH 12, actions |
| server/ShipyardServer | the hammer's actions checked again on the server: owner or op (or anyone for a ship with no owner), reach, sinking/wreck, payment from the inventory (creative free), install/remove (a slept-in berth refused; a chest's contents dropped), rig, option, trade-up (spawns the next hull where she lies if it fits, moves owner/fittings by same socket and kind/chests/options/anchor, refunds the rest, moves everyone aboard to the new helm, discards the old) |
| network/C2SShipyard (53) | ship, action, a, b |
| ui/ShipyardView (pure; `fill` builds its state from a ship) + client/fleet/ShipyardScreen | the menu: Fittings (rows by kind: iron/blanket/wood edge, gold frame when fitted, Fit/Remove, scroll), Hull (trade up, rigs; compact on small screens), Look (choices). Previewed by tools/preview/UiPreview "shipyard" |
| fleet/ShipwrightHammerItem, PieceItems.SHIPWRIGHT_HAMMER | the hammer (Fleet tab; its icon textures/piece/fleet/shipwright_hammer.png) |
| fleet/FleetServer.chest, client/fleet/FleetClient | right-click a fitted chest (within 4.5) opens it (ChestMenu, 3 rows) |
| fleet/ShipMotion.rig | the rig's handling |
| tools/fleet_view.py | 5.0.4: draws from the built jar's merged geo: `--fit=all` (or sockets), `--rig=topsail`, `--options=figurehead=winged_prow;...`; bare by default |

Renders judged this session: the sloop bare (no guns) and fitted (both deck guns at their ports), the Emberwake fitted (six guns, muzzles
outboard), the cutter fitted with the topsail rig, the Breakwater's figurehead standard and winged prow (the standard one gone when the
winged is chosen), the menu at 640x360 and 427x240 (each tab).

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

0. **THE WAKE-UPS (the owner's request):** the 20:52 Lisbon wake (2026-12-04) fired; the next is set for 01:57 Lisbon on 2026-12-05
   (trig_017FaFM9aRrnLg66rj3zYaw9). On every wake-up the FIRST thing is to set the next one 5 h 05 min later (send_later), checking
   list_triggers first so there is never a duplicate, then keep working. (The owner, mid-work after 5.0.4: "Push asap": push often.) The 01:57 wake fired; the next is 06:55 Lisbon on 2026-12-05 (trig_01RAjnLDyqXg3eKmqMRFMFtD; the owner asked for 6:55).
1. **The owner's test of 5.0.4 and 5.0.5** (the hammer, fitting, trading up, the topsail, the chests, walking on the four new hulls;
   painting, the flag, renaming). Fix what they report first.
2. **Customization still open** (the owner: "The entire ship should be entirely customizable"): more fronts and figureheads for the
   four hulls that have none in the pack (ask the owner for models, or build simple ones from the pack's parts), the pack's
   alternate liveries (customization/<ship>_alternate.png: a whole second atlas; could be a "Livery" choice under Paint), the
   heraldic/plain sail tiles (customization/<ship>_heraldic_sail.png, _plain_sail.png), a crew flag shared between ships.
3. **The rest of the original prompt, step by step, one version each:** the shipwright NPC on the docks (buy a starter, refit,
   commission the next hull; the menu's Hull tab is its first half); kits as items carried aboard and placed with a green preview on
   the closest empty socket (the prompt's "Purchase, place and remove equipment"); her health strip at the top of the screen while
   aboard and the "Repairs needed" / "Taking on water" / "Ship sinking" titles; crew names; an aggregated cargo screen; component
   damage and the repair hammer by component. HexPiece has no money: costs stay in materials unless the owner says otherwise.
4. **The rework file, the last lesser fruit: Fuku Fuku no Mi (Common)** (1-Task_New_Fruits.txt): Protective Clothing (Z: reinforced
   clothes for extra damage resistance, a small smoke cloud, arms out), Disguise (X: civilian clothes; ordinary hostile faction NPCs
   ignore the user: LivingChangeTargetEvent (stubbed) cancelled for HexPiece's hostile faction NPCs, not bosses), Quick Change (C:
   "Transform into any mob/player/entity/block they're looking at, clicking the key again untransforms": the server notes the looked-at
   entity type id or block state and tells every client (an S2CUoFx kind in 480-499 or a small packet); each client, on
   RenderPlayerEvent.Pre, cancels the player and draws instead a cached client-side entity of that type (EntityType.create, copied
   position/rotation/limb swing; EntityRenderDispatcher.render) or the block (BlockRenderDispatcher.renderSingleBlock), all names to
   prove with tools/srg_prove.py and srg_shapes; the first-person hand hidden; the nameplate kept or hidden). Then the owner's logo
   (NEW_LOGOS fuku_fuku_no_mi.png) and everything else a fruit needs (5.0.7's list).
5. **The old ships:** cannot spawn (their code and spawning gone since 4.9.5, build.py check_old_ships).
6. Known limits: no one climbs ladders or ratlines (drawn only); the Wyrm's cabin roof (9.06) has no way up; a wreck in shallow water
   lies with her drawing partly in the sea floor; rain's splashes and sounds still use the world's blocks; a ship's light is the light
   at her origin; a ship stops at unloaded chunks; `/kill` removes a ship or a wreck; deeds and the hammer come only from the creative
   tab (no recipes: the shipwright NPC will sell them). The anchor: the owner's lower_anchor clip as given.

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
- Render and judge every animation, effect, model and menu yourself (tools/fleet_view.py for the ships, tools/preview/UiPreview "shipyard"
  for the hammer's menu) and NAME EVERY DEFECT before
  calling it done. Never key the head or legs in a clip.
- One version per push the owner should test (versions roll at 9: tools/next_version.py), with .github/release-notes-<version>.md. A
  push is done only when GitHub's "Build HexPiece" (and "Release HexPiece" when release notes change) runs are green.
- THE USAGE RULE (CLAUDE.md): never stop for the 5-hour usage; at 99% of the WEEKLY usage stop at once: this handoff and
  docs/handoff/next-prompt.md first, unfinished work parked as a patch in docs/handoff/, commit, push. The same when the owner says stop.
- The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
- Building and proving names: next-ai-4.4.9.md section 5. New in 4.9.5: Mixin targets are SRG strings (remap = false); after adding
  one, run `python3 tools/srg_shapes.py <joined.tsrg>` (it now reads the mixins' targets and shadows and every SRG-named override) and
  check the target method is DECLARED in the target class in joined.tsrg (an inject into an inherited method fails the game's start).
