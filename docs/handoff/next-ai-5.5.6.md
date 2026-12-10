# HexPiece: handoff at 5.5.6 (the ships' lights at night, half the pieces, cut once), then the questions, then THE OWNER'S PROGRESSION LIST (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.6). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.5.5.md, next-ai-5.5.4.md, next-ai-5.5.3.md and next-ai-5.5.2.md (whole: their rules and questions stand),
  next-ai-5.5.1.md, next-ai-5.5.0.md, next-ai-5.4.9.md.
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions) and **docs/handoff/owner-requests-progression.md (the owner's NEXT
  list)**.
- Before any ship work: next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **Every standing rule of next-ai-5.5.3.md
stands** (the owner's words, the Efficiency Protocol, the renders rule, the weekly usage, the wake-ups, first person cancelled, no old
worlds, one Fruit card and one Style card).

**THE ORDER, FROM HERE:**
1. Check 5.5.6's runs are green (if not, fix that first).
2. The waiting questions (below and in the handoffs before): ask them once, then carry on with defaults.
3. **The owner's next list:** docs/handoff/owner-requests-progression.md. Its timed events want "cooperative participation between crew
   members": server/CrewServer.mates and CrewStore.of are there for it (5.5.5).
4. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.4 | the hull collection | green |
| 5.5.5 | crews | check (pushed before 5.5.6) |
| 5.5.6 | the ships' lights at night: half the pieces, cut once | this push: check |

## 1. What 5.5.6 made (release notes 5.5.6)

The parked docs/handoff/lag-deck-eye-wip-5.2.8.patch was the tool half of a plan (tools/deck_eye.py: `shown`, `cover`, `--cover=1`
and its counts) whose game half (fleet/LightCover) was never written. Both are in now; the patch is applied (keep the file as history).
- **fleet/LightCover** (pure): shown (a quad's light as a card blends it over its two triangles (v0, v1, v2) and (v2, v3, v0)), cover
  (a face's grid of corner lights in stretches (i0, j0, i1, j1): a stretch whose four corners show every grid point in it within TOL,
  else halved along its longer side, down to one square), TOL 4 (a quarter of a level: tools/deck_eye.py on the Wyrm's weather deck at
  night, the 8 lanterns: max 3/255 off on 17 pixels of 576,000; 8, half a level, showed on 6,363).
- **client/fleet/LitGeo**: a face's cut (Lit: its place in her frame, the block light about her it was cut over, whole or its
  stretches with their corner lights) kept per field (WeakHashMap by the immutable ShipLight: new lights, new cuts) and per GeoQuad (up
  to PLACES 8 places a face: one model's furniture in several places; MOST_FACES 60,000 a field, then cleared); kept while each corner
  is within SAME 1e-3 of where it was and the block light about her is the same; else cut again. Sky light is applied as drawn (time of
  day never re-cuts). The Wyrm's deck: 22,541 lit faces, 60,465 squares, 30,084 stretches.
- **tools/deck_eye.py**: the patch (`--cover=1` draws as LitGeo does now, and prints the counts), its tol 4 as LightCover's.
- Tests: FleetTests.lightCover (400 random faces: the stretches cover each face once, every point within TOL; flat faces and plain
  slopes one stretch; a lantern's falloff under a third of its squares; shown at the corners; LitGeo and deck_eye wired).
- Render (judged, SENT): docs/images/ship-night-light-5.5.6.png (before and after, the Wyrm's deck at night from her helm).

## 2. Defects I named and left

- Only the owner can feel the frame rate in game; the counts and the render are the proof here.
- A face of a model that moves (a sail, a flag) is cut again each frame it moves, as before (it is the minority).
- next-ai-5.5.5.md section 2 and before stand.

## 3. NEXT: the questions, then the owner's Progression list (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions 44 to 49 (next-ai-5.5.3.md), 50 and 51
(next-ai-5.5.4.md), 52 to 54 (next-ai-5.5.5.md, repeated here), and:
52. (5.5.5) A crew is one side only (pirates with pirates, Marines with Marines). Mixed crews? Default: one side.
53. (5.5.5) Crewmates can never hurt one another, nor each other's ships, and the Conqueror's Haki passes them by (no sparring). A
    sparring switch? Default: as is.
54. (5.5.5) Crews are run from a fourth page of the log (P). The owner's Progression list makes P two tabs (Masteries, Quests): the crew
    page moves to a third tab there, or to the ship's hammer? Default: a third tab.
(No new question in 5.5.6.)
