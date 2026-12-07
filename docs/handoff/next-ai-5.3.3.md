# HexPiece: handoff after 5.3.3 (the owner's Soul-Soul fixes), then CONQUEST OF THE SEA (5.3.4), then the rest of the fruit, then THE SEA EXPLORATION (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.3 is pushed with its release notes. Check its runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
- docs/handoff/next-ai-5.3.2.md: Napoleon as released in 5.3.2 (section 1), Conquest of the Sea (section 3, the owner verbatim, the gif,
  the plan), the jar's size (section 3b). Still true, except what section 1 below changes.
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

**THE WAKE-UPS (the owner, 2026-12-07; this replaces 5.3.2's "no more wake-ups"):**
- One is set for 2026-12-07 07:25 Lisbon (a one-shot scheduled task into the session, trig_01HNSBYZn6VGs1TYPhw831vN).
- Each wake-up's FIRST act: schedule the next one 5 hours 5 minutes later (send_later, delay_minutes 305, initiation human_schedule,
  the same message), then carry on with the work.
- On and on until the whole list is done, ready and shipped (the owner: "Don't stop until the whole mod, that everything that I asked
  in the to-do list is done, ready, and shipped").
- If you are a new session, the old session's wake-ups land in the old session, not yours: set your own chain the same way.

**THE ORDER, FROM HERE:**
1. **Check 5.3.3's runs are green** ("Build HexPiece" and "Release HexPiece"). If not, fix that first.
2. **Conquest of the Sea** (next-ai-5.3.2.md section 3), as 5.3.4: Napoleon's right click with the Conqueror's Haki AND Ryou on.
   - The owner's let-go sound: input/soru/conquest-release.mp3.
   - The reference gif: input/soru/one-piece-hakai-kaido-big-mom.zip.
   - The owner: "everything is fixed about this fruit, including the right click of the conquest of the sea".
3. **The rest of the Soul-Soul fruit, one version each:**
   - C Ikoku Sovereignty;
   - M Maser Cannon (3 souls; the key M already reaches the server as ability 41, SoruKit.M_SLOT);
   - the soul-infused Block Homies (the spec file).
4. **THE SEA EXPLORATION** (docs/handoff/sea-exploration-brief.md), in its order:
   - natural pirate and marine ships, randomised ships and flags, the biggest the rarest;
   - never rideable by any player;
   - despawning only when every player is far (player-owned ships never);
   - pirates fight marines;
   - sea combat (Haki, every fruit's moves, sword moves, the Conqueror's Haki: reduced damage to ships);
   - repairing;
   - crates from sunk ships and the crate spear;
   - the treasure maps and their tiers;
   - **THE RULE THAT CANNOT PASS: ONE OF EACH DEVIL FRUIT PER WORLD.**
5. **Then:**
   - THE NAVY COMBAT (next-ai-5.2.7.md section 3; much of it overlaps item 4: merge them, don't build twice);
   - the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch);
   - the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch);
   - crews (docs/handoff/crews-wip-5.1.4.patch);
   - the waiting questions (section 6).
