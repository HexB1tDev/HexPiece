# HexPiece: handoff at 5.6.9 (the bosses kept whole) (read it whole, then CLAUDE.md's rules again)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf` (5.6.6 to 5.6.9).

**THE OWNER MAY BE EDITING WITH ANOTHER CLAUDE ACCOUNT (2026-12-10).** FIRST take the newest branch by its last commit
(`git fetch --all; git branch -a --sort=-committerdate`) and its newest handoff. Their work comes first: never redo or overwrite it.

Push to the branch your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=6"`.

Read with this file: next-ai-5.6.7.md (everything 5.6.7 made; its section 1a on Pyrrhax is SUPERSEDED, see section 1 here),
docs/handoff/owner-requests-5.6.6.md (the owner's list), next-ai-5.6.6.md (the full review's first findings).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** **Every standing rule of next-ai-5.5.3.md stands.**

## THE OWNER'S NEW RULE (2026-12-10): RENDERS FIRST, JUDGED UP CLOSE

The owner, on 5.6.7's Pyrrhax: "How the fuck does the dragon model look good to you now? You fucked the entire positioning. Look,
there's spikes floating ... look at the wings", and before that: "I want to see the renders first."

1. **Show the owner the renders BEFORE pushing** anything that changes a model, an animation, an effect or a menu. Wait for their yes.
2. **Judge every render at FULL SIZE and up close**, at the joints, from several sides. A thumbnail sheet hides gaps between parts.
3. **Never turn or scale one body bone apart from the bones it meets.** Pyrrhax's chest, belly and pelvis are separate bones off its
   root, and so are the Kraken's mantle and arms. A turn or a swell of one alone pulls the body apart and lifts the spikes off.
4. **Never move a bone further than the owner's own clips move it.** Measure the clip's range first; tools/boss_view.py and
   tools/preview/BossDump.java (`BOSS_LIFE`) show the pose. Compare added motion numerically: BossDump with and without `BOSS_LIFE`.
5. Never call a render right because one part of it is right (the 5.6.2 lesson, again).

## THE ORDER, FROM HERE

1. Check that 5.6.9's runs are green. If not, fix that first.
2. Anything the owner reports. Their list after 5.6.6 is done (next-ai-5.6.7.md section 1, with section 1 here).
3. **THE FULL REVIEW** (next-ai-5.6.6.md section 3).
   - Step 1 is written and parked, not applied: **docs/handoff/review-step1-5.6.9.py**. It lets four per-player tables go at logout
     (BossServer.LOOKED, HakiGates.TOLD, IslandEventServer.LAST, StyleServer.HELPED). It removes ProfileServer.migrate,
     PieceRules.honorFromMerit and StyleTests' merit check, and the 3.5.7 Fishman Karate reset in ProfileServer.loggedIn.
   - Apply it (`python3 docs/handoff/review-step1-5.6.9.py`), build to EXIT 0, then push.
   - Then the rest of next-ai-5.6.6.md section 3: FleetShip.migrate, Dockyard's Legacy (check FleetShip.regrid's use first),
     ShipBoard's doubled ships, server tick and network cost, client frame cost, dead code.
   - BountyPosters' first check is NOT old-world code: it also starts a new pirate's poster day. Keep it.
4. The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.6.6 | The one /hp; the sea only fully under water | red twice, fixed, published (green) |
| 5.6.7 | The owner's list after 5.6.6 | published (green), but its Pyrrhax was broken |
| 5.6.8 | Pyrrhax back on the owner's clips | published (green) |
| 5.6.9 | The Kraken kept whole | pushed with this handoff: check |

## 1. What 5.6.8 and 5.6.9 made

### 1a. 5.6.8: Pyrrhax on the owner's clips alone

- **boss/BossMotion no longer moves Pyrrhax at all.** Removed: dragonLife (breathing, tail sway, snarl, flinch), dragonRoar, reachNeck
  (the neck IK), the NECK limits and the "roar" clip. Proven: BossDump gives identical bones with every Life input on, in every clip
  (idle, walk, bite, fire breath, fly, glide).
- **npc/RedDragon:**
  - No roar clip; the roar is sound and shake only.
  - `aim()` sets the mark only while it breathes fire.
  - The bite happens when its foe is within `BossRules.BITE_SLACK` (3) of `biteAhead()`, the bite clip's own jaw distance, measured
    once. It hits whoever is within `BITE_HIT` (3.4) across under the jaw (feet between 7 below and 1 above it).
  - `breathing()` burns from the fire socket toward the mark.
- **npc/LegendBoss.markWorld(partial):** the mark in the world.
- **client/dragon/UoFx.BossAim:** on the ground, the flame leaves the fire socket and turns toward the mark. The head stays where the
  clip holds it.
- **Kept from 5.6.7:** the fire is drawn (`clientBreathAt`), and `outOfWater`/`dryLand`.
- Renders: docs/images/pyrrhax-5.6.8.png (SENT).

### 1b. 5.6.9: the Kraken kept whole (owner approved the renders: "It looks good to me")

- **boss/BossMotion:**
  - The Kraken's mantle and eyes are never moved: no breathing, no rear, no swell, no flinch tilt, no eye turns.
  - The beak opens at most `BEAK_UP` 24° / `BEAK_DOWN` -38°, the owner's beak lunge at its widest (upper -25, lower +40 in GeckoLib's
    signs).
  - Tentacle writhing amplitude is (0.02 + 0.01k)·w, with no segment twist. The sweep's bends are capped (0.24 rad at the root), its
    trail is 0.03·k, and the slam's coil is 0.035 with a ripple of 0.05.
  - Measured added motion: arm joints ≤ 4.5°, tentacle joints ≤ 7.3°. The owner's clips bend up to about 16°.
- Renders: docs/images/kraken-5.6.9.png (SENT, approved).
- **The beak, checked up close:** the open beak (ink beam) drops its lower half to the mantle's lip, a little lower than the owner's own
  lunge (whose clip also pitches the mantle and slides the beak). The owner looked again: "it looks fine ... It looks good to me". Left
  as is.

## 2. Defects I named and left

- Only the owner can test any of it in game.
- The Marine aiming pose was not rendered (no NPC preview tool).
- No ship damage from an NPC's gun ball; the Kraken's beam does not hurt hulls.
- The Phoenix's far eye's brow shows over the crest's ridge from behind the head.
- Pyrrhax's bite only reaches whoever stands where its own clip's jaws close. The owner asked "the neck should angle down to bite the
  player". Bending the neck past the clip opened its plates (5.6.7), so the neck stays as the clip has it. A proper low bite needs the
  owner's own clip for it (question 64).

## 3. Questions

62. (5.6.7) Player ships take fruit, blade and Haki blows massively cut (0.15 of the capped share): fully immune again? Default: as is.
63. (5.6.7) Marine-held islands (world/IslandSide) are unmarked: a flag on their docks, or a line on entering Marine waters? Default:
    unmarked.
64. (5.6.8) Pyrrhax's neck bend for a low bite: a new clip from the owner (a low bite, a roar with spread wings) would do it whole.
    Default: the owner's current clips only.

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE, THE SOUND RULE, the waiting questions and the rules are in next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them. Copy them into the next handoff. Then questions 44 to 61 (next-ai-5.5.3.md, 5.5.4, 5.5.5,
5.6.4 section 4, 5.6.5 and 5.6.6), and 62 to 64 above.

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
