# HexPiece: handoff at 5.5.5 (crews), then the rest of the ships' lag and the questions, then THE OWNER'S PROGRESSION LIST (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.5). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.5.4.md, next-ai-5.5.3.md and next-ai-5.5.2.md (whole: their rules and questions stand), next-ai-5.5.1.md,
  next-ai-5.5.0.md, next-ai-5.4.9.md.
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions) and **docs/handoff/owner-requests-progression.md (the owner's NEXT
  list)**.
- Before any ship work: next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **Every standing rule of next-ai-5.5.3.md
stands** (the owner's words, the Efficiency Protocol, the renders rule, the weekly usage, the wake-ups, first person cancelled, no old
worlds, one Fruit card and one Style card).

**THE ORDER, FROM HERE:**
1. Check 5.5.5's runs are green (if not, fix that first).
2. The rest of the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch: see what 5.5.2's ShipDetail left worth having), the waiting
   questions (below and in the handoffs before).
3. **The owner's next list:** docs/handoff/owner-requests-progression.md. Its timed events want "cooperative participation between crew
   members": server/CrewServer.mates and CrewStore.of are there for it.
4. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.3 | the Conqueror's Haki rework | green |
| 5.5.4 | the hull collection | green |
| 5.5.5 | crews | this push: check |

## 1. What 5.5.5 made (release notes 5.5.5)

The 5.1.4 parked patch (docs/handoff/crews-wip-5.1.4.patch) was a /crew command tree; the owner's later rule ("/hp will now be the main
and only command") ruled that out, so crews were built fresh, run from a page of the log, with the patch as the blueprint (its rules,
its store). The sea's own ships' NPC crews (5.3.8/5.4.2, FleetShip.crew) are a different thing and untouched.
- **crew/CrewRules** (pure): Role CAPTAIN/OFFICER/HAND; Act RENAME, PROMOTE, DEMOTE, CAPTAINCY, DISBAND, INVITE, BANNER, REFIT, KICK and
  may(role, act, target) (the captain all; an officer INVITE, BANNER, REFIT and KICK of a deckhand; a deckhand nothing); Op (the press
  codes C2SCrew carries); cleanName, typable, nameProblem (3 to 24, letters, unique in any case), sideProblem, joinProblem (one side a
  crew: pirates or Marines), kind, successor (first officer, else first deckhand). MEMBERS_MAX 24, INVITE_TICKS 2400, INVITES_MAX 6,
  CANDIDATES_MAX 16.
- **server/CrewStore** (SavedData "hexpiece_crews" on the overworld): crews (id, name, side, members in joining order with places and
  last names, banner), memberOf, invitations (not saved, by expiry tick). found, join, leave (a captain's place to the successor; the
  last out ends it), disband, place (a new captain: the old one an officer), invite, invites, invitation, drop, mates. Load keeps one
  crew a player, at most 24, exactly one captain.
- **server/CrewServer**: act (every press checked whatever the page showed, told in the action bar or the crew's chat), sync/page
  (network/S2CCrew: the crew, its members with who is on, the invitations with their ticks left, the candidates (same side, no crew,
  nearest first) for a captain or officer), changed (every member re-sent, every ship they own stamped), loggedIn (name refreshed,
  crewmates told), loggedOut, attacked (LivingAttackEvent: no harm between crewmates, projectiles by their owner), spares (FleetShip.damage:
  a crewmate's ball or blow never harms her), mates (ConquerorRelease.felled: the release and the gust pass crewmates by), mayWork
  (ShipyardServer.refused: the captain and officers work on a crewmate's ship), crewName (FleetShip.crewName, synced in her outfit as
  "crew", restamped every 40 ticks and on a change; HullBar shows FleetShip.barName()), banner.
- **network/C2SCrew** (63) and **network/S2CCrew** (62); PieceNetwork PROTOCOL 52. PlayerList.m_11314_ (getPlayers) stubbed and proven.
- **ui/CrewView** (pure): the Crew page inside ui/LogbookView (TABS "Crew", CREW 3; Data carries crew and crewAge; State typed, renaming,
  crewPick, armed/armedAt (a "Sure?" lasts 3 s), time, keyTaken): out of a crew the name typed straight in, the invitations (lapsed ones
  hidden), what a crew is; in one the list (members, then the invite list) and the right side (name, side, banner, Rename; the picked
  line's buttons). client/LogbookScreen: typed letters, backspace, Enter, Escape (a rename), up/down, the wheel, a refresh every 2 s
  while the page is open. client/LogbookData: the crew from CrewView.latest with the profile's side.
- **The hammer's Flag tab** (ui/ShipyardView crewButton, crewRow; State crewBanner, crewIn, crewSets; client/fleet/ShipyardScreen):
  "Fly the crew's banner" (the draft; Apply flies it), "Make this the crew's" (C2SCrew BANNER).
- tools/preview/UiPreview `<dir> crews`. Tests: CrewTests (861 checks: the rules, the store, the invitations, the page for each place,
  typing, the presses and their Sure?, and the wiring: no /crew command, the ship, hammer, Conqueror, hull bar and channel hooks).
- Renders (judged, SENT): docs/images/crews-5.5.5.png.

## 2. Defects I named and left

- Only the owner can see crews in game (two players are needed for most of it).
- A player whose side is changed by an operator stays in their crew of the old side until they leave it.
- Pets and summons of a crewmate are not spared (only players and their projectiles).
- next-ai-5.5.4.md section 2 and before stand.

## 3. NEXT: the rest of the ships' lag and the questions, then the owner's Progression list (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions 44 to 49 (next-ai-5.5.3.md), 50 and 51
(next-ai-5.5.4.md), and:
52. (5.5.5) A crew is one side only (pirates with pirates, Marines with Marines). Mixed crews? Default: one side.
53. (5.5.5) Crewmates can never hurt one another, nor each other's ships, and the Conqueror's Haki passes them by (no sparring). A
    sparring switch? Default: as is.
54. (5.5.5) Crews are run from a fourth page of the log (P). The owner's Progression list makes P two tabs (Masteries, Quests): the crew
    page moves to a third tab there, or to the ship's hammer? Default: a third tab.
