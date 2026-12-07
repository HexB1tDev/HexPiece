# HexPiece: handoff at 5.3.9 PARKED (pirates and Marines fight at sea: the sea exploration's item 4), then THE REST OF THE SEA EXPLORATION (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.8 is pushed with its release notes (commit 3b9f3ce; its runs were
still in progress when I stopped: check them). **5.3.9 IS PARKED, NOT PUSHED:** the owner said "prompt in chat and handoff" while its
full local build was running, so I stopped. All of it (fleet/SeaBattle, FleetShip, FleetShot, SeaShipsServer, FleetTests, build.py's
VERSION 5.3.9 and .github/release-notes-5.3.9.md) is in **docs/handoff/sea-battle-5.3.9.patch** (checked: `git apply --check` passes
on this commit). It compiled with -Werror, FleetTests passed (with the 5.3.8 jar on the classpath for the ship data), the quick
PieceVerify passed; the full `python3 build.py` was NOT run to the end. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
- docs/handoff/next-ai-5.3.8.md section 1: the sea's own ships as 5.3.8 made them (fleet/SeaShips, fleet/SeaFlags,
  server/SeaShipsServer, FleetShip.natural): everything here builds on it. Its section 2's defects stand.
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
- A one-shot scheduled task into the working session every 5 hours 5 minutes. The old session's next one
  (trig_01BhABHvvcBhS3aT4CP5iyYL, 2026-12-07T17:41Z) is DISABLED: the owner asked for this handoff, so that session doesn't wake and
  work beside yours. A new session starts its own chain (below) as its first act.
- Each wake-up's FIRST act: check list_triggers (never two pending), then schedule the next one 5 hours 5 minutes later (send_later,
  delay_minutes 305, initiation human_schedule, name "HexPiece wake-up (every 5h05)", the same message word for word), then report
  where things stand, then carry on with the work.
