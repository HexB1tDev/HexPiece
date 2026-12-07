# HexPiece: handoff after 5.3.8 (the sea's own ships: the sea exploration's items 1 to 3), then THE REST OF THE SEA EXPLORATION (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.8 is pushed with its release notes. Check its runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
- docs/handoff/next-ai-5.3.7.md: 5.3.7 as released (section 1: the owner's Soul-Soul fixes, Conquest of the Sea as a drill, the Block
  Homies) and its defects (section 2).
- docs/handoff/next-ai-5.3.6.md and next-ai-5.3.5.md: Maser Cannon and Ikoku Sovereignty, and their defects.
- docs/handoff/sea-exploration-brief.md: THE OWNER'S SEA EXPLORATION LIST, VERBATIM, item by item, and the final review.
- docs/handoff/soru-spec-5.2.8.md: the owner's Soul-Soul spec, verbatim. All of it is built.
- docs/handoff/next-ai-5.2.7.md: section 1 the Soru fruit's base, section 3 THE NAVY COMBAT, section 8 the fruit's tools, section 9
  THE PERSONALITY.
- docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md, before any ship work.
- docs/handoff/next-ai-4.4.9.md section 5: building and proving names.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** The owner wants every AI after me to talk exactly like this (in chat only; the docs
stay plain English).

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS (the owner, 2026-12-07):**
- A one-shot scheduled task into this session every 5 hours 5 minutes. The next is trig_01BhABHvvcBhS3aT4CP5iyYL at
  2026-12-07T17:41Z.
- Each wake-up's FIRST act: check list_triggers (never two pending), then schedule the next one 5 hours 5 minutes later (send_later,
  delay_minutes 305, initiation human_schedule, name "HexPiece wake-up (every 5h05)", the same message word for word), then report
  where things stand, then carry on with the work.
