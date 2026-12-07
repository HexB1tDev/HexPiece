# HexPiece: handoff after 5.3.5 (C Ikoku Sovereignty), then the rest of the Soul-Soul fruit, then THE SEA EXPLORATION (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.5 is pushed with its release notes. Check its runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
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
1. **Check 5.3.5's runs are green** ("Build HexPiece" and "Release HexPiece"). If not, fix that first.
2. **The rest of the Soul-Soul fruit, one version each** (docs/handoff/soru-spec-5.2.8.md):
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
| 5.3.4 | Conquest of the Sea (next-ai-5.3.4.md section 1) | green |
| 5.3.5 | C Ikoku Sovereignty (section 1) | pushed: check |

## 1. 5.3.5 AS RELEASED: C IKOKU SOVEREIGNTY

The owner's spec (docs/handoff/soru-spec-5.2.8.md): "Napoleon transforms into his weapon form, and the player performs a powerful forward
slash, releasing an enormous travelling shockwave. Powerful ranged attack. Pierces multiple enemies. Concentrated, visually defined
shockwave. Strong wind pressure. Screen shake. Returns Napoleon to his previous state after execution. Player animation: Single powerful
horizontal weapon swing. Reuse an existing suitable Kanabo animation whenever possible. Prometheus and Zeus remain in their normal states."

