# HexPiece: handoff at 5.5.8 (the owner's Progression list, phases 2 and 3: the quest framework, the Quests tab, the HUD's tracked quests, the long-term quests, the daily quests), then phase 4 (the Haki unlock quests) (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.8). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.5.7.md (phase 1), next-ai-5.5.6.md, next-ai-5.5.5.md, next-ai-5.5.4.md, next-ai-5.5.3.md and next-ai-5.5.2.md (whole: their rules and
  questions stand),
  next-ai-5.5.1.md, next-ai-5.5.0.md, next-ai-5.4.9.md.
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions), **docs/handoff/owner-requests-progression.md (the owner's list now
  being built) and docs/handoff/progression-plan.md (its phases, in order)**.
- Before any ship work: next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **Every standing rule of next-ai-5.5.3.md
stands** (the owner's words, the Efficiency Protocol, the renders rule, the weekly usage, the wake-ups, first person cancelled, no old
worlds, one Fruit card and one Style card).

**THE ORDER, FROM HERE:**
1. Check 5.5.8's runs are green (if not, fix that first).
2. **The owner's Progression list, phase 4 onward** (docs/handoff/progression-plan.md: 4 the progression quests that gate each Haki, 5 faction, island and the rest of the long-term quests and titles shown, 6 timed world events, 7 the one /hp, 8 the
   sea weakness only fully under water). Ask the waiting questions once along the way, carry on with the defaults.
3. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.5 | crews | green |
| 5.5.6 | the ships' lights at night | green |
| 5.5.7 | Progression phase 1: levels, attributes, the Masteries page, the health bar | check |
| 5.5.8 | Progression phases 2 and 3: quests, daily quests | this push: check |

## 1. What 5.5.8 made (release notes 5.5.8)

- **quest/Deed** (every deed a quest counts, by name: never rename; its detail's form in each one's doc), **quest/QuestDef** (id, title,
  about, Kind (PROGRESSION, DAILY, EVENT, FACTION, LONG_TERM: the tab's sections), Category (the owner's seven filters; display and
  brief), Objective (deed, filter by detail prefix, count, distinct), level, side, Reward (xp, emeralds, items "id count", title; line())),
  **quest/QuestBook** (every quest; 27 long-term ones from the owner's list section 6; add() refuses a second id), **quest/QuestProgress**
  (pure: advance (counts capped, a distinct detail once, at most 64 remembered), complete).
- **server/Quests**: post(player, deed, detail, count) (every open quest counting it moved; done: complete: paid once (emeralds, items,
  title kept in "Titles", XP through ProgressServer.award), done for good in "Done", its progress cleared, untracked; a chime and a
  line), track (C2SQuest; at most QuestsView.TRACKED 3), sync (S2CQuests: each quest's counts, done, open, tracked), loggedIn. Kept in the
  player's ProfileServer.root "Quests" (Done, Track, Titles, P_<id> counts, D_<id>_<k> distinct details).
- **The hooks** (docs/handoff/progression-plan.md "Phase 2's hooks"): ProgressServer (KILL with killed()'s detail, SINK "sea:|player:" +
  side, REPAIR, TREASURE "fruit", COOK "new:"+id the first time, FISH, LEVEL per level gained, MASTERED "haki:" from its tick),
  ShipyardServer (SHIP_FIT kind, SHIP_LOOK), ShipwrightServer.buy (SHIP_BUY), RobberyServer (ROB), FloatingCrate.caught (CRATE),
  SeaTalkServer.remember (BEFRIEND on crossing FRIEND, civilians only), FamilyServer.join (DATE, MARRY) and birth (CHILD),
  GalleyServer.buy and WillDeeds.traded (TRADE), FurnitureServer.place (FURNISH), ProfileServer.addRenown (RENOWN in thousands) and
  style mastery (MASTERED "style:"), ObservationServer.attacked (DODGE).
- **ui/QuestsView** (the log's Quests page: LogbookView.TABS Masteries, Quests, Style & Haki, Devil Fruit, Crew; QUESTS 1, STYLE_HAKI 2,
  FRUIT 3, CREW 4; State questPick, questFilter; Data carries quests): filters, rows by kind (open, then locked with "Lv N"), then
  COMPLETED; the picked quest's objectives with bars, its need, its reward, Track/Untrack. **ui/QuestHudView + client/QuestHud** (the
  tracked quests at the right, a third down; not over a menu).
- **quest/Dailies** (phase 3): DAY 24,000 ticks of the server's game time (Level.getGameTime: a bed or /time never moves it), rotation(),
  left(), PICKED 3 drawn by pick(seed: the player's UUID hash, rotation, Who: level, side, ship (ShipBerths.owned), partner
  (FamilyServer.family's Partner), child (the child quests' own record), Observation (mastery above 0), fruit)), 16 templates with
  whom each suits, xp() (+1% a level). QuestBook lists them; server/Quests.dailies() rotates a player's on the first look in a new
  rotation (progress, done and tracked dailies cleared; "Day" and "Daily" kept), open() lets only the drawn ones count, a daily's XP by
  level at completion, tick() syncs a new rotation every 5 s check ("New daily quests" told). Deed.CHAT (a civilian warmed:
  SeaTalkServer.remember when the trust rises). The tab's DAILY heading shows "new in m:ss"; its reward line the level's XP.
- network/S2CQuests (66: with the dailies' ticks left and the level), C2SQuest (67); PROTOCOL 54. MenuTests' tab check reads the tab list now.
- Tests: QuestTests (the book, progress, the page and the HUD's bounds, the wiring: every deed a quest counts is posted somewhere).
- Renders (judged, SENT): docs/images/quests-5.5.8.png.

## 2. Defects I named and left

- Deeds not posted yet (phase 5): FAMILY_GIFT, FAMILY_TALK; long-term quests that need new hooks wait for them (islands explored,
  distance sailed, a home, gifts for the partner, the relationship's top, wanted cleared on islands, wealth, rare fish).
- Titles are kept (Quests "Titles") but not shown yet (phase 5: titles shown and chosen).
- next-ai-5.5.7.md section 2 and before stand.

## 3. NEXT: phase 3, daily quests (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions 44 to 49 (next-ai-5.5.3.md), 50 and 51
(next-ai-5.5.4.md), 52 to 54 (next-ai-5.5.5.md, repeated here), and:
55. (5.5.7) The attributes' strengths (Vitality +2 health a point; the most each gives: Endurance half the damage, Combat double,
    Fruit +80%, Visual +25% dodge, Conqueror's +60% range and +80% stun) and the XP curve (6,500 to level 25, 5.7 million to 350).
    Stronger, weaker? Default: as is (all in config/hexpiece-progression.json).
56. (5.5.7) N needs 40 Fruit points (the owner named Z X C V B and the Awakening only). Default: 40.
57. (5.5.8) Quest rewards pay emeralds as the money (the mod's shops take emeralds). Berries instead? Default: emeralds.
52. (5.5.5) A crew is one side only (pirates with pirates, Marines with Marines). Mixed crews? Default: one side.
53. (5.5.5) Crewmates can never hurt one another, nor each other's ships, and the Conqueror's Haki passes them by (no sparring). A
    sparring switch? Default: as is.
54. (5.5.5) Crews are run from a fourth page of the log (P). The owner's Progression list makes P two tabs (Masteries, Quests): the crew
    page moves to a third tab there, or to the ship's hammer? Default: a third tab.