- On and on until the whole list is done, ready and shipped (the owner: "Don't stop until the whole mod, that everything that I asked
  in the to-do list is done, ready, and shipped").
- If you are a new session, the old session's wake-ups land in the old session, not yours: set your own chain the same way.

**THE ORDER, FROM HERE:**
1. **Check 5.3.8's runs are green** ("Build HexPiece" and "Release HexPiece"). If not, fix that first.
2. **THE REST OF THE SEA EXPLORATION** (docs/handoff/sea-exploration-brief.md), in its order (items 1 to 3 are 5.3.8, section 1):
   - pirates fight marines (item 4: two of the sea's ships of opposite sides seek each other out and fight, guns and crews);
   - sea combat (item 5: Haki, every fruit's moves, sword moves, the Conqueror's Haki: reduced damage to ships);
   - repairing (item 6; the planks repair at the ship already exists: FleetServer.repair, REPAIR_PER_PLANK);
   - crates from sunk ships and the crate spear (items 7, 8);
   - the treasure maps and their tiers (items 9, 10);
   - **THE RULE THAT CANNOT PASS: ONE OF EACH DEVIL FRUIT PER WORLD** (item 11).
3. **Then:**
   - THE NAVY COMBAT (next-ai-5.2.7.md section 3; much of it overlaps item 2: merge them, don't build twice);
   - the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch);
   - the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch);
   - crews (docs/handoff/crews-wip-5.1.4.patch);
   - the waiting questions (section 6).
4. **FINALLY, THE FULL REVIEW** (the owner: "review the mod step by step, check that it's as optimized as can be ... compatible with
   multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that
   is not needed anymore").

**FIRST PERSON IS CANCELLED** (the owner, 2026-12-07: "We're not doing first persons anymore"). Do not build first-person hand moves
for new moves unless the owner asks again. POINT ONE's "a first-person hand move per move" is suspended by this.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.3.4 | Conquest of the Sea | green |
| 5.3.5 | C Ikoku Sovereignty | green |
| 5.3.6 | M Maser Cannon | green |
| 5.3.7 | the owner's Soul-Soul fixes, the Block Homies | green |
| 5.3.8 | the sea's own ships (section 1) | pushed: check |

## 1. 5.3.8 AS RELEASED: THE SEA'S OWN SHIPS (the sea exploration's items 1 to 3)

The owner (sea-exploration-brief.md): "enemy pirate crews with randomized ships, different randomized flags ... the ships that naturally
spawn are not rideable by the player, and if the player moves too far away from them, they despawn ... the player's ships, player-owned
ships, never despawn ... Marine ships, the biggest ones, are the rarest. Same for the pirate."

### 1a. The pieces

- **fleet/SeaShips** (pure, tested in FleetTests.seaShips): every number.
  - Where and how often: TRY_EVERY 600 ticks, CHANCE 0.4, the ring NEAR 72 to FAR 112 from the player, at most MOST_AROUND 2 within
    AROUND 192 and MOST 16 in a level, never within HOME 320 of the world's spawn, open sea DEPTH 5 deep under her whole square
    (her longest half plus ROOM 6), a player "at sea" over SEA_UNDER 4 of water (or aboard a ship).
  - Going: GONE 192, GONE_AFTER 600 ticks.
  - Which ship: TIER_WEIGHT {0.62, 0.30, 0.08} (tier(roll)), pirate(roll) half and half, crew(tier) 3/5/8, officers(tier) 0/1/1.
  - Sailing: CRUISE 2 (of ShipMotion.SAILS_MAX 3), HOLD_MIN 400 to HOLD_MAX 900 ticks on a course, then a new one within VEER 70
    degrees; LOOK 18 blocks ahead; TURNS {45, -45, 90, -90, 135, -135, 180}; rudder(yaw, want) with an ON_COURSE 4 degree deadband
    (+1 starboard = a bigger Minecraft yaw, as ShipMotion turns). The test sails ShipMotion with it: the short way round, no hunting.
  - name(pirate, seed): "Crimson Widow" (two word lists of 20) or "Justice H-74" (12 Marine names, a letter and a number).
- **fleet/SeaFlags** (pure): the 32x16 flag canvas (ShipLook's palette indices 1..16).
  - pirate(seed): field black 60% / red / purple / green / brown; ink white 78% or yellow; behind the skull crossed bones, crossed
    swords (steel blades, yellow guards, brown grips) or one bone under the jaw; one of 3 hand-drawn 12x10 skulls stamped with a
    field-coloured ring so it reads over what is behind; wear: bare, tricorne, bandana, horns, straw brim or an eye patch; a scar
    sometimes. The test finds 150+ different designs in 300 seeds.
  - marine(seed): the Navy's one emblem, the 26x7 gull over "MARINE" (its own 3- to 5-wide font), blue on white, 1 in 4 inverted.
- **server/SeaShipsServer** (@Mod.EventBusSubscriber):
  - tick (LevelTickEvent END, overworld, every 20 ticks, doMobSpawning on): each player's own timer (NEXT); near(level, p, random)
    tries the ring 8 times (seen: no player within NEAR-16; open; surface) and launch()es.
  - launch: every slot installed, a random rig and livery, HERALDIC sails (PLAIN 3 in 10 where ShipLook.validCloth allows), flag and
    name from one seed, a figurehead half the time (colossal only at tier 3), originalPaint, owner null, natural true, refit, blocked
    check, crewWanted = crew + officers, m_7967_.
  - crew(level, ship): once DeckNav.of(type) is ready (FleetShip.naturalTick calls it every second while crewWanted > 0): SeaFighters of
    her side on her main deck's firm nodes (|ny - deckY| < 0.6), officers first (rank 2 on tier 3, else 1), each tagged
    CREW = her UUID (persistent data) and listed in ship.crew.
  - crewCheck(fighter, level) (SeaFighter.m_8024_, every 100 ticks at 37): its ship not in Decks.ships twice running, the tag goes.
  - unwatched(level, x, z): no non-spectator player within GONE.
  - ahead(level, p, pirate, tier): the operators' command, `/hexpiece seaship pirate|marine [1-3]` (server/PieceCommands): 28 to 76
    blocks along the look (and 20 degrees aside), broadside on.
  - loggedOut: forgets the timer; a player sitting on a natural ship is stood up first (else Minecraft saves the root vehicle into
    the player's data and she would come back with them).
- **fleet/FleetShip**:
  - fields natural (in the outfit tag: saved and synced), crewWanted, crew (UUIDs; saved as "fleet_crew_wanted"/"fleet_crew"
    though she is never saved: kept in case a later version saves her), alone, course, courseUntil, headed;
  - takeStation refuses everything but a seat when natural;
  - m_8119_: naturalTick before the sinking branch (so a sinking ship or a wreck goes too): crew boarding, the alone count (every 20
    ticks), vanish (her crew by UUID, then herself), autopilot while solid;
  - steer(level): no helmsman and natural, SeaShips.rudder to her course;
  - autopilot: a course held, then veered; clearAhead at LOOK/2 and LOOK along it through blocked() (land, unloaded chunks, other hulls);
    else the TURNS; sails CRUISE, or 0 when boxed in; anchored lifted;
  - m_142391_ (shouldBeSaved): false when natural. She is never written to the world: unloaded with her chunk, she is gone.
- **npc/SeaFighter**: m_6785_ false for crew (they go with their ship, not by the vanilla despawn); m_142391_ false for crew.
- **The refusals** ("She sails under her own flag: she is no one's to take"): FleetServer.act (SLEEP, CHEST, STATION but a seat, LOAD,
  REPAIR), ShipyardServer.refused (the hammer: refit, paint, flag, name), FurnitureServer.act. client/fleet/FleetClient.hint shows no
  helm/gun/load/chest/bed prompt on her (seaOwn).

### 1b. Renders and proofs

- tools/sea_ship_preview.py (with tools/preview/SeaShipDump.java): the six hulls fully fitted with a seed's flag on heraldic sails,
  from the port bow, named. Judged: the pirates' skulls read on every sail; the Marines' gull and MARINE read on the brigs and the
  Breakwater; the Tern cutter's square sail shows the flag's right half ("INE") behind its gaff sail, as any flag of a player's would
  on that sail (the owner's mapping).
- New names proven (verify/api-allowlist.txt, "5.3.8"): Entity/PathfinderMob m_142391_ (shouldBeSaved), ServerLevel m_220360_
  (getSharedSpawnPos), GameRules f_46134_ (RULE_DOMOBSPAWNING, stub only: already allowed).

## 2. Defects I named and left

- **Her guns don't fire, and two ships don't seek each other yet**: their crews only fight within reach. Items 4 and 5.
- A ship launched where the world doesn't tick entities (short simulation distance) lies still until a player comes closer.
- The crew stand on the main deck only (DeckNav nodes near deckY); they stroll the whole graph after.
- The Marine flag is one emblem for every Marine ship (asked).
- 5.3.7's defects stand (its section 2).

## 3. NEXT: ITEM 4, PIRATES FIGHT MARINES (then the rest of the list)

Two of the sea's ships of opposite sides within sight of each other close and fight: course to the other (steer like autopilot to
the bearing, sails up), guns fired when one bears (FleetShip.fire, Gunnery; GunAim), crews already fight within reach (SeaFighter.foe).
Read FleetShip.guns/fire and next-ai-5.2.7.md section 3 (THE NAVY COMBAT) first and merge with it. Then item 5, sea combat.
THE FLEET BAR applies to everything here: "No glitches, no mobs flying on top of the ship. No, normal walking on top of the ship at
all times."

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
- One sound a moment, never two or more stacked (Haki sounds go through haki/LightningGate).
- The owner's recordings replace the old sounds wherever they fit, and the old layers are removed.
- Nothing too quiet: measure loudness.
- **A sound on a release must never sit in a tick 0** (1c): the let-go's packet lands between ticks.

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

1. (5.3.8) Sea ships: how often? Default: a 40% chance every 30 seconds at sea, at most 2 within 192 blocks.
2. (5.3.8) Should the Marines' flags vary (a division number, a field), or stay the Navy's one emblem? Default: one emblem.
3. (5.3.7) Block Homies: sneak + right-click on a block with Napoleon, the right gesture? Default: yes.
4. (5.3.7) Should a Block Homie's soul come back to the bar when it turns back into its block? Default: no, it is spent.
5. (5.3.7) Zeus: the sword's idle over the ride pose, is that what the owner meant? Default: yes.
6. (5.3.3) Napoleon's reach (about 1.93) is longer than Yoru's (1.55), because his blade is so much longer. Keep it, or cap it at
   Yoru's? Default: keep it.
7. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
8. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
9. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
10. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
11. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
12. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back, anvils, enchanting tables and smithing tables included
    (the crafting table is allowed, for the dye). Allow any of those? Default: none.
13. The jar's size (next-ai-5.3.2.md section 3b): the offered savings. Default: nothing changed until the owner says.
14. Ikoku Sovereignty (and Maser Cannon) with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.
15. Maser Cannon's 45 seconds of cooldown and 3 souls: right for an ultimate? Default: keep.

## 7. The rules that matter most

- Answer in English; do exactly what the owner asks, nothing unasked. Never claim in-game testing.
- Render and judge every animation, effect, model and menu yourself, and NAME EVERY DEFECT before calling it done:
  - tools/napoleon_preview.py for Napoleon (`blade --clip <name>` for any of his clips);
  - tools/conquest_preview.py for Conquest of the Sea's drill (`--classes <dir> out.png radius ages`);
  - tools/conquest_clip.py writes and fits Conquest's swing (then `napoleon_preview.py out.png blade <ticks> --clip sword_conquest`);
  - tools/ikoku_preview.py for Ikoku Sovereignty's shockwave (`--classes <dir> out.png fly|break ages`), tools/ikoku_clip.py for its
    swing;
  - tools/maser_preview.py for Maser Cannon's charge and beam (`--classes <dir> out.png ages`), tools/maser_clip.py for its hold;
  - tools/block_homie_preview.py for the Block Homies (next-ai-5.3.7.md 1h);
  - tools/sea_ship_preview.py for the sea's own ships, their flags and names (`out.png [seed ...]`; copy a quick compile into
    build/classes first);
  - tools/preview FxPreview with SoruShots for the homies and the Blitz (`sblitz:t:dist`);
  - tools/anim_preview.py for clips;
  - UiPreview for menus and bars.
- Run the mod's own checks on anything a check doesn't cover yet. In 5.3.7 the homies' feet test found a toe going under the ground; in
  5.3.8 the flag test found the Marine flags are one emblem (by design: asked).
- Never key the head or legs in a clip. Every move's animation ends the moment the move ends.
- One version per push the owner should test (versions roll at 9), with .github/release-notes-<version>.md.
- A push is done only when GitHub's "Build HexPiece" (and "Release HexPiece" when release notes change) runs are green.
- THE USAGE RULE (CLAUDE.md): never stop for the 5-hour usage. At 99% of the WEEKLY usage, stop at once: this handoff and
  docs/handoff/next-prompt.md first, unfinished work parked as a patch, commit, push. The same when the owner says stop.
- Client code only in client packages (PieceVerify). Never alter the owner's files in place.
- The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
- The ships: the owner's GeckoLib fleet only (CLAUDE.md). "No glitches, no mobs flying on top of the ship ... normal walking on top of
  the ship at all times."
- Building and proving names: next-ai-4.4.9.md section 5 and next-ai-5.2.4.md section 6 (tools/srg_prove.py, tools/srg_shapes.py,
  tools/forge_patches.py; the last two read build/classes and build/stubs, so copy a quick compile there first or run them after a full
  build).
- The quick compile: `javac -encoding UTF-8 -proc:none -Xlint:all -Xlint:-options -Xlint:-classfile -Xlint:-serial
  -Xlint:-processing -Werror --release 17 -cp build/base.jar:build/stubs -d <dir> $(find src/main/java -name "*.java")`. Compile the
  tests into another directory with `-cp <dir>:build/base.jar:build/stubs`. Run a suite with `java -ea -cp
  <tests>:<dir>:src/main/resources:build/base.jar:build/stubs:build/hexpiece-<version>.jar com.hexhaki.piece.SoruTests`.
- The quick PieceVerify: zip the quick compile's com/hexhaki/piece into a copy of the last jar, list the changed classes (build/changed.txt
  and every class compiled), then run `java --add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED` (and .tree,
  .tree.analysis, .commons) `-cp build/patch-classes PieceVerify <jar> input/hexhaki-2.1.0.jar <stubs> <changed list>
  verify/api-allowlist.txt verify/hexghoul-allowlist.txt`.
- The full `python3 build.py` takes about 15 to 20 minutes.