6. **FINALLY, THE FULL REVIEW** (the owner: "review the mod step by step, check that it's as optimized as can be ... compatible with
   multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that
   is not needed anymore").

**FIRST PERSON IS CANCELLED** (the owner, 2026-12-07: "We're not doing first persons anymore"). Do not build first-person hand moves
for Napoleon's X or for new moves unless the owner asks again. POINT ONE's "a first-person hand move per move" is suspended by this.
The existing first-person work of older fruits stays as it is.

**THE OWNER'S WORDS FOR 5.3.3, VERBATIM** (from their test of 5.3.2):
- "Heavenly Feuer Blitz ... It's not working ... I can't get it to work"
- The worn hat: "around the head and not on top of it" (a screenshot with the head's sides circled in red)
- "when you activate [Haki], the fucking hat turns black, or like coated with [Haki]. That should not happen"
- "it's very small. Like it shrinks instead of like keeping the size or increasing ... It is a very, very big blade"
- "The swings should be like slow, even in [Haki] mode, because it's a big sword"
- "When you start holding it, it flashes forward for some reason ... when you pull out Napoleon from your head. Just one frame"
- "We're not doing first persons anymore"
- Thundercloud Rider: "in the B mode ... he doesn't do anything while he's flying in this mode ... a tap right click turns him into the
  dark variant, and he starts shooting lightning everywhere, not repeatedly, just occasionally, from place to place. If it hits
  someone, it does damage ... Something simple ... it lasts about 15 seconds and goes on cooldown"
- "the player even in survival keeps flying ... instead of ... just dropping to the floor"
- The homies "are very rarely attacking entities ... that are openly attacking the user. This has to be corrected. They should be
  protecting the user"
- "If the user is holding Napoleon or another sword that takes priority in the M2"
- "if the user is stealing someone's soul ... the buddies should never attack that entity"

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.3.0 | B Thundercloud Rider | green |
| 5.3.1 | N Heavenly Feuer Blitz (2 souls) | green |
| 5.3.2 | X Napoleon | green |
| 5.3.3 | the owner's Soul-Soul fixes (section 1) | pushed: check |

## 1. 5.3.3 AS RELEASED

**N works.** `SoruKit.pressed(ability)` maps a key's ability number to its move: N arrives as 40 (`SoruKit.N_SLOT`), M as 41
(`M_SLOT`), every other key by its quick slot. Until 5.3.2, N was compared with `BLITZ.slot()`, which is -1, so N never started
anything. server/SoruMoves uses `pressed`.

**The worn hat round the head** (soru/NapoleonRules, soru/SoruArt, client/sword/NapoleonDraw):
- `WORN_SINK = 4.5` px: the brims come down that far past the head's top.
- `conform(p)`: every point of the worn hat within `FIT_REACH` (1.6 px) of the head box is eased out to at least `FIT_CLEAR` (0.45 px)
  by a smooth curve, so nothing folds.
- The crown's lining: a cap of the crown's own darkest dyed cloth just over the head's top, its four sides down to `LINING_FOOT`, so
  looking up into the hat never shows a hole. Drawn in `SoruArt.lining`.
- `fit` (Pose field) eases the conform and the lining off as he is lifted in the X (1 worn, 0 off) and back on as he is set there.
- Judged: front, side, three-quarters, back, above, head pitched 0 to 50. No skin through him, the eyes clear.

**No Haki black on the hat.** client/sword/NapoleonItemRenderer uses the plain buffers for the hat, the lift and the turn. Only the
blade form takes the coat.

**The big blade, no shrink.** `SWORD_SCALE = WORN_SCALE / GUARD`, `HAT_SCALE = SWORD_SCALE * GUARD` (= WORN_SCALE): he is the worn hat's
size at the guard, never drawn in. TIP is about 50.2.
- Katana.NAPOLEON's own reach: 0.6 → 0.0. His reach is about 1.93 now, which is longer than Yoru's 1.55 (SwordTests pins Napoleon's reach
  between Yoru's and 2.2). This is question 1 for the owner.

**Slow swings with Haki.** `SwordAnims.paced(katana)` is false for Napoleon:
- `SwordServer.fastMace` (Kaido's club's fast Haki swing) only when `paced`;
- the cock-back always applies for Napoleon;
- client/sword/SwordClient never plays the Haki clips for him.

**His own clips** (tools/napoleon_clips.py, NEW; the client swaps `_mace` for `_napoleon` when the clip exists:
`SwordClient.napoleon(name, katana)`):
- **Why:** at the worn size, his guard sat 2.6 to 3.7 px in the head through the whole Kanabo stance.
- **The tool:** each of the 17 Kanabo clips he plays, copied with the right arm's pitch, yaw, roll and bend and the rightItem wrist eased
  (Nelder-Mead simplex, its own; there is no scipy), as little as keeps him `FIT` px off the head and the body.
  - It also keeps every pose inside build.py's sword pose check (sword_anims.clearance: arm_strain within 8 degrees, the arm through
    the body within 0.4 px, no fist in the head or face).
  - Then it is checked every quarter tick, with keys added where a moment between keys still fails.
  - A stance keyed every tick (idle, guard: more than `STEADY_KEYS` keys) is eased by ONE offset for the whole clip (`steady`). Solving
    tick by tick made the arm tremble up to 3 degrees a tick, and the loops did not close.
- **Result:** the stances never touch. The swings graze 1 to 2.3 px for at most 1.75 ticks at their fastest moment (the Kanabo's own
  clips at his size: up to 3.8 px, for up to 13 ticks). All 17 pass the sword pose check's natural-pose rules.
- **Regenerate:** `python3 tools/napoleon_clips.py --classes <compile of src/main/java> [sword_kesa_mace ...]`. Slow: about 2 to 15
  minutes a clip. Run them in parallel.
- **Not checked by build.py:** the sword pose check only covers sword_anims.MOVES. check_animations' anim.lint does cover these clips.
  If you change one, audit it: `python3 tools/napoleon_clips.py --classes <dir> --audit [names]`. It runs sword_anims.clearance's
  natural-pose rules on his clip, at the Kanabo's slow pace (MACE_SLOW: his cuts are read at half speed, like the Kanabo's), and
  measures the clearance every quarter tick, next to the Kanabo's own.
- **The face rule is continuous** (`fist_in`: how deep the fist is in the head or before the face). A flat penalty left the solver stuck
  with the fist before the face.
- **The X ends on the idle.** soru_napoleon's last beat (54) is sword_idle_napoleon's first frame (`soru_anims.napoleon_idle()`).
  SoruTests checks it.

**No one-frame flash at the X's end** (server/NapoleonServer `handOver`):
- At DEPLOY_TICKS the blade form is set and the Kanabo stance starts under the X.
- The X's clip holds `CLIP_HOLD` (10) ticks more and is cleared `HANDOVER` (4) ticks later with a `HANDOVER_FADE` (3) fade.
- It is cleared early if a cut starts or the blade leaves the hand.
- The wrist is read from the WHOLE animation stack (`SwordLayer.whole(player)`: PlayerAnimationAccess.getPlayerAnimLayer, every layer
  blended as the model is posed), not one layer.

**The slash, a crescent** (sword/CrescentCut NEW, pure, drawn by client/sword/SwordFx.drawCuts in AFTER_PARTICLES, debugQuads,
sorted):
- 5.3.2's 34 streak sprites, rendered for the first time (Photon billboards: always upright on screen), were a soft white bar. Now:
  a sickle of light across the body, from high on the striker's right to low on their left.
  - It sags like a swung point and wraps round the body (FRONT, WRAP), thickest in the middle, tapering to points.
  - Bands: an outer fringe, a hot edge, the core, a body fading inward.
  - Drawn tip to tip in SWEEP 2 ticks, held to HOLD 3, faded by LIFE 9.
- The server sends the body's height in S2CSwordFx's dy (`body.m_20206_()`), so the cut scales with the body.
- With Haki: a black blade with the Haki colour (lifted halfway to white) on its edge.
- Preview: `python3 tools/crescent_preview.py --classes <compile> out.png [colourHex]` (tools/preview/CrescentDump.java). Judged from the
  striker's eye, the side and three-quarters over its life.

**B: Zeus's storm while ridden** (SoruKit.RIDE_STORM, SoruMoves.rideStorm, stormTick, stormBolt, stormEnd; SoruRules STORM_*):
- A tap of right click while riding: Zeus goes into his dark variant (`rage`) for 300 ticks.
- A bolt every 14 to 30 ticks: 70% at a seen foe within 16 blocks (6 damage, ×1.25 with Armament), else the ground 4 to 12 blocks away.
  ItoMoves.lightning gives POINT ONE.
- It cools 400 ticks once over or once the ride ends. SoruSounds.STORM_ON (trident thunder, pitch 1.25) with a subtitle.
- client/soru/SoruFx draws the bolt from where Zeus is drawn, keeping his ride size.

**The flight back** (server/FlightBack NEW; used by SoruMoves' ride, PhoenixServer, ItsuServer, DragonServer):
- Only a survival player's own flight (another mod's) is remembered.
- Creative and spectator keep theirs by game mode.
- Everyone else stops flying and loses the flight.

**The homies defend** (SoruMoves.attacked, threat, State.threats; SoruRules DEFEND_EVERY 10, THREAT_MEMORY 200, THREATS_MOST 16):
- Whoever attacks the player is remembered for 10 s and weighed at once.
- A homie lunges at the nearest seen threat first.
- `taking(s, body)`: the Soul Pocus target is never attacked by a homie or by Zeus's bolts.

**Swords first.** `SoruMoves.weaponFirst(player)`: holding any sword (Napoleon included), the right click is the sword's. Neither the
barrage nor the ride storm starts.

## 2. Defects I named and left

- Napoleon's swings: 1 to 2.3 px of grazing for at most 1.75 ticks at the fastest moments (section 1). Measure with the audit in
  tools/napoleon_clips.py (`bad`, `Guard.into`) before trying to do better.
- 5.3.2's leftovers in the X (next-ai-5.3.2.md section 1, "Defects I named and left"): the regrip's blade tip, N_SWING, the tilt
  during the look. Still there; the owner did not raise them.
- KEPT (Napoleon kept through death) is in memory: a server restart between death and respawn loses him, and the next X makes a new
  one.

## 3. CONQUEST OF THE SEA: see next-ai-5.3.2.md section 3 (the owner verbatim, the gif, the plan). Nothing built yet.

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
