# HexPiece: handoff at 5.6.4 (the legendary bosses out; the new Phoenix in progress, parked as a patch) (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.6.4). **THE OWNER MAY BE EDITING WITH ANOTHER CLAUDE ACCOUNT
(2026-12-10): FIRST take the newest branch by its last commit (`git fetch --all; git branch -a --sort=-committerdate`) and its newest
handoff; their work comes first, never redo or overwrite it.** Push to the branch your session names; no pull requests. Answer the owner
in English. Check the runs with `gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file: docs/handoff/next-ai-5.6.2.md (the bosses, 5.6.3, the Phoenix plan: section 1c), next-ai-5.6.1.md and the
handoffs they name, docs/handoff/owner-requests-5.4.8.md (whole: the owner's 2026-12-10 requests at its end),
docs/handoff/owner-requests-progression.md, docs/handoff/progression-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** **Every standing rule of next-ai-5.5.3.md stands.** THE OWNER ON SPEED (2026-12-10):
push a version as soon as its full local build passes (CI is the gate). The owner says when the handoff is to be made ("I'll tell you
when the handoff is to be made"): keep working until then.

**THE ORDER, FROM HERE:**
1. Check 5.6.4's runs are green (if not, fix that first). 5.6.2 and 5.6.3 never published (one unproven reference, fixed in 5.6.4).
2. **Finish the new Phoenix** (section 1 below; apply docs/handoff/phoenix-wip-5.6.5.patch first: `git apply
   docs/handoff/phoenix-wip-5.6.5.patch`), judge every state, ship it as 5.6.5.
3. The Progression list's phase 7 (the one /hp: keep /hp board, event, kraken, dragon) and 8 (the sea weakness only fully under water),
   then the full review. The roars: put the owner's files in sounds.json's piece.kraken.roar and piece.dragon.roar when they come.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.6.1 | The timed world events | green |
| 5.6.2, 5.6.3 | The bosses; Pyrrhax's dragon-fruit fire | never published (an unproven reference) |
| 5.6.4 | Both, fixed | pushed: check |

## 1. THE NEW PHOENIX (parked: docs/handoff/phoenix-wip-5.6.5.patch)

What the patch holds (all of it compiles; nothing in a jar yet):
- **tools/phoenix_full_bake.py** (RUN: `pip install bpy zstandard`, then `python3 tools/phoenix_full_bake.py`): the owner's new file
  (input/phoenix/Marco_-_Phoenix_Rebuilt.blend) baked into assets/hexhaki/phoenix/marco_full.sry + textures/piece/phoenix/marco_full.png
  (both in the patch): 11 parts, 13,793 faces, 25 bones (the file's 20 under the old names + 5 joints), the old take "soar" retargeted,
  scale 1.40 (the old wingspan). The beak split off mesh 02 by the Jaw bone and position ("Bill | beak").
- **client/phoenix/PhoenixFx**: fullModel()/fullShape/birdShape()/FULL_TEXTURE: the full bird (draw, its fire tongues, its stride) on
  the new model; the half form's arm-wings and the human's tail keep the old marco.sry (WING_POSES apart: untouched).
- **phoenix/PhoenixForm**: Shape.jawBone/beakPart/beakTip; pose() turns the jaw bone by JAW_OPEN as the beak opens; mouth() puts the
  flame between the jaw's hinge and the beak's tip (PhoenixFx's gape uses it when the model has no old mouth lines).

Judged so far (tools/preview/PhoenixPreview with marco_full.sry/png; shots state:seconds:yaw:pitch:dist):
- GOOD: rest and the soaring take (symmetric wingbeat), the look (the file's cyan and gold: compare its own cameras, Cycles renders),
  the forming, the beak opening (m-beak).
- TO FIX (the old states' code was tuned on the old rig):
  a. **fly / dive**: the tail's ribbons curl straight up. PhoenixForm.pose turns tail[k] (k = 0..2) about x each: the old tail was three
     separate streamers off tail_root; the new one is ONE chain (tail.1 > tail.2 > tail.3), so the turns add up. Divide them along a
     chain (sh.parent[tail[1]] == tail[0]) or turn only the first.
  b. **perch / walk**: it lies flat on the ground (the old one stands, its body up, legs under it): Shape's feet/legs (footSide, toe
     parts, feetStand, legLength, legSlant, ankle) are found by the old part names ("Foot", toes "L · ... foretoe/hallux"); the new legs
     are "Leg L/R |" with talon bones. Make the standing work from the new leg and talon bones.
  c. **m-flame**: no flame seen in the preview: check PhoenixBreath.drawn is reached with the new mouth().
  d. The wings' flap constants were set on the old rest (wings raised about 35 degrees); the new rest is nearly level: check hover/fly.
- Judge every state again (hover, fly, glide, dive, perch, walk, land, form, unform, m-beak, m-flame) beside the old model's, from the
  side and the front, until right; then build, push as 5.6.5 with renders sent.

## 2. Defects I named and left

- Only the owner can see the bosses in game. next-ai-5.6.2.md section 2 and before stand.

## 3. NEXT: the new Phoenix (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions 44 to 49 (next-ai-5.5.3.md), 50 and 51
(next-ai-5.5.4.md), 52 to 54 (next-ai-5.5.5.md, repeated here), and:
55. (5.5.7) The attributes' strengths (Vitality +2 health a point; the most each gives: Endurance half the damage, Combat double,
    Fruit +80%, Visual +25% dodge, Conqueror's +60% range and +80% stun) and the XP curve (6,500 to level 25, 5.7 million to 350).
    Stronger, weaker? Default: as is (all in config/hexpiece-progression.json).
56. (5.5.7) N needs 40 Fruit points (the owner named Z X C V B and the Awakening only). Default: 40.
57. (5.5.8) Quest rewards pay emeralds as the money (the mod's shops take emeralds). Berries instead? Default: emeralds.
58. (5.5.9) New players have no Haki until the level-25 chain is done (the Progression list), though 5.5.2 put Haki on at the welcome
    screen. Keep the quests' rule? Default: yes. And the chains' stages (fighters, officers, captains, sea beasts, Shanks): harder,
    easier? Default: as is.
52. (5.5.5) A crew is one side only (pirates with pirates, Marines with Marines). Mixed crews? Default: one side.
53. (5.5.5) Crewmates can never hurt one another, nor each other's ships, and the Conqueror's Haki passes them by (no sparring). A
    sparring switch? Default: as is.
54. (5.5.5) Crews are run from a fourth page of the log (P). The owner's Progression list makes P two tabs (Masteries, Quests): the crew
    page moves to a third tab there, or to the ship's hammer? Default: a third tab.
