# HexPiece: handoff at 5.6.0 (the owner's Progression list, phase 5: faction and island quests, the rest of the long-term quests, titles), then phase 6 (timed world events) (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.6.0). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.5.9.md (phase 4), next-ai-5.5.8.md (phases 2 and 3), next-ai-5.5.7.md (phase 1), next-ai-5.5.6.md,
  next-ai-5.5.5.md, next-ai-5.5.4.md, next-ai-5.5.3.md and next-ai-5.5.2.md (whole: their rules and questions stand),
  next-ai-5.5.1.md, next-ai-5.5.0.md, next-ai-5.4.9.md.
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions), **docs/handoff/owner-requests-progression.md (the owner's list now
  being built) and docs/handoff/progression-plan.md (its phases, in order)**.
- Before any ship work: next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **Every standing rule of next-ai-5.5.3.md
stands** (the owner's words, the Efficiency Protocol, the renders rule, the weekly usage, the wake-ups, first person cancelled, no old
worlds, one Fruit card and one Style card).

**THE ORDER, FROM HERE:**
1. Check 5.6.0's runs are green (if not, fix that first).
2. **The owner's Progression list, phase 6 onward** (docs/handoff/progression-plan.md: 6 timed world events, 7 the one /hp, 8 the sea
   weakness only fully under water). Ask the waiting questions once along the way, carry on with the defaults.
3. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.7 | Progression phase 1: levels, attributes, the Masteries page, the health bar | check |
| 5.5.8 | Progression phases 2 and 3: quests, daily quests | check |
| 5.5.9 | Progression phase 4: each Haki unlocked by its own quest chain | check |
| 5.6.0 | Progression phase 5: faction and island quests, the rest of the long-term quests, titles | this push: check |

## 1. What 5.6.0 made (release notes 5.6.0)

- **quest/Deed**: ISLAND (detail the island's number, wanted/WantedRules.island), SAIL (count the blocks; detail "escort" within
  Quests.ESCORT 64 of a passenger ship, SeaShips.CIVILIAN), WANTED and WANTED_CLEAR (detail the island), HOME_SAFE (the stars cooled on
  the family's island), DEVOTED (the partner's trust at its top), WEALTH (emeralds carried: a value reached).
- **server/Quests.explore** (from its 5 s tick): ISLAND on the ground on an island's shape, off any ship; WEALTH; SAIL by the ship under
  the player (or ridden: the helm, a gun), never a jump of 400 or more (a teleport), SAILING forgotten at logout.
- **Faction quests** (QuestBook.faction, Kind FACTION, 6 pirate, 6 Marine, 7 neutral): paid once a WEEK (quest/Dailies.WEEK 7
  rotations on the dailies' unmovable clock; Dailies.week, weekLeft; the save's "Week" key clears them); the other side's never sent
  (Quests.sync); the Marines' and neutral ones closed while the player has wanted stars where they stand ("Closed while you are wanted
  on this island"). The heading on the tab counts down to the next week (S2CQuests.weekLeft, QuestsView.weekSecondsLeft).
- **Long-term**: lt_islands_5/25, lt_sail_10k/100k, lt_wanted_3, lt_clear_3, lt_wealth, lt_rare_fish, rf_romantic_dinner,
  rf_true_love, rf_home (requires rf_marry: a bed set aboard, FURNISH "*bed"), rf_provider, rf_bonds, rf_safe_haven (requires
  rf_marry: HOME_SAFE; FamilyServer.homeIsland, the island where they wed, saved as "HomeIsland").
- **server/SeaTalkServer**: gift() (a meal, the flowers tag or a jewel, JEWELS, to one's partner or own child, once a day each, trust
  +GIFT_REGARD, FAMILY_GIFT "partner:meal" and the like, DEVOTED at the top); a talk with one's child FAMILY_TALK once a day; a civilian
  won't talk to a player with wanted stars where they stand (WANTED_LINES) unless they are partners.
- **server/WantedServer**: WANTED on an island's first star, WANTED_CLEAR when it cools (HOME_SAFE too on the family's island).
- **server/ProgressServer.fished**: a rare catch (RARE_CATCHES among the drops, ItemFishedEvent.getDrops) posts FISH "rare".
- **Titles**: earned by quests (Reward.titled), worn with C2SQuest "title:NAME" (Quests.wear; "" none), sent in S2CQuests (titles,
  title); ui/MasteriesView's glance "Known as" with a Change button (hover "title": QuestsView.nextTitle steps through them and back to
  none); ui/LogbookView's ship scene shows the worn title.
- Tests: QuestTests.phase5 (the new quests, sides, wealth reached, a bed, titles in turn, the week's clock and countdown, escort miles,
  the safe haven, every Deed posted by some system).
- Renders (judged, SENT): docs/images/quests-faction-5.6.0.png (the faction section with its countdown, the Explore filter, the family's
  locked "A Place to Call Home", the title worn with Change lit).

## 2. Defects I named and left

- Only the owner can see the quests in game. The island count needs a village island's shape (WantedServer.shape), as the wanted
  stars do: islands without one never count.
- "Escort Duty" counts any passenger ship within 64 blocks, whoever sails her (the sea's own, never a player's).
- next-ai-5.5.9.md section 2 and before stand.

## 3. NEXT: phase 6, the timed world events (THE ORDER above; the eleven of the owner's list, docs/handoff/owner-requests-progression.md
section 4: countdowns, participation requirements, objectives, difficulty by who takes part, rewards by contribution, crews together).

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
