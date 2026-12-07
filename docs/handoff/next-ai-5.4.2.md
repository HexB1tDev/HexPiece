# HexPiece: handoff at 5.4.2 (the sea's ships get real crews: the owner's fixes on 5.3.9), then THE REST OF THE SEA EXPLORATION (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. Fetch it first: it is the newest. Push to the branch your session
names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.3.9.md: 5.3.9 (pirates and Marines fight at sea, fleet/SeaBattle) and its sections 4 to 7 (the standing
  rule, POINT ONE, the sound rule, the rules), all still in force. Its section 3a (the survey of the moves) is DONE: 5.4.0 below.
- docs/handoff/next-ai-5.3.8.md section 1: the sea's own ships as 5.3.8 made them (fleet/SeaShips, fleet/SeaFlags,
  server/SeaShipsServer, FleetShip.natural).
- docs/handoff/sea-exploration-brief.md: THE OWNER'S SEA EXPLORATION LIST, VERBATIM.
- docs/handoff/next-ai-5.2.7.md: section 3 THE NAVY COMBAT, section 9 THE PERSONALITY.
- docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md, before any ship work.
- docs/handoff/next-ai-4.4.9.md section 5: building and proving names.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS (the owner, 2026-12-07):** a one-shot scheduled task into the working session every 5 hours 5 minutes. Each wake-up's
FIRST act: list_triggers (never two pending), then send_later (delay_minutes 305, initiation human_schedule, name "HexPiece wake-up
(every 5h05)", the same message word for word), then report where things stand, then carry on. A new session starts its own chain as
its first act; an old session's wake-ups land in the old session.

**FIRST PERSON IS CANCELLED** (the owner, 2026-12-07: "We're not doing first persons anymore").

**THE ORDER, FROM HERE:**
1. Check 5.4.2's runs are green (if not, fix that first).
2. **THE REST OF THE SEA EXPLORATION** (docs/handoff/sea-exploration-brief.md), in its order:
   - **crates from sunk ships and the crate spear (items 7, 8): NEXT, 5.4.3.** Mostly written, NOT YET COMPILED: PARKED as
     docs/handoff/crates-wip-5.4.3.patch (the owner stopped the session for a handoff mid-work). `git apply` it, `git rm` the patch, then
     finish it: section 3 says exactly what is done and what is left.
   - the treasure maps and their tiers (items 9, 10);
   - **THE RULE THAT CANNOT PASS: ONE OF EACH DEVIL FRUIT PER WORLD** (item 11).
3. **Then:** THE NAVY COMBAT (next-ai-5.2.7.md section 3; merge it with the sea exploration, much is built now: don't build twice),
   the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch), the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch), crews
   (docs/handoff/crews-wip-5.1.4.patch: check what 5.4.2 already gives the sea's ships before using it), the waiting questions
   (section 6).
4. **FINALLY, THE FULL REVIEW** (the owner: "review the mod step by step, check that it's as optimized as can be ... compatible with
   multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that
   is not needed anymore").

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.3.8 | the sea's own ships | green |
| 5.3.9 | pirates and Marines fight at sea | green |
| 5.4.0 | fruits, swords and Haki hurt ships (item 5) | green |
| 5.4.1 | mending a ship (item 6) | green (066d5f7: Build and Release) |
| 5.4.2 | the owner's fixes on 5.3.9: helmsman, gun crews, crew dead sinks her, slower, near islands by stars, no jib | this push: check |

## 1. What 5.4.0 to 5.4.2 made

### 1a. 5.4.0: sea combat (item 5)

- **fleet/ShipBlows** (pure): a blow's share on a hull. Half its damage on a body, x1.5 with Armament Haki. At most a cannonball's 40,
  or 80 for an ultimate's blow (40 or more on a body). Never more than MOST_OF_HULL (a fifth) of any hull: even the sloop's 200 takes
  five of the hardest. One user's blows count on one ship once every GAP (10) ticks. ULTIMATE_BLOW 60 for the island-shaking
  ultimates. gear()/gearReach() for Gear 5's effects (the original jar's GearServerController lands them through ConquerorAura.gear).
- **server/ShipStrikes**: sphere, line, ahead, cone, ring, wall, hull (a ball's path: returns where it meets a hull) and gear. Each is
  called at a move's damage site, with the move's real damage (32 server files: FleetTests.seaCombatSites lists them). On the ship
  the user stands on, only blows that reach into her deck count (ShipType.hullMet deckOnly), and never her at all unless she is one
  of the sea's own. The damage is quiet (damage(amount, by, false): THE SOUND RULE, the move's sound is the moment's one); her
  shudder shows it. A sea ship struck this way is provoked as by a ball only when the striker's ship fired (FleetShip.provoke).
- AirServer's air bullets and GunShots' balls stop on a hull.

### 1b. 5.4.1: mending (item 6)

- **fleet/Mending** (pure). By hand, sneaking aboard with planks in hand: a plank mends 10 every 5 ticks, each carpenter at their own
  pace. Under fire (a hit in the last 200 ticks): 5 a plank, one plank a second for her whole crew (FleetShip.mendAt), less than one
  gun takes off.
- The shipwright's hammer, Hull tab: a Mend row and button (ui/ShipyardView MEND_ROW, Shipwright.MEND, ServerShipyard.mend). It mends
  her whole hull for the planks it takes by hand (Mending.cost). Never under fire, sinking, whole, or one of the sea's own
  (Mending.blocked says why).
- FleetServer.repair returns early for the sea's own ships.

### 1c. 5.4.2: the owner's fixes on 5.3.9 (pirate and Marine ships alike)

The owner, on 5.3.9 ("0.9"): "they need someone constantly driving it ... they're too fast by default ... a weird fucking sail, like,
in between the sails ... they're spawning too often ... The more stars you got, the more chance it is to spawning. But that's only if
you're close to the island ... if you kill the driver, the ship should stop ... if you kill the entire crew, I think the ship should go
down"; then "Same for the pirate ships ... Same for the cannons. Like if they're gonna use a cannon, they have to physically go to the
cannon, mount it, and use it to shoot and reload. They shouldn't be firing by themselves."

- **fleet/CrewPosts** (pure): roles, the deal of guns, the strokes, founders, quarters. Her first sailor is her HELMSMAN, the next
  `officers` her OFFICERS (no gun), the rest her HANDS (deckhands).
- **The helmsman** (SeaShipsServer.crew: put at her helm, `takePost(fighter, 0)`; FleetShip.helmsman, posts):
  - She sails only while he lives and stands at her helm (FleetShip.helmManned; autopilot furls her sails without him and the
    rudder stays amidships: steer()). She drifts to a stop in about 30 ticks.
  - Knocked off it, he walks back over her graph (FleetShip.steer: the helmsman block before the chase; toPost) and mans it again.
  - He never leaves it to fight; he faces her bow (positionRider, the server's) unless a foe is at his elbow, then his own brain turns
    him on it and he strikes from the wheel.
  - Killed, no one else takes the wheel.
- **The gun crews** (FleetShip.crewTick each second, dealGuns every DEAL_EVERY 40 ticks at quarters):
  - At quarters (a foe ship in sight, and STAND_DOWN 400 ticks after) her guns are dealt to her hands (CrewPosts.deal: the guns that
    bear on her foe first, a gunner at a bearing gun keeps it, one at a gun that does not bear leaves it for one that does, the rest
    to the nearest unmanned guns).
  - Each walks to his gun over her walking graph (toPost: graph, then straight within POST_NEAR 2.5, mans it within TAKE 1.2) and
    rides her at its station (takePost, as a player at a gun; shouldRiderSit keeps him standing).
  - FleetShip.guns: a natural gun is laid and fired ONLY by her gunner at it (layOn(..., gunner)); he squares up and looks down it at
    her foe; his arm swings at CrewPosts.STROKES of the reload (no sound: the gun's own clip has it). A gun no one mans is silent.
  - A hand with a boarder at his elbow (his foe aboard her within BOARDER 6) leaves his gun to fight. Off quarters, every gunner
    leaves his gun (leavePost: m_8127_, set down behind the gun by m_7688_).
- **The crew's chase on deck:** FleetShip.steer now takes a SeaFighter's own foe (SeaFighter.foeNow) when it has no goal target, so
  sea crews chase a boarder over her deck (before they fought only within reach). Decks.walksDeck is true for a ship's station
  riders too (no Minecraft path of their own).
- **Her whole crew dead, she founders** (CrewPosts.founders, FleetShip.founder: she sinks as a ship with no hull left).
- **Slower:** SeaShips.CRUISE 1 sail (2.4 blocks a second; was 2). SeaBattle.CLOSING_SAILS 2 (was every sail) and FIGHT_SAILS 2 (kept:
  on 1 the cutter's bow runs lose her foe; FleetTests' two ships meeting fails).
- **Spawning** (SeaShipsServer.tick, SeaShips): one look a minute (TRY_EVERY 1200, was 600). Only near an island:
  SeaShipsServer.nearLand, at least LAND_SEEN 3 dry columns (ocean floor above the sea's surface) of 16 bearings every 24 blocks out
  to ISLAND_NEAR 160, loaded only. Chance by the stars where they are (WantedServer.stars): 10% + 12% a star, at most 75%. Marines
  likelier with stars (SeaShips.marine: 0.5 + 0.08 a star).
- **Crews:** SeaShips.crew tier 3 is 10 (was 8): a flagship's 9 hands man a whole broadside (the Breakwater's 9 guns bear one way).
- **The jib is gone:** ShipPose.GONE {"sail_jib"}, hidden by client/fleet/FleetModel in every rig (the starters, the Tern Patrol
  Cutter and the Cinderfin Sloop, are the only hulls with one; FleetTests checks it). tools/preview/FleetDump prints it hidden for
  tools/fleet_view.py. ShipyardView names the starters' sail paint group "Sails (plain cloth)" (was "Jib").
- FleetTests.seaCrews covers all of it (the deal over 4000 random decks, the odds, the speeds, the jib, and the wiring by source).

## 2. Defects I named and left

- I could not render an NPC at a gun or at the helm (no tool draws mobs on ships). The posts use the players' own station code
  (positionRider, shouldRiderSit, the leave point), so they should stand as a player does; only the owner can see it.
- A gunner rides his gun's station like a player: if a fruit move throws him, he is off it (dismounted) until the next deal sends
  him back (2 seconds).
- A helmsman who falls overboard (alive) leaves her stopped until he climbs back on: sea fighters only float (FloatGoal); they do not
  swim back to her. She does not founder while he lives.
- Crew in an unloaded chunk count as dead (ServerLevel.getEntity): she could founder with a sailor far away. They stay near her.
- The player's own ship keeps her way when no one is at her helm (asked: section 6, question 1).
- The jib's hiding (ShipPose.GONE, FleetModel) was proven by FleetTests and the source, but NOT RENDERED yet: run tools/fleet_view.py on
  tern_patrol_cutter and cinderfin_sloop (both rigs) after a build, look at it, and fix anything left of the triangle sail.
- next-ai-5.3.8.md section 2 and next-ai-5.3.9.md section 2 stand, except "crews only fight within reach" (fixed) and "fruits,
  swords and Haki don't hurt ships" (5.4.0).

## 3. NEXT: ITEMS 7 AND 8, CRATES AND THE CRATE SPEAR (5.4.3), PARKED HALF DONE

The owner (sea-exploration-brief.md): "If you manage to sink a ship, they can leave provisions, like chests floating in the water ...
they can have food, ores, like nothing too valuable. Depending on the size, the better the rewards, obviously. But you do have to sink
the ship to get the rewards", then "an item that is like a spear ... that acts like a fishing rod, sort of. But like you can grab these
crates and they are transferred to your inventory. Upon placing them, they're going to see the items that you have inside."

**The parked patch** (docs/handoff/crates-wip-5.4.3.patch, `git apply` checked clean on 5.4.2; binary: it carries the spear's icon).
WRITTEN (read every file before going on; nothing of it has been compiled, proven or rendered yet):
- fleet/CrateLoot (pure): STORES by side and tier; crates(tier) 2, 3, or 4-5; roll() one stack a store, 3 to 7 stacks; count() a
  quarter more a tier, never past 64. "Nothing too valuable": food, ores and metal, her own stores; gold and an emerald only seldom.
- fleet/ShipCrateItem (hexhaki:fleet_crate, "Ship's Provisions"): a BlockItem on Minecraft's chest (looked up in ForgeRegistries.BLOCKS),
  stack size 1, its provisions in its BlockEntityTag (so Minecraft places a chest holding them), its tooltip lists them (6 lines at
  most). It overrides m_5524_ getDescriptionId, and as NO-OPS Minecraft's registerBlocks **m_6192_(Map, Item)** and Forge's
  **removeFromBlockToItemMap(Map, Item)**: both confirmed in Forge's 1.20.1 BlockItem patch (MinecraftForge 1.20.1
  patches/minecraft/net/minecraft/world/item/BlockItem.java.patch). Without them Blocks.CHEST.asItem() would become this item: never
  drop them. contents(stacks) builds the tag (slots spread by slot(k, n)); stack(tag) builds the item.
- fleet/FloatingCrate (entity hexhaki:fleet_crate, 0.875 cube): floats a third under (Entity.getFluidHeight m_204036_ with
  FluidTags.WATER, buoyancy with damping), drifts slowly (its own drift direction, saved), moves with Entity.move m_6478_ (so hulls
  and shores stop it: EntityMixin's Decks.collide runs on it), gone after LIFE 12000 ticks, saved (loot, life, drift). Synced REEL (the
  reeler's entity id): reeled toward the player at 0.7 blocks a tick on both sides, caught within 1.6 (or after 80 ticks) into the
  inventory (else dropped at their feet). interact m_6096_: with a crate spear in hand it is speared at once (the spear wears 1); by
  hand an action-bar hint. isPickable true, isAttackable false, isPushable false. stacks(drawn) turns CrateLoot's draws into stacks.
- fleet/CrateHook (entity hexhaki:fleet_crate_hook, never saved): synced OWNER, CRATE, STATE (FLYING, AFLOAT, STUCK, HOOKED). Thrown at
  1.45 blocks a tick from the eye, gravity 0.045, drag 0.99, pointed along its flight (arrow-style yaw and pitch). Server: a floating
  chest along its flight (swept AABB) is bitten; else a block or fluid hit (ClipContext Fluid.ANY): water = AFLOAT (splash, then bites
  any chest within SNAG 1.8, checked every 4 ticks), else STUCK. HOOKED rides the chest's lid (y + 0.72, pitch -55). Its line parts when
  the thrower lets go of the spear (either hand), is dead, is beyond LINE 36, or after LIFE 1200. CrateHook.OUT maps each thrower's UUID
  to their hook (of() drops stale ones). pull(): hooked = the chest is reeled in (the spear wears 1) and the hook rides it; else the
  spear is drawn back.
- fleet/CrateSpearItem (hexhaki:fleet_crate_spear, "Crate Spear", durability 64): use m_7203_ casts or pulls (server), sidedSuccess for
  the swing; wear() = hurtAndBreak m_41622_ with broadcastBreakEvent m_21190_. Recipe data/hexhaki/recipes/fleet_crate_spear.json
  ("  I", " S#", "S #": iron ingot, sticks, string). Icon tools/kit_icons.py "crate_spear" (a barbed harpoon head, hemp lashing),
  written to textures/item/fleet/crate_spear.png; model parent item/handheld. fleet_crate's model is parent minecraft:item/chest.
- client/fleet/CrateRenderer: Minecraft's chest item (ItemRenderer.m_269128_, ItemDisplayContext.NONE) rocking (rock(): bob, roll,
  pitch, its phase by entity id; still while reeled). client/fleet/CrateHookRenderer: the spear item drawn 1.6 long, point at the hook;
  the line from its butt (1.4 back) to the thrower's hand (hand(): spear hand side by main arm, waist height, a little forward), two
  crossed ribbons in RenderType.m_269058_ (textBackground, already proven), taut while flying or reeling, a lead's hang otherwise.
- PieceEntities FLEET_CRATE, FLEET_CRATE_HOOK; PieceItems SHIP_CRATE, CRATE_SPEAR (the spear in FLEET_TAB); FleetRenderer registers
  both renderers; FleetSounds SPEAR_THROW, SPEAR_SPLASH, SPEAR_BITE, SPEAR_REEL, CRATE_CATCH (sounds.json: Minecraft's fishing bobber's
  throw, splash, retrieve, a trident's hit, an item's pickup; lang: names and subtitles).
- FleetShip: a natural ship at sinkTicks == CRATES_AT (30) throws her crates up and out over alternate sides along her length
  (provisions()); her sea-floor salvage chest is now for players' own ships only.

LEFT TO DO, in order:
1. Stubs (compile-only, stubs/): ResourceLocation(String) constructor; Entity m_204036_(TagKey<Fluid>) getFluidHeight, m_6478_(MoverType,
   Vec3) move, m_6096_(Player, InteractionHand) interact, m_6097_ isAttackable; ItemStack static m_41712_(CompoundTag) of,
   m_41739_(CompoundTag) save, m_41786_ getHoverName, m_41622_(int, LivingEntity, Consumer) hurtAndBreak; LivingEntity m_21190_
   broadcastBreakEvent; Item m_5524_ getDescriptionId; BlockItem m_6192_ and removeFromBlockToItemMap; Item.Properties m_41503_
   durability; CompoundTag m_128344_ putByte. Then compile (the quick javac line in next-ai-4.4.9.md section 5) and fix what else it
   names (the first compile stopped at these).
2. Prove every new name: tools/srg_prove.py (already proven this session, add their allowlist lines: m_6096_ interact = joined.tsrg bfj
   "a (Lbyo;Lbdw;)Lbdx; m_6096_" method_5688; m_41739_ save = cfz "b (Lqr;)Lqr;" method_7953; m_41712_ of = cfz "a (Lqr;)Lcfz;"
   method_7915; m_6097_ isAttackable). Then tools/srg_shapes.py and tools/forge_patches.py (BlockItem is newly referenced: it must be
   scanned), then the full build.
3. Tests (FleetTests): CrateLoot (crates by tier, stacks 3..7, never two of one store, counts 1..64, nothing precious, tier-3 only
   emeralds), ShipCrateItem.slot (distinct, 0..26), the rocking bounded, source scans (the two no-op overrides present, salvage only
   for !natural, provisions at CRATES_AT).
4. Render and judge (CLAUDE.md): the floating chest on water and the spear on its line (a new preview tool, tools/fleet_view.py-style),
   the icon in the inventory (it was judged at 16x: scratchpad only).
5. VERSION 5.4.3, .github/release-notes-5.4.3.md (with the questions below carried), handoff, push, check both runs green.
Open questions to carry (defaults in use): may a chest be taken by hand from the water (default: no, the spear only, a hint says so);
should the sea's chests last longer than 10 minutes (default 10).

## 4. THE STANDING RULE (copy into every handoff)

The owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every handoff". Every weapon comes
with a category, made with its category's animations:
- **Katana:** as the katanas are now.
- **Saber:** more aggressive than the katanas; idle and draw as they are (Gryphon).
- **Mace** (renamed Kanabo in 5.0.6): right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach,
  ragdolling hits, slow to cock, fast swing.
- **Yoru:** Yoru alone, the strongest blade ever.
- **Gun:** one-handed, badass pose, one bullet a shot, reload one bullet into the barrel, the owner's bullet model. Haki on: pure black,
  faster bullets through up to 10 blocks. Relaxed lowered poses, spun on the hand, a running animation. 4.9.4: a long gun (the Marine
  Longarm) is held in both hands with its own clips (gun/GunRules.Spec per gun).

Napoleon's blade is a KANABO (the owner's spec), coated with Haki like every blade (the owner: "blade gets also coated with haki,
remember that"). From 5.3.3, he is always slow ("because it's a big sword"), and he is never droppable or storable. From 5.3.7 his hits
show no picture: Minecraft's own damage only.

## 5. POINT ONE AND THE SOUND RULE (never drop them, pass them on)

**POINT ONE:**
- Every fruit is made in the style of the Light, Gura and Magma fruits: 3D meshes and clips without the head or unused limbs. (The
  first-person hand moves are suspended: the owner dropped first person.)
- With the Conqueror's Haki and Ryou on, every move of every fruit throws the Conqueror's lightning, out of its end explosion when it
  has one.
- There is ONE Haki lightning in the game, the Conqueror's release's: 3D tubes with needle tips. A bolt between two points is
  ConquerorStorm.between. Never add another lightning look.
- Fruit sounds are Minecraft's own, except explosions and Haki (CC0 from the web), and except the owner's recordings, which win
  wherever they fit.
- The Conqueror's Haki colour is the player's WILL's (CLAUDE.md).

**THE SOUND RULE:**
- One sound a moment, never two or more stacked (Haki sounds go through haki/LightningGate). (5.4.0: a blow on a hull is quiet; 5.4.2:
  her sails come in quietly when her helmsman falls, his fall is the moment's sound.)
- The owner's recordings replace the old sounds wherever they fit, and the old layers are removed.
- Nothing too quiet: measure loudness.
- **A sound on a release must never sit in a tick 0**: the let-go's packet lands between ticks.

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

The release notes of 5.4.2 carry them, numbered as here.
1. (5.4.2) Your own ship: take her sails in when no one is at her wheel? Default: no, only the sea's ships need a helmsman.
2. (5.3.9) Sea ships: hunt the ships of players on the other side, or only fight back when shot at? Default: hunt.
3. (5.3.8) Should the Marines' flags vary (a division number, a field), or stay the Navy's one emblem? Default: one emblem.
4. (5.3.7) Block Homies: sneak + right-click on a block with Napoleon, the right gesture? Default: yes.
5. (5.3.7) Should a Block Homie's soul come back to the bar when it turns back into its block? Default: no, it is spent.
6. (5.3.7) Zeus: the sword's idle over the ride pose, is that what the owner meant? Default: yes.
7. (5.3.3) Napoleon's reach (about 1.93) is longer than Yoru's (1.55). Keep it, or cap it at Yoru's? Default: keep it.
8. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
9. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
10. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
11. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
12. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
13. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back. Allow any of those? Default: none.
14. The jar's size (next-ai-5.3.2.md section 3b): the offered savings. Default: nothing changed until the owner says.
15. Ikoku Sovereignty (and Maser Cannon) with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.
16. Maser Cannon's 45 seconds of cooldown and 3 souls: right for an ultimate? Default: keep.
17. (5.4.0) Should a bare fist (no Armament Haki) dent a hull? Default: no, only with Haki (StyleCombat strikes ships only with
    Armament on).
18. (5.4.0) Sword fights on an enemy ship's deck: should they hurt her too? Default: no, only blows that reach into her deck.
19. (5.4.1) Mending is cheap (a plank mends 10). Cost more, or iron nails for the bigger hulls? Default: planks only.
20. (5.4.1) Your own ship sunk is lost for good. Should the shipwright raise her for a price? Default: not yet.
(Answered by the owner on 5.3.9, gone from the list: how often sea ships come: near islands, by stars, 5.4.2.)

## 7. The rules that matter most

next-ai-5.3.9.md section 7, all of it, plus:
- tools/fleet_view.py renders a hull (`OUT.png SHIP 1 0.2 2 0 0 0 0 99 --views=port,three,bow --fine=4 --rig=topsail`); it runs
  FleetDump against build/classes, so build first. tools/sea_ship_preview.py for the sea's own ships.
- Build in a copy when you keep working during a build: `tar --exclude=./.git -cf - . | tar -xf - -C <copy>`, build there, and
  compare the copy's src with the tree before you commit. Never edit the tree while an in-tree build runs.
- The usage rule (CLAUDE.md): at 99% of the WEEKLY usage, stop at once: this handoff and next-prompt.md, unfinished work parked as a
  patch, commit, push.
