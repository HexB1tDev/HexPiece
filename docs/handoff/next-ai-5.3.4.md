# HexPiece: handoff after 5.3.4 (Conquest of the Sea), then the rest of the Soul-Soul fruit, then THE SEA EXPLORATION (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.4 is pushed with its release notes. Check its runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
- docs/handoff/next-ai-5.3.3.md: 5.3.3 as released (section 1: N, the worn hat, the Haki coat, Napoleon's size and his own clips, the
  flash, the crescent slash, Zeus's storm, FlightBack, the homies defending, swords first) and its defects (section 2).
- docs/handoff/next-ai-5.3.2.md: Napoleon as released in 5.3.2 (section 1), Conquest of the Sea as the owner asked it (section 3), the
  jar's size (section 3b).
- docs/handoff/sea-exploration-brief.md: THE OWNER'S SEA EXPLORATION LIST, VERBATIM, item by item, and the final review.
- docs/handoff/soru-spec-5.2.8.md: the owner's Soul-Soul spec, verbatim (C, M and the Block Homies are in it).
- docs/handoff/next-ai-5.2.7.md: section 1 the Soru fruit's base, section 3 THE NAVY COMBAT, section 8 the fruit's tools, section 9
  THE PERSONALITY.
- docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md, before any ship work.
- docs/handoff/next-ai-4.4.9.md section 5: building and proving names.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** The owner wants every AI after me to talk exactly like this (in chat only; the docs
stay plain English).

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS (the owner, 2026-12-07):**
- The first fired at 2026-12-07 07:25 Lisbon. The next is set for 12:31 Lisbon the same day (trig_0147KbBhqa3mhHZiLzDBBpBN, a one-shot
  scheduled task into this session).
- Each wake-up's FIRST act: schedule the next one 5 hours 5 minutes later (send_later, delay_minutes 305, initiation human_schedule,
  the same message word for word), then report where things stand, then carry on with the work.
- On and on until the whole list is done, ready and shipped (the owner: "Don't stop until the whole mod, that everything that I asked
  in the to-do list is done, ready, and shipped").
- If you are a new session, the old session's wake-ups land in the old session, not yours: set your own chain the same way.

**THE ORDER, FROM HERE:**
1. **Check 5.3.4's runs are green** ("Build HexPiece" and "Release HexPiece"). If not, fix that first.
2. **The rest of the Soul-Soul fruit, one version each** (docs/handoff/soru-spec-5.2.8.md):
   - C Ikoku Sovereignty;
   - M Maser Cannon (3 souls; the key M already reaches the server as ability 41, SoruKit.M_SLOT);
   - the soul-infused Block Homies.
3. **THE SEA EXPLORATION** (docs/handoff/sea-exploration-brief.md), in its order:
   - natural pirate and marine ships, randomised ships and flags, the biggest the rarest;
   - never rideable by any player;
   - despawning only when every player is far (player-owned ships never);
   - pirates fight marines;
   - sea combat (Haki, every fruit's moves, sword moves, the Conqueror's Haki: reduced damage to ships);
   - repairing;
   - crates from sunk ships and the crate spear;
   - the treasure maps and their tiers;
   - **THE RULE THAT CANNOT PASS: ONE OF EACH DEVIL FRUIT PER WORLD.**
4. **Then:**
   - THE NAVY COMBAT (next-ai-5.2.7.md section 3; much of it overlaps item 3: merge them, don't build twice);
   - the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch);
   - the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch);
   - crews (docs/handoff/crews-wip-5.1.4.patch);
   - the waiting questions (section 6).
