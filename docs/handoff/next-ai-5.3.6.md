# HexPiece: handoff after 5.3.6 (M Maser Cannon), then the Block Homies, then THE SEA EXPLORATION (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.6 is pushed with its release notes. Check its runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
- docs/handoff/next-ai-5.3.5.md: 5.3.5 as released (section 1: C Ikoku Sovereignty, the ghost Napoleon in the hand) and its defects
  (section 2).
- docs/handoff/next-ai-5.3.4.md: 5.3.4 as released (section 1: Conquest of the Sea) and its defects (section 2).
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
1. **Check 5.3.6's runs are green** ("Build HexPiece" and "Release HexPiece"). If not, fix that first.
2. **The last of the Soul-Soul fruit** (docs/handoff/soru-spec-5.2.8.md): the soul-infused Block Homies.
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
| 5.3.4 | Conquest of the Sea (next-ai-5.3.4.md section 1) | green |
| 5.3.5 | C Ikoku Sovereignty (next-ai-5.3.5.md section 1) | green |
| 5.3.6 | M Maser Cannon (section 1) | pushed: check |

## 1. 5.3.6 AS RELEASED: M MASER CANNON

The owner's spec (docs/handoff/soru-spec-5.2.8.md): "Ultimate ability combining all three special Homies. Napoleon transforms into his
weapon form. Prometheus switches to his aggressive attack model and surrounds Napoleon's blade with intense animated flames. Zeus switches
to his black thundercloud attack model and surrounds the blade with violent deep-purple lightning ... After a brief charging period, the
player releases an enormous concentrated beam of combined elemental energy. Dense, powerful central beam. Fire spiraling around the beam.
Deep-purple lightning wrapping around and branching from the beam. Extremely high damage. Long attack range. Pierces multiple enemies.
Powerful impact explosion. Consumes three stored souls. Long cooldown. Player animation: Hold Napoleon forward with both hands during
charging and firing. After execution, Prometheus and Zeus immediately return to their normal models and positions. Napoleon returns to
whichever form he was using before the ability was activated."

**The key:** `SoruKit.MASER` on "[M]" (ability 41, `SoruKit.M_SLOT`; SoruMoves.press hands it to `MaserServer.press`). Energy 50
(FruitEnergy, "soru_maser"), 3 souls (`MaserRules.SOULS`), cooldown `MaserRules.COOL` 900 ticks (45 s).

**When it starts** (server/MaserServer.press): as Ikoku Sovereignty (next-ai-5.3.5.md section 1), and the homies must be out
(`SoruMoves.free`). The souls are checked ("Maser Cannon needs 3 souls (you have n)"), then the energy, then the souls are paid.

**Napoleon:** exactly Ikoku's ghost (no item ever moves). `MASER_START` (S2CUoFx kind `SoruMoves.MASER` 528) makes the same ghost in
client/soru/IkokuFx with `maser` set (`IkokuFx.start`, `stop`, `maser`). `NapoleonDraw.ikoku` takes a `maser` flag and runs
soru/MaserRules' timeline: Ikoku's own steps held at the slash (`MaserRules.shift`) until `BACK` 72, then his blade in (72 to 76) and
him back (76 to `END` 79). Already the blade: the move ends at `STANCE_END` 76.