- On and on until the whole list is done, ready and shipped (the owner: "Don't stop until the whole mod, that everything that I asked
  in the to-do list is done, ready, and shipped").
- If you are a new session, the old session's wake-ups land in the old session, not yours: set your own chain the same way.

**THE ORDER, FROM HERE:**
1. **Check 5.3.8's runs are green** ("Build HexPiece" and "Release HexPiece" on 3b9f3ce). If not, fix that first.
   **Then ship 5.3.9:** `git apply docs/handoff/sea-battle-5.3.9.patch`, `git rm docs/handoff/sea-battle-5.3.9.patch`, run
   `python3 build.py` to EXIT 0, commit, push, check both runs green.
2. **THE REST OF THE SEA EXPLORATION** (docs/handoff/sea-exploration-brief.md), in its order (items 1 to 3 are 5.3.8, item 4 is
   5.3.9, section 1):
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
| 5.3.5 | C Ikoku Sovereignty | green |
| 5.3.6 | M Maser Cannon | green |
| 5.3.7 | the owner's Soul-Soul fixes, the Block Homies | green |
| 5.3.8 | the sea's own ships (next-ai-5.3.8.md section 1) | pushed, in progress when I stopped: check |
| 5.3.9 | pirates and Marines fight at sea (section 1) | PARKED: docs/handoff/sea-battle-5.3.9.patch (apply, build, push) |

## 1. 5.3.9 AS PARKED: PIRATES FIGHT MARINES (the sea exploration's item 4; its release notes are in the patch)

The owner (sea-exploration-brief.md): "if two ships spawn, like pirates usually fight marines, just like they do."

### 1a. The pieces

- **fleet/SeaBattle** (pure, tested in FleetTests.seaBattle):
  - LOOK_EVERY 40 ticks, SIGHT 112, LOSE 160.
  - Distances past `room` (her radius() plus her foe's: their bounding circles touch at it): CLOSE 26, KEEP_OFF 8, RANGE 56, BOW_OFF
    30; FIGHT_SAILS 2; RELOAD 100 ticks a gun; LAID 2.5 degrees; SPREAD_YAW 1.6 and SPREAD_PITCH 0.9 degrees (gaussian, a new draw
    each shot); BOW_AWAY 100, BOW_ON 12 degrees.
  - bearing(x, z, tx, tz): Minecraft's yaw toward a point (her bow along (-sin, cos)).
  - course(yaw, bearing, d, room, broadside): broadside ships: past CLOSE straight at her; inside it her side to her (the side nearer her
    heading, bearing +-90); inside KEEP_OFF +-125 (bearing away). Bow-gun ships (the Tern cutter, the only hull with no beam gun): bow on
    her down to KEEP_OFF, then +-BOW_AWAY.
  - sails(yaw, bearing, d, room, broadside): SAILS_MAX past CLOSE, else FIGHT_SAILS; a bow-gun ship between KEEP_OFF and BOW_OFF hove
    to (0), or 1 while her foe is more than BOW_ON off her bow (she turns faster with way on; at rest ShipMotion.REST_TURN still turns her
    0.3 degrees a tick).
  - elevation(across, up, speed): bisection over -20..40 degrees of height() (FleetShot's own flight: move, then DRAG, then GRAVITY each
    tick), the low shot; NaN out of reach. flight(): ticks to come across. bears(gun, dx, dz): GunAim.aim's swing within the gun's yaw
    limits (+1 degree). broadside(guns): any gun bears on +-X.
  - Searched with a duel harness (the test's last part): every pairing closes, stays in range ~100%, broadside bearing ~100%, never
    touching (least distance > room); the cutter's bow on her foe 250+ of 1800 ticks (the brig circles her). A track picture showed
    two brigs falling into a running fight side by side, the cutter hove to in the middle swinging after the circling brig.
- **fleet/FleetShip**:
  - `foe` (entity id, -1 none), `provokedBy`, the spread arrays; never saved (she isn't).
  - naturalTick: lookForFoe every LOOK_EVERY ticks (keep her foe while afloat, within LOSE and hostile or the one that provoked her;
    else the nearest hostile ship within SIGHT); foeShip(level); provoke(Entity) (FleetShot.burst calls it with the ship that fired).
  - autopilot: with a foe, SeaBattle's course and sails (clearAhead and the TURNS still win over it); her ordinary course resumes after.
  - guns(): unmanned guns on a natural ship with a foe go to layOn: the muzzle's world point (GunAim.muzzle, the gun as laid), the foe's
    hull side (her frame y + deckY/2, 0.5..1.5) led by the foes' relative way (frame - before) over the flight, elevation, local
    direction, bears() and the pitch limits checked, slewed at SLEW with the spread, fired when laid within LAID and reloaded:
    volley(level, g, every muzzle, null), reload SeaBattle.RELOAD.
  - fire(gunner, g) now ends in volley(level, g, firing, gunner) (the shot loop split out; ConquerorAura only with a gunner).
- **server/SeaShipsServer.hostile(ship, other)**: both natural: opposite sides. A player's ship: its owner online, within 32 blocks of
  it, not creative or spectator; a Marine ship takes it if the owner is wanted where they are (WantedServer.hunted) or a pirate
  (ProfileServer faction); a pirate ship if the owner is a Marine. Unset-side players only by provoking.
- **FleetShot.burst**: hitShip.provoke(the firing ship).

### 1b. Proofs

No new Minecraft names (PieceVerify: every reference proven; srg-shapes and forge-patches unchanged).

## 2. Defects I named and left

- Crews only fight within reach: ships fighting at range keep them apart (boarding is the Navy combat's: next-ai-5.2.7.md section 3).
- Two broadside ships in a running fight can sail far together (they break off past LOSE, turn from land as always).
- Fruits, swords and Haki don't hurt ships yet (item 5).
- next-ai-5.3.8.md section 2 stands.

## 3. NEXT: ITEM 5, SEA COMBAT (then the rest of the list)

The owner: "proper sea combat using Haki as well, and devil fruits, as in counting devil fruits, and sword moves like that cut and
shit should deal damage to the ship, but obviously reduced. Conqueror's Haki should also deal some damage to the ship."
What hurts a ship now: cannonballs (FleetShot, 40) and explosions (FleetServer.exploded on ExplosionEvent.Detonate:
EXPLOSION_DAMAGE 10 x radius, falling off; FleetShots are skipped there). FleetShip.m_6469_ returns false, and most moves gather their
targets as LivingEntity (63 queries over the server package, plus the original jar's own fruits), so ships are never in them.
Survey before building: the shared helpers (StyleCombat.arc/line/land, SwordServer's hits, HakiSlashes, GunShots, ConquerorRelease,
UoMoves.explode, MaguMoves.damage, each fruit's Moves class) and the original jar's fruits (PiecePatch). A plan that fits: one
server/ShipStrikes helper ("a blow of this size here, from this player": the ships whose hull it meets take a reduced share, never her
own ship while she is aboard) called where each family of moves lands its blow; the Conqueror's release (ConquerorRelease) as a ring
round the user. THE FLEET BAR applies.

### 3a. My survey of the moves (started, nothing written yet)

Most fruits don't search for bodies themselves: they go through a few shared target-finders. Hooking ships into these (or next to
their damaging callers) covers most moves with few edits. Counts are call sites in src/main/java:
- `PikaMoves.foes(player, centre, radius)`: 54 callers (Pika, Gura, Magu, Mochi and more): a sphere round a point.
- `ItoMoves.foes(owner, centre, radius)`: 30 callers (Ito, Mochi and more); `ItoMoves.ahead(player, reach, arc)`: 5.
- `MaguMoves.along(player, a, b, reach)`: a capsule from a to b (29 `along(` calls over the package).
- `UoMoves.explode(user, level, at, dir, radius, damage, fire, knock)`: 21 callers; it carries the centre, radius AND the damage, the
  best single hook. UoMoves' beam tick (Beam.tick) is a line.
- `GuraMoves.shock(...)` (6), `PhoenixMoves.blast`, `SupaMoves.ahead`, `IronFist.ahead`, `SoruMoves.targets`,
  `ItsuMoves.swarmTargets`, `PikaMoves.crossed`, `SwordServer.crossed` and `SwordServer.strike`, `HakiSlashes` (a moving slash),
  `GunShots.strike` (a ball's path), `StyleCombat.arc/line/land` (the fighting styles), `ConquerorRelease.struck/taken/hurt`.
- The damage helpers per family: `PikaMoves.hit(player, body, damage, thrown, heavy)`, `MaguMoves.hurt(player, body, damage)`,
  GuraMoves' 4 direct hurts, `SwordServer.strike(user, target, damage, ...)`.
- CAUTION: not every `foes()` query is a blow. Some are homing, pulling or "anyone near?" checks, some run every tick over a lingering
  area. Hooking a finder blindly would hurt ships with non-damaging moves, or every tick. Either add the ship strike at the damaging
  call sites (with the move's real damage), or hook the finders and give the non-damaging callers a quiet variant. Review each site.
- The plan: server/ShipStrikes with sphere(user, centre, radius, damage), capsule(user, a, b, radius, damage) and ring(user, radius,
  damage). The ships whose hull meets the shape (FleetShip's hull test, as FleetShot.hits uses) take a reduced share (about half the
  move's damage, never more than a cannonball's 40 per blow unless it's an ultimate), at most one blow per (user, ship) every ~10
  ticks. Never the user's own ship, nor the ship they stand on. A natural ship is provoked (FleetShip.provoke, in the patch). Cover the
  original jar's own fruits too (PiecePatch: Gear, Pika).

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

1. (5.3.9) Sea ships: hunt the ships of players on the other side, or only fight back when shot at? Default: hunt.
2. (5.3.8) Sea ships: how often? Default: a 40% chance every 30 seconds at sea, at most 2 within 192 blocks.
3. (5.3.8) Should the Marines' flags vary (a division number, a field), or stay the Navy's one emblem? Default: one emblem.
4. (5.3.7) Block Homies: sneak + right-click on a block with Napoleon, the right gesture? Default: yes.
5. (5.3.7) Should a Block Homie's soul come back to the bar when it turns back into its block? Default: no, it is spent.
6. (5.3.7) Zeus: the sword's idle over the ride pose, is that what the owner meant? Default: yes.
7. (5.3.3) Napoleon's reach (about 1.93) is longer than Yoru's (1.55), because his blade is so much longer. Keep it, or cap it at
   Yoru's? Default: keep it.
8. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
9. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
10. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
11. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
12. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
13. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back, anvils, enchanting tables and smithing tables included
    (the crafting table is allowed, for the dye). Allow any of those? Default: none.
14. The jar's size (next-ai-5.3.2.md section 3b): the offered savings. Default: nothing changed until the owner says.
15. Ikoku Sovereignty (and Maser Cannon) with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.
16. Maser Cannon's 45 seconds of cooldown and 3 souls: right for an ultimate? Default: keep.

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
  5.3.8 the flag test found the Marine flags are one emblem (by design: asked); in 5.3.9 the duel test found the cutter's first bow
  runs touching a big hull, and her bow seldom on her foe (both fixed: section 1a).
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
