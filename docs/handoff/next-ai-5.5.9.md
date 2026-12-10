# HexPiece: handoff at 5.5.9 (the owner's Progression list, phase 4: each Haki unlocked by its own quest chain), then phase 5 (faction, island and the rest of the long-term quests, titles) (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.9). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.5.8.md (phases 2 and 3), next-ai-5.5.7.md (phase 1), next-ai-5.5.6.md, next-ai-5.5.5.md, next-ai-5.5.4.md, next-ai-5.5.3.md and next-ai-5.5.2.md (whole: their rules and
  questions stand),
  next-ai-5.5.1.md, next-ai-5.5.0.md, next-ai-5.4.9.md.
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions), **docs/handoff/owner-requests-progression.md (the owner's list now
  being built) and docs/handoff/progression-plan.md (its phases, in order)**.
- Before any ship work: next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **Every standing rule of next-ai-5.5.3.md
stands** (the owner's words, the Efficiency Protocol, the renders rule, the weekly usage, the wake-ups, first person cancelled, no old
worlds, one Fruit card and one Style card).

**THE ORDER, FROM HERE:**
1. Check 5.5.9's runs are green (if not, fix that first).
2. **The owner's Progression list, phase 5 onward** (docs/handoff/progression-plan.md: 5 faction, island and the rest of the long-term
   quests and titles shown, 6 timed world events, 7 the one /hp, 8 the sea weakness only fully under water). Ask the waiting questions
   once along the way, carry on with the defaults.
3. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.7 | Progression phase 1: levels, attributes, the Masteries page, the health bar | check |
| 5.5.8 | Progression phases 2 and 3: quests, daily quests | check |
| 5.5.9 | Progression phase 4: each Haki unlocked by its own quest chain | this push: check |

## 1. What 5.5.9 made (release notes 5.5.9)

- **quest/QuestDef**: requires (the stage before) and unlocks (a power) on every quest (the short constructor: none); Objective.reach
  (a value reached: its highest kept, never summed) and a "*" filter (the text anywhere in the detail: "*:officer", "*:captain").
- **quest/Deed**: MASTERY (where a mastery stands: ProgressServer's tick every 5 s posts each Haki's), KILL_COATED (a foe beaten with
  Armament on); KILL's detail for a sea fighter is "npc:<side>:<grunt|officer|captain>" (its rank()).
- **quest/QuestBook.chain**: "pq_<power>_1..3" for ARMAMENT 25, OBSERVATION 50, CONQUEROR 100, RYOU 175, FUTURE_SIGHT 250,
  ADVANCED_CONQUEROR 350 (Kind PROGRESSION, Category HAKI), each stage after the one before (Quests.open checks requires), the third
  a trial unlocking the power; unlocking(power), first(power).
- **server/HakiGates**: open(player, power) (op mode: all; else the unlocking quest done), refuse (told which level opens it, once in 3 s),
  armamentLocked (switching off always allowed), conquerorLocked. Gated: PiecePatch.hakiGates (the heads of the original's
  HakiServerController.toggleArmament and beginConqueror: GATED), ObservationServer.hold, ConquerorGust.begin, RyouServer.afterArmament,
  ConquerorRelease (the full-power release: joy, maxHold and its storm (Release.full, no longer final) off, power under 0.95; forceMax
  returns), ObservationServer.chance (+FUTURE_SIGHT 0.10 once Advanced Visual is open). Client: FutureSight.active and the HUD's Haki
  chips (AbilityPanel.haki) by QuestsView.unlocked(power) (true until the server has said).
- ui/QuestsView: a locked stage says "Lv N" (level short) or "next" (the stage before not done); its detail says why.
- Tests: QuestTests.chains (levels, stages, unlocks, reach, "*", every gate wired).
- Renders (judged, SENT): docs/images/haki-quests-5.5.9.png.

## 2. Defects I named and left

- Only the owner can see the gates in game; the original's own key handling may show a charge's first frame before beginConqueror
  refuses (the refusal is at its start).
- The 5.5.2 rule "Haki is on the moment the player finishes the welcome screen" keeps the Haki switch on; each power now waits for its
  quest (the newer list). Question 58.
- next-ai-5.5.8.md section 2 and before stand.

## 3. NEXT: phase 5 (THE ORDER above).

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
