# HexPiece: handoff at 5.7.7 (the full review, step 5: what the one power system left behind, and resources nothing uses) (read next-ai-5.7.6.md, next-ai-5.7.5.md, next-ai-5.7.4.md, next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.7.7)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORK THIS BRANCH AT ONCE (2026-12-11).** 5.7.1 and 5.7.3
are session A's; 5.7.2, 5.7.4, 5.7.5, 5.7.6 and 5.7.7 are session B's. `git fetch` before every push, read the newest handoff before
starting an item, and say in your handoff which item you take next. Their work comes first: never redo or overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 to 5.7.7 did.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.7.4 | The full review, step 2: the P menu's Style & Haki leftovers (session B) | Release: check (its Build was cancelled by 5.7.5's push, as the workflow's concurrency does) |
| 5.7.5 | The full review, step 3: dead code swept out (session B) | check |
| 5.7.6 | The full review, step 4: values kept for nothing, what the server says twice (a world event's outcome stuck on the HUD), the frame's boss searches (session B) | check |
| 5.7.7 | The full review, step 5: what the one power system left behind; the will page (session B) | pushed with this handoff: check |

## 1. What 5.7.7 made

- **server/WillDeeds, removed whole.** 4.4.9's Conqueror's mastery by the will's deeds: handlers on every LivingDeathEvent,
  LivingHurtEvent, TradeWithVillagerEvent, AdvancementEarnEvent and EntityPlaceEvent, explore() every 40 ticks from
  RyouServer.playerTick (a King's biomes and 512-block lands written into the player's HexPiece data: WillBiomes, WillLands,
  WillLandCount, up to 2000 lands) and shipBroken() from FleetShip's hits. Every one ended in HakiProgression.award, which
  patch/PiecePatch has rerouted to OnePower.award (nothing) since 5.7.0. Its one live line, the villager trade's
  Quests.post(TRADE, "villager"), is now Quests.traded. Old saves keep the three keys unread (NO OLD WORLDS: no clean-up).
- **ObservationServer:** its three HakiProgression.award calls (every held tick, and each dodge of a blow or a ball) removed.
  A sweep finds no other call into the rerouted trainers (HakiProgression.award and tickPassive, FruitData.award, GearData.addXp)
  and no mastery written anywhere but OnePower.
- **The will page (ui/WillView, renders before and after sent to the owner):** "Its mastery grows by:" is now "What drives it:"
  (the deeds are the will's character, no longer what earns mastery); the intro's "what makes it grow" is "what drives it"; the
  chat line as a will is found (WillServer.set) says "What drives it:". The two panels' labels were cut on every will ("Haki: Red
  and Bl...", "Ryou: Red & Yell..."): each panel now has "Haki" or "Ryou" (WillView.KIND, softer) over the colour's whole name, the
  sphere and the fist centred in what is left (checked at 960x600 and 854x480: the longest, "Gold and Yellow", fits the small one).
  ConquerorWill.deeds' doc and WillServer's doc no longer speak of mastery.

- **Resources nothing uses (claimed for 5.7.8 at first, done here):** every file of src/main/resources' assets checked against
  src/main/java, the built jar's JSON (build.py generates the katanas' and guns' item models, hence their *_icon textures) and the
  original jar's strings. Removed: sounds/piece/conqueror/web (thunder1 to 3 and their SOURCES.txt: 2.9.4's Conqueror's web clips,
  played by nothing since 5.0.2 put the owner's own on every Conqueror's event; sounds.json checked strictly, every other .ogg is
  named there), player_animation/pika_test.json (2.9.0's "test" clip, named nowhere), tools/conqueror_sounds.py (it only wrote that
  folder). ConquerorMix's docs and conqueror/SOURCES.txt now say the owner's recordings play. Checked and kept: the 56 other clips
  named nowhere literally (sword_*_napoleon and *_mace_haki derived from the mace clips, each one's mace clip exists; the gun_ and
  rifle_ sets; conqueror_<side>_release(_partial) and *_armed), the NPC skins (looks: 12 pirates and Marines, 12 children, 14
  townsfolk, each with _closed), and the 51 lang keys of items registered by built names (katana_, gun_, the fruits).
- **5.7.6's claim, looked at and left:** the client's per-tick entity searches (only BoardingClient's, a box of LINE + 8 round the
  player each tick: cheap) and the 19 HUD overlays' per-frame work. Each returns at once with nothing to show. AbilityHud builds its
  small Input record every frame and lays out (measures text) only when it changes; building it once a tick would delay the HUD after
  R by up to 50 ms, and the owner asked for it at once (5.7.0). QuestHud filters about 30 lines and formats a few numbers a frame.
  Nothing there is worth the risk of a change.

## 2. Still to do

- **Noticed, not changed (the owner's call):** ObservationServer.dodgesBall (a gun's ball dodged with Visual Haki) does not post
  the DODGE quest deed; the dodge of a blow does. If the owner wants bullets to count for "dodge" quests, it is one line.
- **Session B TAKES THIS NEXT (5.7.8): tools/ generators whose outputs nothing uses any more** (THE FULL REVIEW's "Remove redundant
  stuff"): each tools/*.py and tools/preview class, whether what it writes is still in the jar or still read by a test, and the
  ones only for removed things (as conqueror_sounds.py was) removed with their mentions. Never the owner's files.
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