**The key:** `SoruKit.IKOKU` on "[C]" (one of the original's quick slots, `move.slot()`; SoruMoves.press hands it to
`IkokuServer.press`). Energy 30 (FruitEnergy's table, "soru_ikoku"), cooldown `IkokuRules.COOL` 140 ticks.

**When it starts** (server/IkokuServer.press):
- The eater is alive, not a spectator, powers on, not in the sea, not riding.
- No Soul-Soul move under way, no ride, no X turn or hand-over (`NapoleonServer.turning`, new), the sword not mid-blow
  (`SwordServer.fighting`).
- Their live Napoleon is somewhere on them (`NapoleonServer.find`); if not: "Napoleon is not with you: press X to call him".
- If their hand holds another katana, it refuses ("Your hand holds another blade").

**Where he was** (`IkokuRules.FROM_*`):
- `FROM_HEAD`: worn, a hat;
- `FROM_PACK`: anywhere else;
- `FROM_HELD`: a hat in the main hand;
- `FROM_BLADE`: his blade in the main hand.

**THE ITEM NEVER MOVES (no dupes possible).** Every client draws him in the hand through the move and hides what is really there:
- S2CUoFx kind `SoruMoves.IKOKU` (527): `IKOKU_START` carries the dye (a.x), where he was (size) and the move's length (ticks).
- client/soru/IkokuFx keeps a ghost per player.
- client/sword/SwordLayer, first thing: while `IkokuFx.ghost` is on, it draws `NapoleonDraw.ikoku`. A katana carried elsewhere (hip,
  back, sheathed) is still drawn; a drawn one is not.
- `IkokuFx.hide` (RenderPlayerEvent.Pre, LOWEST) takes the drawn player's main-hand stack and, from the head, the worn Napoleon out of
  that player's client inventory for the one drawing. `show` (Post) puts them back. `restore` at every Pre and every client tick puts
  back anything left over, only into an empty slot.

**His timeline** (soru/IkokuRules, pure; ticks from the press):
- 0 to `FLY` 2: off the head into the hand (`inHand`, the X's own lift path: `NapoleonDraw.between`, the X's `transforming` generalised),
  or grown out of the fist from the pack (`appear`).
- `FLY` to `OUT` 6: the X's DEPLOY steps from his angry face (22) to the grip taken (40), sped up (`turnAge`). His snap plays at 3.
- His blade through the slash. `LAUNCH` 10: the shockwave leaves.
- `BACK` 17 to 21: the X again's steps (RETRACT 4 to 14), his blade in (his sheathe sound). The server lets the clip go at 17 over
  `ARM_DOWN` 6 ticks, so the arm comes down.
- 21 to `END` 24: he hops back onto the head (his "on" sound) or shrinks back into the fist.
- `FROM_BLADE`: the blade throughout; the move ends at `SWING` 26 and the clip hands over to the Kanabo stance under it.

**The swing** (`soru_ikoku`, 26 ticks; tools/ikoku_clip.py): Conquest of the Sea's poses, quicker (the owner's "reuse an existing Kanabo
animation"):
- the right fist up by the shoulder to catch him;
- drawn back behind the right shoulder in both hands (3 to 7);
- the great horizontal swing round through the front (9 to 10);
- held out pushing (12 to 16);
- the Kanabo stance by 26.

It was fitted for Napoleon's guard by napoleon_clips.make: deepest +0.68 px, the arm eased at most 39 degrees. No head, no legs. It
was rendered with napoleon_preview `blade ... --clip soru_ikoku` and judged.

**The shockwave** (IkokuServer.Wave, a UoMoves.Live):
- Born 1.8 blocks ahead at chest height (`HEIGHT` 1.1), flying along the flat look at 1.5 blocks a tick for 22 ticks (33 blocks), in
  two half-steps a tick, so nothing slips through.
- A crescent `WIDTH` 9 tip to tip, tips swept back `BOW` 2.2, `TALL` 1.7 at its middle tapering to sharp tips, `DEPTH` 1.6.
- **Cuts** each foe in it once (`MaguMoves.hurt`, 16, 1.25 times with Armament), throws them along its way (1.5) and up (0.35).
- **Wind**, once each: anyone up to `WIND` 3.5 blocks past its tips and near its face is shoved out of its way (0.55) and along it.
- It breaks where its middle meets a block with a body (or an unloaded chunk): `IKOKU_STOP`, the owner's blast pitched up, quiet.
- The swing's quake: `Impact.quake` 22 blocks.
- **POINT ONE:** `ConquerorAura.mixed` (it checks Ryou and the Conqueror's Haki itself) off the blade at the let-go and along the wave
  every 3 ticks.
- **THE SOUND RULE:** his snap at 3, the owner's heavy Kanabo swing (`SwordSounds.MACE_SWING_HEAVY`, pitch 0.72) at the let-go, his
  sheathe at 17, his "on" at 24: one a moment.

**What clients draw** (IkokuFx; soru/IkokuMesh, pure, debugQuads after the particles):
- The crescent: a white-hot edge in front, the pale pink body darkening to crimson at its rims, a thin black-crimson line round its top
  and bottom (its shape), 4 fading copies trailing behind, white wind streaks.
- It opens over its first ticks, shimmers, and fades at its end. Broken on a wall, it spreads and fades over `BREAK` 6 ticks, with a
  row of puffs.
- Dust off the ground under it, sparks (CRIT) where it cuts.
- Judged with tools/ikoku_preview.py (four views). The first version read as a fat pink pill; it was thinned to a sharp lens from
  behind and a crescent from above.

**Also:**
- The sword system ignores every input but a release while Ikoku is under way (`SwordServer.input`, `SoruMoves.ikoku`).
- SoruMoves.forget sends `IKOKU_END` (the client drops the ghost at once).

**Tests:** SoruTests.ikoku (564 new checks, 2546 in all):
- on C;
- the timeline's order;
- his blade fully in the hand, by its handle, through the slash, whatever he came from;
- from the head and back, out of the pack and back;
- only a hat flies;
- 25 to 40 blocks, at least 7 wide;
- its half-steps shorter than its depth;
- the crescent's shape;
- the mesh drawn as wide as it cuts, faded to nothing;
- the clip: no head or leg keyed, as long as the swing, turning the wrist.

## 2. Defects I named and left

- **His blade comes out during the wind-up** (2 to 6), not before it: the whole move is about a second.
- **The fly off the head** is the X's lift path in two ticks: quick. It was not rendered off-game frame by frame (napoleon_preview has
  no Ikoku mode yet); the slash itself (form BLADE) was.
- **The hide trick** takes the stacks out of the client's copy of the inventory only while that player is drawn. A mod that cancels
  RenderPlayerEvent.Pre after ours (LOWEST) would leave them out until the next Pre or client tick puts them back.
- **The shockwave breaks only where its middle meets a block** (chest height): lower walls it flies over, drawn through them.
- **A gun in the hand** is drawn by GunLayer from its own state; if it is held, it may show beside him (not checked).
- 5.3.4's defects stand (next-ai-5.3.4.md section 2).

## 3. NEXT: M MASER CANNON (3 souls; docs/handoff/soru-spec-5.2.8.md, the owner verbatim; M reaches the server as ability 41, SoruKit.M_SLOT). Then the Block Homies.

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
9. Ikoku Sovereignty with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.

## 7. The rules that matter most

- Answer in English; do exactly what the owner asks, nothing unasked. Never claim in-game testing.
- Render and judge every animation, effect, model and menu yourself, and NAME EVERY DEFECT before calling it done:
  - tools/napoleon_preview.py for Napoleon (`blade --clip <name>` for any of his clips);
  - tools/crescent_preview.py for the slash;
  - tools/conquest_preview.py for Conquest of the Sea's tornado and burst (`--classes <dir> out.png vortex|blast radius ages`);
  - tools/conquest_clip.py writes and fits Conquest's swing (then `napoleon_preview.py out.png blade <ticks> --clip sword_conquest`);
  - tools/ikoku_preview.py for Ikoku Sovereignty's shockwave (`--classes <dir> out.png fly|break ages`), tools/ikoku_clip.py for its
    swing (`--classes <dir>`, then `napoleon_preview.py out.png blade <ticks> --clip soru_ikoku`);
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