**The timeline** (ticks from the press):
- 0 to 6: into the hands, his blade out (Ikoku's FLY and OUT). Both homies enraged (`SoruMoves.rage`).
- To `GATHER` 8: Prometheus and Zeus fly beside the blade (client/soru/SoruFx.follow, `Pair.maserAt`, `MaserRules.homie`: 0.4 of
  the way along it, Prometheus 1.15 to its right, Zeus 1.15 to its left a little higher, bobbing; stiff springs).
- 8 to `CHARGE` 30: the charge (`MaserRules.charge` 0 to 1).
- 30 to 70 (`FIRE` 40): the beam pours. Feet planted until 70.
- 70: `MASER_DONE`: both homies calm, and SoruFx snaps them home at once (`SoruFx.maser(user, false)` sets `placed = false`).
- 72: the clip let go over `ARM_DOWN`, his sheathe sound. 79: back where he was.

**The blade held forward** (`MaserRules.blade`, from the eye along the BODY's facing `yBodyRot`): his guard `HILT_DOWN` 0.52 /
`HILT_AHEAD` 0.73 / `HILT_RIGHT` 0.25, his point `TIP_DOWN` 0.15 / `TIP_AHEAD` 3.49 / `TIP_RIGHT` -0.12. These were MEASURED off the
clip's still hold on the game's rig (napoleon_preview's chain: `sword_units(clip_pose("soru_maser", 45), 0, size(BLADE))` applied to
his guard (0, GUARD_Y, 0) and his point (0, 8.38, 0); the entity frame there is +x right, +y up, -z ahead, in blocks; his drawn
blade is 2.81 blocks, the player drawn at 15/16). If the clip changes, measure again. The beam leaves from his point; with his point
through a wall (the guard-to-point line hits a block), it strikes that wall at once.

**The beam** (MaserServer.pour, every tick from 30):
- Its aim follows the look by at most `TURN` 2.5 degrees a tick (`MaserRules.follow`).
- A ray from the point (`RANGE` 64) finds where it strikes; its front runs out `RUN` 9 blocks a tick (`MaserRules.front`).
- `MASER_BEAM` every other tick: the point, the way, where it strikes, how long since it left. Clients ease between the last two.
- Every `HURT_EVERY` 4 ticks: everyone within `REACH` 1.5 (plus half their width) of its line up to its front is hurt `HURT` 9 (1.25
  times coated) and set alight `BURN` 5 s. It pierces them all.
- The first strike: `UoMoves.explode` `IMPACT` 6.5, 50 damage, knock 2.6 (POINT ONE's lightning thrown out of it by explode itself),
  a crater (`Craters.open`) when it hit a block and terrain damage is on, a quake, `MASER_IMPACT`, the Dragon's blast sound.
- Then a `SPLASH` 3.2 blast (10 damage) every `SPLASH_EVERY` 8 ticks where it keeps striking.
- THE SOUND RULE: the Dragon's charge at the press, its beam at the let-go, its blast at the strike, his sheathe and "on" as in Ikoku.

**What clients draw** (client/soru/MaserFx; soru/MaserMesh, pure, debugQuads after the particles):
- The charge (`MaserMesh.charge`, from the drawn player's lerped eye and body facing): two chains of the Dragon's fire puffs wound
  round the blade streaming to the point, the white-violet heart growing at the point with its light, three rings closing in on it,
  sparks of heat drawn in.
- Zeus's lightning round the blade while it charges, round the beam while it pours, and out of each impact: ConquerorStorm.between
  bolts in deep purple (SoruFx.PURPLE) through HakiBolts.sparks (THE one lightning look), rebuilt to burn only 5 to 7 ticks
  (`MaserFx.brief`) so they flicker with the beam instead of hanging where it was. Round the beam: a coil of short bolts along a
  turning path (`MaserMesh.coil`) and a branch torn off it, every other tick.
- The beam (`MaserMesh.beam`): a narrow neck at the point (`neck`), a white-hot core (`CORE` 0.6), a violet sheath and a faint purple
  haze; two ribbons of the Dragon's fire wound round it (`PITCH` 3.4 blocks a turn) flowing out along it, small fire puffs riding them;
  four shock rings racing out; violet and orange light; where it strikes, the purple flaring and fire billowing.
- Each impact: UoFire.explosion and purple bolts bursting out of it.
- Judged with tools/maser_preview.py (`--classes <dir> out.png ages`, three views). The first beam was a pile of fat fire puffs hiding
  the spiral and the core; the puffs were made small and few, the ribbons wider and vivid, the sheaths thinner, the core thicker.

**The hold** (`soru_maser`, 76 ticks; tools/maser_clip.py), kept extremely simple (the owner's rule for player animations: "Holding
a static pose"): Ikoku's catch by the right shoulder; by 5, Napoleon held out level and low, braced at the hip as a cannon, his hat
standing as a shield before the body with his face ahead, the right fist on his handle, the left palm bracing under his brim; leaning
in as it charges; the beam's kick throws the fist back and the point up 19 degrees at 31; a still hold from 35 while it pours; the
Kanabo stance by 76. Fitted for his guard by napoleon_clips.make: deepest +0.78 px, the arm eased at most 46 degrees, no problems
left. No head, no legs. Rendered with napoleon_preview (`blade 8,31,45 --clip soru_maser`) and judged.

How it got there: fists dead centre put his guard in the chest and the left arm through the body (143 problems); at arm's length the
blade still pointed 30 degrees up, because a Minecraft wrist turns at most 55 degrees (sword_rig.solve_blade's wrist_limit) and a blade
leaves a hanging fist straight ahead, so a fist held high cannot level him. Low at the hip it can.

**Also:** `SoruMoves.ikoku` (the sword system's input gate) is true during Maser too. SoruMoves.forget sends `MASER_END`.

**Tests:** SoruTests.maser: on M; three souls; a long cooldown; the charge brief; Napoleon back only after the beam; his blade out in
the hands through it all, whatever he came from; from the head and back; the charge and strength curves; the range; the front stops
where it strikes; at least 40 damage a second; the slow aim the short way round; the blade forward under the eye; the homies either
side; the meshes drawn, not too heavy, nothing at no strength; the coil; the clip (no head or leg, as long as the stance, both hands).

## 2. Defects I named and left

- **The point is the server's reckoning** (`MaserRules.blade` along the body's facing), not the drawn model's: turning fast, the drawn
  point and the beam's start can be apart for a moment.
- **The body follows the look as Minecraft lets it**; the blade follows the body and the beam the look, so with the head turned far
  from the body the beam leaves the point at an angle.
- **The bolts are particles of HakiBolts** with its own cap (5000 alive); with the particle setting low, fewer are thrown.
- **The left hand braces under his brim, not on his handle:** his handle is too short for a second fist below that hat. The spec says
  "with both hands"; both hands are on him, one on the handle.
- 5.3.5's defects stand (next-ai-5.3.5.md section 2).

## 3. NEXT: THE SOUL-INFUSED BLOCK HOMIES (docs/handoff/soru-spec-5.2.8.md, the owner verbatim). Then THE SEA EXPLORATION.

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
9. Ikoku Sovereignty (and Maser Cannon) with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.
10. Maser Cannon's 45 seconds of cooldown and 3 souls: right for an ultimate? Default: keep.

## 7. The rules that matter most

- Answer in English; do exactly what the owner asks, nothing unasked. Never claim in-game testing.
- Render and judge every animation, effect, model and menu yourself, and NAME EVERY DEFECT before calling it done:
  - tools/napoleon_preview.py for Napoleon (`blade --clip <name>` for any of his clips);
  - tools/crescent_preview.py for the slash;
  - tools/conquest_preview.py for Conquest of the Sea's tornado and burst (`--classes <dir> out.png vortex|blast radius ages`);
  - tools/conquest_clip.py writes and fits Conquest's swing (then `napoleon_preview.py out.png blade <ticks> --clip sword_conquest`);
  - tools/ikoku_preview.py for Ikoku Sovereignty's shockwave (`--classes <dir> out.png fly|break ages`), tools/ikoku_clip.py for its
    swing (`--classes <dir>`, then `napoleon_preview.py out.png blade <ticks> --clip soru_ikoku`);
  - tools/maser_preview.py for Maser Cannon's charge and beam (`--classes <dir> out.png ages`), tools/maser_clip.py for its hold
    (`--classes <dir>`, about 5 minutes; then `napoleon_preview.py out.png blade <ticks> --clip soru_maser`);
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
