# HexPiece: handoff at 5.5.0 (Village 2.0), then THE REST OF THE OWNER'S LIST (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.0; it holds everything of `claude/nice-bell-gam7qf`,
5.4.8). Fetch it first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English. Check the
runs with `gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- **docs/handoff/owner-requests-5.4.8.md: the owner's list, verbatim, item by item, with their additions of 2026-12-09 at its end**
  (the respawn point dropped for /hp board; the Ryou lag; the Gura logo; the renders rule).
- **docs/handoff/owner-requests-progression.md: the owner's NEXT list (the Progression, Masteries & Quest Overhaul, then the one /hp
  command), verbatim, with notes. After the current list, before the full review.**
- **docs/handoff/next-ai-5.4.9.md (whole: what 5.4.9 made, its rules and questions; all of it stands).**
- docs/handoff/next-ai-5.4.8.md (whole: its section 3e is the next work), next-ai-5.4.7.md, next-ai-5.4.6.md, next-ai-5.4.5.md,
  next-ai-5.4.4.md (its reading list, its section 3b VILLAGE 2.0, its rules in section 7).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE OWNER, 2026-12-09 (Execution Efficiency Protocol):** maximum speed without compromising quality: work in parallel, batch, never
re-read what has not changed, reuse what exists, decide technical things yourself; never skip a feature, never a placeholder or a TODO,
never claim done unverified; targeted checks while building, a full validation at the end, no needless full rebuilds.

**THE RENDERS RULE (the owner, 2026-12-09):** "at the end of each to-do list article I insist I get a picture of whatever render is
possible (for new things, not bug fixes ...)". Every new thing (a model, an effect, a menu, an icon) ends with its renders SENT to the
owner (SendUserFile), besides judging them yourself.

**THE WEEKLY USAGE (the owner, 2026-12-08):** "at 99%, we're gonna call it a day ... When it reaches 99, a handoff is to be written, push
the final version that we got, and calling it a day." CLAUDE.md's usage rule says the same.

**THE WAKE-UPS:** as next-ai-5.4.4.md says (list_triggers first, then send_later 305 minutes, human_schedule, "HexPiece wake-up (every
5h05)", the same message). Start your own chain; an old session's chain lands in the old session.

**FIRST PERSON IS CANCELLED.**

**THE ORDER, FROM HERE:**
1. Check 5.5.0's runs are green (if not, fix that first).
2. **More ships at sea** (items 1, 3, 4): pirates more often and some passing by, civilian passenger ships (robbable: npc/Robbery has the
   rules), sea beasts attacking ships (next-ai-5.4.8.md section 3e).
3. Then the Navy combat, the ships' lag, the hull collection, crews, the waiting questions (next-ai-5.4.9.md section 6), as
   next-ai-5.4.4.md says.
4. **The owner's next list:** docs/handoff/owner-requests-progression.md (the Progression, Masteries & Quest Overhaul, then the one /hp:
   5.4.9 already rebuilt /hp, next-ai-5.4.9.md 1a; and, also last, the fruits' sea weakness only when FULLY under water).
5. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.4.9 | /hp board, one ship each, safe upgrades, the Boarding Hook, robberies and the Navy's pay, the Ryou lag and speed, the Gura logo | green (Build and Release) |
| 5.5.0 | Village 2.0 | this push: check |

## 1. What 5.5.0 made (item 14 of the list; release notes 5.5.0)

- **The data:** tools/village2_build.py writes data/hexhaki/structures/village2/ (80 pieces), worldgen/template_pool/village2/ (12 pools),
  worldgen/processor_list/village2/ (5) and licenses/village2/ from two pinned zips in input/village/ (each with its licence and
  SOURCE.txt): Repurposed Structures' oak village (LGPL-3.0: town centres, streets, 36 houses, decor, terminators, pools, processors;
  its zombie village, villagers, iron golem pool, own pillar processor and lily feature left out; its chests' loot vanilla's plains
  house; every name moved into hexhaki:village2/) and Fisherman's Coast's lighthouse (Apache-2.0, NOTICE; an entrance jigsaw added at
  its north door's ledge; its villager and frames stripped; its chest's loot vanilla's fisher). Its other buildings stand on piles over
  water: not used. RS's "ocean" village is underwater: not used. Every write is read back; no other mod's name anywhere; every pool,
  piece and processor named is written.
- **Ours:** the tavern (15 x 11: the bar counter, barrels, brewing stand, stools, four tables, a brick hearth with a campfire, lanterns
  under the beams, a jukebox; the innkeeper look 7, three pirates, a local), the kitchen (11 x 9: furnaces and smokers under a brick
  hood, a campfire and chimney, barrels, a cauldron, a crafting table, a long table; a cook look 12 or 13), and people pieces (the
  villagers' shape: 1 x 3 x 1, a bottom jigsaw, one entity): townsfolk of every trade's look, pirates, an innkeeper. Every person
  HexPieceStays.
- **Every village has its shipwright, tavern and kitchen:** each town centre's first villager spot is the pool village2/shipwright, its
  first street the pool village2/main_street (RS's straight_06 with its side places nearest its middle the tavern's (west) and the
  kitchen's (east), its other side places left open: the game tries a piece's places in a shuffled order, a house beside them took
  their room). tools/village2_layout.py (a simplified jigsaw placement: shuffled weights, turns, connectors named as targets, box
  overlap with all but the parent, depth 6, 80 blocks) found the tavern and the kitchen in 40 villages of 40, about 28 houses and 22
  people a village.
- **Never on the water:** world/VillageGround.dry (the start and rings at 28 and 56 blocks, 8 spokes, every point TreasureRules.ground:
  island field and river field from the world's seed) asked by mixin/StructureMixin on Structure.findValidGenerationPoint (m_262864_,
  RETURN, our structure by its registry name). The biome tag is #minecraft:is_overworld (the ground decides). sea_village.json: jigsaw,
  start village2/town_centers, size 6, absolute 0, use_expansion_hack. The old villages (village/, tools/village_build.py) are deleted.
- **Tests:** WorldTests.villages (the structure, every pool's names, every piece a structure naming no other mod and no villager, every
  town centre's shipwright and main street, the tavern's and kitchen's contents and entrances, the licences; VillageGround on 400
  spots: none at sea).
- **Renders (judged, SENT to the owner):** docs/images/village2-a-5.5.0.png, village2-b-5.5.0.png (whole villages, flat ground),
  village2-tavern-kitchen-5.5.0.png (outside, then cut away). tools/structure_view.py draws any structure file (--corner, --cut).

## 2. Defects I named and left

- The layout preview is a simplified jigsaw placement on flat ground: real worlds follow the island's ground and the game's own shape
  checks; the 40-of-40 tavern and kitchen is the preview's, not proven in game.
- The renders are cube colours: furniture shapes (stairs, slabs, lanterns) are not drawn as they are.
- A village's rim (beyond 56 blocks) may reach a coast: its paths over water become planks (RS's path processor), a house there may
  stand partly over the beach.
- People are persistent (HexPieceStays): about 22 a village; many villages loaded at once are many NPCs (the full review's lag pass).
- next-ai-5.4.9.md section 2 stands.

## 3. NEXT: more ships at sea (items 1, 3, 4)

As next-ai-5.4.8.md section 3e. A civilian passenger ship's townsfolk are robbable by npc/Robbery's rules.

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7, all of them
(copy them into the next handoff), plus:
- (5.5.0) Third-party structures: only with a licence that lets them ship (LGPL, Apache, CC0, CC-BY), pinned in input/ with their
  licence, every foreign name moved into ours, the licence and the changes shipped in data/hexhaki/licenses/.
- (5.5.0) A village piece's guaranteed building: a dedicated pool on a dedicated connector (the main street), never a weight.