5. **FINALLY, THE FULL REVIEW** (the owner: "review the mod step by step, check that it's as optimized as can be ... compatible with
   multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that
   is not needed anymore").

**FIRST PERSON IS CANCELLED** (the owner, 2026-12-07: "We're not doing first persons anymore"). Do not build first-person hand moves
for new moves unless the owner asks again. POINT ONE's "a first-person hand move per move" is suspended by this.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.3.0 | B Thundercloud Rider | green |
| 5.3.1 | N Heavenly Feuer Blitz (2 souls) | green |
| 5.3.2 | X Napoleon | green |
| 5.3.3 | the owner's Soul-Soul fixes (next-ai-5.3.3.md section 1) | green |
| 5.3.4 | Conquest of the Sea (section 1) | pushed: check |

## 1. 5.3.4 AS RELEASED: CONQUEST OF THE SEA

The owner (verbatim in next-ai-5.3.2.md section 3): "the right click of Napoleon upon unlocking Conqueror's Haki and Rio should become
Conquest of the Sea ... a horizontal tornado, like that pushes and drags everything along with it and explodes at the end, like a really
thick, like mass of energy with lightning of the conquerors like crackling all along it. It's a slow move that is a huge blast, causes
knockback and just an explosion at the end. But it's full of colors and it's really beautiful."

**When.** `SwordServer.release`: Napoleon let go with Armament Haki paid for (the Haki slash's cost), Ryou on and the Conqueror's Haki
awakened (`ConquerorAura.awakened`) sets `State.conquest`. Its cooldown is the Haki slash's (30 s). Without all three, the right click
stays 5.3.2's Thunder Bagua dash and crescent slash.

**The swing** (`SwordAnims.CONQUEST` = 900, past every move's number; the clip `sword_conquest`, 34 ticks = `ConquestRules.SWING`):
- From Thunder Bagua's held charge: the blade drawn back and up in both hands as the power gathers (ticks 0 to 9).
- One great horizontal swing round from behind through the front at belly height, the left hand flung out (ticks 9 to 12).
- The tornado leaves the blade at tick 12 (`LAUNCH`); held out, then home to his stance by 34.
- Written by tools/conquest_clip.py with sword_anims.py's solver for the Kanabo, then fitted for Napoleon's great guard by
  napoleon_clips.make (now with `out`/`note` for a clip fitted in place). Audit: 0 unnatural, his guard grazes 0.7 px for a quarter
  tick. No head, no legs (SoruTests checks).
- The server plants the feet through tick 18 (`ConquestServer.swing`). The sword's `tickRelease` hands every tick to it.

**The let-go sound:** the owner's recording (input/soru/conquest-release.mp3) through tools/owner_sounds.py (`ELSEWHERE` reads owner
files kept outside input/sounds by their path from input/): `conquest_release`, 0 to 5.6 s, a 1.6 s fade, levelled as BLAST (it needed
+0.8 dB). The event `piece.napoleon.conquest` (OwnerSounds.CONQUEST, its json volume 0.25, sent at 4.0 like Thunder Bagua, heard to 96
blocks), with a subtitle. It plays at the let-go (tick 0) and is the moment's one sound.

**The tornado** (server/ConquestServer.Tornado, a UoMoves.Live; numbers in soru/ConquestRules, pure):
- Born `AHEAD` 2.5 blocks ahead of the player, `height(radius)` over the feet, rolling along the flat look at `SPEED` 0.35 blocks a tick
  for `LIFE` 90 ticks (31.5 blocks).
- Radius 2.6 to 4.0 with the hold; its body `LENGTH` 2.6 radii behind the head, wide at the head, narrowing to the tail (the same
  envelope the mesh draws).
- A block with a body a third of a radius ahead of its middle (or an unloaded chunk) stops it: it grinds there `GRIND` 10 ticks, then
  bursts.
- **The drag:** every foe (FruitUtil.foe) in its body is pulled to a ring inside it (`PULL`), spun round its axis (`SPIN`), carried along
  (`CARRY` times its speed; not once it is stopped), never faster than 1.4 blocks a tick, its fall forgiven; hurt 3 to 6 every 10 ticks
  (times the blade's edge and the mastery), staggered by entity id.
- **The burst:** UoMoves.explode (radius 5 to 8, 18 to 40 at the middle times the edge and the mastery, knock 2.2 to 3.4). It throws the
  Conqueror's lightning out of the explosion (ConquerorAura.exploded: POINT ONE). Then a burst of the release's bolts and bolts up into
  the sky; those it carried but the blast missed are flung on along its way; a crater on the ground under it (Craters: grown back after
  30 s, mobGriefing and PieceConfig.TERRAIN obeyed); the quake; the owner's explosion (UoSounds.BLAST, pitched 0.8).
- Its owner dead, gone or in another world: it ends without a burst (CONQUEST_END).

**The messages:** S2CUoFx kind `SoruMoves.CONQUEST` (526): CONQUEST_GO (the head, the way, the radius, the life), CONQUEST_STOP (where a
wall stopped it), CONQUEST_BLAST (where, its radius), CONQUEST_END. SoruFx.accept hands them to client/soru/ConquestFx.

**What every client draws** (client/soru/ConquestFx, its own tick and AFTER_PARTICLES stage, debugQuads, the game sorts the quads):
- The tornado (soru/ConquestMesh.vortex) from the head the server named, rolling at the same pace on the client's own clock, grown out
  of the blade over 5 ticks, stopped where the server says, faded into its burst over `FADE` 6 ticks. The gif's colours:
  - a red heart glowing in the head;
  - twisted red and magenta stripes, then green and black ones, spiralling round and down it, each band its own spin;
  - the front a dome of the gif's rings head on;
  - the magenta-purple haze round its length, lit at its outline;
  - white wind streaks racing round it.
- The Conqueror's lightning crackling along it every 3 ticks: one or two of the release's bolts (ConquerorStorm.between: the ONE look)
  from a point on its body to another further down, round the other side, in the thrower's will's colour (RyouColors by id, so it is
  right even when the thrower is out of sight), silent.
- The burst (ConquestMesh.blast): a white flash, the fire flung out and cooling, the gif's colour rings racing out flat (the haze, black,
  green, magenta, bold), then smoke rolling up. Rings standing up were tried and read as a wire globe: left out.

**Judged off-game** (tools/conquest_preview.py, four views; tools/napoleon_preview.py for the swing) against the gif's frames
(input/soru/one-piece-hakai-kaido-big-mom.zip). Head on it reads as the gif: the haze, a black ring, a green ring, magenta, the red
heart.

**Tests:** SoruTests.conquest: the rules (the swing lets it go inside itself, 25 to 35 blocks, slow, stops at the wall, a longer hold is
bigger and harder, clamped), the mesh drawn from the head back along its length, faded to nothing, the burst drawn and over, Napoleon
plays sword_conquest for its length with no head or leg keyed, the owner's recording registered and played.

## 2. Defects I named and left

- **Conquest's held pose** after the swing rises about 30 degrees up and to the left: the solver can't hold a blade that size level
  that far out in one hand (it misses its target by 27 to 32 degrees). It reads as the swing's momentum carrying up. The let-go itself
  (tick 12) is level.
- **The tornado only stops when its middle meets a block**, so it rolls through walls lower than its middle (about 2.2 to 2.6 blocks
  up). Its lower half is drawn through the ground and low walls (no clipping of a mesh against blocks).
- **The client reckons the head on its own clock**, a few ticks off the server's with latency; when a wall stops it, the head may pull
  back by about a block.
- **The lightning crackling along it** was not rendered off-game on the tornado: it is the release's bolt (ConquerorStorm.between), as
  Zeus's bolts, already judged.
- **The burst's fire** is FireMesh's puffs (the house style, as UoFire's bombs): at this size they read as big crumpled blobs.
- 5.3.3's defects stand (next-ai-5.3.3.md section 2): Napoleon's swings graze 1 to 2.3 px for at most 1.75 ticks; the X's small
  leftovers; KEPT in memory.

## 3. NEXT: C IKOKU SOVEREIGNTY (docs/handoff/soru-spec-5.2.8.md, the owner verbatim). Then M Maser Cannon, then the Block Homies.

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
remember that"). From 5.3.3, he is always slow ("because it's a big sword"), and he is never droppable or storable.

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

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

1. (5.3.3) Napoleon's reach (about 1.93) is now longer than Yoru's (1.55), because his blade is so much longer. Keep it, or cap it at
   Yoru's? Default: keep it.
2. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
3. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
4. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
5. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
6. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
7. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back, anvils, enchanting tables and smithing tables included
   (the crafting table is allowed, for the dye). Allow any of those? Default: none.
8. The jar's size (next-ai-5.3.2.md section 3b): the offered savings. Default: nothing changed until the owner says.

## 7. The rules that matter most

- Answer in English; do exactly what the owner asks, nothing unasked. Never claim in-game testing.
- Render and judge every animation, effect, model and menu yourself, and NAME EVERY DEFECT before calling it done:
  - tools/napoleon_preview.py for Napoleon (`blade --clip <name>` for any of his clips);
  - tools/crescent_preview.py for the slash;
  - tools/conquest_preview.py for Conquest of the Sea's tornado and burst (`--classes <dir> out.png vortex|blast radius ages`);
  - tools/conquest_clip.py writes and fits Conquest's swing (then `napoleon_preview.py out.png blade <ticks> --clip sword_conquest`);
  - tools/preview FxPreview with SoruShots for the homies;
  - tools/anim_preview.py for clips;
  - UiPreview for menus and bars.
- Run the mod's own checks on anything a check doesn't cover yet. In 5.3.3 the sword pose audit found 10 of Napoleon's first solved clips
  past a natural wrist or with the fist before the face, and the idle trembling; build.py would have passed them all.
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
  tools/forge_patches.py).
- The quick compile: `javac -encoding UTF-8 -proc:none -Xlint:all -Xlint:-options -Xlint:-classfile -Xlint:-serial
  -Xlint:-processing -Werror --release 17 -cp build/base.jar:build/stubs -d <dir> $(find src/main/java -name "*.java")`. Compile the
  tests into another directory with `-cp <dir>:build/base.jar:build/stubs`. Run a suite with `java -ea -cp
  <tests>:<dir>:src/main/resources:build/base.jar:build/stubs:build/hexpiece-<version>.jar com.hexhaki.piece.SoruTests`.
- The full `python3 build.py` takes about 15 to 20 minutes.
