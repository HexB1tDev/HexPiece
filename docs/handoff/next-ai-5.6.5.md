# HexPiece: handoff at 5.6.5 (the new Phoenix moved by the owner's 19 animations) (read it whole, then CLAUDE.md's rules again)

The repo is HexB1tDev/HexPiece; 5.6.5 is on branch `claude/nice-bell-gam7qf`. Its parent was `claude/hexpiece-fleet-ships-y0z7dn` (5.6.4),
and the older nice-bell branch was an ancestor of it.

**THE OWNER MAY BE EDITING WITH ANOTHER CLAUDE ACCOUNT (2026-12-10).** FIRST take the newest branch by its last commit
(`git fetch --all; git branch -a --sort=-committerdate`) and its newest handoff. Their work comes first: never redo or overwrite it.

Push to the branch your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=6"`.

Read with this file:
- docs/handoff/next-ai-5.6.4.md and next-ai-5.6.2.md (the bosses), next-ai-5.6.1.md and the handoffs they name;
- docs/handoff/owner-requests-5.4.8.md (whole: the owner's 2026-12-10 requests at its end);
- docs/handoff/owner-requests-progression.md;
- docs/handoff/progression-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** **Every standing rule of next-ai-5.5.3.md stands.**

THE OWNER ON SPEED (2026-12-10): push a version as soon as its full local build passes; CI is the gate. The owner says when the handoff
is to be made ("I'll tell you when the handoff is to be made"): keep working until then.

**THE ORDER, FROM HERE:**
1. Check that 5.6.5's runs are green. If not, fix that first.
2. The Progression list's phase 7: the one /hp. Keep /hp board, event, kraken and dragon.
3. Phase 8: the sea weakness only when fully under water.
4. Then the full review.
5. The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.6.4 | The legendary bosses, Pyrrhax's dragon-fruit fire | green (Build and Release) |
| 5.6.5 | The new Phoenix with the owner's 19 clips | pushed: check |

## 1. THE NEW PHOENIX (5.6.5)

The owner sent `input/phoenix/Marco_-_Phoenix_Animation_Library.blend` mid-work ("wait I got animations done for you, apropriate them to
the apropriate moves").

**What the library holds:**
- The same 8 meshes as Marco_-_Phoenix_Rebuilt.blend.
- A 28-bone rig: Root, Torso, Neck, Head, Jaw, Crest, Tail.00-03, Wing/Wing.Mid/Wing.Tip .L/.R, Leg/Talon .L/.R, Digit.1-4 .L/.R.
- 19 Actions at 24 fps, with pose markers.
- The ground at Z = 0 and loops with continuous ends.

The parked WIP patch (phoenix-wip-5.6.5.patch) is applied and deleted.

### tools/phoenix_full_bake.py

Run with `pip install bpy zstandard`, then `python3 tools/phoenix_full_bake.py`.

- It bakes the library into assets/hexhaki/phoenix/marco_full.sry plus textures/piece/phoenix/marco_full.png: 11 parts, 13,793 faces,
  33 bones, 19 clips, 540 channels, scale 1.40.
- Each Action is sampled frame by frame. A bone gets a channel only where it leaves its rest.
- CLIPS maps the Action names to the game's names.
- The markers are printed. They are PhoenixClips' constants.

### phoenix/PhoenixClips (new)

This poses the full bird from the clips. PhoenixForm.pose is still used for the half form's arm-wings only, untouched.

**Blending:** layers are lerped one after another, `alpha = W / (1 - F + S)`, so the human shape keeps the share left over.

**Locomotion:**
- idle and walk on the ground; walk is one cycle every STRIDE 2.6 blocks.
- hover, fly and fly_fast are blended by speed and share one wingbeat phase (`rate`).
- glide.
- bank_left and bank_right, by turn (PhoenixFx's bank / 30).
- dive.
- takeoff, played from TAKEOFF_FROM as the bird leaves the ground (Motion.aloft).
- land, timed by height over the ground from LAND_FROM 3.5 blocks (Motion.height), its "Feet down" at the touchdown (Motion.down).

**Moves (server/PhoenixMoves.ACT_* 1 to 10, sent on the move's own ticks):** each act's clip is WIND (to its contact over the act, then
on), HOLD (held at TO until let go) or PLAY. The tables are MOVE_CLIP, MOVE_MODE, MOVE_FROM, MOVE_TO and HOLD_IN.

| act | clip | where |
|---|---|---|
| ACT_SLASH | slash | X, the Fire Tornado (FUJI_WIND) |
| ACT_SNATCH, ACT_SEIZE | snatch | C, Hawk Rush: the rush held, then the grab to the release |
| ACT_RISE | takeoff | V's climb |
| ACT_CRY | cry | V's top |
| ACT_DIVE | dive | V's dive |
| ACT_KICK | kick | V, KICK_LEAD 3 ticks before the impact |
| ACT_IMPACT | kick | V's impact, played from contact |
| ACT_BEAM | beam | B's charge, held |
| ACT_FIRE | beam | B's shot, from the cue |

client/phoenix/PhoenixMoveFx keeps the act before the current one for a 0.25 s cross-fade. A held act with no word from the server is
let go at its length + 0.5 s.

**Other clips:**
- bite, held by Motion.breath (M1, the flamethrower), with the neck and head aim.
- recoil, on hurt (PhoenixFx sees `f_20916_` rise).
- flare, the transformation (Motion.formed; let go by FLARE_END 2.3 s).

**Placement (PhoenixFx.draw):** the clips keep the ground at y = 0. The anchor moves from humanShoulder to flightChest as the shape
forms, the coded bank and tilt are off while a move plays, and the beak flame comes from PhoenixForm.mouth (between the jaw's hinge and
the beak's tip).

**Fixes on the way:**
- PhoenixFx.glowBone read the OLD shape's bone numbers; it now takes the shape.
- tools/preview/PhoenixPreview's beak flame needed the old bill; it now uses mouth().

**Judged (renders in docs/images/phoenix-clips-5.6.5.png).** Every clip played raw beside the owner's own EEVEE renders of the file is
the same pose. Through the player, all of these look right:
- idle, walk, takeoff, hover, fly, fast, glide, both banks (mirrored), dive and landing;
- every move: x, c (rush and grab), v (rise, cry, dive, kick, impact), b (charge, shot);
- the flamethrower from five angles;
- hurt, and the change in and out.

The low, horizontal ground stance is the owner's design: their idle and walk are like that.

Preview states (tools/preview/PhoenixPreview, full model): idle, walk, takeoff, hover, fly, fast, glide, bankl, bankr, dive, landseq,
flame, hurt, kform, kunform, x, c, v and b, plus `c-<clip>` for one raw clip.

## 2. Defects I named and left

- Only the owner can see it in game. next-ai-5.6.2.md section 2 and before stand.
- **The 19 Healing Flare has no healing move to play on**: the Phoenix's kit has none. It plays as the transformation (question 59).

## 3. NEXT: the one /hp (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE, THE SOUND RULE, the waiting questions and the rules are in next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them. Copy them into the next handoff. Then questions 44 to 49 (next-ai-5.5.3.md), 50 and 51
(next-ai-5.5.4.md), and 52 to 58 (next-ai-5.6.4.md section 4, repeated there), and:

59. (5.6.5) The library's "19 Healing Flare - Pose Only" plays as the transformation (the wings bursting open as the bird takes
    shape), since the Phoenix has no healing move.
    - Did the owner make it for a real healing move, for example the phoenix's regeneration on a key (N is free in its kit)?
    - Default: the transformation.

THE STANDING RULE (copied, as every handoff must). Every weapon comes with a category, made with its category's animations:
- Katana: as the katanas are now.
- Saber: more aggressive; Gryphon.
- Mace, renamed Kanabo: right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach, ragdolling hits, slow
  to cock, fast swing.
- Yoru: Yoru alone, the strongest blade ever.
- Gun: one-handed, badass pose, one bullet a shot, reload into the barrel. Haki gives black faster bullets through up to 10 blocks.
  Relaxed lowered poses, spun on the hand, a running animation. The Marine Longarm is two-handed with its own clips.

Napoleon's blade is a Kanabo, coated with Haki like every blade, and always slow. Napoleon is never dropped and never stored.

ONE OF EACH DEVIL FRUIT PER WORLD: treasure/FruitLedger and server/TreasureServer. Never add a way to get a fruit around it.
