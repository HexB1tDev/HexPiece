# HexPiece: handoff at 5.6.7 (the owner's bug list after 5.6.6) (read it whole, then CLAUDE.md's rules again)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf` (5.6.6 fixed and 5.6.7).

**THE OWNER MAY BE EDITING WITH ANOTHER CLAUDE ACCOUNT (2026-12-10).** FIRST take the newest branch by its last commit
(`git fetch --all; git branch -a --sort=-committerdate`) and its newest handoff. Their work comes first: never redo or overwrite it.

Push to the branch your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=6"`.

Read with this file: docs/handoff/owner-requests-5.6.6.md (the owner's list, verbatim), next-ai-5.6.6.md (the one /hp, the sea under
water, the full review's first findings) and the handoffs they name.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** **Every standing rule of next-ai-5.5.3.md stands.**

THE OWNER ON SPEED (2026-12-10): push a version as soon as its full local build passes; CI is the gate.

**THE ORDER, FROM HERE:**
1. Check that 5.6.7's runs are green. If not, fix that first.
2. Anything the owner reports about 5.6.7 (their list: owner-requests-5.6.6.md; every item is done in 5.6.7, section 1).
3. **THE FULL REVIEW** (next-ai-5.6.6.md section 3: what it found so far, what is still to do).
4. The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.6.6 | The one /hp; the sea only fully under water | red twice, fixed (an unlisted SRG name, `m_204029_`; BeastTests' stale `/hexpiece spawn` check), re-published |
| 5.6.7 | The owner's list after 5.6.6 | pushed: check |

**A LESSON (5.6.6):** that version was pushed before its full build finished, and two failures reached CI. Run `python3 build.py` to its
end (EXIT 0) before every push; a strict compile alone is not enough.

## 1. What 5.6.7 made (release notes 5.6.7)

### 1a. The bosses alive (boss/BossMotion: new)

**boss/BossMotion** (pure, the server and every client alike) is laid over the owner's clips by boss/BossPose (`full()` for made clips,
`BossMotion.life` after the fade and the slap). It has three parts.

- **Made clips over a pack clip** (`MADE`: base clip, length):
  - kraken: `ink_beam` 3.6 s (`INK_FROM` 0.75 to `INK_TO` 3.0), `bubble_volley` 2.6 s (`VOLLEY` shots 1.0/1.4/1.8), `roar` 2.8 s;
  - kraken_tentacle: `sweep` 2.1 s (`sweepTurn`: coil to `SWEEP_FROM` -1.15 rad, whip to `SWEEP_TO` 1.35, `SWEEP_HIT` 0.8);
  - red_dragon: `roar` 2.9 s;
  - plus a deeper coil and a ripple added over the pack's own tentacle `slam`.
- **Life** (`Life`): age, mark (its own frame, baked), reach, hurt, moving.
  - Tentacles writhe: a wave up each arm, by clip (`writhe`).
  - The Kraken's arms curl and sway (`arms`, `armWay`), its mantle breathes, its eyes follow the mark.
  - The dragon breathes, its tail sways (with `moving`), it snarls, and it flinches (`hurt`).
- **Pyrrhax's neck IK** (`reachNeck`): the yaw toward the mark is shared down neck_01..head (`NECK_YAW`). Then cyclic coordinate descent
  runs in the side plane (5 rounds) within `NECK_DOWN`/`NECK_UP` per joint. The tip is `jaw` for the bite, `fire_socket` otherwise.

**Signs, proven by renders:**
- A bone's +x rotation lifts what lies ahead of it.
- +y turns it toward baked -x.
- The dragon's wing_l is raised by **+z** and wing_r by **-z** (the first try had them reversed: the wings drooped to the ground).

**npc/LegendBoss:**
- Synced `MARK_X/Y/Z` (hundredths) and `REACH` (thousandths), set by `aimAt(world, reach, ease)`. They are eased on the server and
  drawn between ticks on a client (`markBefore`/`markNow`).
- `lifeNow` fills the pose's Life: age, flinch from `f_20916_` hurtTime, `moving()`, the mark.
- `boneAt` (where a blow lands) uses the mark and reach but no writhing (age -1).

**npc/Kraken:**
- **Tentacles one at a time:**
  - `hidden` rises the next tentacle only when none is up and `nextRise` has passed (`BossRules.NEXT_TENTACLE` 50 ticks after one
    goes down).
  - It rises with `seaNear` near the nearest player: `RISE_NEAR` 6 to `RISE_FAR` 11 blocks, depth ≥ 3, clear of ship radius + 2.5.
  - `DOWN` (synced) counts the beaten ones.
  - `deepBubbles` every `DEEP_BUBBLES` (200 + up to 100) ticks while hidden.
- **Hidden:**
  - Never drawn (client/boss/BossRenderer returns) and not pickable (`m_6087_`).
  - All eight down: it moves to deep water 16 to 22 blocks from the nearest player, surfaces, and roars.
- **Risen:**
  - It turns at `KRAKEN_TURN` 2.5°/tick (slower while it pours ink) and aims its mark at the foe's eyes.
  - It picks its attack by distance: beak_lunge, all_arm_slam (now a ring of splashes), ink_beam or bubble_volley. It roars now and then.
  - `beam(partial)`: from the beak (boneNow on a client, beakNow on the server) toward the mark, `INK_REACH` 46, cut at the sea.
  - `inkBeam` hurts within `INK_WIDTH` 1.8 every `INK_EVERY` 3 ticks: blindness 60 ticks and slowness.

**npc/KrakenTentacle:**
- It turns to its mark at 3°/tick.
- `sweep` (`SWEEP_CHANCE` 0.4 when 3 to `SWEEP_REACH` 15 away): `sweepLands` throws everyone in the front arc and cracks hulls a little.
- The slam throws up a ring of splashes.

**npc/KrakenBubble** (new entity, `PieceEntities.KRAKEN_BUBBLE`, its renderer `BossRenderer.Unseen` draws nothing):
- It flies straight and deterministically (`launch`). The server checks blocks (`m_45547_`), players and hulls.
- `burst` deals `BUBBLE_DAMAGE` 10 within `BUBBLE_BLAST` 3.4 with a throw, cracks hulls (`BUBBLE_HULL`) and shakes.
- Struck first, it pops harmlessly. Its life is `BUBBLE_LIFE` 140 ticks. It is never saved.
- Drawn by **client/boss/KrakenFx** (one pass) through **boss/KrakenArt** (pure: `bubble`, `ink`; FireMesh shells and tubes on debugQuads).

**npc/RedDragon:**
- `aim()` sets the mark and reach per clip.
- Bite from `BITE_NEAR` 4 to `BITE_REACH` 13 (its neck is long) within 40° ahead, landing within `BITE_HIT` 3.4 of the IK'd jaw.
- Breath is a 3D cone along the IK'd head (`BREATH_LENGTH` 22).
- `roar` clip, now and then and when met.
- `outOfWater()`: in the water it takes wing for `dryLand()` (rings to 96 blocks). In the air it makes for land when it would come down
  over water. It never walks into the sea (`dryUnder` 6 blocks ahead).
- `clientBreathAt` lets client/dragon/UoFx draw its fire. THE FIRE BUG was the early return when no player's dragon-fruit effect was
  active.

**The quest bug:** server/ProgressServer.killed returns `"tentacle"` for a KrakenTentacle. quest/QuestDef matches by prefix, so
`boss:kraken_tentacle` had counted as `boss:kraken`.

**Sounds** (BossSounds, sounds.json, lang): piece.kraken.bubble, volley, ink, sweep, piece.dragon.water (Minecraft's own).

**HUD:** ui/BossBarView `HIDDEN` (-2): the hidden Kraken's entry heads the tentacles ("3 / 8"). The beaten ones are crossed, the live one
red, the rest dim.

### 1b. Events found, never announced (server/WorldEvents)

- `State.seen` (saved) holds who came upon it.
- `announce` sets no countdown (start in 3 s) and says nothing. `begin` says nothing.
- `run` → `discover()` the first time a player is `there()`: one `Say` line and `send`. `give()` also discovers, so the Cooking
  Festival is found by cooking.
- `tellSeen` replaces `tellAll`. `info()` shows the event only to those who saw it.
- `/hp event start` discovers it for the operator.
- **world/IslandSide** (new, pure): an island's side from the seed. MARINE 32%, PIRATE 25%, else FREE.
- `place()`: a BLOCKADE only round a MARINE island, a MANHUNT only on a PIRATE one, looked for over 5×5 cells.

### 1c. Chat (server/Say: new)

- `Say.to(p, look, tag, text)`: an icon and bold tag, a `│`, then the line. Looks: EVENT, BOSS, QUEST, LEVEL, SEA.
- Used by: the events, BossServer.fallen (only to who hurt it or is within 128), Quests' "Quest done", ProgressServer's level-up.
- BossServer.tellNear hints now go to the action bar.

### 1d. Ships

- **fleet/ShipBlows:**
  - `onSea(damage, haki, hull)`: `SEA_SCALE` 6×, Haki 1.5×, no cap; damage ≥ `ULTIMATE` (40) takes the whole hull.
  - `onPlayers`: the capped share × `PLAYER_SHARE` 0.15.
- **server/ShipStrikes.Blow.may:** any ship but the striker's own (crewmates spared in FleetShip.damage, offline owners immortal).
  `land()` picks onSea or onPlayers.
- **server/Wreck** (new):
  - `sunk(ship)` (called by FleetShip.damage at 0 health) tags the sea ship's crew (`SeaShipsServer.CREW` = her UUID) within her box
    + 16 as `HexPieceWrecked`.
  - Wrecked crew: EntityInteract and EntityInteractSpecific are cancelled at HIGHEST, Bubbles.say says nothing.
  - In water they sink (`SINK` 0.09) and take `m_287172_` damage 3 a second with their eyes under.

### 1e. Marines with guns

- **npc/MarineGuns** (new, pure): `CHANCE` by rank (0.5, 0.55, 0.6) for Marines without a sword. Captains get the LONGARM half the
  time. Also `CLOSE` 3.5, `RANGE` 26, `HOLD` 14, `AIM` 14 ticks, `RELOAD` 48/70, and `spread` 2° + 0.16°/block.
- **npc/SeaFighter:**
  - Synced `GUN` and `AIM_AT`. The gun is in its main hand.
  - `gunner()` in its combat tick: in range and sight it holds off (aboard: its post), aims, fires `GunShots.fire(this, …)` at the
    body, and reloads.
- **server/GunShots:** `Ball.owner` is a LivingEntity now. An NPC's ball uses `m_269333_` mobAttack, and no Conqueror's lightning.
  ShipStrikes ignores NPC balls.
- **client/npc/SeaFighterRenderer.Model.aim:** the right arm is raised along the look while aiming (both arms for the Longarm).
- **NOT rendered:** the Marine aiming in a preview (NPC poses have no preview tool). Only the owner can see it.

### 1f. The Captain's Log: red and cream

- **ui/PirateUi:** `LOG_*` colours, ROPE/ROPE_DARK, `rope`, `ropeFrame` (knotted corners), `seal` (a red wax seal).
- **LogbookView.draw:**
  - The background is the world dimmed, still. The old animated sea, ship and stars are gone.
  - The wanted plaque is on the left. The cover is red with rope round it.
  - Tabs lift on hover; the open tab gets a gold underline. Buttons are red with a gold edge.
- MasteriesView, QuestsView, CrewView and LogbookView's pages have every blue mapped to a warm colour. The "+" buttons are seals.
- Renders: docs/images/log-5.6.7.png (SENT).

### 1g. The Phoenix's eyes

- **phoenix/PhoenixEyes** (new, pure) builds both eyes from the eye part's posed vertices: an almond toward the beak, an amber iris
  with a flame-orange rim, a slit pupil, a glint, lids by `blink()`, a brow wedge and a lower rim.
- **Blink rhythm:** a period of 4.2 to 6 s, a 0.19 s blink, a double blink 25% of the time.
- `PhoenixForm.Shape.eyePart` is the new model's "Eye |" part (only when it has a jaw bone). PhoenixFx skips its emit and draws `eyes()`.
- tools/preview/PhoenixPreview draws the same (`--blink=`).
- Renders: docs/images/phoenix-eyes-5.6.7.png (SENT).

### 1h. Renders (all judged, all SENT)

docs/images/pyrrhax-5.6.7.png, kraken-5.6.7.png, kraken-ink-bubbles-5.6.7.png (tools/preview/KrakenShots in FxPreview: kbubble,
kbubbles, kink), phoenix-eyes-5.6.7.png, log-5.6.7.png, kraken-bars-5.6.7.png. tools/preview/BossDump reads `BOSS_LIFE`
(age,markX,markY,markZ,reach,hurt,moving).

## 2. Defects I named and left

- Only the owner can test any of it in game.
- The Marine aiming pose was not rendered.
- No ship damage from an NPC's gun ball.
- The Kraken's beam does not hurt hulls.
- The dragon's straight-ahead bite at 8 blocks shows its head nearly vertical (a peck). At 11 blocks it is angled. Both reach you.
- In the Phoenix eye render from behind the head, the far eye's brow shows over the crest's ridge.

## 3. Questions (asked in the release notes)

62. (5.6.7) Player ships now take fruit, blade and Haki blows massively cut (0.15 of the capped share). This changes 5.4.8's "just not
    player-owned ships", following the owner's newest words. Fully immune again? Default: as is.
63. (5.6.7) Marine-held islands (world/IslandSide) are not marked. A flag on their docks, or a line on entering Marine waters?
    Default: unmarked (the surprise).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE, THE SOUND RULE, the waiting questions and the rules are in next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them. Copy them into the next handoff. Then questions 44 to 61 (next-ai-5.5.3.md, 5.5.4, 5.5.5,
5.6.4 section 4, 5.6.5 and 5.6.6), and 62 and 63 above.

THE STANDING RULE (copied, as every handoff must). Every weapon comes with a category, made with its category's animations:
- Katana: as the katanas are now.
- Saber: more aggressive; Gryphon.
- Mace, renamed Kanabo: right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach, ragdolling hits, slow
  to cock, fast swing.
- Yoru: Yoru alone, the strongest blade ever.
- Gun: one-handed, badass pose, one bullet a shot, reload into the barrel. Haki gives black faster bullets through up to 10 blocks.
  Relaxed lowered poses, spun on the hand, a running animation. The Marine Longarm is two-handed with its own clips.

Napoleon's blade is a Kanabo, coated with Haki like every blade, and always slow. Napoleon is never dropped and never stored.

ONE OF EACH DEVIL FRUIT PER WORLD: treasure/FruitLedger and server/TreasureServer (and /hp fruit give). Never add a way to get a fruit
around it.
